#!/usr/bin/env python3
"""QA Eng Agent executor for CMart POS PRs.

Is: executor + reporter + merge blocker
Isn't: inventing coverage from nothing, or deciding product priority
"""

from __future__ import annotations

import argparse
import json
import os
import re
import subprocess
import sys
import time
import urllib.request
from datetime import datetime, timedelta, timezone
from pathlib import Path

UTC8 = timezone(timedelta(hours=8))

MODULE_RULES = [
    (r"^src/cmart/ui/auth/|^src/cmart/service/AuthService\.java$|^src/cmart/security/", "Auth & User"),
    (r"^src/cmart/ui/admin/|^src/cmart/service/UserAdminService\.java$", "Auth & User"),
    (r"^src/cmart/ui/sale/|^src/cmart/service/SaleService\.java$|^src/cmart/dao/SaleDao\.java$|^src/cmart/model/Sale|^src/cmart/util/Money\.java$|^src/cmart/util/PackMath\.java$|^src/cmart/util/CreditRules\.java$", "Sales"),
    (r"^src/cmart/ui/invoice/|^src/cmart/service/InvoiceService\.java$|^src/cmart/dao/CustomerPaymentDao\.java$", "Invoices"),
    (r"^src/cmart/ui/product/|^src/cmart/service/ProductService\.java$|^src/cmart/dao/ProductDao\.java$|^src/cmart/model/Product\.java$", "Products"),
    (r"^src/cmart/ui/customer/|^src/cmart/service/CustomerService\.java$|^src/cmart/dao/CustomerDao\.java$|^src/cmart/model/Customer\.java$", "Customers"),
    (r"^src/cmart/ui/supplier/|^src/cmart/service/SupplierService\.java$|^src/cmart/dao/SupplierDao\.java$|^src/cmart/model/Supplier\.java$", "Suppliers"),
    (r"^src/cmart/ui/employee/|^src/cmart/service/EmployeeService\.java$|^src/cmart/dao/EmployeeDao\.java$|^src/cmart/model/Employee\.java$", "Employees"),
    (r"^src/cmart/ui/attendance/|^src/cmart/service/AttendanceService\.java$|^src/cmart/dao/AttendanceDao\.java$|^src/cmart/model/Attendance\.java$", "Attendance"),
    (r"^src/cmart/ui/expense/|^src/cmart/service/ExpenseService\.java$|^src/cmart/dao/ExpenseDao\.java$|^src/cmart/model/Expense\.java$", "Expenses"),
    (r"^src/cmart/ui/stock/|^src/cmart/service/StockAdjustService\.java$|^src/cmart/dao/StockAdjustDao\.java$", "Stock adjust"),
    (r"^src/cmart/ui/purchase/|^src/cmart/service/PurchaseService\.java$|^src/cmart/dao/PurchaseDao\.java$|^src/cmart/util/ReceiveMath\.java$", "Purchase"),
    (r"^src/cmart/ui/refund/|^src/cmart/service/ReturnService\.java$|^src/cmart/dao/ReturnDao\.java$", "Returns"),
    (r"^src/cmart/ui/shift/|^src/cmart/service/ShiftService\.java$|^src/cmart/dao/ShiftDao\.java$|^src/cmart/util/ShiftWindow\.java$", "Cashier shift"),
    (r"^src/cmart/ui/dashboard/|^src/cmart/service/DashboardService\.java$|^src/cmart/dao/DashboardDao\.java$", "Dashboard"),
    (r"^src/cmart/ui/settings/|^src/cmart/service/SettingService\.java$|^src/cmart/ui/onboarding/", "Settings"),
    (r"^src/cmart/ui/report/|^src/cmart/resources/reports/|^src/cmart/service/BusinessReportService\.java$|^src/cmart/service/PayablesService\.java$", "Reports"),
    (r"^src/cmart/ui/phase6/", "Phase 6 stubs"),
    (r"^src/cmart/db/|^src/cmart/config/|^sql/", "Database"),
    (r"^src/cmart/ui/shell/|^src/cmart/ui/theme/", "Shell / Home"),
    (r"^test/", "QA harness"),
    (r"^\.github/agents/|^\.github/workflows/qa_|^scripts/qa_agent\.py$", "QA Agent"),
]

# Product modules that require related tests when touched (QA harness / QA Agent exempt).
COVERAGE_REQUIRED = {
    "Auth & User",
    "Sales",
    "Invoices",
    "Products",
    "Customers",
    "Suppliers",
    "Employees",
    "Attendance",
    "Expenses",
    "Stock adjust",
    "Purchase",
    "Returns",
    "Cashier shift",
    "Dashboard",
    "Settings",
    "Reports",
    "Phase 6 stubs",
    "Database",
    "Shell / Home",
}

MODULE_TEST_HINTS = {
    "Auth & User": ["Auth", "Login", "Password", "User", "Session", "Role", "Recovery"],
    "Sales": ["Sale", "Money", "Cart", "Checkout", "NonNegative", "PackMath", "CreditRules"],
    "Invoices": ["Invoice", "CreditRules", "Payment"],
    "Products": ["Product", "PackMath"],
    "Customers": ["Customer", "PartyValidation"],
    "Suppliers": ["Supplier", "PartyValidation"],
    "Employees": ["Employee", "PartyValidation"],
    "Attendance": ["Attendance"],
    "Expenses": ["Expense"],
    "Stock adjust": ["Stock", "StockAdjust"],
    "Purchase": ["Purchase", "Receive"],
    "Returns": ["Return", "Refund"],
    "Cashier shift": ["Shift"],
    "Dashboard": ["Dashboard"],
    "Settings": ["Setting", "Theme", "Onboarding"],
    "Reports": ["Report", "Payables", "BusinessReport"],
    "Phase 6 stubs": ["Phase6"],
    "Database": ["Schema", "Connection", "Dao", "AppInfo"],
    "Shell / Home": ["Home", "PanelLoader", "UiTheme"],
}


def run(cmd: list[str], cwd: Path) -> subprocess.CompletedProcess:
    return subprocess.run(cmd, cwd=str(cwd), text=True, capture_output=True)


def git_changed_files(repo: Path, base_ref: str) -> list[str]:
    fetch = run(["git", "fetch", "origin", base_ref, "--depth=0"], repo)
    # shallow clones may need merge-base; fall back to diff against origin/base
    merge = run(["git", "merge-base", f"origin/{base_ref}", "HEAD"], repo)
    if merge.returncode == 0 and merge.stdout.strip():
        base = merge.stdout.strip()
    else:
        base = f"origin/{base_ref}"
    diff = run(["git", "diff", "--name-only", f"{base}...HEAD"], repo)
    if diff.returncode != 0:
        diff = run(["git", "diff", "--name-only", f"origin/{base_ref}...HEAD"], repo)
    files = [line.strip().replace("\\", "/") for line in diff.stdout.splitlines() if line.strip()]
    return files


def map_modules(files: list[str]) -> dict[str, list[str]]:
    hit: dict[str, list[str]] = {}
    for path in files:
        for pattern, module in MODULE_RULES:
            if re.search(pattern, path):
                hit.setdefault(module, []).append(path)
    return hit


def list_java(root: Path) -> list[Path]:
    return sorted(root.rglob("*.java"))


def write_sources_list(paths: list[Path], out: Path, repo: Path) -> None:
    lines = []
    for path in paths:
        try:
            rel = path.resolve().relative_to(repo.resolve())
        except ValueError:
            rel = path
        entry = str(rel).replace("\\", "/")
        if " " in entry:
            entry = f'"{entry}"'
        lines.append(entry)
    out.write_text("\n".join(lines) + "\n", encoding="utf-8")


def compile_sources(repo: Path, out_dir: Path) -> tuple[bool, str, float]:
    src_files = list_java(repo / "src")
    if not src_files:
        return False, "No Java sources under src/", 0.0
    out_dir.mkdir(parents=True, exist_ok=True)
    args_file = out_dir / "sources.argfile"
    write_sources_list(src_files, args_file, repo)
    # Relative paths avoid Windows drive / space breakage with @argfile.
    rel_out = out_dir.relative_to(repo).as_posix()
    rel_args = args_file.relative_to(repo).as_posix()
    classpath = "lib/*"
    started = time.time()
    proc = run(
        [
            "javac",
            "-encoding",
            "UTF-8",
            "-source",
            "8",
            "-target",
            "8",
            "-cp",
            classpath,
            "-d",
            rel_out,
            f"@{rel_args}",
        ],
        repo,
    )
    duration = time.time() - started
    log = (proc.stdout or "") + (proc.stderr or "")
    return proc.returncode == 0, log, duration


def ensure_junit(repo: Path) -> Path:
    junit_dir = repo / ".qa-tools" / "junit"
    junit_dir.mkdir(parents=True, exist_ok=True)
    jars = {
        "junit-platform-console-standalone-1.10.2.jar": (
            "https://repo1.maven.org/maven2/org/junit/platform/"
            "junit-platform-console-standalone/1.10.2/"
            "junit-platform-console-standalone-1.10.2.jar"
        )
    }
    for name, url in jars.items():
        path = junit_dir / name
        if not path.exists():
            urllib.request.urlretrieve(url, path)
    return junit_dir / "junit-platform-console-standalone-1.10.2.jar"


def compile_and_run_tests(repo: Path, classes_dir: Path) -> tuple[int, int, int, str, float, list[dict]]:
    """Returns total, passed, failed, log, duration, failure details."""
    test_root = repo / "test"
    test_files = list_java(test_root)
    if not test_files:
        return 0, 0, 0, "No tests under test/.\n", 0.0, []

    junit_jar = ensure_junit(repo)
    test_classes = repo / "build" / "qa-test-classes"
    test_classes.mkdir(parents=True, exist_ok=True)
    args_file = test_classes / "tests.argfile"
    write_sources_list(test_files, args_file, repo)
    rel_classes = classes_dir.relative_to(repo).as_posix()
    rel_test_classes = test_classes.relative_to(repo).as_posix()
    rel_junit = junit_jar.relative_to(repo).as_posix()
    rel_args = args_file.relative_to(repo).as_posix()
    # javac accepts lib/*; keep compile classpath simple.
    compile_cp = os.pathsep.join([rel_classes, "lib/*", rel_junit])

    started = time.time()
    compile_proc = run(
        [
            "javac",
            "-encoding",
            "UTF-8",
            "-source",
            "8",
            "-target",
            "8",
            "-cp",
            compile_cp,
            "-d",
            rel_test_classes,
            f"@{rel_args}",
        ],
        repo,
    )
    if compile_proc.returncode != 0:
        log = (compile_proc.stdout or "") + (compile_proc.stderr or "")
        return 1, 0, 1, log, time.time() - started, [
            {
                "module": "QA harness",
                "item": "Test sources failed to compile",
                "severity": "High",
                "detail": log[-4000:],
                "fix": "Fix compilation errors under test/.",
            }
        ]

    reports_dir = repo / "build" / "qa-test-reports"
    reports_dir.mkdir(parents=True, exist_ok=True)
    rel_reports = reports_dir.relative_to(repo).as_posix()
    # Exclude groovy/jasper from the JUnit runtime CP — old groovy breaks ConsoleLauncher on JDK 17+.
    skip_libs = {"groovy-all-2.0.1.jar", "jasperreports-5.6.0.jar"}
    lib_jars = [
        p.relative_to(repo).as_posix()
        for p in sorted((repo / "lib").glob("*.jar"))
        if p.name not in skip_libs
    ]
    run_cp = os.pathsep.join([rel_test_classes, rel_classes, rel_junit] + lib_jars)
    # Do not use `java -jar` here — it ignores -cp. Launch ConsoleLauncher on the classpath.
    run_proc = run(
        [
            "java",
            "-cp",
            run_cp,
            "org.junit.platform.console.ConsoleLauncher",
            "execute",
            "--scan-class-path",
            rel_test_classes,
            f"--reports-dir={rel_reports}",
            "--details=tree",
        ],
        repo,
    )
    duration = time.time() - started
    log = (run_proc.stdout or "") + (run_proc.stderr or "")
    total, passed, failed = parse_junit_counts(log, reports_dir)
    failures = parse_junit_failures(log)
    if run_proc.returncode != 0 and failed == 0:
        failed = max(1, failed)
        total = max(total, failed)
        if not failures:
            failures.append(
                {
                    "module": "QA harness",
                    "item": "JUnit exited non-zero",
                    "severity": "High",
                    "detail": log[-4000:],
                    "fix": "Inspect JUnit console output and fix failing tests.",
                }
            )
    return total, passed, failed, log, duration, failures


def parse_junit_counts(log: str, reports_dir: Path) -> tuple[int, int, int]:
    found_m = re.search(r"(\d+)\s+tests?\s+found", log)
    ok_m = re.search(r"(\d+)\s+tests?\s+successful", log)
    bad_m = re.search(r"(\d+)\s+tests?\s+failed", log)
    if found_m and ok_m and bad_m:
        return int(found_m.group(1)), int(ok_m.group(1)), int(bad_m.group(1))

    xml = list(reports_dir.glob("**/TEST-*.xml")) if reports_dir.exists() else []
    if not xml:
        return 0, 0, 0
    found = ok = bad = 0
    for path in xml:
        text = path.read_text(encoding="utf-8", errors="ignore")
        tm = re.search(r'tests="(\d+)"', text)
        fm = re.search(r'failures="(\d+)"', text)
        em = re.search(r'errors="(\d+)"', text)
        t = int(tm.group(1)) if tm else 0
        f = int(fm.group(1)) if fm else 0
        e = int(em.group(1)) if em else 0
        found += t
        bad += f + e
        ok += max(0, t - f - e)
    return found, ok, bad


def parse_junit_failures(log: str) -> list[dict]:
    failures: list[dict] = []
    for block in re.finditer(r"([^:\n]+):(\d+)[^\n]*\n([\s\S]*?)(?=\n\n|\Z)", log):
        # Keep conservative: only mark lines that look like assertion failures
        pass
    for line in log.splitlines():
        if "AssertionFailedError" in line or "expected:" in line.lower():
            failures.append(
                {
                    "module": "QA harness",
                    "item": line.strip()[:200],
                    "severity": "High",
                    "detail": line.strip(),
                    "fix": "Inspect the failing assertion and align code or test expectation.",
                }
            )
    if "tests failed" in log and not failures and re.search(r"[1-9]\d* tests failed", log):
        failures.append(
            {
                "module": "QA harness",
                "item": "One or more unit tests failed",
                "severity": "High",
                "detail": log[-4000:],
                "fix": "Open the JUnit output above and fix the failing cases.",
            }
        )
    return failures


def module_has_tests(repo: Path, module: str) -> bool:
    hints = MODULE_TEST_HINTS.get(module, [module.split()[0]])
    for path in list_java(repo / "test"):
        name = path.stem
        if any(h.lower() in name.lower() for h in hints):
            return True
    return False


def next_report_id(reports_dir: Path, day: str) -> str:
    existing = list(reports_dir.glob(f"QA-{day}-*.md")) + list(reports_dir.glob(f"{day}-*.md"))
    n = len(existing) + 1
    return f"QA-{day}-{n:03d}"


def render_report(
    *,
    report_id: str,
    generated_at: str,
    pr_number: str,
    pr_title: str,
    branch: str,
    base: str,
    commit: str,
    verdict: str,
    modules: dict[str, list[str]],
    errors: list[dict],
    total: int,
    passed: int,
    failed: int,
    no_coverage: int,
    duration: float,
) -> str:
    lines = [
        "# QA Agent Report",
        "",
        f"- Report ID: {report_id}",
        f"- Generated At: {generated_at} (UTC+8)",
        f'- Triggered By: PR #{pr_number} - "{pr_title}"',
        f"- Branch: {branch} → {base}",
        f"- Commit: {commit}",
        f"- Verdict: {verdict}",
        "",
        "## Affected modules",
        "| Module | Why flagged |",
        "|--------|-------------|",
    ]
    if modules:
        for module, files in sorted(modules.items()):
            why = ", ".join(Path(f).name for f in files[:5])
            if len(files) > 5:
                why += f" (+{len(files) - 5} more)"
            lines.append(f"| {module} | {why} |")
    else:
        lines.append("| _(none mapped)_ | No module paths matched the diff |")

    lines.extend(["", "## ❌ Error Summary", "| # | Module | Error Item | Severity |", "|---|--------|------------|----------|"])
    if errors:
        for i, err in enumerate(errors, 1):
            lines.append(f"| {i} | {err['module']} | {err['item']} | {err['severity']} |")
    else:
        lines.append("| — | — | No errors | — |")

    lines.extend(["", "## 🔍 Detailed Analysis"])
    if errors:
        for i, err in enumerate(errors, 1):
            lines.append(f"### Error {i}: {err['item']}")
            lines.append(f"- Test Case / Check: {err.get('check', err['item'])}")
            lines.append(f"- Root Cause: {err.get('detail', '').strip()[:1500] or 'See workflow logs'}")
            lines.append(f"- Fix Suggestion: {err.get('fix', 'See module owners / MODULES.md')}")
            lines.append("")
    else:
        lines.append("All executed checks passed.")
        lines.append("")

    lines.extend(
        [
            "## 📊 Test Summary",
            "| Total | Passed | Failed | Skipped / No coverage | Duration |",
            "|-------|--------|--------|------------------------|----------|",
            f"| {total} | {passed} | {failed} | {no_coverage} | {duration:.1f}s |",
            "",
            "## ✅ Next Steps",
        ]
    )
    if verdict == "PASS":
        lines.extend(
            [
                "1. QA Agent is green for this commit",
                "2. Merge when other required checks / reviewers are satisfied",
            ]
        )
    else:
        lines.extend(
            [
                "1. Fix errors listed above",
                f"2. Push changes to `{branch}`",
                "3. Agent will re-run automatically",
                "4. Merge blocked until all QA Agent checks pass",
            ]
        )
    lines.append("")
    return "\n".join(lines)


def write_github_output(name: str, value: str) -> None:
    out = os.environ.get("GITHUB_OUTPUT")
    if not out:
        return
    with open(out, "a", encoding="utf-8") as fh:
        if "\n" in value:
            fh.write(f"{name}<<EOF\n{value}\nEOF\n")
        else:
            fh.write(f"{name}={value}\n")


def main() -> int:
    parser = argparse.ArgumentParser(description="CMart QA Eng Agent")
    parser.add_argument("--base", default=os.environ.get("QA_BASE_REF", "main"))
    parser.add_argument("--pr", default=os.environ.get("QA_PR_NUMBER", "0"))
    parser.add_argument("--title", default=os.environ.get("QA_PR_TITLE", "local run"))
    parser.add_argument("--branch", default=os.environ.get("QA_HEAD_REF", "HEAD"))
    parser.add_argument("--commit", default=os.environ.get("QA_COMMIT", ""))
    parser.add_argument("--repo", default=".")
    args = parser.parse_args()

    repo = Path(args.repo).resolve()
    commit = args.commit or run(["git", "rev-parse", "--short", "HEAD"], repo).stdout.strip()
    now = datetime.now(UTC8)
    day = now.strftime("%Y-%m-%d")
    stamp = now.strftime("%Y-%m-%d-%H%M")
    generated_at = now.strftime("%Y-%m-%d %H:%M:%S")

    reports_dir = repo / "docs" / "qa-reports"
    reports_dir.mkdir(parents=True, exist_ok=True)
    try:
        scripts_dir = str(Path(__file__).resolve().parent)
        if scripts_dir not in sys.path:
            sys.path.insert(0, scripts_dir)
        from cleanup_qa_reports import cleanup as cleanup_qa_reports

        removed = cleanup_qa_reports(reports_dir)
        if removed:
            print(
                f"Removed {len(removed)} QA report(s) older than 1 day.",
                file=sys.stderr,
            )
    except Exception as cleanup_error:
        print(f"QA report cleanup skipped: {cleanup_error}", file=sys.stderr)
    report_id = next_report_id(reports_dir, day)

    changed = git_changed_files(repo, args.base)
    modules = map_modules(changed)

    errors: list[dict] = []
    total_duration = 0.0

    classes_dir = repo / "build" / "qa-classes"
    ok_compile, compile_log, d1 = compile_sources(repo, classes_dir)
    total_duration += d1
    if not ok_compile:
        errors.append(
            {
                "module": "Database" if any("db" in f or "config" in f for f in changed) else "QA harness",
                "item": "Project failed to compile",
                "severity": "High",
                "check": "javac src/**/*.java",
                "detail": compile_log[-4000:],
                "fix": "Fix compiler errors before merge. Re-run locally with the same javac command.",
            }
        )

    total = passed = failed = 0
    test_log = ""
    if ok_compile:
        total, passed, failed, test_log, d2, test_errors = compile_and_run_tests(repo, classes_dir)
        total_duration += d2
        errors.extend(test_errors)
        if total == 0 and not test_errors:
            # No tests at all in repo
            for module in sorted(m for m in modules if m in COVERAGE_REQUIRED):
                errors.append(
                    {
                        "module": module,
                        "item": f"No automated tests for module {module}",
                        "severity": "Medium",
                        "check": "coverage honesty",
                        "detail": "test/ has no JUnit cases covering this module.",
                        "fix": "Add baseline JUnit tests under test/ before merging module changes.",
                    }
                )

    no_coverage = 0
    if ok_compile and total > 0:
        for module in sorted(m for m in modules if m in COVERAGE_REQUIRED):
            if not module_has_tests(repo, module):
                no_coverage += 1
                errors.append(
                    {
                        "module": module,
                        "item": f"No automated tests for module {module}",
                        "severity": "Medium",
                        "check": "coverage honesty",
                        "detail": f"Diff touched {module} but no matching test class name hints under test/.",
                        "fix": f"Add tests whose class names relate to: {', '.join(MODULE_TEST_HINTS.get(module, []))}",
                    }
                )

    verdict = "PASS" if not errors else "FAIL"
    report_name = f"{stamp}.md"
    report_path = reports_dir / report_name
    body = render_report(
        report_id=report_id,
        generated_at=generated_at,
        pr_number=str(args.pr),
        pr_title=args.title,
        branch=args.branch,
        base=args.base,
        commit=commit,
        verdict=verdict,
        modules=modules,
        errors=errors,
        total=total,
        passed=passed,
        failed=failed,
        no_coverage=no_coverage,
        duration=total_duration,
    )
    # Append machine logs for debugging
    body += "\n## 📎 Raw logs (truncated)\n\n```text\n"
    body += (compile_log if not ok_compile else test_log)[-6000:]
    body += "\n```\n"
    report_path.write_text(body, encoding="utf-8")

    summary = {
        "verdict": verdict,
        "report": str(report_path.relative_to(repo)).replace("\\", "/"),
        "errors": len(errors),
        "high": sum(1 for e in errors if e["severity"] == "High"),
        "medium": sum(1 for e in errors if e["severity"] == "Medium"),
    }
    (reports_dir / f"{stamp}.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")

    write_github_output("verdict", verdict)
    write_github_output("report_path", summary["report"])
    write_github_output("error_count", str(summary["errors"]))
    comment_lines = []
    if verdict == "PASS":
        comment_lines.append(f"✅ QA Agent: Checks passed. See `{summary['report']}`.")
    else:
        comment_lines.append(f"❌ QA Agent Alert: Checks failed. See `{summary['report']}`.")
        for e in errors[:8]:
            comment_lines.append(f"- [{e['severity']}] {e['module']}: {e['item']}")
    comment = "\n".join(comment_lines)
    write_github_output("pr_comment", comment)
    comment_file = reports_dir / f"{stamp}-comment.md"
    comment_file.write_text(comment + "\n", encoding="utf-8")
    write_github_output("comment_path", str(comment_file.relative_to(repo)).replace("\\", "/"))

    print(body)
    print(f"\nWrote {summary['report']} verdict={verdict}", file=sys.stderr)
    return 0 if verdict == "PASS" else 1


if __name__ == "__main__":
    sys.exit(main())

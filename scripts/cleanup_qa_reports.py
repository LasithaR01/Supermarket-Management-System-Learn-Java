#!/usr/bin/env python3
"""Delete docs/qa-reports/*.md and *.json older than 1 day (UTC+8).

Keeps README.md and .gitkeep forever.
"""

from __future__ import annotations

import argparse
import re
import sys
from datetime import datetime, timedelta, timezone
from pathlib import Path

UTC8 = timezone(timedelta(hours=8))
KEEP_NAMES = {"readme.md", ".gitkeep"}
# 2026-12-03-0111.md / .json / -comment.md
STAMP = re.compile(r"^(\d{4}-\d{2}-\d{2})-(\d{4})")


def report_age_cutoff(now: datetime | None = None) -> datetime:
    current = now or datetime.now(UTC8)
    return current - timedelta(days=1)


def stamped_time(path: Path) -> datetime | None:
    match = STAMP.match(path.name)
    if not match:
        return None
    try:
        return datetime.strptime(
            f"{match.group(1)} {match.group(2)}",
            "%Y-%m-%d %H%M",
        ).replace(tzinfo=UTC8)
    except ValueError:
        return None


def should_delete(path: Path, cutoff: datetime) -> bool:
    if not path.is_file():
        return False
    if path.name.lower() in KEEP_NAMES:
        return False
    if path.suffix.lower() not in {".md", ".json"}:
        return False

    stamped = stamped_time(path)
    if stamped is not None:
        return stamped < cutoff

    # Fallback for unexpected names: use filesystem mtime in UTC+8.
    mtime = datetime.fromtimestamp(path.stat().st_mtime, tz=UTC8)
    return mtime < cutoff


def cleanup(reports_dir: Path, cutoff: datetime | None = None) -> list[Path]:
    limit = cutoff or report_age_cutoff()
    if not reports_dir.is_dir():
        return []
    removed: list[Path] = []
    for path in sorted(reports_dir.iterdir()):
        if should_delete(path, limit):
            path.unlink()
            removed.append(path)
    return removed


def main() -> int:
    parser = argparse.ArgumentParser(description="Remove QA reports older than 1 day")
    parser.add_argument("--repo", default=".")
    parser.add_argument(
        "--dry-run",
        action="store_true",
        help="List files that would be deleted without removing them",
    )
    args = parser.parse_args()

    repo = Path(args.repo).resolve()
    reports_dir = repo / "docs" / "qa-reports"
    cutoff = report_age_cutoff()
    print(f"Cutoff (UTC+8): {cutoff.strftime('%Y-%m-%d %H:%M:%S')}")

    if args.dry_run:
        doomed = [
            p
            for p in sorted(reports_dir.iterdir())
            if should_delete(p, cutoff)
        ] if reports_dir.is_dir() else []
        for path in doomed:
            print(f"would delete {path.relative_to(repo).as_posix()}")
        print(f"{len(doomed)} file(s)")
        return 0

    removed = cleanup(reports_dir, cutoff)
    for path in removed:
        print(f"deleted {path.relative_to(repo).as_posix()}")
    print(f"Removed {len(removed)} old QA report file(s).")
    return 0


if __name__ == "__main__":
    sys.exit(main())

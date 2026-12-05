# CMart Activity Log

Living timeline for **developers**, **QA**, and the team. Updated automatically on GitHub push from `git` commits + curated seed history.

## How to read this

| Column | Meaning |
|--------|---------|
| When | Date and time (local commit / seed time) |
| Who | Git author name |
| Type | `feat` feature · `fix` bugfix · `docs` docs · `refactor` cleanup · `chore` tooling · `test` tests · `perf` performance |
| Module | Area of the app (`sales`, `product`, `ui`, `docs`, …) |
| Note | What changed |
| Source | `git` = from commit · `seed` = curated history |

## Commit message format (required for clean auto rows)

```text
feat(sales): add barcode-first add-to-cart
fix(product): block save when qty is empty
docs(docs): update ACTIVITY seed for Nov sprint
```

Full guide: [COMMIT_GUIDE.md](COMMIT_GUIDE.md)

---

## Timeline (newest first)

| When | Who | Type | Module | Note | Source |
|------|-----|------|--------|------|--------|
| 2026-12-06 03:37 | Lasitha Ransara | `chore` | `repo` | Merge pull request #35 from LasithaR01/feat/fix-qa-agent-coverage | git `5efc9ec` |
| 2026-12-06 03:36 | Lasitha Ransara | `chore` | `general` | Ignore Python __pycache__ from local QA agent runs. | git `92fe534` |
| 2026-12-06 03:36 | Lasitha Ransara | `fix` | `general` | Fix QA Agent coverage gaps for Wave 3 modules. | git `448158e` |
| 2026-12-06 03:18 | Lasitha Ransara | `chore` | `repo` | Merge pull request #34 from LasithaR01/feature | git `4f744a6` |
| 2026-12-06 03:16 | Lasitha Ransara | `feat` | `general` | Enhance attendance and expense management features | git `f6beaed` |
| 2026-12-06 03:14 | Lasitha Ransara | `feat` | `general` | Add attendance and expense management features | git `bfcb0aa` |
| 2026-12-05 02:05 | Lasitha Ransara | `chore` | `repo` | Merge pull request #33 from LasithaR01/feat/per-user-recovery-code | git `e3a2f4d` |
| 2026-12-05 02:04 | Lasitha Ransara | `fix` | `general` | Add password recovery QA report | git `9ee9b34` |
| 2026-12-05 02:03 | Lasitha Ransara | `feat` | `general` | Add JUnit coverage for per-user recovery modules. | git `66a5fe5` |
| 2026-12-05 01:58 | Lasitha Ransara | `chore` | `general` | Move password recovery to per-user codes in Settings. | git `c8f8465` |
| 2026-12-03 04:18 | Lasitha Ransara | `chore` | `repo` | Merge pull request #31 from LasithaR01/bugfix | git `dd3236b` |
| 2026-12-03 04:17 | Lasitha Ransara | `chore` | `repo` | Merge branch 'main' into bugfix | git `d75675a` |
| 2026-12-03 04:16 | Lasitha Ransara | `chore` | `repo` | Merge pull request #32 from LasithaR01/fix/qa-once-and-automerge | git `a2443b6` |
| 2026-12-03 04:14 | Lasitha Ransara | `ci` | `qa` | run once, no report push loop, auto-merge on PASS | git `74f6f41` |
| 2026-12-03 03:55 | Lasitha Ransara | `feat` | `sale` | enhance sale completion process and reset UI fields | git `1e03b5a` |
| 2026-12-02 23:02 | Lasitha Ransara | `chore` | `repo` | Merge pull request #30 from LasithaR01/docs/update-activity-seed | git `f39573a` |
| 2026-12-02 23:01 | Lasitha Ransara | `docs` | `docs` | refresh activity-seed.json with sales fixes and QA/CI work | git `2d16202` |
| 2026-12-02 22:55 | Lasitha Ransara | `chore` | `repo` | Merge pull request #29 from LasithaR01/feat/qa-report-retention | git `a66261f` |
| 2026-12-02 22:54 | Lasitha Ransara | `chore` | `ci` | Auto-delete docs/qa-reports md/json older than 1 day | seed |
| 2026-12-02 22:54 | Lasitha Ransara | `chore` | `qa` | auto-delete QA report md/json older than 1 day | git `4d56843` |
| 2026-12-02 22:51 | Lasitha Ransara | `chore` | `repo` | Merge pull request #28 from LasithaR01/fix/activity-never-fail | git `c9eb43e` |
| 2026-12-02 22:50 | Lasitha Ransara | `fix` | `ci` | Activity log: never fail workflow when push/PR publish is blocked | seed |
| 2026-12-02 22:50 | Lasitha Ransara | `fix` | `ci` | never fail Update activity log when push/PR is blocked | git `b79dbad` |
| 2026-12-02 22:48 | Lasitha Ransara | `chore` | `repo` | Merge pull request #27 from LasithaR01/fix/activity-log-workflow | git `fc06d37` |
| 2026-12-02 22:47 | Lasitha Ransara | `fix` | `ci` | Activity log: publish via chore PR when main push is blocked | seed |
| 2026-12-02 22:47 | Lasitha Ransara | `fix` | `ci` | publish ACTIVITY.md via PR when main push is blocked | git `c7c09c3` |
| 2026-12-02 22:44 | Lasitha Ransara | `chore` | `repo` | Merge pull request #26 from LasithaR01/integration | git `a758811` |
| 2026-12-02 22:43 | Lasitha Ransara | `chore` | `repo` | Merge branch 'integration' of https://github.com/LasithaR01/Supermarket-Management-System-Learn-Java into integration | git `0e4bf0f` |
| 2026-12-02 22:40 | github-actions[bot] | `docs` | `qa` | QA Agent report for PR #31 | git `fdd2657` |
| 2026-12-02 22:40 | Lasitha Ransara | `chore` | `repo` | Merge pull request #25 from LasithaR01/integration | git `5b41600` |
| 2026-12-02 22:39 | Lasitha Ransara | `fix` | `ci` | Broaden QA Agent triggers so Actions runs on PR/integration | seed |
| 2026-12-02 22:39 | Lasitha Ransara | `fix` | `qa` | broaden QA Agent workflow triggers so Actions runs | git `69a4666` |
| 2026-12-02 22:29 | Lasitha Ransara | `feat` | `ci` | QA Eng Agent — PR gate, JUnit, docs/qa-reports, merge blocker | seed |
| 2026-12-02 22:29 | Lasitha Ransara | `feat` | `qa` | Implement QA Eng Agent with reporting and validation for PRs | git `9d4bb68` |
| 2026-12-02 17:11 | github-actions[bot] | `docs` | `qa` | QA Agent report for PR #25 | git `248f7c0` |
| 2026-12-02 02:34 | Lasitha Ransara | `fix` | `sales` | Reject checkout when paid amount is less than bill total | seed |
| 2026-12-02 02:34 | Lasitha Ransara | `chore` | `repo` | Merge pull request #24 from LasithaR01/bugfix | git `338ce42` |
| 2026-12-02 02:33 | Lasitha Ransara | `fix` | `sales` | Money.round/format — stop Balance float noise (e.g. 2.71999 → 2.72) | seed |
| 2026-12-02 02:33 | Lasitha Ransara | `feat` | `util` | Add Money utility class for handling monetary values | git `3ed6312` |
| 2026-11-26 23:10 | Lasitha Ransara | `chore` | `repo` | Merge pull request #23 from LasithaR01/bugfix | git `cefc810` |
| 2026-11-26 23:09 | Lasitha Ransara | `fix` | `sales` | Block negative Qty on till (NonNegativeNumberFilter) — TC3 | seed |
| 2026-11-26 23:09 | Lasitha Ransara | `feat` | `ui` | Add NonNegativeNumberFilter to prevent negative input in quantity fields | git `4cae0d9` |
| 2026-11-23 03:43 | Lasitha Ransara | `chore` | `repo` | Merge pull request #22 from LasithaR01/addmodule | git `79b78ab` |
| 2026-11-23 03:42 | Lasitha Ransara | `docs` | `docs` | GitHub achievements / badge-friendly commit + PR guidelines | seed |
| 2026-11-23 03:42 | Lasitha Ransara | `feat` | `github` | Add guidelines for achieving GitHub profile badges through structured commits and PRs | git `94c7241` |
| 2026-11-23 03:23 | Lasitha Ransara | `docs` | `docs` | Update README.md | git `804547e` |
| 2026-11-23 03:10 | Lasitha Ransara | `chore` | `repo` | Merge pull request #21 from LasithaR01/addmodule | git `48ca5e7` |
| 2026-11-23 02:59 | Lasitha Ransara | `feat` | `security` | Enhance Super Admin ACL / access control | seed |
| 2026-11-23 02:59 | Lasitha Ransara | `feat` | `security` | Enhance Super Admin features and access control | git `1a27868` |
| 2026-11-23 02:25 | Lasitha Ransara | `feat` | `admin` | Super Admin system monitor features | seed |
| 2026-11-23 02:25 | Lasitha Ransara | `feat` | `systemmonitor` | Add Super Admin monitoring features | git `b21674b` |
| 2026-11-23 02:02 | Lasitha Ransara | `feat` | `auth` | Audit logging and password management features | seed |
| 2026-11-23 02:02 | Lasitha Ransara | `chore` | `repo` | Merge pull request #20 from LasithaR01/feature | git `5e9ec76` |
| 2026-11-23 02:02 | Lasitha Ransara | `feat` | `audit` | Implement audit logging and password management features | git `4312f21` |
| 2026-11-23 00:33 | Lasitha Ransara | `chore` | `repo` | Merge pull request #19 from LasithaR01/bugfix | git `878ef86` |
| 2026-11-23 00:29 | Lasitha Ransara | `feat` | `db` | POS SQL dump + SaleCheckoutRequest model | seed |
| 2026-11-23 00:29 | Lasitha Ransara | `feat` | `database` | Add SQL dump for POS system and implement SaleCheckoutRequest model | git `07b9d5f` |
| 2026-11-22 23:54 | Lasitha Ransara | `chore` | `repo` | Merge pull request #18 from LasithaR01/addmodule | git `4b07ec2` |
| 2026-11-22 23:51 | Lasitha Ransara | `chore` | `repo` | Merge main into addmodule; resolve MODULES and CHANGELOG conflicts. | git `b76113d` |
| 2026-11-22 23:48 | Lasitha Ransara | `docs` | `docs` | MODULES.md full build checklist + CHANGELOG refresh | seed |
| 2026-11-22 23:48 | Lasitha Ransara | `docs` | `general` | Revise MODULES.md into a comprehensive build checklist and update CHANGELOG.md with recent enhancements | git `1626b41` |
| 2026-11-22 16:58 | Lasitha Ransara | `chore` | `repo` | Merge pull request #17 from LasithaR01/feature | git `ff1d012` |
| 2026-11-22 16:57 | Lasitha Ransara | `feat` | `db` | Security/settings tables + user/settings DAOs | seed |
| 2026-11-22 16:57 | Lasitha Ransara | `feat` | `database` | Add security and settings tables, and implement DAOs for user and settings management | git `07fd1e2` |
| 2026-11-22 03:06 | Lasitha Ransara | `chore` | `repo` | Merge pull request #16 from LasithaR01/feature | git `fd2193a` |
| 2026-11-22 03:05 | Lasitha Ransara | `feat` | `product` | Product retrieval helpers and stock management methods | seed |
| 2026-11-22 03:05 | Lasitha Ransara | `feat` | `product` | Add methods for product retrieval and stock management | git `e9d810c` |
| 2026-11-22 02:12 | Lasitha Ransara | `chore` | `repo` | Merge pull request #15 from LasithaR01/feature | git `667591b` |
| 2026-11-22 02:12 | Lasitha Ransara | `chore` | `general` | merge: resolve ACTIVITY.md conflict with regenerated timeline | git `3bfc7a9` |
| 2026-11-22 02:09 | Lasitha Ransara | `docs` | `general` | Update activity log and commit guide with JSON format for entries | git `4d319f7` |
| 2026-11-22 02:05 | Lasitha Ransara | `docs` | `general` | Update activity log and commit guide with GitHub Actions cleanup feature | git `d26f1bb` |
| 2026-11-22 02:03 | Lasitha Ransara | `ci` | `ci` | Auto-delete GitHub Actions runs older than 2 days (keep Actions tab clean) | seed |
| 2026-11-22 02:01 | Lasitha Ransara | `chore` | `repo` | Merge pull request #14 from LasithaR01/feature | git `5b64523` |
| 2026-11-22 02:00 | Lasitha Ransara | `docs` | `general` | Add team activity log and commit guide to improve project documentation | git `cde9f84` |
| 2026-11-22 01:54 | Lasitha Ransara | `docs` | `docs` | Add team ACTIVITY log + GitHub Action auto-update on push (dev/QA timeline) | seed |
| 2026-11-22 01:12 | Lasitha Ransara | `refactor` | `ui` | Unify UI layout and enhance styling across customer, employee, and invoice panels | seed |
| 2026-11-22 01:00 | Lasitha Ransara | `fix` | `ui` | Sync Design = Run for all screens (Products, Sales, Invoices, Reports, Customers, Suppliers, Employees) | seed |
| 2026-11-22 00:56 | Lasitha Ransara | `fix` | `ui` | Sync HomeFrame Design = Run (green shell + welcome cards in .form) | seed |
| 2026-11-22 00:39 | Lasitha Ransara | `refactor` | `repo` | Clean up project structure and remove unused legacy files | seed |
| 2026-11-22 00:39 | Lasitha Ransara | `refactor` | `general` | Clean up project structure and remove unused files | git `58e88f7` |
| 2026-11-22 00:34 | Lasitha Ransara | `docs` | `docs` | Recreate docs + layered cmart restructure after chat reset | seed |
| 2026-11-22 00:26 | Lasitha Ransara | `docs` | `docs` | Discuss public repo copyright / All Rights Reserved vs private repo | seed |
| 2026-11-22 00:24 | Lasitha Ransara | `refactor` | `repo` | Flatten package to src/cmart/ (remove deep com/cmart/pos folders) | seed |
| 2026-11-22 00:16 | Lasitha Ransara | `refactor` | `repo` | World-class layered package structure (config/db/model/dao/service/ui) | seed |
| 2026-11-22 00:10 | Lasitha Ransara | `docs` | `docs` | Create docs/SMART_POS_ROADMAP.md, MODULES.md, CHANGELOG.md | seed |
| 2026-11-22 00:08 | Lasitha Ransara | `docs` | `docs` | Smart POS vision: grow app into fast real-world POS; list modules to update step by step | seed |
| 2026-11-21 23:58 | Lasitha Ransara | `chore` | `ui` | Stop tracking generated NetBeans build files. | git `815f3b1` |
| 2026-11-21 23:55 | Lasitha Ransara | `chore` | `repo` | Stop tracking generated NetBeans build/dist/private files; tighten .gitignore | seed |
| 2026-11-21 23:53 | Lasitha Ransara | `chore` | `repo` | Merge pull request #13 from LasithaR01/feature | git `8675dfd` |
| 2026-11-21 23:52 | Lasitha Ransara | `feat` | `ui` | Enhance UI functionality and layout across multiple components | seed |
| 2026-11-21 23:42 | Lasitha Ransara | `feat` | `ui` | RunView layouts applied so Run screens use friendly layout before Design forms | seed |
| 2026-11-21 23:39 | Lasitha Ransara | `fix` | `ui` | Align Home Design path toward NetBeans Design view (run vs designer mismatch) | seed |
| 2026-11-21 23:34 | Lasitha Ransara | `docs` | `docs` | Create / update README with CMart setup instructions | seed |
| 2026-11-21 23:34 | Lasitha Ransara | `docs` | `docs` | Update README.md | git `56281ef` |
| 2026-11-21 23:34 | Lasitha Ransara | `feat` | `docs` | Create README.md | git `65e95d4` |
| 2026-11-21 23:29 | Lasitha Ransara | `chore` | `repo` | Merge pull request #12 from LasithaR01/feature | git `a56601f` |
| 2026-11-21 23:27 | Lasitha Ransara | `feat` | `ui` | Refactor UI components and improve UX (feature branch) | seed |
| 2026-11-21 23:27 | Lasitha Ransara | `feat` | `general` | Refactor UI components and improve user experience | git `37a3a83` |
| 2026-11-21 23:20 | Lasitha Ransara | `feat` | `ui` | Shared UiTheme + Home shell with welcome cards; clearer labels and button colors | seed |
| 2026-11-21 22:55 | Lasitha Ransara | `chore` | `repo` | Update .gitignore | seed |
| 2026-11-21 22:51 | Lasitha Ransara | `chore` | `repo` | NetBeans / CMart POS project setup on current tree | seed |
| 2026-11-21 22:51 | Lasitha Ransara | `build` | `general` | Project Setup | git `9793baf` |
| 2024-12-24 00:00 | Lasitha Ransara | `chore` | `repo` | Merge pull request #11 from LasithaR01/brand_model | git `f1648b6` |
| 2024-12-23 23:59 | Lasitha Ransara | `feat` | `product` | Brand model coding | seed |
| 2024-12-23 23:59 | Lasitha Ransara | `chore` | `product` | Coded Brand Model | git `a2f47f5` |
| 2024-12-21 13:07 | Lasitha Ransara | `chore` | `repo` | Merge pull request #10 from LasithaR01/category_model | git `55dd82a` |
| 2024-12-21 13:06 | Lasitha Ransara | `feat` | `product` | Category Delete button | seed |
| 2024-12-21 12:48 | Lasitha Ransara | `chore` | `repo` | Merge pull request #9 from LasithaR01/category_model | git `dcb9661` |
| 2024-12-21 12:47 | Lasitha Ransara | `feat` | `product` | Category Edit button | seed |
| 2024-12-21 01:25 | Lasitha Ransara | `chore` | `repo` | Merge pull request #8 from LasithaR01/category_model | git `441de84` |
| 2024-12-21 01:24 | Lasitha Ransara | `feat` | `product` | Category table coding | seed |
| 2024-12-21 01:24 | Lasitha Ransara | `chore` | `product` | Coded Category Table | git `9155032` |
| 2024-12-20 19:26 | Lasitha Ransara | `feat` | `product` | Add Category table UI | seed |
| 2024-12-20 19:26 | Lasitha Ransara | `feat` | `product` | Add Table for Category | git `3fecca2` |
| 2024-12-20 17:04 | Lasitha Ransara | `chore` | `repo` | Merge pull request #7 from LasithaR01/category_model | git `bb6ef3c` |
| 2024-12-20 17:03 | Lasitha Ransara | `feat` | `product` | Create Category interface (JFrame) | seed |
| 2024-12-20 17:03 | Lasitha Ransara | `feat` | `product` | Create Category Interface Using JFrame | git `0fec64a` |
| 2024-12-16 20:21 | Lasitha Ransara | `chore` | `repo` | Project build again | seed |
| 2024-12-16 20:21 | Lasitha Ransara | `chore` | `ui` | Project Build | git `a4acc83` |
| 2024-12-16 19:08 | Lasitha Ransara | `chore` | `repo` | Delete / rebuild project structure | seed |
| 2024-12-16 19:08 | Lasitha Ransara | `chore` | `general` | Delete Project | git `4b0fe91` |
| 2024-12-15 16:17 | Lasitha Ransara | `feat` | `db` | Connect MySQL database | seed |
| 2024-12-15 16:17 | Lasitha Ransara | `chore` | `db` | Connect Database | git `bcf74f6` |
| 2024-12-15 14:05 | Lasitha Ransara | `feat` | `sales` | Create SalesFacts model | seed |
| 2024-12-15 14:05 | Lasitha Ransara | `chore` | `repo` | Merge pull request #6 from LasithaR01/salesfacts_model | git `93d9bb5` |
| 2024-12-15 14:05 | Lasitha Ransara | `feat` | `sales` | Create SalesFacts.java | git `b48a360` |
| 2024-12-15 14:03 | Lasitha Ransara | `chore` | `repo` | Merge pull request #5 from LasithaR01/promotion_model | git `8afc339` |
| 2024-12-15 14:02 | Lasitha Ransara | `feat` | `sales` | Create Promotion model | seed |
| 2024-12-15 14:02 | Lasitha Ransara | `feat` | `general` | Create Promotion.java | git `5713d98` |
| 2024-12-15 13:59 | Lasitha Ransara | `feat` | `customer` | Create Customer model | seed |
| 2024-12-15 13:59 | Lasitha Ransara | `chore` | `repo` | Merge pull request #4 from LasithaR01/customer_model | git `5c85ae1` |
| 2024-12-15 13:59 | Lasitha Ransara | `feat` | `customer` | Create Customer.java | git `b64a6fc` |
| 2024-12-15 13:55 | Lasitha Ransara | `chore` | `repo` | Merge pull request #3 from LasithaR01/employee_model | git `ead7868` |
| 2024-12-15 13:54 | Lasitha Ransara | `feat` | `employee` | Create Employee model | seed |
| 2024-12-15 13:54 | Lasitha Ransara | `feat` | `employee` | Create Employee.java | git `3c27725` |
| 2024-12-15 13:40 | Lasitha Ransara | `chore` | `repo` | Merge pull request #2 from LasithaR01/department_model | git `18d1890` |
| 2024-12-15 13:39 | Lasitha Ransara | `feat` | `employee` | Create Department model | seed |
| 2024-12-15 13:39 | Lasitha Ransara | `feat` | `general` | Create Department.java | git `d3bb62e` |
| 2024-12-15 13:30 | Lasitha Ransara | `chore` | `repo` | Merge pull request #1 from LasithaR01/product_model | git `f01d9f8` |
| 2024-12-15 13:28 | Lasitha Ransara | `feat` | `product` | Create Product model | seed |
| 2024-12-15 13:28 | Lasitha Ransara | `feat` | `product` | Create Product.java | git `a6ddf14` |
| 2024-12-15 11:55 | Lasitha Ransara | `docs` | `docs` | Added ER diagram (ER-Supermarket.png) | seed |
| 2024-12-15 11:55 | Lasitha Ransara | `feat` | `general` | Create ER-Supermarket.png | git `120e052` |
| 2024-12-13 09:58 | Lasitha Ransara | `chore` | `repo` | Project setup for supermarket management learning project | seed |
| 2024-12-13 09:58 | Lasitha Ransara | `chore` | `general` | Project Setup | git `8bbfb2d` |
| 2024-12-12 19:38 | Lasitha Ransara | `chore` | `repo` | Initial commit — repository created | seed |
| 2024-12-12 19:38 | Lasitha Ransara | `chore` | `general` | Initial commit | git `08d1ec0` |

---

*Generated by `scripts/generate_activity.py`. Do not hand-edit the table; update `activity-seed.json` or commit with a conventional message.*

# QA Agent reports

Timestamped Markdown / JSON reports are produced by the **QA Eng Agent** on Pull Requests.

- Agent rules: [../../.github/agents/qa.agent.md](../../.github/agents/qa.agent.md)
- Workflow: [../../.github/workflows/qa_agent_check.yml](../../.github/workflows/qa_agent_check.yml)
- Executor: [../../scripts/qa_agent.py](../../scripts/qa_agent.py)

## Do not commit report files

`YYYY-MM-DD-HHMM.md`, `.json`, and `*-comment.md` are **workflow artifacts** and PR comments.
They are listed in `.gitignore`. Keep only this `README.md` and `.gitkeep` in git.

When QA fails, fix the **finding in the PR comment** (add tests / fix compile) — do not commit a report to "clear" the check.

## Retention

File name pattern: `YYYY-MM-DD-HHMM.md` / `.json` (UTC+8).

Generated reports older than **1 day** are deleted automatically
(`scripts/cleanup_qa_reports.py`, `cleanup-qa-reports.yml`, and on each QA Agent run).

The agent is an **executor + reporter + merge blocker**. It does not invent tests from nothing or decide product priority.

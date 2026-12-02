# QA Agent reports

Timestamped Markdown reports written by the **QA Eng Agent** on Pull Requests to `main` / `master`.

- Agent rules: [../../.github/agents/qa.agent.md](../../.github/agents/qa.agent.md)
- Workflow: [../../.github/workflows/qa_agent_check.yml](../../.github/workflows/qa_agent_check.yml)
- Executor: [../../scripts/qa_agent.py](../../scripts/qa_agent.py)

File name pattern: `YYYY-MM-DD-HHMM.md` / `.json` (timestamp in **UTC+8**).

**Retention:** `.md` and `.json` reports older than **1 day** are deleted automatically
(`scripts/cleanup_qa_reports.py`, daily workflow `cleanup-qa-reports.yml`, and on each QA Agent run).
`README.md` and `.gitkeep` are kept forever.

The agent is an **executor + reporter + merge blocker**. It does not invent tests from nothing or decide product priority.

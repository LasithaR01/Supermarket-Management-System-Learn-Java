# QA Agent reports

Timestamped Markdown reports written by the **QA Eng Agent** on Pull Requests to `main` / `master`.

- Agent rules: [../../.github/agents/qa.agent.md](../../.github/agents/qa.agent.md)
- Workflow: [../../.github/workflows/qa_agent_check.yml](../../.github/workflows/qa_agent_check.yml)
- Executor: [../../scripts/qa_agent.py](../../scripts/qa_agent.py)

File name pattern: `YYYY-MM-DD-HHMM.md` (timestamp in **UTC+8**).

The agent is an **executor + reporter + merge blocker**. It does not invent tests from nothing or decide product priority.

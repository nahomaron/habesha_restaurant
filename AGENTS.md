# Rules for coding agents

Claude Code and Codex both follow this file. `CLAUDE.md` only imports it, so put shared rules here.

## Working together

- `TASKS.md` is the tracker. Use the `work-on-task` skill to take, update and hand over tasks.
- Work on one task per branch. Never push to `main`; a person merges.
- Shared skills live in `skills/`. See `skills/README.md` to add one.

## Code rules

- `api/openapi.yaml` is the contract. Change it first, then the backend and apps, in the same pull request.
- The server calculates every price. Clients send IDs and quantities, never amounts.
- Money is a whole number of minor units (cents) plus a currency code. Never use floating point.
- Store times in UTC. Each branch has its own time zone.
- Every menu, order and staff record belongs to a restaurant; branch-specific data also names the branch.
- `com.habesha.pricing` stays free of Spring and database code.
- Never edit a migration that has reached `main`; add a new one.
- Card data must never reach this code. An order is paid only after the server verifies it with the provider.
- No secrets, customer data or real merchant details in this repository. It is public.
- Changes to payments, authentication or refunds need review by a person, not only another agent.

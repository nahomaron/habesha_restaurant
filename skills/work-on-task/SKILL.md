---
name: work-on-task
description: Take, carry out and hand over a task from TASKS.md. Use when asked to work on a task ID such as T-010, to pick the next task, or to add or update a task.
---

# Work on a task

## Take it

1. Run `git fetch`, then read `TASKS.md` on the latest `main` and check the open branches for the same task ID.
2. Take the ID you were given. If none was given, take the first `Todo` with no owner whose Needs are all `Done`.
3. Stop and tell the person if a Need is not `Done`, someone else owns it, or the owner is `Person`.
4. Create a branch named after it, such as `t-010-customer-sign-in`.
5. Set Status to `Doing` and Owner to `Claude` or `Codex`. Commit and push that first, so the other agent can see it.

## Do it

- "Done when" is the target. Write tests for it before the code.
- Follow `change-api`, `change-database` and `sensitive-change` when they apply.
- Keep to the task. Add other problems you find to the tracker as new `Todo` rows.

## Hand it over

1. Run the tests. If something could not be run, say so in Notes.
2. Set Status to `Review` and Owner to `Person`. Add a line to the Progress log. Never set your own work to `Done`; a person does that when merging.
3. Report what changed, what was tested and what a person should check.

If you get stuck, set `Blocked`, give the reason in Notes and tell the person.

## Add or edit rows

- Use the next free number in the section. Never reuse or renumber an ID.
- "Done when" must be something a person can check.
- Change only the rows for your task, so two agents rarely conflict.

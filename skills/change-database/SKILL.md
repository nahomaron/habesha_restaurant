---
name: change-database
description: Add or change database tables, columns, constraints or demo data. Use before touching backend/src/main/resources/db or writing SQL in a repository class.
---

# Change the database

1. Add `V<next>__<what_it_does>.sql` in `backend/src/main/resources/db/migration`. Never edit a migration that is on `main`.
2. If two branches used the same number, renumber the one that is not merged.
3. Make it safe for existing rows: give a new required column a default or fill it in first.
4. Update `db/demo/R__demo_data.sql` if the demo needs it. It must be safe to run twice and contain only invented data.
5. Run `docker compose up -d`, then `cd backend && mvn verify`.

## Conventions

- Put rules in the database as well as the code: `NOT NULL`, `CHECK`, `UNIQUE` and foreign keys.
- Rows belong to a restaurant. Use composite foreign keys that include `restaurant_id`, as `branch_menu_item` does.
- Money is `bigint` minor units. Moments in time are `timestamptz`.
- Always pass values as query parameters. Never build SQL from input.
- Orders keep their own copy of names and prices, so later menu edits do not alter past orders.

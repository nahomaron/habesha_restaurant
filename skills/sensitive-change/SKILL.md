---
name: sensitive-change
description: Rules for payments, refunds, sign-in, roles, personal data and secrets. Use for any task marked with a warning sign in TASKS.md or any code that touches these areas.
---

# Sensitive changes

These need review by a person. An agent's review does not count.

## Payments and refunds

- Card details never reach our apps or server. Use the provider's checkout or SDK.
- Mark an order paid only after the server confirms the payment with the provider and the order, amount and currency all match.
- Check the signature on every notification before using it. Handle repeats and late or out-of-order arrivals.
- Send an idempotency key when creating payments and refunds. Total refunds can never exceed the amount paid.
- A timeout means "unknown", not "failed". Ask the provider before trying again.

## Sign-in and access

- One-time codes are random, short-lived, single-use, stored hashed and rate limited.
- Check on the server that the caller owns the order or works at the branch. Hiding a button is not enough.
- Do not reveal whether an account exists.

## Data and secrets

- Collect only what the order needs. Keep codes, tokens, addresses and phone numbers out of logs.
- Secrets come from environment variables. If one is committed, stop and tell the person so it can be replaced; deleting it from the file is not enough.

## Before handing over

Test the misuse cases as well as success: another customer's ID, a repeated request, a changed amount, an expired code, the wrong role. List for the reviewer the files that matter most and anything you were unsure about.

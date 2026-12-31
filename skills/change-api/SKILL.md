---
name: change-api
description: Change an HTTP endpoint, request, response or error code. Use before editing api/openapi.yaml, a backend controller, or the Swift API client.
---

# Change the API

1. Edit `api/openapi.yaml` first. Quote descriptions that contain a comma.
2. Validate it: `pip install openapi-spec-validator`, then `python3 -m openapi_spec_validator api/openapi.yaml`.
3. Change the backend to match, then any app code that uses it.
4. Add a case to an API test for success and for each new error.

## Conventions

- Paths start with `/v1`. Installed apps cannot be updated at once, so do not remove or rename a field, make an optional input required, or change a meaning. Add something new instead.
- Money fields end in `Minor` and are whole numbers. The currency is stated in the response.
- Requests never carry a price, total or payment status.
- Errors are `application/problem+json`. Use 400 for a malformed request, 404 for something missing or not the caller's, and 422 with a `code` for a valid request that cannot be fulfilled.
- Null and empty can mean different things. For allergens, null means not confirmed; say which applies in the contract.

# Test evidence

The [full-page API demonstration screenshot](api-demonstration.jpg) was captured from the local application on 29 November 2026. It shows actual HTTP requests and responses from the bundled browser API test client, not mock responses.

The screenshot includes:

1. Running application: GET `/api/info`, 200, student ID 73476.
2. POST customer: 201, generated ID and Location header.
3. GET all customers: 200.
4. GET customer by ID: 200.
5. PUT customer: 200 and updated fields.
6. GET with name filter: 200 and matching customer.
7. Invalid POST: 400 and field validation errors.
8. DELETE customer: 204 and an empty body.
9. GET deleted customer: 404 and a JSON error.

Open the image at full size to read every response. Reproduce it by starting the application, visiting `http://127.0.0.1:8080/`, and clicking **Run API demonstration**.

The statistics screenshot is intentionally pending until the partner implements the endpoint through a Pull Request.

## Automated verification

`mvnw verify`: **7 tests, 0 failures, 0 errors, 0 skipped**.

Tests run against a separate in-memory H2 database. See `src/test/java/pl/vistula/crud/CustomerApiTest.java` for assertions covering CRUD, filtering, validation, malformed JSON, immutable generated IDs, missing records and `/api/info`.

The database is configured for file storage. An additional manual restart check was not performed because automatic command approval blocked the restart command.

See [requests.http](requests.http) for individual HTTP requests and [assessment-guide.md](assessment-guide.md) for independent practice.

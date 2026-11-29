# Oral and practical assessment preparation

## Explain a request

For `POST /api/customers`, Spring deserializes JSON into `CustomerRequest`. `@Valid` checks its annotations. The controller calls `CustomerService.create`, which constructs an entity and uses the repository to save it. H2 generates the ID. The controller returns 201, the saved customer and a Location header. Explain each step while pointing to its actual Java file.

## Know the layers

- Controller: URL mappings, HTTP methods and response status.
- Service: application operations and transaction boundaries.
- Repository: Spring Data generates database access from the interface.
- Entity: maps Java fields to the database table.
- Request record: separates client-provided fields from the generated ID.
- Exception handler: converts failures to JSON; validation errors include field names.
- Configuration: database connection, student ID, application name and version.

`@Transactional` keeps each write within a database transaction. Read methods use a read-only transaction. Constructor injection supplies dependencies; you do not instantiate controllers or repositories yourself.

## Explain the status codes

200 means a successful read or update. 201 means a new customer was created. 204 means deletion succeeded and the response has no body. 400 means the request cannot be accepted, for example an invalid email. 404 means the requested customer does not exist. PUT updates an existing resource here; it does not create one if the ID is absent.

## Practise independently

1. Create a customer, stop and restart the application from the same directory, then fetch the customer again. Explain why it persists.
2. Send an invalid email and explain why no record is saved.
3. Change the maximum first-name length and update a test.
4. Add a new field through the entity, request record and tests.
5. Change filtering to match only last names, then restore it.
6. Explain why tests use a different database and why production data must not be committed.
7. With your partner, implement statistics using the database count. Test empty, one-customer and deleted-customer cases.

## Debugging practice

If port 8080 is occupied, stop the earlier instance or run the JAR with `--server.port=8081` and use that port in requests. If Java is not found, check `java -version` and JDK installation/PATH. If validation fails unexpectedly, inspect the error's `errors` object. If a record is missing after restarting, confirm that the working directory and datasource URL are unchanged.

Be able to explain the repository's long filter method name: first name contains the term OR last name contains it, both ignoring case, ordered by ID ascending.

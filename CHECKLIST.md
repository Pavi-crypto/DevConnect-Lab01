# Verification checklist - DevConnect Group C

All checks below were run against a real PostgreSQL 17 database (`devconnectc / user devconnect_c`) with the application started via `./mvnw spring-boot:run`, and the same flows are covered by the automated test `ApiIntegrationTests` (H2). The matching Postman collection is `postman/DevConnect-C.postman_collection.json` (import it into Postman, set `baseUrl` if needed, then run the collection; each request carries its own assertions).

### Developers

| # | Request | Expected | Result |
|---|---|---|---|
| 01 | `POST /api/v1/developers` | 201 | Passed |
| 02 | `POST /api/v1/developers` | 409 | Passed |
| 03 | `POST /api/v1/developers` | 400 | Passed |
| 04 | `GET /api/v1/developers` | 200 | Passed |
| 05 | `GET /api/v1/developers/{{developerId}}` | 200 | Passed |
| 06 | `GET /api/v1/developers/999999` | 404 | Passed |
| 07 | `GET /api/v1/developers/search?skill=java` | 200 | Passed |
| 08 | `GET /api/v1/developers/search?skill=cobol-xyz` | 200 | Passed |
| 09 | `GET /api/v1/developers/search` | 400 | Passed |
| 10 | `PUT /api/v1/developers/{{developerId}}` | 200 | Passed |
| 11 | `PUT /api/v1/developers/{{developerId}}` | 400 | Passed |
| 12 | `PATCH /api/v1/developers/{{developerId}}` | 200 | Passed |
| 13 | `PATCH /api/v1/developers/999999` | 404 | Passed |

### Projects

| # | Request | Expected | Result |
|---|---|---|---|
| 14 | `POST /api/v1/projects` | 201 | Passed |
| 15 | `POST /api/v1/projects` | 409 | Passed |
| 16 | `POST /api/v1/projects` | 404 | Passed |
| 17 | `GET /api/v1/projects` | 200 | Passed |
| 18 | `GET /api/v1/projects/{{projectId}}` | 200 | Passed |
| 19 | `GET /api/v1/projects/999999` | 404 | Passed |
| 20 | `GET /api/v1/projects/search?skill=JAVA` | 200 | Passed |
| 21 | `GET /api/v1/projects/search?skill=cobol-xyz` | 200 | Passed |
| 22 | `GET /api/v1/projects/developer/{{developerId}}` | 200 | Passed |
| 23 | `GET /api/v1/projects/developer/999999` | 404 | Passed |
| 24 | `PUT /api/v1/projects/{{projectId}}` | 200 | Passed |
| 25 | `PUT /api/v1/projects/{{projectId}}` | 400 | Passed |
| 26 | `PATCH /api/v1/projects/{{projectId}}` | 200 | Passed |
| 27 | `PATCH /api/v1/projects/999999` | 404 | Passed |

### Other checks

| Check | Result |
|---|---|
| Application starts and connects to PostgreSQL | Passed |
| Created, replaced and patched data is stored in the database (row counts checked with `psql`) | Passed |
| Data survives an application restart (stopped the app, started it again, `GET /developers` and `GET /projects` returned the same records) | Passed |
| Response JSON follows the DTO contract: no entity graphs, no recursive relationships, no password/internal fields | Passed |
| No credentials committed (`DB_PASSWORD` is read from the environment) | Passed |
| `./mvnw test` | Passed |

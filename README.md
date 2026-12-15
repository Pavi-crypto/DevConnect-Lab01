# DevConnect API (Group C) - Developer & Project modules

Spring Boot 4 / Spring Data JPA / PostgreSQL. Layers: controller -> service -> repository, with DTOs at the API boundary (entities are never accepted or returned by controllers).

## Run locally
1. Create the database (once): user `devconnect_c` and database `devconnectc`.
2. Set the password as an environment variable (never committed):
   `$env:DB_PASSWORD="<your password>"`  (optional overrides: `DB_USERNAME`, `DB_URL`)
3. `./mvnw spring-boot:run`  (server on :8080)
4. Tests (no PostgreSQL needed, they use in-memory H2): `./mvnw test`

## Endpoints
| Operation | Developers `/api/v1/developers` | Projects `/api/v1/projects` |
|---|---|---|
| Create | `POST` -> 201 + Location | `POST` -> 201 + Location |
| List all | `GET` -> 200 (list, may be empty) | `GET` |
| By ID | `GET /{id}` -> 200 / 404 | `GET /{projectId}` |
| Full update | `PUT /{id}` | `PUT /{projectId}` |
| Partial update | `PATCH /{id}` | `PATCH /{projectId}` |
| Skill search | `GET /search?skill=java` | `GET /search?skill=java` |
| Projects by developer | | `GET /developer/{developerId}` (via `Project.projectOwner`) |

Status codes: 200/201 success; 400 validation, malformed body or missing parameter; 404 unknown id (or unknown owner); 409 duplicate (developer email/phone; project title for the same owner). Errors are returned as `{timestamp, status, error, message, details[]}`.

## DTO contracts
- Create, PUT and PATCH each have their own request DTO; responses use a full DTO (single object) and a summary DTO (lists).
- IDs and `createdAt`/`updatedAt` are server-controlled and appear only in responses.
- Related records are IDs or bounded summaries: a project exposes `ownerId` + `ownerName`; skills are plain names (unknown developer skills are created automatically).
- **PUT** = full replacement: required fields must be sent; omitted optional fields (and skills) are cleared. A project's owner cannot be changed.
- **PATCH** = partial: omitted fields stay unchanged. **An explicit `null` is treated exactly like an omitted field (unchanged)**, so PATCH cannot clear a field - use PUT for that. A supplied `skills` list replaces the skill set (`[]` removes all).

## Model notes
- `Project.memberIds` was removed: it mapped a second table to the name `project_members`, which clashes with the `ProjectMember` entity. Membership is available through `members`.
- Project skills are stored in the existing `Project.skills` string collection and searched case-insensitively.

## Request / response fields

| DTO | Fields |
|---|---|
| Create developer (POST) | name, email, phoneNumber (+<country>-<number>), bio, yearsOfExperience (0-60), githubUrl, linkedInUrl, city, skills[] (names) |
| Full update developer (PUT) | same fields as create; omitted optional fields are cleared |
| Partial update developer (PATCH) | any subset of the create fields; omitted or `null` = unchanged |
| Developer response (single) | id, name, email, phoneNumber, bio, city, yearsOfExperience, githubUrl, linkedInUrl, skills[], createdAt, updatedAt |
| Developer summary (list/search) | id, name, email, yearsOfExperience, skills[] |
| Create project (POST) | title, description, gitHubUrl, ownerId, skills[] |
| Full update project (PUT) | title, description, gitHubUrl, skills[] (owner cannot change) |
| Partial update project (PATCH) | any subset of: title, description, gitHubUrl, skills[]; omitted or `null` = unchanged |
| Project response (single) | id, title, description, gitHubUrl, ownerId, ownerName, skills[], memberCount, createdAt |
| Project summary (list/search/by developer) | id, title, ownerId, skills[] |
| Error body | timestamp, status, error, message, details[] |

IDs and timestamps are never accepted from the client.

## Checks performed
Run against PostgreSQL 17 (database `devconnectc / user devconnect_c`) and covered by `./mvnw test`. Full list: [CHECKLIST.md](CHECKLIST.md). Postman collection: `postman/DevConnect-C.postman_collection.json`.
- Create and retrieve a developer and a project; list records.
- Full update (PUT) and partial update (PATCH); untouched fields stay unchanged and an explicit `null` is ignored.
- Skill search with a matching and a non-matching skill (developers and projects); projects by developer ID.
- Unknown IDs return 404; duplicate email/phone (developers) and duplicate title for the same owner (projects) return 409; invalid bodies return 400.
- Data is persisted in PostgreSQL and survives an application restart.

## Incomplete work
None. All required endpoints, DTOs, service logic and repository queries are implemented. Bean Validation and a global exception handler were added although the lab lists them as optional; pagination and authentication are not implemented (out of scope).

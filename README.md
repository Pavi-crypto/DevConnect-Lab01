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

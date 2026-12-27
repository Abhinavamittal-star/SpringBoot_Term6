# DevConnect REST API

DevConnect is a Spring Boot REST API for developer profiles and collaborative projects. It implements the Developer and Project modules for Spring Boot Lab 01 with DTO boundaries, service-layer mapping, and JPA persistence.

## Group

- Group: DevConnect Lab 01
- Repository: `ayushsharmasst/DevConnect-2`

## Setup

Requirements:

- Java 25 LTS
- Maven Wrapper 3.10.0
- PostgreSQL for the normal runtime profile

### Quick start with Docker Compose (recommended)

Docker Compose starts both PostgreSQL and the Spring Boot application. No local Java,
Maven, or PostgreSQL installation is required.

```powershell
git clone https://github.com/ayushsharmasst/DevConnect-2.git
cd DevConnect-2
docker compose up --build
```

The API starts at `http://localhost:8080`. PostgreSQL is available on
`localhost:5432` with the local development credentials in `compose.yaml`.
The database is persisted in the `devconnect-postgres` Docker volume.

To customize the local ports or PostgreSQL credentials, copy `.env.example` to
`.env` and edit it before running Compose:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Stop the containers with `docker compose down`. Add `--volumes` only when you also
want to delete all persisted PostgreSQL data.

### Postman

1. Start the application with `docker compose up --build`.
2. Import `postman/DevConnect.postman_collection.json`.
3. Import `postman/DevConnect.postman_environment.json`.
4. Select the **DevConnect Local** environment.
5. Run the collection in order.

The collection creates a developer, captures its ID, creates a project using that
ID, and exercises the health, list, search, get, PUT, and PATCH endpoints.

### Local Java setup

Create a PostgreSQL database and user, then provide credentials through environment variables:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/devconnect"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<local database password>"
.\mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080`.

Run the automated tests:

```powershell
.\mvnw.cmd clean test
```

Tests use an isolated H2 database and exercise CRUD, PATCH semantics, skill searches, project relationships, duplicate profiles, missing IDs, and DTO response shapes.

## Endpoint list

| Method | Path | Success | Errors |
|---|---|---|---|
| `POST` | `/api/v1/developers` | `201` | `400`, `409` |
| `GET` | `/api/v1/developers` | `200` | - |
| `GET` | `/api/v1/developers/{id}` | `200` | `404` |
| `PUT` | `/api/v1/developers/{id}` | `200` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | `200` | `400`, `404`, `409` |
| `GET` | `/api/v1/developers/search?skill={skill}` | `200` | - |
| `POST` | `/api/v1/projects` | `201` | `400`, `409` |
| `GET` | `/api/v1/projects` | `200` | - |
| `GET` | `/api/v1/projects/{id}` | `200` | `404` |
| `PUT` | `/api/v1/projects/{id}` | `200` | `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | `200` | `400`, `404`, `409` |
| `GET` | `/api/v1/projects/search?skill={skill}` | `200` | - |
| `GET` | `/api/v1/projects/developers/{id}` | `200` | `404` |

Empty list/search results return `200` with `[]`.

## Request and response fields

### Developer create

Required: `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`.

Optional: `githubUrl`, `linkedinUrl`, `skills` (skill names). Omitted `skills` starts empty.

### Developer full update (`PUT`)

Required: `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `skills`.

Optional: `githubUrl`, `linkedinUrl`. Omitted optional URLs are cleared. `skills: []` removes all skills.

### Developer partial update (`PATCH`)

Any writable field may be sent. Omitted fields stay unchanged.

- Explicit `null` on `githubUrl` or `linkedinUrl` clears that URL.
- Explicit `null` on `skills` clears the skill list.
- Explicit `null` on required fields or `yearsOfExperience` is rejected.
- An empty PATCH body is rejected.

### Developer responses

Single-object responses contain `id`, `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills`, `activeProjectCount`, `createdAt`, and `updatedAt`.

List/search responses are bounded summaries containing `id`, `name`, `email`, `yearsOfExperience`, and `skills`.

### Project create

Required: `projectTitle`, `ownerId`.

Optional: `description`, `skills` (skill names), `githubUrl`, `members` (developer IDs). Omitted `skills` and `members` start empty.

### Project full update (`PUT`)

Required: `projectTitle`, `skills`, `members`.

Optional: `description`, `githubUrl`.

The owner is server-controlled and cannot be changed by updates. `skills` and `members` are complete replacements; use `[]` for no skills or contributors.

### Project partial update (`PATCH`)

Any writable field may be sent. Omitted fields stay unchanged.

- Explicit `null` on `description` or `githubUrl` clears that value.
- Explicit `null` on `skills` clears the technology stack.
- Explicit `null` on `members` removes all contributors while retaining the owner.
- Explicit `null` on `projectTitle` is rejected.
- An empty PATCH body is rejected.

### Project responses

Single-object responses contain `projectId`, `projectTitle`, `description`, `skills`, `ownerId`, `githubUrl`, `members`, `createdAt`, and `updatedAt`. Members are bounded summaries containing `developerId`, `role`, and `joinedAt`.

List/search responses are bounded summaries containing `projectId`, `projectTitle`, `ownerId`, `skills`, and `createdAt`.

## Duplicate and relationship rules

- Developer email and phone numbers must be unique.
- Project titles must be unique per owner, case-insensitively.
- Project owners and submitted member IDs must identify existing developers.
- Project owner membership has role `OWNER`; submitted contributor IDs have role `CONTRIBUTOR`.
- The owner ID is removed from the contributor list to avoid duplicate membership.
- Skill searches and project-by-developer queries use `DISTINCT` to avoid duplicate rows from collection joins.

## Checks performed

- Create and retrieve developers/projects.
- List records and verify bounded summary fields.
- Full update (`PUT`) preserves generated IDs and timestamps.
- Partial update (`PATCH`) preserves omitted fields.
- Matching and nonmatching skill searches.
- Projects by developer for owners and contributors.
- Unknown IDs and duplicate contact/title conflicts.
- DTO JSON contains no persistence entities or recursive relationships.
- Automated tests pass with Java 25 and H2.
- PostgreSQL restart persistence should be checked with a local database before submission.

The equivalent request checklist is in [docs/api-request-checklist.md](./docs/api-request-checklist.md).

## Film Festival Submission Portal (Labs 02 and 03)

This repository also contains the Film Festival Submission Portal lab project in
`edu.sst.filmfestivalsubmissionportal`, separate from the DevConnect application.
Run its main class explicitly:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/devconnect"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<local database password>"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.main-class=edu.sst.filmfestivalsubmissionportal.FilmFestivalSubmissionPortalApplication"
```

Flyway creates the filmmaker-profile, genre-tag, and film-entry tables. The API
uses `/api/v1/filmmaker-profiles` and `/api/v1/film-entries`; the matching request
checklist and JSON examples are in `docs/api-request-checklist.md`. Both APIs share
the configured database and port when run separately; only one application should
be started on port 8080 at a time.

The Film Festival test suite runs against the isolated H2 `test` profile as part of:

```powershell
.\mvnw.cmd -Dtest=FilmFestivalSubmissionPortalTests test
```

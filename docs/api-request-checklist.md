# DevConnect API request checklist

Use Postman or another HTTP client with `http://localhost:8080`. Create a developer before creating projects.

## Developer checks

1. `POST /api/v1/developers` — expect `201`.

   ```json
   {
     "name": "Ada Lovelace",
     "email": "ada@example.test",
     "phoneNumber": "+15550000001",
     "bio": "Builds thoughtful software.",
     "yearsOfExperience": 8.0,
     "githubUrl": "https://github.com/ada",
     "linkedinUrl": "https://linkedin.com/in/ada",
     "skills": ["Java", "Spring"]
   }
   ```

2. `GET /api/v1/developers/{id}` — expect `200`; verify `phoneNumber`, timestamps, and skill names.
3. `GET /api/v1/developers` — expect `200`; verify list items are summaries without `phoneNumber`, `bio`, or timestamps.
4. `GET /api/v1/developers/search?skill=java` — expect the matching profile.
5. `GET /api/v1/developers/search?skill=missing` — expect `200` and `[]`.
6. `PUT /api/v1/developers/{id}` — send every required field plus `skills`; expect `200`, same ID, and same `createdAt`.
7. `PATCH /api/v1/developers/{id}` — send `{"name":"Ada Byron"}`; verify untouched fields remain unchanged.
8. `PATCH /api/v1/developers/{id}` — send `{"githubUrl":null}`; verify the URL clears.
9. `POST /api/v1/developers` with an existing email or phone — expect `409`.
10. Use an unknown ID for GET, PUT, and PATCH — expect `404`.

## Project checks

1. `POST /api/v1/projects` — expect `201`.

   ```json
   {
     "projectTitle": "DevConnect API",
     "description": "Find collaborators.",
     "ownerId": 1,
     "members": [],
     "skills": ["Java", "Spring"],
     "githubUrl": "https://github.com/example/devconnect-api"
   }
   ```

2. `GET /api/v1/projects/{id}` — expect `200`; verify the owner is represented by `ownerId` and the owner membership has role `OWNER`.
3. `GET /api/v1/projects` — expect `200`; verify list items are summaries without `description`, `members`, `githubUrl`, or `updatedAt`.
4. `GET /api/v1/projects/search?skill=spring` — expect the matching project.
5. `GET /api/v1/projects/search?skill=missing` — expect `200` and `[]`.
6. `GET /api/v1/projects/developers/{id}` — verify projects returned for an owner and contributor.
7. `PUT /api/v1/projects/{id}` — send `projectTitle`, `description`, `skills`, `members`, and `githubUrl`; do not send `ownerId`. Verify the owner, ID, and `createdAt` remain unchanged.
8. `PATCH /api/v1/projects/{id}` — send `{"description":null}`; verify description clears and omitted fields remain unchanged.
9. `PATCH /api/v1/projects/{id}` — send `{"members":null}`; verify contributors clear while the owner remains.
10. `POST /api/v1/projects` with the same title and owner — expect `409`.
11. Use unknown owner/member/project IDs — expect `400` or `404` as applicable.

## Persistence and JSON

1. Create records using PostgreSQL, stop the application, restart it, and retrieve them by ID.
2. Confirm response JSON contains only DTO fields and no entity graphs or recursive relationships.
3. Confirm list responses contain only summary fields.

## Automated checks

Run:

```powershell
.\mvnw.cmd clean test
```

The test suite uses H2 and verifies create/list/get/PUT/PATCH, skill searches, project relationships, duplicate project titles, missing IDs, and DTO response shapes.

## Film Festival Submission Portal (Labs 02 and 03)

Run `edu.sst.filmfestivalsubmissionportal.FilmFestivalSubmissionPortalApplication`
explicitly and use `http://localhost:8080`. The app uses the configured PostgreSQL
database; Flyway applies `V2__create_film_festival_schema.sql`.

### Filmmaker profiles

1. `POST /api/v1/filmmaker-profiles` — expect `201`.

   ```json
   {
     "filmmakerName": "Mira Chen",
     "email": "mira@example.test",
     "bio": "Independent filmmaker and editor.",
     "genreTags": ["Drama", "Documentary"]
   }
   ```

2. `GET /api/v1/filmmaker-profiles/{id}` — expect `200` with the profile fields.
3. `GET /api/v1/filmmaker-profiles?page=0&size=20` — expect a page response.
4. `GET /api/v1/filmmaker-profiles/search?tag=drama&page=0&size=20` — expect case-insensitive tag matches without duplicate profiles.
5. `PUT /api/v1/filmmaker-profiles/{id}` — replace all profile fields; expect `200`.
6. `PATCH /api/v1/filmmaker-profiles/{id}` with `{"filmmakerName":"Mira C."}` — omitted fields remain unchanged.
7. `DELETE /api/v1/filmmaker-profiles/{id}` — expect `204` if it owns no film entries; otherwise expect `409`.
8. Reusing an email with different casing returns `409`; missing IDs return `404`.

### Film entries

1. `POST /api/v1/film-entries` — expect `201`; `ownerId` must refer to an existing profile.

   ```json
   {
     "filmTitle": "Quiet Harbor",
     "synopsis": "A family returns to its coastal hometown.",
     "genreTags": ["Drama"],
     "ownerId": 1
   }
   ```

2. `GET /api/v1/film-entries/{id}` — expect `200`.
3. `GET /api/v1/film-entries?page=0&size=20` — expect a page response.
4. `GET /api/v1/film-entries/search?tag=drama&page=0&size=20` — expect case-insensitive tag matches without duplicate entries.
5. `GET /api/v1/film-entries/owners/{ownerId}?page=0&size=20` — expect entries owned by that profile.
6. `PUT /api/v1/film-entries/{id}` — replace all writable entry fields; expect `200`.
7. `PATCH /api/v1/film-entries/{id}` with `{"filmTitle":"New title"}` — omitted fields remain unchanged; empty and explicit-null patches return `400`.
8. `DELETE /api/v1/film-entries/{id}` — expect `204`; missing IDs return `404`.

All five list/search/owner collection routes accept zero-based `page` (default `0`)
and `size` (default `20`, maximum `100`). Empty or out-of-range results return
`200` with an empty `content` array. Invalid input returns `400`, and each page
includes `content`, `page`, `size`, `totalElements`, and `totalPages`.

Run the focused automated checks with:

```powershell
.\mvnw.cmd -Dtest=FilmFestivalSubmissionPortalTests test
```

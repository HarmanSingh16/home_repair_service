# Home Repair Service Hub

Spring Boot Lab 02 covers customer profiles and their repair requests. Each controller delegates to a service that maps DTOs and uses Spring Data JPA repositories.

## Setup

Run from the repository root with JDK 17 or later. The Maven Wrapper downloads Maven on first use.

```sh
./mvnw spring-boot:run
```

On Windows, run `mvnw.cmd spring-boot:run`.

The API base URL is `http://localhost:8080/api`. H2 creates `./data/hub.mv.db` on first use. Hibernate updates the schema on startup. No database server or manual SQL is required. Stop with Ctrl+C and run the same command from the same directory to reopen the database.

## Project layout

Under `src/main/java/edu/sst/homerepairservicehub`, controllers are in `controller`, DTOs are grouped by resource in `dto/customerprofile` and `dto/repairrequest`, and JPA entities and repositories are in `model` and `repository`. Service interfaces are in `service`, with their Spring implementations in `service/impl`. Application configuration lives in `src/main/resources`.

## DTOs and updates

Each resource has separate create, replace, patch and response records. Responses include a generated `id`. Writes take the target ID from the path for updates.

- Profiles expose `name`, `email`, `description` and `tags` for service areas. Emails are stored in lowercase and must be unique regardless of case.
- Listings expose `title`, `description`, repair category `tags` and `ownerId`. The ID refers to an existing profile through a JPA many-to-one relationship. Responses include only the owner's ID.
- POST and PUT require all editable fields. Text must be nonblank. Descriptions allow 2,000 characters and other strings allow 255. Tags form a nonempty set.
- PATCH ignores omitted fields and explicit `null`. A supplied tag array replaces the set. Search matches whole tags case-insensitively and returns each record once.

## Request checklist

Use the base URL above and send bodies as `application/json`. Run in order on a fresh database. Substitute the returned IDs for `1` if needed and use a nonexistent ID for `99`.

| Request | JSON body | Expected status and list result |
| --- | --- | --- |
| `GET /profiles` | — | 200 `[]` |
| `GET /listings` | — | 200 `[]` |
| `POST /profiles` | `{"name":"Sam Patel","email":"sam@example.test","description":"Customer in North District","tags":["north-district"]}` | 201 |
| `GET /profiles` | — | 200 · one match |
| `GET /profiles/1` | — | 200 |
| `GET /profiles/search?tag=North-DISTRICT` | — | 200 · one match |
| `GET /profiles/search?tag=Nort` | — | 200 `[]` |
| `GET /profiles/99` | — | 404 |
| `GET /profiles/search?tag=` | — | 400 |
| `PUT /profiles/1` | `{"description":"Incomplete"}` | 400 |
| `PATCH /profiles/1` | `{"tags":[]}` | 400 |
| `GET /listings/by-owner/1` | — | 200 `[]` |
| `POST /listings` | `{"title":"Leaking kitchen tap","description":"Kitchen tap leaks at the base","tags":["plumbing"],"ownerId":1}` | 201 |
| `GET /listings` | — | 200 · one match |
| `GET /listings/1` | — | 200 |
| `GET /listings/search?tag=PlUmBiNg` | — | 200 · one match |
| `GET /listings/search?tag=PlUm` | — | 200 `[]` |
| `GET /listings/99` | — | 404 |
| `GET /listings/search?tag=` | — | 400 |
| `PUT /listings/1` | `{"description":"Incomplete"}` | 400 |
| `PATCH /listings/1` | `{"tags":[]}` | 400 |
| `GET /listings/by-owner/1` | — | 200 · one match |
| `GET /listings/by-owner/99` | — | 404 |
| `POST /profiles` | `{"name":"Sam Patel","email":"SAM@example.test","description":"Customer in North District","tags":["north-district"]}` | 409 |
| `POST /profiles` | `{"name":"Sam Patel","email":"bad","description":"Customer in North District","tags":["north-district"]}` | 400 |
| `POST /listings` | `{"title":"Leaking kitchen tap","description":"Kitchen tap leaks at the base","tags":["plumbing"],"ownerId":99}` | 404 |
| `PATCH /listings/1` | `{"ownerId":99}` | 404 |
| `PUT /profiles/1` | `{"name":"S. Patel","email":"sam@example.test","description":"Customer in West District","tags":["west-district"]}` | 200 |
| `PATCH /profiles/1` | `{"name":"Sam Patel","description":null}` | 200 |
| `GET /profiles/1` | — | 200 |
| `PUT /listings/1` | `{"title":"Loose hinge","description":"Kitchen door hinge is loose","tags":["carpentry"],"ownerId":1}` | 200 |
| `PATCH /listings/1` | `{"title":"Loose kitchen hinge","description":null}` | 200 |
| `GET /listings/1` | — | 200 |
| **Restart the application** | | |
| `GET /profiles/1` | — | 200 |
| `GET /listings/1` | — | 200 |
| `GET /listings/by-owner/1` | — | 200 · one match |

## Verification results

All 36 requests passed using Spring MockMvc, the application services and JPA repositories, and a temporary file-backed H2 database. Successful response bodies matched the expected DTO fields. Both PATCH requests changed only the supplied non-null field. The profile retained its West District description, email and tags. The listing retained its description, carpentry tag and owner. Closing and reopening the Spring context against the same database preserved both records and their relationship.

Maven compilation passed offline. Verification used cached H2 2.2.220 because the Spring Boot managed version (2.4.240) was unavailable offline. The full Maven package step was blocked by missing Surefire dependencies. HTTP socket testing was unavailable in the sandbox.

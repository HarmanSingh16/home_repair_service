# Home Repair Service Hub

Spring Boot Lab 02 covers customer profiles and their repair requests. Each controller delegates to a service that maps DTOs and uses Spring Data JPA repositories.

## Setup

Use JDK 17 or later and a running PostgreSQL server. The default connection uses `localhost:5432`, your operating system username and an empty password. If your PostgreSQL role differs or requires a password, set `DB_USERNAME` and `DB_PASSWORD` in your shell before starting the application.

Create the database once using a role with permission to create databases. The application role must be able to create tables in the database.

```sh
createdb -h localhost -p 5432 -U "${DB_USERNAME:-$(whoami)}" home_repair_service
```

Run from the repository root. The Maven Wrapper downloads Maven on first use.

```sh
./mvnw spring-boot:run
```

On Windows, run `mvnw.cmd spring-boot:run`.

The API base URL is `http://localhost:8080/api`. Hibernate updates the PostgreSQL schema on startup. To verify persistence, stop the application with Ctrl+C and restart it against the same database.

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

The application built successfully with `./mvnw -B -ntp clean package`. All 36 HTTP checks above passed against PostgreSQL 15.20 in a disposable Docker container using the `postgres:15-alpine` image. The checks verified status codes for validation errors and duplicate emails, as well as response bodies for successful requests, including case-insensitive tag searches and partial updates.

After restarting both the application and the PostgreSQL container, the profile, listing, and owner relationship were still available. Direct SQL queries confirmed all four tables, the unique email constraint, the listing owner foreign key, and the persisted records. The test container and its data were removed after verification.

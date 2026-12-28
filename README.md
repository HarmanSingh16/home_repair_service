# Home Repair Service Hub

Spring Boot Lab 03 adds input validation, database pagination and consistent JSON errors to the customer profile and repair request APIs.

## Setup

Use JDK 17 or later. To start a disposable PostgreSQL database with Docker, run the following from the repository root.

```sh
docker run --rm -d --name home-repair-lab03-postgres \
  -e POSTGRES_USER=lab03 -e POSTGRES_PASSWORD=lab03-local-test \
  -e POSTGRES_DB=home_repair_service -p 127.0.0.1:5432:5432 postgres:15-alpine
docker exec home-repair-lab03-postgres pg_isready -U lab03 -d home_repair_service
```

Once PostgreSQL is ready, start the app.

```sh
DB_USERNAME=lab03 DB_PASSWORD=lab03-local-test ./mvnw spring-boot:run
```

For an existing PostgreSQL installation, create the `home_repair_service` database and use a role that can create tables. The application defaults to `localhost:5432` with your operating system username and an empty password. Override the connection with `SPRING_DATASOURCE_URL`, `DB_USERNAME` and `DB_PASSWORD` as needed. On Windows, use `mvnw.cmd`.

## API

The base URL is `http://localhost:8080/api`. Each resource supports POST on its collection and GET, PUT and PATCH on individual IDs. IDs must be positive integers. Listings reference an existing profile by `ownerId`.

| Collection route | Filter |
| --- | --- |
| `GET /profiles` | All profiles |
| `GET /profiles/search?tag=plumbing` | Profiles with the full tag, matched case-insensitively |
| `GET /listings` | All listings |
| `GET /listings/search?tag=plumbing` | Listings with the full tag, matched case-insensitively |
| `GET /listings/by-owner/{ownerId}` | Listings for the specified profile |

Collection responses contain `content`, `page`, `size`, `totalElements`, `totalPages`, `first` and `last`. Records are sorted by ascending ID. The zero-based `page` defaults to 0 and `size` defaults to 10 with an allowed range of 1–100. Pages beyond the end return empty content with the matching totals. Search applies the tag filter before pagination and trims the supplied tag. A missing owner returns 404.

POST and PUT require every editable field. A profile has `name`, `email`, `description` and `tags`. A listing has `title`, `description`, `tags` and `ownerId`. Names and titles must be 2–100 characters and descriptions 5–1,000 characters after trimming. Emails must be valid and at most 254 characters. The API stores lowercase emails and rejects duplicates. Send 0–10 tags, each 1–40 characters after trimming.

PATCH accepts any subset of editable fields. Omitted fields retain their values, explicit `null` is invalid, and `"tags": []` clears the tags. An empty object leaves the record unchanged. Error responses contain `status`, `message`, `path` and an `errors` object with field or parameter details when available.

## Verification

With the app running against a fresh disposable database, run the HTTP checks from a second terminal using Python 3.

```sh
python3 scripts/check_lab03.py --postgres-container home-repair-lab03-postgres
```

The checks create profiles and listings, exercise all five paginated routes, validate error responses and verify rejected updates leave data unchanged. The script temporarily installs a PostgreSQL trigger to simulate an unexpected write failure and verify the HTTP 500 response. It removes the trigger after the check.

Stop the application with Ctrl+C and run `docker stop home-repair-lab03-postgres` when finished.

# Template for Spring Boot 3 application

[![Java CI with Maven](https://github.com/andrei-punko/spring-boot-3-template/actions/workflows/maven.yml/badge.svg?branch=master)](https://github.com/andrei-punko/spring-boot-3-template/actions/workflows/maven.yml)
[![Coverage](.github/badges/jacoco.svg)](https://github.com/andrei-punko/spring-boot-3-template/actions/workflows/maven.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A Spring Boot 3 template with a REST API on port **9080** under **`/api/v1`**
(articles CRUD and paged list). OpenAPI/Swagger documents the request/response examples and
error shapes.

## Prerequisites

- JDK 21
- Docker (Docker Compose)
- Maven 3 — optional, the Maven wrapper (`mvnw`) is included

## Build

    ./mvnw clean package

On Windows CMD use `mvnw.cmd clean package`.

Build the Docker image (after the JAR is built):

    docker build ./ -t backend-template-app

## Run locally (H2)

The `dev` profile uses an in-memory H2 database; Flyway migrations run on startup.

    ./mvnw spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=dev

The same with the packaged JAR:

    java -jar target/spring-boot-3-template-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev

Helper scripts:

- `run.bat` — Windows, H2
- `start-app-as-daemon.sh` — Linux/macOS, background process, dev profile, logs in `logs/application.log`
- `run-in-docker.bat` — Docker Compose up
- `run-func-tests.bat` — functional tests (the application must already be running)

## Run with PostgreSQL and Docker Compose

Start Postgres and the application:

    docker compose up

Rebuild the image, recreate the containers and start:

    docker compose up --build --force-recreate

Stop the containers (add `-v` to delete the database volume):

    docker compose down

Host ports default to `9080` (application) and `5432` (Postgres); override them with
`APP_PORT` and `POSTGRES_PORT`. See `.env.example`.

## Functional tests

Start the application first (for example with `docker compose up` or the `dev` profile),
then:

    cd func-test
    ./gradlew test        # Linux/macOS
    gradlew.bat test      # Windows

The service URL defaults to `http://localhost:9080`; override it with the `SERVICE_URL`
environment variable. Reports are written to
`func-test/build/reports/tests/test/index.html`.

## Quick links

- Articles: http://localhost:9080/api/v1/articles
- Swagger UI: http://localhost:9080/swagger-ui.html
- OpenAPI JSON: http://localhost:9080/v3/api-docs

## Useful curl commands

### Create an article

```bash
curl -i -H "Accept: application/json" -H "Content-Type: application/json" \
  -d '{ "title": "Some title", "text": "Some text", "author": "Pushkin" }' \
  -X POST http://localhost:9080/api/v1/articles
```

### Get an article

```bash
curl -i http://localhost:9080/api/v1/articles/1
```

### Update an article

```bash
curl -i -H "Accept: application/json" -H "Content-Type: application/json" \
  -d '{ "title": "Another title" }' \
  -X PATCH http://localhost:9080/api/v1/articles/2
```

### List articles with pagination

```bash
curl -i 'http://localhost:9080/api/v1/articles?size=2&page=4&sort=author,DESC'
```

### Delete an article

```bash
curl -i -X DELETE http://localhost:9080/api/v1/articles/1
```

## Configuration and environment variables

| Variable | Purpose |
|----------|---------|
| `DB_URL` | JDBC URL (required when using Postgres) |
| `DB_USER` | Database user |
| `DB_PASSWORD` | Database password |
| `APP_PORT` | Host port for the application in Docker Compose (default `9080`) |
| `POSTGRES_PORT` | Host port for Postgres in Docker Compose (default `5432`) |
| `SERVICE_URL` | Base URL used by the functional tests (default `http://localhost:9080`) |
| `logging.file.path` | Log directory (default `logs`; see `logback-spring.xml`) |

Spring profile **`dev`** selects in-memory **H2** (`application-dev.properties`). The default
`application.properties` expects the Postgres-related variables from the table above.

## Deployment

1. **Runnable JAR:** `./mvnw clean package`, then run
   `java -jar target/spring-boot-3-template-0.0.1-SNAPSHOT.jar` with the right profile and
   `DB_*` variables (or `--spring.profiles.active=dev` for H2).
2. **Docker image:** `docker build ./ -t backend-template-app` (build the JAR first).
3. **Docker Compose:** `docker compose up --build` starts Postgres and the service with
   healthchecks and optional `.env`.

## Security (production)

REST APIs ship **without Spring Security** — suitable for local development only. Before a
public deployment, add authentication (e.g. Spring Security or an API gateway), keep secrets in
environment variables (see `.env.example` for Compose), and restrict Actuator in production
(`RECOMMENDATIONS.md`).

## Video with project description

[![YouTube link](https://markdown-videos-api.jorgenkh.no/url?url=https%3A%2F%2Fyoutu.be%2Fh18Q1iYyg3M)](https://youtu.be/h18Q1iYyg3M)

## Related project

The same project but with usage of Spring Boot 2 available
[here](https://github.com/andrei-punko/spring-boot-2-template)

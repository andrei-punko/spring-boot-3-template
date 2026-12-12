# Template for Spring Boot 3 application

![Java CI with Maven](https://github.com/andrei-punko/spring-boot-3-template/workflows/Java%20CI%20with%20Maven/badge.svg)
[![Coverage](.github/badges/jacoco.svg)](https://github.com/andrei-punko/spring-boot-3-template/actions/workflows/maven.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Includes web-server on port **9080** with REST API under **`/api/v1`** (articles CRUD and paged list). OpenAPI/Swagger describes request/response examples and error shapes.

## Prerequisites:

- Maven 3
- JDK 21
- Docker

## How to build:

    mvn clean install

#### Build Docker image with application inside:

    docker build ./ -t backend-template-app

## Start application using a starting script:

Use [run.bat](./run.bat) script

## Start application (with in-memory DB H2) by running executable jar:

    java -jar target/spring-boot-3-template-0.0.1-SNAPSHOT.jar \
     --spring.datasource.url=jdbc:h2:mem:testdb \
     --spring.datasource.username=sa \
     --spring.datasource.password=password \
     --spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect \
     --spring.datasource.driver-class-name=org.h2.Driver

## Same thing but using Spring profile to determine properties:

    java -jar target/spring-boot-3-template-0.0.1-SNAPSHOT.jar \
     --spring.profiles.active=dev

## Start application (with in-memory DB H2) using Maven:

    mvn spring-boot:run -Dspring-boot.run.arguments="\
    --spring.datasource.url=jdbc:h2:mem:testdb \
    --spring.datasource.username=sa \
    --spring.datasource.password=password \
    --spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect \
    --spring.datasource.driver-class-name=org.h2.Driver"

## Same thing but using Spring profile to determine properties:

    mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=dev

## Start Docker containers (application & Postgres DB) using existing images:

    docker compose up

## Build images, force recreate and start Docker containers (application & Postgres DB):

    docker compose up --build --force-recreate

## Stop and delete containers:

    docker compose down

## Run functional tests:

Start the application first (for example with `docker compose up` or the `dev` profile), then:

    cd func-test
    ./gradlew test        # Linux/macOS
    gradlew.bat test      # Windows

The service URL defaults to `http://localhost:9080`; override it with the `SERVICE_URL` environment variable.
Reports are written to `func-test/build/reports/tests/test/index.html`.

## Link for quick check:

- Articles: http://localhost:9080/api/v1/articles  
- Swagger UI: http://localhost:9080/swagger-ui.html  
- OpenAPI JSON: http://localhost:9080/v3/api-docs  

## Useful CURL commands

### New article addition:

```bash
curl -i -H "Accept: application/json" -H "Content-Type: application/json" -d '{ "title": "Some tittle", "text": "Some text", "author": "Pushkin" }' -X POST http://localhost:9080/api/v1/articles
```

### Get existing article:

```bash
curl -i http://localhost:9080/api/v1/articles/1
```

### Update existing article:

```bash
curl -i -H "Accept: application/json" -H "Content-Type: application/json" -d '{ "title": "Another tittle" }' -X PATCH http://localhost:9080/api/v1/articles/2
```

### Get a list of articles with pagination support:

```bash
curl -i 'http://localhost:9080/api/v1/articles?size=2&page=4&sort=author,DESC'
```

### Deletion of article:

```bash
curl -i -X DELETE http://localhost:9080/api/v1/articles/1
```

## Configuration and environment variables

| Variable | Purpose |
|----------|---------|
| `DB_URL` | JDBC URL (required when using Postgres) |
| `DB_USER` | Database user |
| `DB_PASSWORD` | Database password |
| `logging.file.path` | Log directory (default `logs`; see `logback-spring.xml`) |

Spring profile **`dev`** selects in-memory **H2** (`application-dev.properties`). Default `application.properties` expects Postgres-related variables.

## Deployment

1. **Runnable JAR:** `mvn clean package`, then run `java -jar target/spring-boot-3-template-0.0.1-SNAPSHOT.jar` with the right profile and `DB_*` (or `--spring.profiles.active=dev` for H2).
2. **Docker image:** `docker build ./ -t backend-template-app` (the build expects `target/*.jar` to exist—run `mvn package` first).
3. **Docker Compose:** `docker compose up --build` brings up Postgres and the service with healthchecks and optional `.env`.

## Security (production)

REST APIs ship **without Spring Security**—suitable for local development only. Before a public deployment, add authentication (e.g. Spring Security or an API gateway), keep secrets in environment variables (see `.env.example` for Compose), and restrict Actuator in production (`RECOMMENDATIONS.md`).

## Video with project description

[![YouTube link](https://markdown-videos-api.jorgenkh.no/url?url=https%3A%2F%2Fyoutu.be%2Fh18Q1iYyg3M)](https://youtu.be/h18Q1iYyg3M)

## Related project

The same project but with usage of Spring Boot 2 available [here](https://github.com/andrei-punko/spring-boot-2-template)

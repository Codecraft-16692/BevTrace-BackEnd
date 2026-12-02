# BevTrace Platform (backend)

![Java](https://img.shields.io/badge/Java-27-007396?logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?logo=springsecurity&logoColor=white) ![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?logo=spring&logoColor=white) ![MySQL](https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white) ![OpenAPI](https://img.shields.io/badge/OpenAPI-Swagger-85EA2D?logo=swagger&logoColor=black) ![Deploy](https://img.shields.io/badge/Deploy-Railway-0B0D0E?logo=railway&logoColor=white)

REST API of **BevTrace**, an IoT traceability platform for beverage logistics: inventory, dispatch, route traceability, device telemetry,
incidents, analytics and subscriptions. Java 27 · Spring Boot 4.1 · Spring Data JPA · Spring Security (JWT) · MySQL · OpenAPI.

It serves the Angular frontend (`BevTrace-FrontEnd`) with the same resource names and fields as its `db.json` mock and moves the business rules out
of the browser into domain commands.

## Run it

Requirements: JDK 27, Maven 3.9 and a MySQL server (or Docker).

```bash
mvn spring-boot:run                      # local MySQL (docker compose up -d db), dev profile
docker compose up --build                # MySQL + API in Docker
```

* API `http://localhost:8080/api/v1` · Swagger UI `http://localhost:8080/swagger-ui.html`

### Configuration (environment variables)

| Variable | Default | Purpose |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | `dev` (MySQL localhost), `prod` |
| `DATABASE_URL` (host), `DATABASE_PORT`, `DATABASE_NAME`, `DATABASE_USER`, `DATABASE_PASSWORD` | `localhost`, `3306`, `bevtrace`, `root`, `root` (dev only; required in prod) | database |
| `JWT_SECRET` | required in prod | JWT signing secret (>= 32 chars); dev uses the value in `application.properties` |
| `CORS_ORIGINS` | `http://localhost:4200` | allowed Angular origins (comma separated) |
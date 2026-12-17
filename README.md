# Flagship – Feature Flag Service

A multi-tenant feature-flag platform (a mini LaunchDarkly) built with Spring Boot.

**Status: Week 1 – foundation.** Organizations, projects, environments, and flags with per-environment on/off state, exposed through a versioned REST API.

## Tech stack

- Java 21, Spring Boot 3.3
- Spring Web, Spring Data JPA, Bean Validation
- PostgreSQL 16 + Flyway migrations
- springdoc-openapi (Swagger UI)
- JUnit 5 + MockMvc integration tests (H2 in Postgres mode)

## Domain model

```
Organization (tenant)
 └── Project            e.g. "Checkout App"
      ├── Environment    development | staging | production  (created automatically)
      └── Flag           e.g. "new-checkout-flow"
           └── FlagConfig   one per environment: enabled true/false
```

A flag is **defined once per project** and **configured separately in each environment**, so it can be on in staging and off in production.

## Running locally

Requirements: Java 21, Maven 3.9+, Docker.

```bash
# 1. Start Postgres
docker compose up -d

# 2. Run the app (Flyway creates the schema on startup)
mvn spring-boot:run

# 3. Run the tests (no Docker needed)
mvn test
```

- API: http://localhost:8080/api/v1
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## API (v1)

| Method | Path | Description |
|---|---|---|
| POST | `/orgs` | Create an organization |
| GET | `/orgs/{orgId}` | Get an organization |
| POST | `/orgs/{orgId}/projects` | Create a project (+ 3 default environments) |
| GET | `/orgs/{orgId}/projects` | List an org's projects |
| GET | `/projects/{projectId}` | Get a project and its environments |
| POST | `/projects/{projectId}/flags` | Create a flag (off in every environment) |
| GET | `/projects/{projectId}/flags` | List active flags |
| GET | `/projects/{projectId}/flags/{flagKey}` | Get a flag |
| PATCH | `/projects/{projectId}/flags/{flagKey}` | Update name/description |
| DELETE | `/projects/{projectId}/flags/{flagKey}` | Archive a flag (soft delete) |
| PUT | `/projects/{projectId}/flags/{flagKey}/environments/{envKey}` | Turn a flag on/off in one environment |

Errors use RFC 7807 problem details: `400` validation (with per-field errors), `404` not found, `409` duplicate key.

## Try it

```bash
# Create an org
curl -s -X POST localhost:8080/api/v1/orgs \
  -H 'Content-Type: application/json' \
  -d '{"name":"Acme Corp","slug":"acme"}'

# Create a project (replace ORG_ID)
curl -s -X POST localhost:8080/api/v1/orgs/ORG_ID/projects \
  -H 'Content-Type: application/json' \
  -d '{"name":"Checkout App","key":"checkout"}'

# Create a flag (replace PROJECT_ID)
curl -s -X POST localhost:8080/api/v1/projects/PROJECT_ID/flags \
  -H 'Content-Type: application/json' \
  -d '{"key":"new-checkout-flow","name":"New checkout flow"}'

# Turn it on in staging
curl -s -X PUT localhost:8080/api/v1/projects/PROJECT_ID/flags/new-checkout-flow/environments/staging \
  -H 'Content-Type: application/json' \
  -d '{"enabled":true}'
```

Example response:

```json
{
  "key": "new-checkout-flow",
  "name": "New checkout flow",
  "archived": false,
  "environments": { "development": false, "staging": true, "production": false }
}
```

## Project structure

Code is organized **by feature**, not by layer:

```
com.flagship
├── common/          exceptions + global error handler
├── organization/    entity, repository, service, controller, DTOs
├── project/         projects + environments
└── flag/            flags + per-environment configs
```

## Design decisions

- **Flyway owns the schema.** Hibernate runs with `ddl-auto: validate`, so the entities must match the migrations. This is how production teams work.
- **UUID primary keys.** They're safe to expose in URLs and don't leak record counts.
- **Flags are addressed by key, not ID.** SDKs will look up `new-checkout-flow`, not a UUID.
- **Soft delete.** Archived flags keep their history for the audit log (week 7).
- **Records for DTOs.** Entities never leave the service layer.
- **`open-in-view: false`.** No lazy loading surprises in controllers.

## Roadmap

- [x] **Week 1:** schema, CRUD API, validation, error handling, Swagger, integration tests
- [ ] **Week 2:** JWT auth, org membership, RBAC, SDK API keys
- [ ] **Week 3:** targeting rules + percentage rollouts
- [ ] **Week 4:** Redis caching + load testing
- [ ] **Week 5:** Kafka events, SSE streaming, Java SDK
- [ ] **Week 6:** React dashboard
- [ ] **Week 7:** audit log, production approvals, OIDC SSO, Testcontainers
- [ ] **Week 8:** CI/CD, cloud deployment, demo

# Flagship – Feature Flag Service

A multi-tenant feature-flag platform (a mini LaunchDarkly) built with Spring Boot.

**Status: Week 2 – security.** JWT login, organization members with role-based access control (RBAC), and API keys for SDK clients, on top of the Week 1 flag API.

## Tech stack

- Java 21, Spring Boot 3.3
- Spring Web, Spring Data JPA, Bean Validation
- Spring Security (JWT resource server, BCrypt, custom API-key filter)
- PostgreSQL 16 + Flyway migrations
- springdoc-openapi (Swagger UI)
- JUnit 5 + MockMvc integration tests (H2 in Postgres mode)

## Domain model

```
User ──< Membership (role) >── Organization (tenant)
                                 └── Project            e.g. "Checkout App"
                                      ├── Environment    development | staging | production
                                      │    └── ApiKey    SDK key, reads this environment only
                                      └── Flag           e.g. "new-checkout-flow"
                                           └── FlagConfig   one per environment: on/off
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

## Security model

There are two kinds of caller, each with its own Spring Security filter chain:

| Caller | Endpoints | Authenticated by |
|---|---|---|
| People (dashboard, curl, Swagger) | everything except `/sdk/**` | `Authorization: Bearer <JWT>` from `/auth/login` |
| Customer apps (SDKs) | `/sdk/**` | `X-API-Key: fs_...` scoped to one environment |

### Roles

| Action | VIEWER | DEVELOPER | ADMIN | OWNER |
|---|:-:|:-:|:-:|:-:|
| Read org, projects, flags, members | ✓ | ✓ | ✓ | ✓ |
| Create, edit, toggle, archive flags | | ✓ | ✓ | ✓ |
| Create projects, manage API keys | | | ✓ | ✓ |
| Add/remove members (not owners) | | | ✓ | ✓ |
| Change roles, add/remove owners | | | | ✓ |

- Whoever creates an organization becomes its first OWNER.
- An organization always keeps at least one OWNER.
- Non-members get **404**, not 403, so the API doesn't reveal which orgs exist.

## API (v1)

| Method | Path | Description |
|---|---|---|
| POST | `/auth/register` | Create an account, returns a token |
| POST | `/auth/login` | Sign in, returns a token |
| GET | `/auth/me` | The signed-in user |
| POST | `/orgs` | Create an organization (you become OWNER) |
| GET | `/orgs` | Organizations you belong to, with your role |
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
| GET | `/orgs/{orgId}/members` | List members |
| POST | `/orgs/{orgId}/members` | Add an existing user with a role |
| PATCH | `/orgs/{orgId}/members/{userId}` | Change a member's role |
| DELETE | `/orgs/{orgId}/members/{userId}` | Remove a member |
| POST | `/projects/{projectId}/api-keys` | Create an SDK key (full key shown once) |
| GET | `/projects/{projectId}/api-keys` | List keys (prefix only) |
| DELETE | `/projects/{projectId}/api-keys/{keyId}` | Revoke a key |
| GET | `/sdk/flags` | **SDK:** all flags for the key's environment |

Errors use RFC 7807 problem details: `400` validation (with per-field errors), `401` not signed in, `403` role too low, `404` not found, `409` conflict.

## Try it

The easiest way is **Swagger UI**: call `/auth/register`, copy the `accessToken`, click **Authorize**, and paste it into **bearerAuth**.

With curl:

```bash
# Sign up and keep the token
TOKEN=$(curl -s -X POST localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"me@example.com","password":"correct-horse-1","displayName":"Me"}' | jq -r .accessToken)

# Create an org and a project
ORG=$(curl -s -X POST localhost:8080/api/v1/orgs -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"name":"Acme Corp","slug":"acme"}' | jq -r .id)
PROJECT=$(curl -s -X POST localhost:8080/api/v1/orgs/$ORG/projects -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"name":"Checkout App","key":"checkout"}' | jq -r .id)

# Create a flag and turn it on in production
curl -s -X POST localhost:8080/api/v1/projects/$PROJECT/flags -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"key":"new-checkout-flow","name":"New checkout flow"}'
curl -s -X PUT localhost:8080/api/v1/projects/$PROJECT/flags/new-checkout-flow/environments/production \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d '{"enabled":true}'

# Create a production SDK key, then read flags the way an app would
KEY=$(curl -s -X POST localhost:8080/api/v1/projects/$PROJECT/api-keys -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"environment":"production","name":"Checkout backend"}' | jq -r .key)
curl -s localhost:8080/api/v1/sdk/flags -H "X-API-Key: $KEY"
# {"new-checkout-flow":true}
```

(`jq` pulls fields out of JSON: `brew install jq`.)

## Project structure

Code is organized **by feature**, not by layer:

```
com.flagship
├── common/          exceptions, error handler, OpenAPI config
├── security/        filter chains, JWT issuing, API-key filter
├── user/            accounts, register/login
├── membership/      roles, members, access checks
├── organization/    entity, repository, service, controller, DTOs
├── project/         projects + environments
├── flag/            flags + per-environment configs
├── apikey/          SDK keys
└── sdk/             endpoints for customer apps
```

## Design decisions

- **Flyway owns the schema.** Hibernate runs with `ddl-auto: validate`, so the entities must match the migrations. This is how production teams work.
- **UUID primary keys.** They're safe to expose in URLs and don't leak record counts.
- **Flags are addressed by key, not ID.** SDKs will look up `new-checkout-flow`, not a UUID.
- **Soft delete.** Archived flags keep their history for the audit log (week 7).
- **Records for DTOs.** Entities never leave the service layer.
- **`open-in-view: false`.** No lazy loading surprises in controllers.
- **Stateless JWTs signed with HS256.** No server-side sessions, so the API scales horizontally. The signing secret comes from `JWT_SECRET`.
- **Passwords use BCrypt; API keys use SHA-256.** BCrypt is deliberately slow to resist guessing short passwords. API keys are 256-bit random strings, so a fast hash is safe and lets the key be looked up by its hash.
- **API keys are shown once.** Only a hash and a short prefix are stored, as with GitHub and Stripe keys.
- **Explicit access checks.** Each controller method states the role it needs (`access.requireProjectRole(id, Role.DEVELOPER)`), so permissions are easy to audit.
- **Same error for unknown email and wrong password.** Login doesn't reveal which emails have accounts.

## Roadmap

- [x] **Week 1:** schema, CRUD API, validation, error handling, Swagger, integration tests
- [x] **Week 2:** JWT auth, org membership, RBAC, SDK API keys
- [ ] **Week 3:** targeting rules + percentage rollouts
- [ ] **Week 4:** Redis caching + load testing
- [ ] **Week 5:** Kafka events, SSE streaming, Java SDK
- [ ] **Week 6:** React dashboard
- [ ] **Week 7:** audit log, production approvals, OIDC SSO, Testcontainers
- [ ] **Week 8:** CI/CD, cloud deployment, demo
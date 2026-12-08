# Sprint 1: Secure API access

- **Status:** Planned
- **Timebox:** 2 weeks
- **Project phase:** Phase 1 — MVP

## Baseline

The runnable foundation is already in place: Spring Boot, Docker Compose with PostgreSQL and Redis, Flyway migrations, city and vehicle APIs, customer/vendor registration, and the starter UI. Registration hashes passwords, but users cannot sign in yet and the admin-city write endpoint is not protected.

This sprint continues the existing PRD Sprint 1; it does not redo the completed setup work.

## Sprint goal

Let a registered customer or vendor authenticate through the API, and ensure protected routes reject anonymous or unauthorized callers.

## Committed backlog

### PBI 1 — Authenticate users and protect API routes

- **Priority:** P0
- **Estimate:** Not story-pointed yet. Use this first sprint to establish team velocity; there is one developer.

**Acceptance criteria**

1. The authentication design is recorded in an ADR. Follow the existing Spring Security/JWT direction unless the ADR identifies a concrete reason to change it.
2. `POST /api/v1/auth/login` authenticates an existing registered account and returns a usable credential; invalid credentials fail without revealing whether an email address exists.
3. `GET /api/v1/users/me` returns the authenticated user's profile only. Responses never include a password or password hash.
4. Protected routes return `401 Unauthorized` when credentials are missing or invalid. A valid identity without the required role receives `403 Forbidden`.
5. `POST /api/v1/admin/cities` is restricted to an administrator. The local admin-provisioning method is documented; no default password or signing secret is committed.
6. Registration remains available and existing password hashing behavior is unchanged.
7. Automated tests cover successful and failed authentication, profile access, role enforcement, and password-hash non-disclosure.
8. The Postman collection demonstrates registration, login, authenticated profile access, and unauthorized/forbidden responses.

## Work breakdown

| Order | Work item | Evidence of completion |
|---|---|---|
| 1 | Agree the auth route/role matrix and record the security decision | ADR and route matrix reviewed |
| 2 | Add Spring Security authentication using the existing user repository and password encoder | Valid credentials authenticate; invalid credentials are rejected |
| 3 | Add the authenticated profile endpoint and protect the admin-city write route | Correct `200`, `401`, and `403` behavior |
| 4 | Add focused integration tests for authentication and authorization | Tests pass against the Compose PostgreSQL database |
| 5 | Add Postman requests and update setup/troubleshooting docs | Auth flow can be replayed locally |
| 6 | Run the full backend suite and Compose smoke checks; review and retrospect | Green test/build evidence and sprint notes recorded |

## Capacity and working cadence

Use the standard two-week timebox. The current availability note is about 30 minutes per workday: roughly five hours total across ten workdays, including planning and review. Because no team velocity is known yet, do not invent a story-point commitment; keep the UI login out of scope and split the backlog further if the backend work exceeds this capacity.

- **Planning:** confirm the sprint goal, API contract, and acceptance criteria before implementation.
- **Daily check-in:** record yesterday's result, today's small task, and any blocker.
- **Review:** demonstrate the authentication flow with Postman against the running local stack.
- **Retrospective:** record one thing to keep, one improvement, and the next action.

## Definition of done

- Acceptance criteria are met and reviewed.
- Java 21 tests pass, including database-backed tests.
- Compose health checks pass and the Postman flow is repeatable.
- No credentials, signing secrets, or password hashes are exposed or committed.
- README, project status, and the relevant troubleshooting/interview notes reflect the delivered behavior.

## Explicitly out of scope

- Customer move-request creation and vendor allocation.
- Vendor verification, booking, payment, and dashboards.
- A frontend login screen.
- Microservice extraction or additional infrastructure.

These remain later backlog items; keeping them out makes this sprint achievable and leaves a clear demoable security increment.

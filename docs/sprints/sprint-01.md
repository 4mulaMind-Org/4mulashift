# Sprint 1: Customer move-request flow

- **Status:** Complete (2026-12-08)
- **Timebox:** 2 weeks
- **Project phase:** Phase 1 — MVP

## Baseline

The runnable foundation is in place: Spring Boot, Docker Compose with PostgreSQL and Redis, Flyway migrations, city and vehicle APIs, customer/vendor registration, and the starter UI. The database already has the `leads` table, but there is no login, lead API, or UI flow to save a move.

## Sprint goal

An authenticated customer can submit a move request, have it persisted with status `NEW` and a vehicle recommendation, then see that saved request in the UI.

This is a real database-backed increment, not a mock/demo response. Vendor offers, allocation and bookings are intentionally later steps. WebSocket updates are also deferred until there are actual post-submission status changes to publish.

## Feature requirements

| ID | Requirement | Source |
|---|---|---|
| REQ-001 | An existing customer can sign in; protected requests require a valid identity. | Sprint 1 scope; `docs/user-stories.md` US-01 |
| REQ-002 | A signed-in customer can submit city, pickup/drop addresses, move date, volume and weight; a valid request is saved as `NEW`. | US-01 |
| REQ-003 | The saved request includes the smallest vehicle type that fits both volume and weight; an oversized load is rejected without saving. | US-02 |
| REQ-004 | Repeating a request with the same customer and idempotency key does not create another lead; reusing the key with different request data returns a conflict. | US-04 |
| REQ-005 | A customer can list only their own saved requests and see each request's current status and vehicle recommendation. | US-06 |

## Task breakdown

| Task | Work item | Requirement mapping | Acceptance evidence |
|---|---|---|---|
| T001 | Add secure API authentication and customer identity resolution, reusing the existing password hashes. | REQ-001 | Login returns a credential; invalid credentials fail; password/hash is never returned. |
| T002 | Map the existing `leads` schema to a JPA entity/repository and validate active city and request fields. | REQ-002 | Tests show valid data can persist; invalid or inactive-city requests create no row. |
| T003 | Match vehicle capacity and create a lead with status `NEW` inside one transaction. | REQ-002, REQ-003 | Response includes saved ID, `NEW`, vehicle type and creation time; over-capacity returns `422` and leaves no lead. |
| T004 | Add customer-owned create/list APIs with required idempotency-key handling. | REQ-001, REQ-004, REQ-005 | Same key/payload returns the existing result; changed payload conflicts; one customer cannot read another's leads. |
| T005 | Add a simple login and move-request/history flow to the existing frontend. | REQ-001–REQ-005 | Register, sign in, submit, refresh/reopen and view the persisted request without implying a vendor booking. |
| T006 | Add focused integration tests, Postman requests, and update launch/troubleshooting documentation. | REQ-001–REQ-005 | Java 21 suite passes; browser flow verifies the Compose-backed customer journey; Postman collection is schema-valid and covers the same API behavior. |

## Definition of done

- All requirements and acceptance evidence above pass.
- SOLID boundaries are preserved in both backend and frontend: focused responsibilities and interfaces, injected collaborators, and tests for allowed/denied behavior.
- The lead is persisted in PostgreSQL; no in-memory or success-shaped fallback is used.
- Authorization is based on the authenticated customer, never a caller-supplied customer ID.
- API validation and business failures use the project's standard error response.
- Java 21 tests pass, including database-backed tests; Compose health checks pass.
- Postman collection includes registration/login, create, list, validation and idempotency cases.
- README, project status, dev log and troubleshooting/interview notes match the implemented behavior.

## Verification record

- Java 21 `./mvnw clean test`: 46 tests, 0 failures, 0 errors, 0 skipped.
- Compose backend, PostgreSQL and Redis were healthy during the browser smoke test.
- Browser flow covered registration, sign-in, request submission, reload and persisted history; temporary smoke data was removed.
- Frontend JavaScript syntax, Postman collection JSON and Compose configuration passed validation.
- The Postman collection has not been run through Postman Desktop/Newman; API behavior is covered by integration tests and the browser end-to-end flow.

## Capacity and working cadence

Use the standard two-week timebox. The current availability note is about 30 minutes per workday, or roughly five hours total across ten workdays. This is a first velocity-setting sprint; keep the scope to this vertical slice, split tasks smaller when needed, and do not claim vendor allocation or live status updates yet.

- **Planning:** review this goal, API contract, task order and acceptance criteria.
- **Daily check-in:** record yesterday's result, today's small task and any blocker.
- **Review:** demonstrate registration/sign-in, saved request creation, reload/history, and API responses.
- **Retrospective:** record one thing to keep, one improvement, and the next action.

## Explicitly out of scope

- Vendor onboarding/verification, fair allocation and offer acceptance.
- Booking, payment, dashboards and customer phone-number release rules.
- WebSocket/live push updates; no later status transition exists in this increment.
- Microservice extraction or additional infrastructure.

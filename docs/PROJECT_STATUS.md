# Project Status: 4mulaShift

**Last updated:** 2026-12-08
**Phase:** Phase 1 (MVP), Sprint 1 complete
**Current step:** Sprint 1 customer flow implemented and verified; Sprint 2 not started ([Sprint 1 plan](sprints/sprint-01.md))

## One-line summary

Relocation platform. MVP: moving leads in one city, fair allocation to top 3 vendors, row-locked booking, idempotent payment.

## Stack (in use)

Java 21, Spring Boot 4.1.2, Maven, modular HTML/CSS/JavaScript served by Spring Boot, PostgreSQL 16, Redis 7, Flyway, Docker Compose, Spring Security/JWT, Lombok, Actuator and Postman. Testcontainers remain future work.

## Repo

https://github.com/4mulaMind-Org/4mulashift
Local path: `~/Desktop/workSpace/project/4mulashift`
Backend: `services/backend` (package `com.mulashift`)
Migrations: `services/backend/src/main/resources/db/migration/`

## Progress

| Step | Status |
|---|---|
| 0. Repo, folders, README, .gitignore | Done |
| 1. Scope fixed (MVP) | Done |
| 2. PRD v0.1 | Done (launch city still to decide) |
| 3. User stories (16) | Done |
| 4. ER diagram, HLD, API spec, ADR 0001 to 0003 | Done (apply TS-005 index fix to `er-diagram.md`) |
| Postman collection | Authenticated customer flow and API smoke requests added |
| Sprint 1 Day 1: Spring Boot project | Done |
| Sprint 1 Day 2: Docker Compose (Postgres, Redis) | Done, both healthy |
| Sprint 1 Day 3: connect app to Postgres and Redis | Done, health UP |
| Sprint 1 Day 4: Flyway V1 (cities, users) | Done |
| Sprint 1 Day 5: Flyway V2 (vehicle_types, vendors, vehicles) | Done, verified in startup log (schema version 2) |
| Sprint 1 Day 6: Flyway V3 (leads, lead_allocations) | Done and verified (schema version 3) |
| Sprint 1 Day 7: Flyway V4 (bookings, payments) | Done and verified (schema version 4) |
| Sprint 1 Day 8: Flyway V5 (audit_logs) | Done and verified (schema version 5) |
| City and vehicle modules | Implemented with API and tests |
| User registration module | Implemented with password hashing and tests |
| HTML/CSS/JavaScript starter UI | Served by Spring Boot; connects to supported APIs |
| Docker backend service | Added to Compose; full runtime verification passed on 2026-12-08 |
| Public demo deployment | Live on Render + Neon: https://fourmulashift-demo.onrender.com/ |
| Flyway V4 (bookings, payments), V5 (audit_logs) | Done and verified (schema versions 4 and 5) |
| Entities and repositories | City, vehicle, user and lead implemented |
| Customer request flow | Sprint 1 complete: login, saved leads, vehicle recommendation and reload-persistent history |
| Allocation engine, booking with row lock, concurrency test | Not started |
| Idempotency filter, payment | Not started |

## Decisions so far

- MVP is moving leads only, one city.
- Modular monolith with layers: controller, service, repository, entity, DTO.
- PostgreSQL for booking, payment and locking; Redis for idempotency keys.
- Strategy pattern for allocation scoring (`ScoringStrategy`).
- System picks the first free matching vehicle on accept (changeable).
- Pending bookings hold the slot for a payment window of 15 minutes (assumption).
- Spring Boot 4.1.x because 3.x is out of free support; pinned Docker image versions; schema only through Flyway.
- Idempotency key on `leads` is unique per customer `(customer_id, idempotency_key)`, not globally (refines the ER diagram; apply the same idea to `bookings` and `payments`).
- "First accept wins" is enforced by a partial unique index on ACCEPTED allocations per lead.

## Open items

- Confirm placeholder `max_kg` values in `vehicle_types`.
- PRD section 11 open questions (fairness formula, accept window, fewer than 3 vendors, offer expiry, refunds, commission) and the launch city.
- Before planning later phases, identify the legacy data source, define the two-photo AI estimate and photo-retention policy, and clarify the delivery/last-mile scope.
- GitHub Projects board not created yet.
- Design-phase dates in `dev-log.md` are approximate; check with `git log --date=short`.
- Vendor allocation, booking and payment follow in later sprints.
- The public demo currently has only Mathura, Uttar Pradesh configured as an active city; add only verified service locations.
- Run the Postman collection in Postman Desktop; equivalent registration/login/create/history paths were verified through the browser and integration tests.
- Vendor allocation, booking/payment workflows and real-time status updates are not implemented.

## Known issues and tips

- Terminal `git push` can time out; push from IntelliJ (Cmd + Shift + K).
- Stop the app before restarting. Check `lsof -i :8080` for a leftover process.
- Never edit an applied migration; add a new version.
- `.env` is ignored by Git; `.env.example` is the template. `spring.config.import` lists both `../../.env` and `./.env`.
- Local `.env` must use credentials matching the existing Compose database volume and a private `JWT_SECRET`; never commit it.
- Copying text out of the chat loses markdown symbols; download the file cards instead.

## Documentation index

- `docs/PRD.md`, `docs/user-stories.md`
- `docs/sprints/sprint-01.md`
- `docs/02-design/`: `er-diagram.md`, `hld.md`, `api-spec.md`
- `docs/03-adr/`: ADR 0001 to 0003
- `docs/interview/`: notes 00 to 07 (07 has daily entries)
- `docs/dev-log.md`, `docs/troubleshooting-log.md`, `docs/LOCAL_DEVELOPMENT.md`, `docs/PROJECT_STATUS.md`
- `postman/4mulaShift-local.postman_collection.json`

## Working agreement

Every step produces: the work, a dev-log entry, an interview note entry, and a troubleshooting-log entry for any problem. Daily time budget is 30 minutes because of GATE preparation: one small task per day.

## How to resume in a new chat

Paste this file and say which step you are on. The assistant has no memory between chats.

## Status updates

Baseline above is as of 2026-11-15. Each update below lists only what changed. Where an update differs from the baseline, the newest update wins.

### 2026-11-22

**Progress**
- Sprint 1 Day 6 (Flyway V3: `leads`, `lead_allocations`): done and verified (schema version 3).
- Sprint 1 Day 7 (Flyway V4: `bookings`, `payments`): file ready, not yet applied.
- ER diagram revision added to `er-diagram.md`.

**Decisions**
- At most one active booking per lead and one active booking per vehicle and day (partial unique indexes over `PENDING_PAYMENT` and `CONFIRMED`).
- A booking's vehicle must belong to the booking's vendor (composite foreign key).
- Idempotency keys are scoped to the caller (per customer on leads, per vendor on bookings, per booking on payments).

**Open items**
- Closed: TS-005 (booking index design), the `er-diagram.md` update.
- Opened and closed since the baseline: TS-013, TS-014 (see `troubleshooting-log.md`).
- Still open: TS-011 (switch the runtime JDK to 21), placeholder `max_kg` values, PRD section 11 questions and launch city, GitHub Projects board, design-phase dates in the dev log.

**Next**
- Apply and verify V4, write V5 (`audit_logs`), then the JPA entities.

> Baseline as of 2026-11-15. See "Status updates" at the bottom for later changes.

### 2026-11-23

**Progress**
- Runtime JDK switched to Java 21 and verified from the startup log. All five Flyway migrations validate on the new JDK.

**Decisions**
- No new decisions.

**Open items**
- Closed: TS-011.
- Still open: placeholder `max_kg` values, PRD section 11 questions and launch city, GitHub Projects board, design-phase dates in the dev log.

**Next**
- First Java code: the `City` entity and repository, verified by a test against the real database.

### 2026-12-08: Runnable starter slice

**Progress**
- Completed the initial `user` module for customer/vendor registration. Passwords are BCrypt-hashed and responses exclude the password hash.
- Added an HTML/CSS/JavaScript frontend served by Spring Boot. It uses the real city, vehicle-type, vehicle-match and registration APIs; it labels estimates as non-bookings.
- Added a backend Dockerfile, a backend service in Compose and a Postman collection for implemented endpoints.
- Added launch/troubleshooting instructions and updated the README, dev log and interview note.

**Architecture**
- Kept the documented modular monolith. PostgreSQL and Redis remain local Compose dependencies; no microservices were introduced.

**Verification**
- `./mvnw clean package -DskipTests` succeeded with Java 21.
- 28 database-independent backend unit tests passed before Docker was available.
- Frontend JavaScript syntax, Postman collection JSON, Compose syntax and inclusion of the static UI in the executable JAR were verified.
- The Compose stack was subsequently built and started; PostgreSQL and Redis became healthy, and the backend stayed up.
- `GET /`, `/actuator/health`, city and vehicle endpoints returned expected responses; a 180 CFT / 900 kg estimate returned TEMPO.
- `./mvnw clean test` passed against PostgreSQL on Java 21: 38 tests, 0 failures, 0 errors.
- TS-022 is resolved; see the verification update in `docs/dev-log.md` and `docs/troubleshooting-log.md`.

**Open items**
- Protect the currently open admin-city endpoint before any public deployment.
- Confirm placeholder `max_kg` values and decide the remaining PRD questions.

**Next**
- Implement the lead creation/allocation workflow as the next vertical slice; execute the Postman collection as part of the API smoke workflow.

### 2026-12-08: Sprint 1 customer flow complete

**Progress**
- Completed customer login, authenticated lead creation, idempotency, active-city and capacity validation, and customer-owned history.
- The frontend is split into focused API, auth, session, catalog, estimate, lead and health modules; the HLD records SRP, OCP, LSP, ISP and DIP boundaries.
- Rebuilt and browser-verified the full Compose application. A saved request remained visible after reload as `NEW` with the recommended TEMPO vehicle.
- Removed the temporary browser-test customer and its lead after verification.

**Verification**
- `./mvnw clean test` on Java 21 passed: 46 tests, 0 failures, 0 errors, 0 skipped.
- Frontend JavaScript syntax, Postman JSON and Compose configuration validation passed.
- Docker Compose backend, PostgreSQL and Redis were running; the browser exercised registration, sign-in, request submission, reload and history.

**Open items**
- Execute the prepared Postman collection from Postman Desktop; automated backend tests and the browser flow cover its core customer endpoints.
- Vendor allocation, booking/payment and live status updates remain out of scope.

**Next**
- Plan Sprint 2 around vendor allocation and offer acceptance after confirming the unresolved product rules in the PRD.

### 2026-12-08: Public demo deployment

**Progress**
- Added a Render free web-service Blueprint, Neon PostgreSQL SSL configuration and a deployment guide.
- The Blueprint keeps JWT generation on the host and requires cloud database/admin secrets through the Render dashboard.
- Deployed the demo at https://fourmulashift-demo.onrender.com/ with Neon PostgreSQL.
- Added separate pickup/current-location and destination State/City selectors, populated from active city records. Browser geolocation fills pickup coordinates after sign-in and permission; it does not reverse-geocode or share coordinates with a third-party geocoder.

**Verification**
- Render YAML parsed successfully; local Compose configuration and diff whitespace checks passed.
- Java 21 backend suite passed: 46 tests, 0 failures, 0 errors, 0 skipped.
- The public page and location assets return HTTP 200; the active-city API currently returns Mathura, Uttar Pradesh.

**Status**
- Live demo only; use test data and do not treat the sample city as confirmed service availability.

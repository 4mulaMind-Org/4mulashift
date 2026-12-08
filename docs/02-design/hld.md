# High-Level Design (HLD): 4mulaShift MVP

**Status:** Draft v0.1 | **Related:** `docs/PRD.md`, `docs/user-stories.md`, `docs/02-design/er-diagram.md`

## 1. Architecture style

A **modular monolith**: one Spring Boot application, one deployable, split into business modules with strict boundaries. Modules can be extracted into services later if one needs independent scaling.

Why not microservices now: one developer, one team, one database transaction boundary for booking. Microservices would add network failures and distributed transactions with no benefit at this stage.

## 2. System context

```mermaid
flowchart LR
    C[Customer<br/>web UI] --> APP
    V[Vendor<br/>web UI] --> APP
    A[Admin<br/>web UI] --> APP

    subgraph APP[4mulaShift Spring Boot application]
        direction TB
        API[Controllers + security + idempotency filter]
        MOD[Business modules]
        API --> MOD
    end

    MOD --> PG[(PostgreSQL 16)]
    MOD --> RD[(Redis 7)]
    MOD --> PAY[Razorpay<br/>test mode]
    MOD --> WS[WebSocket<br/>notifications]
    WS --> C
    WS --> V
```

## 3. Modules and responsibilities

| Module | Responsibility | Owns tables |
|---|---|---|
| `user` | Registration, login, roles, JWT | `users` |
| `vendor` | Vendor profile, KYC status, quota, rating | `vendors`, `vehicles` |
| `vehicle` | Vehicle catalog and capacity matching | `vehicle_types` |
| `lead` | Create and track requests, status flow | `leads` |
| `allocation` | Score eligible vendors, create 3 offers, handle accept, reject and expiry | `lead_allocations` |
| `booking` | Confirm booking with row lock, cancellation | `bookings` |
| `payment` | Create payment, verify webhook, idempotent updates | `payments` |
| `audit` | Append-only record of every decision | `audit_logs` |
| `common` | Config, exceptions, idempotency filter, utilities | none |

### Dependency rules

```mermaid
flowchart TD
    lead --> allocation
    lead --> vendor
    allocation --> vendor
    booking --> allocation
    booking --> vendor
    booking --> payment
    lead -. event .-> audit
    allocation -. event .-> audit
    booking -. event .-> audit
    payment -. event .-> audit
```

- A module never reads another module's repository or tables. It calls the other module's **service interface**.
- `audit` is fed by **application events**, so business modules do not depend on it directly.
- No circular dependencies. This is checked with ArchUnit or Spring Modulith tests.

## 4. Layers inside each module

```
controller  ->  service (interface + impl)  ->  repository  ->  entity
                  |
                  +-- dto, mapper, exception, strategy
```

- Controller: validates input, returns DTOs, contains no business logic.
- Service: business rules and `@Transactional` boundaries.
- Repository: data access only.
- Entities never leave the service layer; the API uses DTOs.

## 5. SOLID boundaries

The current customer-request slice applies SOLID at both application edges:

| Principle | Backend | Frontend |
|---|---|---|
| Single Responsibility | Controllers translate HTTP; services own use cases; repositories persist; mappers translate DTOs. | `ApiClient` handles HTTP, services handle endpoint use cases, UI modules handle DOM events/rendering, and `SessionStore` owns token storage. |
| Open/Closed | New use cases are added behind service contracts and new routes rather than expanding unrelated controllers. | New screens/features are composed from modules and injected services; existing API transport code stays unchanged. |
| Liskov Substitution | `AuthService`, `LeadService`, `CityService` and `VehicleMatchingService` implementations honor their contracts; controllers depend on the interfaces. | UI modules accept collaborators by their method contract, so an alternate service implementation can be injected without changing rendering logic. |
| Interface Segregation | Services expose focused operations per domain instead of one application-wide service interface. | UI modules receive only the service they need; authentication, catalog and lead flows remain separate. |
| Dependency Inversion | Controllers depend on service interfaces; use-case services depend on repositories and other module interfaces, not on their controllers or persistence details. | UI modules receive API/domain services through composition in `app.js`; endpoint access is isolated in the API client/services. |

Integration tests cover both allowed and denied roles, customer ownership, persistence and idempotency. Extend those contract tests whenever a service implementation or injected collaborator changes.

## 6. Key flow 1: request to allocation

The sequence below is the planned full MVP lifecycle. The current Sprint 1 implementation stops after the transactional save: the lead remains `NEW`, vehicle matching is completed through the `vehicle` service interface, and vendor allocation is not yet invoked.

```mermaid
sequenceDiagram
    participant C as Customer
    participant F as Idempotency filter
    participant L as LeadService
    participant A as AllocationService
    participant V as VendorService
    participant DB as PostgreSQL

    C->>F: POST /leads (Idempotency-Key)
    F->>F: key seen before?
    alt duplicate key
        F-->>C: stored response
    else new key
        F->>L: continue
        L->>DB: save lead (NEW)
        L->>L: choose vehicle type from volume matrix
        L->>A: allocate(lead)
        A->>V: eligible vendors (city, ACTIVE, quota left)
        A->>A: score with ScoringStrategy, take top 3
        A->>DB: save 3 allocations (OFFERED)
        A-->>C: lead status OFFERED
    end
```

## 7. Key flow 2: accept to confirmed booking

```mermaid
sequenceDiagram
    participant Ve as Vendor
    participant A as AllocationService
    participant B as BookingService
    participant DB as PostgreSQL
    participant P as PaymentService
    participant N as Notification

    Ve->>A: accept(allocationId)
    A->>DB: mark ACCEPTED if lead still open
    A->>B: confirm(lead, vendor, vehicle, date)
    B->>DB: BEGIN
    B->>DB: SELECT vehicle FOR UPDATE
    B->>DB: confirmed booking exists for vehicle and date?
    alt already booked
        B->>DB: ROLLBACK
        B-->>Ve: rejected, already booked
    else free
        B->>DB: insert booking, update vendor counters
        B->>DB: COMMIT
        B->>P: create payment (idempotency key)
        P-->>B: result
        B->>N: notify customer and vendor
    end
```

## 8. Cross-cutting concerns

| Concern | Approach |
|---|---|
| Idempotency | Servlet filter checks Redis (24h TTL); database unique keys are the final guard |
| Security | JWT, role-based access (CUSTOMER, VENDOR, ADMIN), rate limiting |
| Transactions | `@Transactional` in services; booking uses pessimistic lock |
| Validation | Bean Validation on DTOs, global exception handler with consistent error format |
| Audit | Application events written to `audit_logs` |
| Observability | Structured logs with correlation ID, health endpoint, error tracking |
| Config | Environment variables, secrets never committed |
| Migrations | Flyway, one migration per change |

## 9. Technology choices

| Layer | Choice | Reason |
|---|---|---|
| Language and framework | Java 21, Spring Boot 4.1.2 | Strength of the developer, mature transactions |
| Database | PostgreSQL 16 | ACID, row-level locking |
| Cache and keys | Redis 7 | Fast idempotency keys with TTL |
| Migrations | Flyway | Versioned schema in the repo |
| Tests | JUnit 5, Testcontainers | Real PostgreSQL and Redis in tests, proves locking |
| API testing | Postman | Collection stored in the repo |
| Frontend | HTML, CSS, JavaScript served by Spring Boot | Small MVP UI shares the API origin |
| Packaging | Docker, Docker Compose | One command to run the app, Postgres and Redis |
| CI | GitHub Actions | Build and test on every push |

## 10. Deployment view (MVP)

```mermaid
flowchart LR
    subgraph DC[docker compose]
        APP[app container<br/>Spring Boot] --> PG[(postgres)]
        APP --> RD[(redis)]
    end
    U[Browser] --> APP
    APP --> RZ[Razorpay test API]
```

## 11. Requirement coverage

| Requirement | Where it is handled |
|---|---|
| No double booking (US-12) | `booking` module: `FOR UPDATE` plus partial unique index |
| No duplicate request or payment (US-04, US-05) | Idempotency filter plus unique keys |
| Fair allocation to 3 vendors (US-03, US-09) | `allocation` module with `ScoringStrategy` |
| Audit (US-14) | `audit` module via events |
| Roles (US-15) | Security layer, JWT |
| Real-time status (US-06) | WebSocket notifications |

## 12. Extension points (later phases)

- New lead types (PG, flat): add a `LeadType` value and a new `ScoringStrategy`; allocation, booking and payment stay unchanged.
- AI scoring: a separate Python service behind the same `ScoringStrategy` interface, with the rule-based version as fallback.
- Microservices: extract a module along its service interface; tables are already owned per module.

## 13. Architecture Decision Records to write next

- ADR-001: Pessimistic row lock in PostgreSQL for booking
- ADR-002: Modular monolith instead of microservices
- ADR-003: Idempotency in Redis plus database constraints

## 14. Open design questions

- Offer expiry: scheduled job or delayed check? (A scheduled job is the simpler MVP choice.)
- Where should the accept-window logic live if we add one?
- How is a vehicle chosen for a vendor at confirmation time: vendor selects, or the system picks the first free vehicle of the required type?

## Revision 2026-11-24

- A `city` module was added. It owns the `cities` table and exposes `CityService` to other modules (vendor and lead).
- Every module uses the same layout: controller, service (interface and implementation), repository, entity, dto, mapper, exception. Shared code lives in `common` (error handling).

## Revision 2026-11-25

- A `vehicle` module was added. It owns `vehicle_types` and `vehicles` and exposes `VehicleMatchingService` to the lead module. The `vendor` module owns vendors only.
- Matching is rule-based: the smallest vehicle type where both volume and weight fit. Loads that fit no single vehicle return a business error (HTTP 422).
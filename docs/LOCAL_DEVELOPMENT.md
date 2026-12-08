# Local Development and Troubleshooting

The runnable stack keeps the documented modular-monolith architecture:

- Java 21 / Spring Boot REST API and static HTML/CSS/JavaScript frontend
- PostgreSQL 16 as the application database
- Redis 7, available for later allocation and notification workflows
- Docker Compose for the backend and infrastructure containers
- Postman for manual API exploration

The UI is served from the same Spring Boot application and calls its real REST endpoints. No Node installation or separate frontend server is required for the current UI.

## What is implemented

| Capability | API | UI | Persistence |
|---|---|---|---|
| Active city lookup | `GET /api/v1/cities` | Displays configured cities | PostgreSQL |
| Vehicle catalog | `GET /api/v1/vehicle-types` | Shows configured limits | PostgreSQL |
| Vehicle matching | `POST /api/v1/vehicle-matches` | Estimates by CFT and kg | Reads catalog; does not save a move |
| Customer/vendor registration | `POST /api/v1/auth/register` | Registration form | PostgreSQL; password is BCrypt-hashed |
| Customer login | `POST /api/v1/auth/login` | Sign-in form | BCrypt verification; short-lived JWT |
| Current profile | `GET /api/v1/users/me` | Restores an existing browser session | PostgreSQL |
| Customer move request | `POST /api/v1/leads` | Validated request form | PostgreSQL; `NEW` status and matched vehicle |
| Customer request history | `GET /api/v1/leads`, `GET /api/v1/leads/{id}` | Saved request list | Customer ownership enforced by the API |
| Admin city setup | `POST /api/v1/admin/cities` | Postman/API only | Requires an ADMIN token |
| Health | `GET /actuator/health` | Connection indicator | Spring Boot / configured dependencies |

Vendor allocation, offer acceptance, bookings, payments and live status notifications are not implemented. A saved request is not a vendor booking or confirmation. Login tokens are kept in the current browser tab's session storage.

The customer request form has separate pickup/current-location and destination State/City selectors, populated from `GET /api/v1/cities`; choosing a city also selects its state. The request form (including the location button) is enabled after a customer signs in. "Use my current location" uses the browser Geolocation API to put latitude/longitude into the pickup address. It requires browser permission and a secure context (HTTPS or localhost); it does not reverse-geocode coordinates or contact a third-party geocoder. Coordinates are sent to this app only when the customer submits the request. The selected pickup/service city is sent as `cityId`; destination city/state is included in the `dropAddress` text to preserve the existing API contract.

## Run the complete app in Docker

### Prerequisites

- Docker Desktop and Docker Compose

From the repository root, create `.env` from `.env.example` only if no `.env` exists. Do not overwrite an existing `.env`, commit it, or paste its contents into logs. Set `JWT_SECRET` to the output of `openssl rand -base64 32` before starting the app.

To manage service cities on a fresh database, optionally set both `ADMIN_BOOTSTRAP_EMAIL` and `ADMIN_BOOTSTRAP_PASSWORD` in `.env` before first startup. The password must be at least 12 characters and no more than 72 UTF-8 bytes. The app creates this account once with the ADMIN role and hashes its password; leaving both values empty disables bootstrap. Never commit or share the credentials.

```bash
cp .env.example .env
docker compose up --build -d
docker compose ps
```

Wait until PostgreSQL and Redis are healthy and the backend has started. The application and UI are at `http://localhost:8080`; health is at `http://localhost:8080/actuator/health`. Flyway applies pending migrations at application startup.

Follow logs:

```bash
docker compose logs -f backend
```

Stop containers without deleting data:

```bash
docker compose down
```

`docker compose down -v` deletes the named database and cache volumes. Use it only when you intentionally want to reset local state.

## Run backend directly (development)

This mode still uses Docker for PostgreSQL and Redis. It requires JDK 21:

```bash
docker compose up -d postgres redis
cd services/backend
./mvnw spring-boot:run
```

On Windows, run `mvnw.cmd spring-boot:run`. If Maven uses the wrong JDK, set `JAVA_HOME` to Java 21 before starting it. In this mode, both API and frontend are still served at `http://localhost:8080`.

On macOS, when Java 21 is installed through the standard JDK location:

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
```

Check `./mvnw -version` to confirm which JDK Maven actually uses. UI assets are in `services/backend/src/main/resources/static/`; restart/rebuild the backend after changes if the updated resource is not picked up.

## Try the API

Get the vehicle types and match a sample load:

```bash
curl http://localhost:8080/api/v1/vehicle-types

curl -i -X POST http://localhost:8080/api/v1/vehicle-matches \
  -H 'Content-Type: application/json' \
  -d '{"volumeCft":180,"weightKg":900}'
```

The match response should identify the smallest configured vehicle that fits both limits. A valid load that exceeds all capacities returns HTTP 422 with `LOAD_EXCEEDS_CAPACITY`. Non-positive values return HTTP 400 with `VALIDATION_ERROR`.

Register a development account using non-sensitive test data:

```bash
curl -i -X POST http://localhost:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"name":"Demo Customer","email":"demo@example.test","phone":"+919876543210","password":"change-this-demo-password","role":"CUSTOMER"}'
```

Registration returns HTTP 201 and a user profile without the password/hash. Repeating the same email returns a duplicate-email response. Sign in with `POST /api/v1/auth/login` to receive a short-lived access token. Send it as `Authorization: Bearer <access-token>` to `/api/v1/users/me` and customer lead endpoints. Never use a real password for this local demo.

Create a customer request with the returned token and a configured active city:

```bash
curl -i -X POST http://localhost:8080/api/v1/leads \
  -H 'Authorization: Bearer <access-token>' \
  -H 'Idempotency-Key: <unique-request-key>' \
  -H 'Content-Type: application/json' \
  -d '{"cityId":1,"pickupAddress":"Pickup address","dropAddress":"Drop address","moveDate":"2030-01-15","volumeCft":180,"weightKg":900}'
```

The request is saved as `NEW` and includes the smallest configured vehicle that fits. In the browser UI, `cityId` is the selected pickup/service city; the selected destination city/state is included in `dropAddress`. Repeating the same customer/key/body returns the existing request; changing the body while reusing the key returns `409 IDEMPOTENCY_KEY_REUSED`. An oversized load returns `422 LOAD_EXCEEDS_CAPACITY` without creating a row.

## City seed data (local development only)

The city table starts empty on a fresh database. After configuring the optional bootstrap admin, sign in with that email/password to obtain an access token, then create a city:

```bash
curl -i -X POST http://localhost:8080/api/v1/admin/cities \
  -H 'Authorization: Bearer <admin-access-token>' \
  -H 'Content-Type: application/json' \
  -d '{"name":"Mathura","state":"Uttar Pradesh"}'
```

The admin endpoint requires the ADMIN role. The city value in the vehicle estimator is planning context only; only a saved request includes a city.

## Postman

Import [`postman/4mulaShift-local.postman_collection.json`](../postman/4mulaShift-local.postman_collection.json) into Postman. The collection uses `http://localhost:8080` as its default `baseUrl` and includes health, city, vehicle matching, registration, login and saved-request flows. Configure the admin credentials in the collection when testing protected city setup. Registration uses Postman's GUID dynamic variable to avoid email collisions.

Use only test data and never store a production token or password in a shared Postman environment.

## Troubleshooting

### `Connection to localhost:5432 refused`

PostgreSQL is not accepting connections. Start Docker Desktop, run `docker compose up -d postgres redis` (or `docker compose up --build -d` for the whole stack), and check `docker compose ps`. Do not change credentials to fix a connection-refused error.

### `password authentication failed` or unresolved `${POSTGRES_USER}`

Confirm that the repository-root `.env` exists and has the variable names shown in `.env.example`, including a valid Base64 `JWT_SECRET` of at least 32 bytes. The backend reads the root `.env` when run from the backend folder; Compose also reads it for container configuration. Do not paste credentials into chat or commit `.env`.

### `class file version 65` / Java runtime recognizes only up to 61

The compiled classes target Java 21 (class version 65), but Maven is running on Java 17 (class version 61). Set `JAVA_HOME` to JDK 21, confirm `./mvnw -version` reports Java 21, then run `./mvnw clean test`.

### Database-backed tests fail to connect

The repository and application-context tests use the configured PostgreSQL database. Start the Compose services before `./mvnw clean test`. Unit tests can be run separately without a database:

```bash
./mvnw -Dtest=VehicleMatchingServiceImplTest,CityServiceImplTest,UserServiceImplTest,PasswordConfigTest test
```

Do not treat database connection errors as application test assertion failures; capture the connection cause and rerun after infrastructure is healthy.

### `Address already in use` on port 8080, 5432 or 6379

Stop the existing application/container using the port or configure a deliberate alternative. On macOS/Linux, inspect a port with `lsof -i :8080` (replace the port as needed). Do not terminate an unknown process.

### The UI says the API is offline or no cities are shown

- Confirm the API responds at `http://localhost:8080/actuator/health`.
- In Docker, inspect `docker compose logs backend`; in local mode, inspect the Spring Boot terminal.
- A fresh database has no active city until an ADMIN adds one. Configure the optional admin bootstrap credentials in `.env`, restart the backend, sign in as that admin and use `POST /api/v1/admin/cities`.
- Vehicle types are seeded by Flyway V2. If the catalog is empty, inspect Flyway logs and `GET /api/v1/vehicle-types`.

## Capacity warning

The `max_kg` values seeded for vehicle types are placeholders from the design stage. Verify these against real fleet data before relying on estimates in production.

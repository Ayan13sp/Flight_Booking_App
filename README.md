# Book My Flight ✈

A flight-deals booking app built with **Spring Boot** and **React**. Admins publish limited-time
flight deals; customers book them with their name and phone number (no account needed). Deal
changes reach every open browser instantly over WebSockets.

**Live demo:** https://book-my-flight-3ff2.onrender.com
<sub>(Hosted on a free tier: the first request after a period of inactivity can take up to a minute while the server wakes up.)</sub>

![Customer view](docs/home.png)

<details>
<summary>Admin dashboard</summary>

![Admin view](docs/admin.png)
</details>

## Features

- **Browse & book**: active deals with a live countdown; book with name + phone number
- **Booking rules**: expired deals can't be booked, and a phone number can book a deal only once
  (enforced in the service layer *and* by a database unique constraint)
- **Admin dashboard** (login required): create, edit and delete deals, view all bookings
- **Real-time updates**: STOMP over WebSocket pushes deal changes to all connected clients
- **Consistent errors**: validation and business errors returned as RFC 9457 `ProblemDetail` JSON

## Tech stack

| Layer    | Technology |
|----------|------------|
| Backend  | Java 21, Spring Boot 4, Spring Web MVC, Spring Data JPA (Hibernate), Spring Security, Spring WebSocket (STOMP), Bean Validation, Lombok |
| Database | H2 (local dev & tests), PostgreSQL (production) |
| Frontend | React 19, Vite |
| Testing  | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test |
| DevOps   | Gradle, Docker (multi-stage), GitHub Actions CI |

## Architecture

```
React (Vite)  ──REST──▶  Controller ──▶ Service ──▶ Repository ──▶ DB
     ▲                                     │
     └────── WebSocket /topic/deals ◀──────┘  (event published after the transaction commits)
```

- **Layered design**: controllers handle HTTP only; services hold business rules and transactions;
  Spring Data repositories handle persistence.
- **DTOs (Java records)** for every request/response, so JPA entities are never exposed to the API.
- **Validation** with Jakarta Bean Validation (`@Valid`, `@Pattern`, `@Future`, and a custom `@AssertTrue` rule).
- **Global exception handling** with `@RestControllerAdvice`: 400 for invalid input, 404 for missing
  resources, 409 for rule violations.
- **After-commit notifications**: services publish a domain event; a `@TransactionalEventListener`
  sends the WebSocket message only once data is committed, so clients never re-fetch stale data.
- **Security**: public read/booking endpoints; `/api/admin/**` requires HTTP Basic auth with the `ADMIN` role.
- **Time zones**: expiry is stored as a UTC `Instant` and converted to the user's local time in the browser.
- **Single deployable**: the Docker build bundles the React app into the Spring Boot jar, giving one
  container and one URL with no CORS setup.

## REST API

| Method | Endpoint                   | Auth  | Description |
|--------|----------------------------|-------|-------------|
| GET    | `/api/deals`               | –     | Active (unexpired) deals, soonest-ending first |
| POST   | `/api/bookings`            | –     | Book a deal `{dealId, passengerName, phone}` |
| GET    | `/api/admin/deals`         | Admin | All deals, including expired |
| POST   | `/api/admin/deals`         | Admin | Create a deal `{departureCity, arrivalCity, cost, expiresAt}` |
| PUT    | `/api/admin/deals/{id}`    | Admin | Update a deal |
| DELETE | `/api/admin/deals/{id}`    | Admin | Delete a deal (409 if it already has bookings) |
| GET    | `/api/admin/bookings`      | Admin | All bookings, newest first |
| GET    | `/actuator/health`         | –     | Health check |

Example error response:

```json
{
  "status": 400,
  "title": "Bad Request",
  "detail": "Validation failed",
  "errors": { "phone": "must be 7-15 digits, optionally starting with +" }
}
```

## Running locally

**Prerequisites:** JDK 17+ (Gradle downloads JDK 21 automatically if needed) and Node.js 20+.

```bash
# 1. Backend: http://localhost:8080 (in-memory H2 database, sample deals seeded)
./gradlew bootRun

# 2. Frontend (in a second terminal): http://localhost:5173
cd frontend
npm install
npm run dev
```

Admin login for local development: **admin / admin123**.

### Run the tests

```bash
./gradlew test
```

### Run with Docker

```bash
docker build -t book-my-flight .
docker run -p 8080:8080 book-my-flight
# open http://localhost:8080
```

## Configuration

The app runs with zero configuration locally. In production, activate the `prod` profile and set:

| Variable                 | Description |
|--------------------------|-------------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL`                 | JDBC URL, e.g. `jdbc:postgresql://host:5432/bookings` |
| `DB_USERNAME`            | Database user |
| `DB_PASSWORD`            | Database password |
| `ADMIN_USERNAME`         | Admin login (required in prod) |
| `ADMIN_PASSWORD`         | Admin password (required in prod) |
| `PORT`                   | HTTP port (default `8080`) |

## Deployment

Deployed on **Render** (Docker web service) with a **Neon** serverless PostgreSQL database.
`render.yaml` is a Render Blueprint describing the service; on creation Render prompts for the
database and admin credentials. Every push to `main` triggers an automatic redeploy.

## Project structure

```
src/main/java/com/flight/bookings
├── config/        Security, WebSocket, demo data seeding
├── controller/    REST controllers (public + admin)
├── dto/           Request/response records
├── exception/     Custom exceptions + global handler
├── model/         JPA entities
├── repository/    Spring Data repositories
└── service/       Business logic, transactions, events
frontend/src
├── components/    Home, DealCard, Admin, LoginForm
├── api.js         REST client
└── useDealUpdates.js  WebSocket subscription hook
```

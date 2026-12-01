# Candidate Tracker

Candidate Tracker is a web application for receiving job applications. Candidates apply for positions and submit their CVs through a public form. The API currently supports listing positions and applications, creating applications, and employee login. The intended stack is Angular, Spring Boot, and PostgreSQL.

## API

### GET

| Method | Path | Query params | Access | Description |
|---|---|---|---|---|
| GET | `/api/positions` | Optional `active` boolean: `true` for active positions, `false` for inactive. If omitted, returns all positions. | public | List positions |
| GET | `/api/applications` | — | public | List all applications |

### POST

| Method | Path | Request body | Access | Description |
|---|---|---|---|---|
| POST | `/api/applications` | `multipart/form-data` with an `application` part containing application details and a `cv` PDF file | public | Submit a new application |
| POST | `/api/employees/login` | JSON object with `email` and `password` | public | Authenticate an active employee |

The `application` part uses `name`, `email`, `phone_number`, `recommendation`, and `consent_given_at`. `job_position_id` is optional; omit it or submit `null`/an empty value if no position is selected. `message` is also optional.
Every valid submission creates a separate application, even when the same email address has been used before.

Employee login accepts a JSON body with `email` and `password`. On success, it returns the employee's `id`, `name`, and `email`; invalid credentials or inactive accounts return `401`. The login endpoint does not issue a session or token.

The applications endpoint returns an array of application records, including candidate contact details, application status, and job position (which may be `null`). These endpoints are currently public.

Interactive API documentation is available at `http://localhost:8080/swagger-ui.html`; the raw OpenAPI JSON is at `http://localhost:8080/v3/api-docs`.

## Run tests

### Backend

From the repository root, run the controller tests (these use mocked repositories and do not require a database):

```powershell
.\backend\mvnw.cmd -f backend\pom.xml '-Dtest=ApplicationControllerTest,JobPositionControllerTest' test
```

To run the full backend test suite:

```powershell
.\backend\mvnw.cmd -f backend\pom.xml test
```

The full test suite does not require PostgreSQL. The application-context test uses an in-memory H2 database and disables Flyway; this test configuration does not affect the PostgreSQL setup used when running the application.

### Frontend

From the repository root:

```powershell
Set-Location frontend
npm ci
npm test
```

For frontend development with live reload, run:

```powershell
npm start -- --port 4300
```

Open `http://localhost:4300`. The development server proxies API requests to `http://localhost:8080`. Port `4200` is used by the Docker Compose frontend by default.

## Run with Docker Compose

Docker Compose starts PostgreSQL, applies the Flyway migrations, and builds and starts the Spring Boot API and Angular frontend. Requirements: Docker with the Compose plugin.

```powershell
docker compose up --build -d
docker compose ps
docker compose logs api frontend
```

The frontend is available at `http://localhost:4200`, the API at `http://localhost:8080`, and PostgreSQL at `localhost:5432` by default. The frontend's Nginx server forwards `/api` requests to the API container. Set `FRONTEND_PORT`, `API_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, or `POSTGRES_PORT` in a `.env` file to override the ports and database settings; do not use the development password outside local development.

The Docker frontend serves a static build and does not live-reload source changes. Rebuild and recreate it after frontend edits:

```powershell
docker compose up -d --build frontend
```

If the page still shows cached assets, hard-refresh the browser.

Flyway migrations live in `backend/src/main/resources/db/migration` and are applied by the API at startup after PostgreSQL becomes healthy. To stop the services while retaining database data, run `docker compose down`. To also delete the local database volume, run `docker compose down -v`.

# Candidate Tracker

Candidate Tracker is a web application for receiving job applications. Candidates apply for positions and submit their CVs through a public form. The API supports listing positions and applications, retrieving individual applications and CVs, creating applications, and employee session management. The intended stack is Angular, Spring Boot, and PostgreSQL.

## API

### GET

| Method | Path | Query params | Access | Description |
|---|---|---|---|---|
| GET | `/api/positions` | Optional `active` boolean: `true` for active positions, `false` for inactive. If omitted, returns all positions. | public | List positions |
| GET | `/api/applications` | — | employee session | List all applications; the API does not paginate or search |
| GET | `/api/applications/{id}` | — | employee session | Get one application by ID |
| GET | `/api/applications/{id}/cv` | Optional `download` boolean: defaults to `false` for inline preview; set to `true` to download the PDF. | employee session | Preview or download an application's CV |
| GET | `/api/applications/{id}/notes` | — | employee session | List notes for an application |
| GET | `/api/applications/{id}/status-history` | — | employee session | List status changes for an application |
| GET | `/api/employees/me` | — | employee session | Get the signed-in employee |

### POST

| Method | Path | Request body | Access | Description |
|---|---|---|---|---|
| POST | `/api/applications` | `multipart/form-data` with an `application` part containing application details and a `cv` PDF file | public | Submit a new application |
| POST | `/api/applications/{id}/notes` | JSON object with a `message` | employee session | Add a note to an application |
| POST | `/api/positions` | JSON object with a `title` | employee session | Create a job position |
| POST | `/api/employees/login` | JSON object with `email` and `password` | public | Authenticate an active employee |
| POST | `/api/employees/logout` | — | employee session (optional) | Invalidate the current employee session |

### PATCH

| Method | Path | Request body | Access | Description |
|---|---|---|---|---|
| PATCH | `/api/positions/{id}/active` | JSON object with an `active` boolean | employee session | Change a position's active status |
| PATCH | `/api/positions/{id}/title` | JSON object with a `title` | employee session | Rename a position |
| PATCH | `/api/applications/{id}/status` | JSON object with a `status` | employee session | Update an application's status |

### PUT

| Method | Path | Request body | Access | Description |
|---|---|---|---|---|
| PUT | `/api/employees/me/password` | JSON object with `currentPassword` and `newPassword` | employee session | Change the current employee's password |

The `application` part uses `name`, `email`, `phone_number`, `recommendation`, and `consent_given_at`. `job_position_id` is optional; omit it or submit `null`/an empty value if no position is selected. `message` is also optional.
Every valid submission creates a separate application, even when the same email address has been used before.

Employee login accepts a JSON body with `email` and `password`. On success, it returns the employee's `id`, `name`, and `email`, and creates a server-side session identified by the `JSESSIONID` cookie. Invalid credentials or inactive accounts return `401`. The cookie is HTTP-only and uses `SameSite=Lax`; sessions expire after 8 hours of inactivity. Send the cookie with subsequent employee requests.

There is no employee self-registration screen or public employee-registration API. Employee accounts are created by the company using the startup provisioning script.

Run the provisioning script from PowerShell and enter the initial password securely:

```powershell
.\scripts\provision-employee.ps1 `
  -Name "Ime Prezime" `
  -Email "zaposleni@firma.rs"
```

The script asks for the password, sets startup environment variables, and recreates the API container with them. The API creates the employee once at startup and does not replace an existing account with the same email address. Passwords must contain 12-72 characters. The `EMPLOYEE_PROVISION_NAME`, `EMPLOYEE_PROVISION_EMAIL`, and `EMPLOYEE_PROVISION_PASSWORD` variables can also be supplied directly when starting the API.

The old development accounts in migration `V4__insert_employees.sql` are removed by migration `V7__remove_demo_employees.sql` and must not be used for production.

`GET /api/employees/me` returns the current employee's `id`, `name`, and `email`, or `401` if there is no valid employee session. `POST /api/employees/logout` invalidates the current session and returns `204 No Content`.

Password changes require the current password and a new password of 12–72 characters. A successful change returns `204 No Content`; an incorrect current password returns `400`, and a missing or expired session returns `401`.

Employee login blocks an account after five consecutive incorrect passwords for 15 minutes. Successful login or waiting for the lockout period resets the failed-attempt count. Login rejection always uses the same `401` response so the UI does not reveal whether an email belongs to an account.

`GET /api/applications` returns all application records, including candidate contact details, application status, and job position (which may be `null`), and requires an active employee session. Pagination (20 per page) and filtering by candidate name/email, status, and position are performed client-side by the employee dashboard; the API does not accept pagination or search parameters. Candidate application submission remains public.

`GET /api/applications/{id}` returns one application or `404` if it does not exist. `GET /api/applications/{id}/cv` returns the associated PDF inline by default; add `?download=true` to return it as a download. Both endpoints require an active employee session, and the CV endpoint returns `404` if the application or its CV is missing.

`PATCH /api/positions/{id}/active` accepts `{"active": true}` or `{"active": false}`, requires an active employee session, and returns the updated position. It returns `404` if the position does not exist.

Interactive API documentation is available at `http://localhost:8080/swagger-ui.html`; the raw OpenAPI JSON is at `http://localhost:8080/v3/api-docs`.

## Frontend pages

The candidate application form is available at `/`. Employees can sign in at `/login`; after a successful login, the app navigates to `/employee/dashboard`, which displays candidate applications. The employee area contains the `/employee/dashboard`, `/employee/positions`, and `/employee/profile` pages, with `/employee` redirecting to the dashboard. The positions page allows employees to activate or deactivate positions. The profile page displays the signed-in employee's name and email, with the password-change form always visible below. Employee child routes check the server-side session through `GET /api/employees/me`.

The employee route guard is client-side navigation behavior. Any sensitive employee API operations must also validate the session on the server.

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

Docker Compose starts PostgreSQL, Mailpit, the Spring Boot API, and Angular frontend, and applies the Flyway migrations. Requirements: Docker with the Compose plugin.

```powershell
docker compose up --build -d
docker compose ps
docker compose logs api frontend
```

The frontend is available at `http://localhost:4200`, the API at `http://localhost:8080`, PostgreSQL at `localhost:5432`, and the Mailpit inbox at `http://localhost:8025` by default. The API is configured to send SMTP mail through `mailpit:1025`; SMTP is also available from the host at `localhost:1025`. The published Mailpit ports are bound to localhost. The generic `EmailSender` interface and `SmtpEmailSender` adapter are in `common/email`; no feature currently sends email.

The frontend's Nginx server forwards `/api` requests to the API container. Set `FRONTEND_PORT`, `API_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_PORT`, `MAILPIT_SMTP_PORT`, `MAILPIT_UI_PORT`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS_ENABLE`, or `MAIL_FROM` in a `.env` file to override local settings. Keep SMTP credentials and the database password out of version control.

The Docker frontend serves a static build and does not live-reload source changes. Rebuild and recreate it after frontend edits:

```powershell
docker compose up -d --build frontend
```

If the page still shows cached assets, hard-refresh the browser.

Flyway migrations live in `backend/src/main/java/com/manageitout/candidate_tracker/common/resources/db/migration` and are applied by the API at startup after PostgreSQL becomes healthy. To stop the services while retaining database data, run `docker compose down`. To also delete the local database volume, run `docker compose down -v`.

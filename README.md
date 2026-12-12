# HelpDesk

A full-stack support ticket management system with a static web frontend, a Spring Boot API, and PostgreSQL. Docker Compose runs the API and database; the frontend is served separately during local development.

## Features

- Account registration and login with session-based authentication
- BCrypt password hashing
- `USER` accounts can create tickets and see their tickets in the dashboard
- `SUPPORT` accounts can view all tickets
- Ticket statuses: `OPEN`, `IN_PROGRESS`, and `RESOLVED`
- Ticket title and description validation
- Responsive HTML, CSS, and JavaScript frontend

Support ticket status changes are intended to be available to `SUPPORT` accounts. See [Known limitations](#known-limitations) before relying on that endpoint.

## Tech stack

- Java 21 and Spring Boot
- Spring Security and Spring Data JPA / Hibernate
- PostgreSQL 17
- HTML, CSS, and vanilla JavaScript
- Docker Compose and Maven

## Run locally with Docker

### Prerequisites

- Docker Engine with the Docker Compose plugin
- Visual Studio Code with the Live Server extension, or another static file server

The frontend does not need a separate build step. Docker Compose builds and starts the backend and PostgreSQL containers.

### 1. Clone the repository and configure the database

```bash
git clone https://github.com/basiladzedato/HelpDesk.git
cd HelpDesk
cp .env.example .env
```

In PowerShell, use `Copy-Item .env.example .env` instead of `cp`. Edit `.env` and replace the example `POSTGRES_PASSWORD` with a local password. The `.env` file is ignored by Git.

### 2. Start the backend and database

```bash
docker compose up --build
```

The Spring Boot API is available at `http://127.0.0.1:8081`. PostgreSQL is published on host port `5433`; the backend connects to the database over the Compose network on port `5432`.

### 3. Start the frontend

Open `frontend/index.html` in Visual Studio Code and select **Go Live**. Use the origin `http://127.0.0.1:5500` (for example, `http://127.0.0.1:5500/frontend/index.html`). The backend's CORS configuration allows this exact origin. Using `localhost`, a different port, or opening the file directly may prevent the browser from reaching the API.

The backend address is an API endpoint, not a web page; the user interface is served by Live Server.

## Accounts and roles

Register an account in the frontend and sign in. New accounts are always assigned the `USER` role. There is no built-in demo account or admin screen for creating support users.

For local development, promote an existing account to `SUPPORT` by running this command from the repository directory while the database container is running:

```bash
docker compose exec db psql -U helpdesk -d helpdesk -c "UPDATE users SET role = 'SUPPORT' WHERE username = 'your_username';"
```

Replace `your_username` with the registered username. If you changed `POSTGRES_USER` or `POSTGRES_DB` in `.env`, use those values in the command. Sign out and back in after changing the role so the new role is loaded into the session.

## API overview

The frontend calls the backend at `http://127.0.0.1:8081` and uses the session cookie for authenticated requests.

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/register-user` | Register a `USER` account with JSON fields `username` and `password` |
| `POST` | `/login` | Sign in with form fields `username` and `password` |
| `POST` | `/logout` | End the current session |
| `GET` | `/api/me` | Return the signed-in username and role |
| `GET` | `/api/tickets` | List the signed-in user's tickets, or all tickets for `SUPPORT` |
| `GET` | `/api/tickets/{id}` | Fetch a ticket by ID; currently lacks an ownership check for non-support users |
| `POST` | `/api/tickets` | Create a ticket with `title` and optional `description` |
| `PUT` | `/api/tickets/{id}/status?status=OPEN` | Intended for `SUPPORT` status changes; see limitations below |

## Architecture

```text
Static frontend
      ↓ session-based HTTP requests
Spring Security
      ↓
REST controllers → services → repositories → PostgreSQL
```

## Docker data and shutdown

Stop the containers while keeping the PostgreSQL data volume:

```bash
docker compose down
```

To also delete the database volume and its accounts and tickets, run `docker compose down -v`.

## Known limitations

- The support status-update handler currently has a malformed `@PreAuthorize` expression. Fix it in `TicketController` before relying on ticket status updates.
- The authenticated `GET /api/tickets/{id}` handler does not check that a non-support user owns the requested ticket. Add an ownership check before treating ticket access as private or exposing the API beyond local development.

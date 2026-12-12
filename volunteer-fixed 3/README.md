# Volunteer Management System

Single Spring Boot application that is both the web server (serves `static/index.html`) and the backend (REST API + business logic + MySQL).

```
Browser (HTML/CSS/JS)  --JSON over HTTP-->  Controllers (API layer)
                                            -> Services (business logic)
                                            -> Repositories / Entities (data layer)
                                            -> MySQL
```

## Run
1. Start MySQL (the database is created automatically if the user may create it).
2. Set credentials (defaults: user `root`, empty password):
   `export DB_USERNAME=root DB_PASSWORD=yourpassword`
3. `./mvnw spring-boot:run` then open http://localhost:8080
   Port busy? `SERVER_PORT=9090 ./mvnw spring-boot:run`

Default admin (created on first start): `admin@gmail.com` / `admin123` (override with `ADMIN_EMAIL`, `ADMIN_PASSWORD`).

## API
| Method | Path | Who |
|---|---|---|
| POST | /api/auth/register, /login, /logout; GET /me | public / logged in |
| GET | /api/users, /users/coordinators, /users/coordinators/pending | admin |
| PUT | /api/users/{id}/approve; DELETE /api/users/{id} | admin |
| GET | /api/events (coordinators see only theirs), /events/{id} | logged in |
| POST/PUT/DELETE | /api/events[/{id}] | admin |
| POST | /api/applications `{eventId}`; DELETE /api/applications/{id} | volunteer |
| GET | /api/applications (scoped by role) | logged in |
| PUT | /api/applications/{id}/status `{status}` | admin, assigned coordinator |

Errors are returned as `{"error": "..."}` with the right HTTP status.
Tests use in-memory H2 (`src/test/resources`): `./mvnw test`

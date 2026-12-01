# Smart Healthcare Management System

A Spring Boot REST API for managing hospitals, doctors, patients, appointments and medical services,
secured with JWT authentication and role-based access (Admin, Doctor, Patient).

## Tech Stack
Java 17+, Spring Boot 3, Spring Security, JWT (jjwt), Spring Data JPA (Hibernate), MySQL, Maven, Lombok, Bean Validation

## Features
- JWT login and registration with BCrypt password hashing
- Role-based access control: ADMIN, DOCTOR, PATIENT
- Ownership rules: patients only see and change their own data, doctors only their own appointments
- CRUD APIs for hospitals, doctors, patients, medical services and appointments
- Appointment booking with double-booking prevention
- Request validation with clear error messages
- Global exception handling with proper HTTP status codes (400, 401, 403, 404, 409)
- DTO layer so database entities and password hashes are never exposed

## Project structure
```
controller/   REST endpoints
service/      business logic and ownership checks
repository/   database access (Spring Data JPA)
entity/       database tables
dto/          request and response objects
security/     JWT service, authentication filter, security rules
exception/    custom exceptions + global handler
```

## Run locally
1. Install Java 17+, Maven and MySQL.
2. Set these environment variables (or edit the defaults in `src/main/resources/application.properties` locally, but never commit real secrets):
   - `DB_PASSWORD` - your MySQL root password
   - `JWT_SECRET` - a long random string (32+ characters)
   - `ADMIN_PASSWORD` - password for the first admin account
3. Run: `mvn spring-boot:run` (or run `SmartHealthcareApplication` from your IDE).
4. Open http://localhost:8080/api/health (should show status UP).

The database `healthcare_db`, all tables and the first admin user (`admin`) are created automatically on first run.

## Authentication flow
1. `POST /api/auth/register` (patients) or `POST /api/auth/login` returns a JWT token.
2. Send it with every request: `Authorization: Bearer <token>`.
3. Doctor accounts are created by an admin: `POST /api/admin/doctors/{doctorId}/account`.

## API endpoints
| Resource | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/me` |
| Admin | `POST /api/admin/doctors/{id}/account` |
| Hospitals | `POST/GET /api/hospitals`, `GET/PUT/DELETE /api/hospitals/{id}`, filter `?city=` |
| Doctors | `POST/GET /api/doctors`, `GET/PUT/DELETE /api/doctors/{id}`, filters `?specialization=` `?hospitalId=` |
| Patients | `POST/GET /api/patients`, `GET/PUT/DELETE /api/patients/{id}` |
| Medical services | `POST/GET /api/medical-services`, `GET/PUT/DELETE /api/medical-services/{id}`, filter `?hospitalId=` |
| Appointments | `POST/GET /api/appointments`, `GET /api/appointments/my`, `GET/DELETE /api/appointments/{id}`, `GET /api/appointments/patient/{id}`, `GET /api/appointments/doctor/{id}`, `PATCH /api/appointments/{id}/status?status=` |

See [docs/API_TESTING.md](docs/API_TESTING.md) for Postman examples and the full role permission table.

## Database tables
`users`, `hospitals`, `doctors`, `patients`, `medical_services`, `appointments`

# Smart Healthcare Management System (Full Stack)

A full stack web application for managing hospitals, doctors, patients, appointments and medical services,
with JWT authentication and role-based access for Admin, Doctor and Patient.

| Part | Folder | Tech |
|---|---|---|
| Backend | `backend/` | Java 17+, Spring Boot 3, Spring Security, JWT, Spring Data JPA (Hibernate), MySQL, Maven |
| Frontend | `frontend/` | React 18, React Router, Vite |

## Features
- JWT login and patient registration, BCrypt password hashing
- Role-based access: ADMIN, DOCTOR, PATIENT (patients only see their own data)
- CRUD REST APIs for hospitals, doctors, patients, medical services and appointments
- Appointment booking with double-booking prevention
- Validation and global exception handling (400, 401, 403, 404, 409)
- React dashboard, tables and forms that change by role

## Run locally

### 1. Backend (http://localhost:8080)
1. Install Java 17+ and MySQL.
2. Set environment variables (or edit the defaults in `backend/src/main/resources/application.properties` locally, never commit real secrets):
   - `DB_PASSWORD` - MySQL root password
   - `JWT_SECRET` - random string, 32+ characters
   - `ADMIN_PASSWORD` - password for the first admin account
3. Open the `backend` folder in IntelliJ and run `SmartHealthcareApplication`, or run `mvn spring-boot:run`.
4. Check http://localhost:8080/api/health

The database, tables and the first admin user (`admin`) are created automatically.

### 2. Frontend (http://localhost:5173)
1. Install Node.js (LTS).
2. In the `frontend` folder run:
   ```
   npm install
   npm run dev
   ```
3. Open http://localhost:5173 and log in as `admin`, or register as a patient.

## API documentation
See `backend/docs/API_TESTING.md` for Postman examples and the full permission table.

## Roles
- **Admin**: manages hospitals, doctors, services; creates doctor logins; manages all appointments
- **Doctor**: views and completes their own appointments
- **Patient**: registers, books and cancels their own appointments

# Testing the API with Postman

Base URL: `http://localhost:8080`
For POST/PUT requests choose **Body -> raw -> JSON**.

Almost every endpoint now needs a login token. After logging in, copy the `token` from the response and in Postman
open the **Authorization** tab -> Type **Bearer Token** -> paste the token.

## 1. Log in as admin
The admin account is created automatically on first start (see `app.admin.*` in `application.properties`).

`POST /api/auth/login`
```json
{ "username": "admin", "password": "ChangeMe@123" }
```
Response:
```json
{ "token": "eyJhbGciOi...", "tokenType": "Bearer", "username": "admin", "role": "ROLE_ADMIN" }
```

## 2. As admin: create a hospital, a doctor and a service
`POST /api/hospitals`
```json
{ "name": "City Care Hospital", "address": "MG Road", "city": "Vijayawada", "phone": "0866-1234567" }
```
`POST /api/doctors`
```json
{ "name": "Dr. Ravi Kumar", "specialization": "Cardiology", "phone": "9876543210", "hospitalId": 1 }
```
`POST /api/medical-services`
```json
{ "name": "Blood Test", "description": "Complete blood count", "price": 350.00, "hospitalId": 1 }
```

## 3. As admin: give the doctor a login
`POST /api/admin/doctors/1/account`
```json
{ "username": "drravi", "email": "ravi@citycare.com", "password": "Doctor@123" }
```

## 4. Register a patient (public, no token needed)
`POST /api/auth/register`
```json
{
  "username": "anjali",
  "email": "anjali@example.com",
  "password": "Patient@123",
  "fullName": "Anjali",
  "age": 28,
  "gender": "Female",
  "phone": "9123456780",
  "address": "Guntur"
}
```
The response contains a token, so the patient is already logged in.

## 5. As the patient: check who you are and book an appointment
`GET /api/me` -> shows your `patientId`.

`POST /api/appointments` (use your own patientId; date must be in the future)
```json
{ "patientId": 1, "doctorId": 1, "appointmentTime": "2026-12-20T10:30:00", "reason": "Chest pain checkup" }
```

`GET /api/appointments/my` -> your appointments.

## 6. As the doctor: see and complete appointments
Log in as `drravi`, then:
- `GET /api/appointments/my`
- `PATCH /api/appointments/1/status?status=COMPLETED`

## Things to try (these should be blocked)
| Try this | Expected |
|---|---|
| Any endpoint without a token | `401 Unauthorized` |
| Wrong password on login | `401` "Invalid username or password" |
| Patient calls `POST /api/hospitals` | `403 Forbidden` |
| Patient calls `GET /api/appointments` (all) | `403 Forbidden` |
| Patient books for another patient's id | `403` "You can only book appointments for yourself" |
| Patient views another patient's appointment | `403` |
| Same doctor + same time booked twice | `409 Conflict` |
| Register with an existing username | `409 Conflict` |

## Who can do what
| Action | Admin | Doctor | Patient |
|---|---|---|---|
| Register / login | public | public | public |
| View hospitals, doctors, services | yes | yes | yes |
| Create / edit / delete hospitals, doctors, services | yes | no | no |
| Create doctor logins (`/api/admin/**`) | yes | no | no |
| List all patients | yes | yes | no |
| View a patient | any | any | only self |
| Update a patient | any | no | only self |
| Delete a patient | yes | no | no |
| Book an appointment | any | no | only for self |
| List all appointments | yes | no | no |
| View own appointments (`/my`) | all | own | own |
| Change appointment status | any | own appointments | cancel own only |
| Delete an appointment | yes | no | no |

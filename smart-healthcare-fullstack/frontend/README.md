# Smart Healthcare - React Frontend

React + Vite frontend for the Smart Healthcare Management System (Spring Boot backend).

## Features
- Login and patient registration (JWT)
- Role-based UI for Admin, Doctor and Patient
- Dashboard with live counts
- Hospitals and doctors: view, filter, and (admin) add/delete
- Patients list (admin and doctors)
- Appointments: patients book and cancel, doctors complete and cancel, admin manages all

## Run
1. Start the backend first (http://localhost:8080).
2. Install Node.js (LTS) from https://nodejs.org
3. In this folder run:
   ```
   npm install
   npm run dev
   ```
4. Open http://localhost:5173

Requests to `/api` are proxied to the backend (see `vite.config.js`).

## Tech
React 18, React Router 6, Vite, Fetch API, Context API for auth state.

# AROVIAX – Intelligent Hospital Management System
*Connecting Care. Simplifying Health.* 

AROVIAX is an academic Hospital Management System capstone project built around a role-based, microservices architecture. It brings patient registration, doctor discovery, appointment scheduling, consultation records, prescriptions, billing, and in-app notifications into one application.

> **Demonstration notice:** This project uses demonstration data. Payment processing is simulated; no real payment is collected or transferred. Do not use this application for real patient care or store real patient information.

## Architecture
```mermaid
flowchart LR
  UI[React :5173] --> GW[API Gateway :8080]
  GW --> A[Auth 8081] & P[Patient 8082] & D[Doctor 8083] & AP[Appointment 8084] & M[Medical Record 8085] & B[Billing 8086] & N[Notification 8087]
  A & P & D & AP & M & B & N -. register .-> E[Eureka 8761]
  A & AP & M & B -- outbox --> K[(Kafka)]
  K --> P & D & B & N
```
Each business service owns a MySQL database (`aroviax_<service>`), created automatically.

## Run on Windows 11
Needs Java 21, Maven, Node 20+, MySQL 8 and Docker Desktop (for Kafka). Without Docker, run Kafka locally on port 9092.

    $env:DB_USER="root"; $env:DB_PASSWORD="your-password"
    .\scripts\start.ps1     # build and start everything
    .\scripts\stop.ps1      # stop
    mvn test                # unit and concurrency tests

If scripts are blocked: `Set-ExecutionPolicy -Scope Process Bypass`.
Open http://localhost:5173. API docs: `http://localhost:808X/swagger-ui.html` per service.

## Accounts
Admin: `admin@aroviax.local` / `Admin@12345` (set `ADMIN_PASSWORD` before first run to change it).
Patients register themselves. The admin creates doctors.

## Demonstration
1. Admin: Doctors & patients → add a doctor (department and fee).
2. Doctor: Schedule → set hours for tomorrow's weekday.
3. Patient: register → Find doctors → book a slot.
4. Doctor: Appointments → Check in → Consult → add medicine → complete.
5. Patient: view record, print prescription, Billing → simulate payment, open notifications.

## Main endpoints (via gateway, `/api`)
| Area | Endpoints |
|---|---|
| Auth | POST /auth/register, /auth/login, /auth/doctors; GET /auth/users |
| Patients | GET/PUT /patients/me; GET /patients, /patients/{id} |
| Doctors | GET /doctors, /doctors/departments; PUT /doctors/{id}, /doctors/me/availability; POST /doctors/me/leave |
| Appointments | GET /appointments, /appointments/slots; POST /appointments; PATCH /{id}/cancel, /{id}/check-in |
| Records | POST /records; GET /records, /records/patient/{id} |
| Billing | GET /billing/invoices; POST /billing/invoices/{id}/pay |
| Notifications | GET /notifications, /notifications/activity; PATCH /notifications/{id}/read |

## Database
users · patients · doctors, departments, doctor_availability, doctor_leave · appointments, appointment_history, slot_reservations · medical_records, prescription_items · invoices, payments · notifications. Publishing services also use `outbox`; consumers use `processed_events`.

## Reliability and security
- Unique `(doctor_id, slot_start)` blocks double booking (HTTP 409); cancelling releases the slot.
- Events are saved to an outbox and retried until Kafka accepts them; consumers ignore repeats; failures go to `aroviax.events.DLT`.
- BCrypt passwords, 8-hour JWTs validated by every service, secrets from environment variables.

## Known limitations
- Logout discards the token in the browser; disabling an account does not revoke an issued token.
- Pagination and search run in the browser.
- Some endpoints return entities directly instead of separate response DTOs.
- One half-hour slot length; one time range per weekday.
- Admins can disable accounts but not delete them; departments cannot be renamed or removed.

# REST API documentation

Base path: `/api`. JSON requests and responses. Dates use ISO local date-time, e.g. `2027-07-01T09:00:00`, interpreted in Asia/Kolkata. Interactive Swagger is `/swagger-ui.html`; machine-readable OpenAPI is `/v3/api-docs`. The OpenAPI document includes request validation shapes and bearer authentication.

## Authentication and representation

`POST /auth/login` accepts `{ "email": "admin1@example.com", "password": "your-configured-demo-password" }`. Success returns `token`, `expiresIn:3600`, and a safe user DTO. Supply `Authorization: Bearer <token>` thereafter. Invalid credentials, expired/tampered tokens, and inactive subjects return 401. Permission failures return 403. Accounts are created by administrators, not self-registered.

Resources return `{ "id": 1, "fields": { "fullName": "Synthetic Patient 001", ... } }`. No entity or password hash is returned. Lists expose Spring pagination metadata including `content`, `totalElements`, `totalPages`, `number`, and `size`.

| Method | Path | Behavior |
|---|---|---|
| GET | /health | Public process health; synthetic-data flag |
| GET | /users/me | Current safe user profile |
| GET, POST | /users | Admin list/create staff |
| PUT | /users/{id} | Admin update/role/active/password; own admin access cannot be removed |
| GET | /staff | Minimal eligible-staff lookup |
| GET | /departments | Department lookup |
| GET | /doctors | Paginated consultant lookup |
| GET, POST | /patients | Directory/create |
| GET, PUT | /patients/{id} | Detail/update |
| GET | /patients/{id}/history | Paginated sections of enquiries, appointments, follow-ups and communications |
| GET, POST | /enquiries | Directory/create |
| GET, PUT | /enquiries/{id} | Detail/update |
| POST | /enquiries/{id}/convert-to-appointment | Atomic appointment creation and stage change |
| GET, POST | /appointments | Date-filtered directory/create |
| PUT | /appointments/{id} | Update status or reschedule |
| DELETE | /appointments/{id} | Soft cancellation; keeps row/history |
| GET, POST | /follow-ups | Worklist/create |
| PUT | /follow-ups/{id} | Update/complete; timestamps managed by service |
| GET, POST | /communications | Read/record service communication |
| GET | /dashboard/summary | Scope-aware aggregate counts and charts |
| GET | /audit-logs | Administrator event registry |
| GET | /notifications | Admin/reception/manager notification registry |
| POST | /notifications/appointment-confirmation | `{appointmentId, simulateFailure}` |
| POST | /notifications/follow-up-reminder | `{followUpId, simulateFailure}` |

## Queries

Lists support zero-based `page`, `size` (1–100; default 20), `sort` (allowed public field; default id), and `direction=asc|desc`. Common applicable filters are `status`, `departmentId`, `patientId`, `assignedUserId`, and `doctorId`. `search` matches supported name/email/phone/reason/notes fields. Unsupported filters for a resource are ignored; unsupported sort fields return 400. Department scoping is applied independently of client filters.

Appointments accept inclusive `from=2026-12-10&to=2026-12-16` dates. Follow-ups accept `overdue=true` and/or `today=true`; combined filters intersect. Example: `/api/follow-ups?overdue=true&assignedUserId=2&size=15`.

## Workflow payloads

Patient fields: `fullName, age, gender, phone, email, city, departmentId, status`. Age is 0–120; phone is `FAKE-` plus 6–12 digits; email must be a valid example.com address. See dictionary for allowed genders/statuses.

Enquiry fields: `patientId, source, reason, departmentId, assignedUserId, priority, status, notes`. APPOINTMENT_SCHEDULED can only be set after actual conversion. The patient's identity cannot be changed during update. CLOSED/CANCELLED set `closedAt`.

Appointment/conversion fields:

```json
{"patientId":1,"doctorId":1,"departmentId":1,"startsAt":"2027-07-01T09:00:00","type":"INITIAL","status":"SCHEDULED","notes":"Synthetic service coordination"}
```

Conversion retains the enquiry patient and department and requires SCHEDULED/CONFIRMED. Closed/cancelled/already converted enquiries return 409. A cancelled converted appointment does not clear the enquiry's historical conversion association.

Follow-up fields: `patientId, enquiryId, appointmentId, assignedUserId, dueAt, communicationType, status, notes`. At least one parent is required. Setting COMPLETED sets `completedAt`; reopening clears it. Communication creation accepts `patientId, type, notes`; the author comes from the authenticated user.

## Errors and status codes

```json
{"status":400,"message":"Validation failed","errors":{"age":"must be less than or equal to 120"}}
```

Success currently uses 200 for creates/updates. 400 indicates invalid fields or relationships; 401 authentication; 403 permissions/scope; 404 missing records; 409 duplicate contacts/booking/conflicting constraints; 500 sanitized unexpected failure. Provider failures deliberately return 200 with a persisted `status=FAILED` notification and sanitized `errorMessage`, because the attempt was recorded successfully. No real email is sent. Exceptions never return SQL or stack traces.

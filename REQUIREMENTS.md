# Requirements and acceptance criteria

## Problem and boundaries

Disconnected enquiry spreadsheets make ownership, booking availability, pending contacts, and department workload difficult to inspect. CareConnect provides a shared service workflow with related patient, enquiry, appointment, activity, notification, and audit records. This is a synthetic portfolio demonstration for a digital analyst / CRM implementation discussion; it makes no claim of hospital adoption or measured operational benefit.

## Functional traceability

| ID | Requirement | Acceptance criterion | Implementation / evidence |
|---|---|---|---|
| AUTH-01 | Login and access control | Invalid credentials/token return 401; disallowed role returns 403 | SecurityConfig, login controller, integration tests |
| AUTH-02 | Administrator creates staff | Password is hashed; hash absent from DTO; role change audited | WorkflowService.user, mapper |
| PAT-01 | Patient directory | Create/edit/detail/search/filter records; invalid age/contact rejected | PatientInput, directory and detail pages |
| PAT-02 | Duplicate validation | Existing normalized email or identical fake phone returns 409 | Service precheck and unique indexes |
| ENQ-01 | Enquiry coordination | Store patient, source, reason, owner, department, priority, notes, status | EnquiryInput, service, form |
| ENQ-02 | Conversion | Eligible enquiry creates one appointment and updates stage in one transaction | Conversion integration tests; unique enquiry_id |
| APP-01 | Booking | Doctor and department agree; starts at :00/:30; occupied doctor/patient slot rejected | Validation and PostgreSQL constraints |
| APP-02 | Change/cancel | PUT reschedules; DELETE changes status to CANCELLED and preserves history | Service and audit tests |
| FUP-01 | Follow-through | Related enquiry/appointment must belong to patient; active staff owner required | Service checks and composite foreign keys |
| FUP-02 | Due work | Pending activities before current time appear overdue; completion sets completedAt | Query specification and integration tests |
| INT-01 | Notification abstraction | Mock success/failure persists result; failure does not cancel appointment | NotificationService and mock provider |
| AUD-01 | Accountability | Operational mutations and notification attempts record actor, action, resource | AuditLogRepository and tests |
| DASH-01 | Visibility | Counts reflect scoped database rows; charts use real aggregate values | DashboardService |
| UI-01 | Usable interface | Labels, keyboard controls, loading/error/empty states, responsive layout | React components, CSS, component tests |
| DATA-01 | Reproducible demo | Fixed seed yields identical SQL and JSON with valid relationships | Generator, CI regeneration check |

## Role permissions

| Capability | Administrator | Receptionist | Doctor | Coordinator | Manager |
|---|---|---|---|---|---|
| Read patient/enquiry/appointment/follow-up | All | All | Own department | Own department | All |
| Create/update patient and workflows | All | All | No | Own department | No |
| Record communication / send mock notices | All | All | No | Scoped records | No |
| Dashboard | All | All | Own department | Own department | All |
| User management | Yes | No | No | No | No |
| Audit registry | Yes | No | No | No | No |
| Notification registry | Yes | Yes | No | No | Yes |
| Staff lookup | Minimal active-staff identifiers | Same | Department plus unscoped staff | Department plus unscoped staff | Minimal active-staff identifiers |

Doctor visibility intentionally covers their department, not only their personal calendar. Roles are checked against current database state on each authenticated request. Staff lookup excludes passwords and login addresses. Clinical record processing, medical advice, real notifications, billing, and real healthcare data are outside scope.

## Non-functional requirements

PostgreSQL is the source of truth; database constraints protect concurrent writes. Inputs use DTO validation; errors use status/message/errors. Secrets are external configuration. Lists have bounded pagination and allowed sorting fields. Changes have automated verification in GitHub Actions. There is no uptime, performance, compliance, accessibility certification, or business-outcome guarantee; known production gaps are documented in `LIMITATIONS.md`.

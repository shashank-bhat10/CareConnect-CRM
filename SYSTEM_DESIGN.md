# System design

## Context and business workflow

The platform coordinates patient-service requests rather than clinical care. A receptionist records a synthetic patient, captures an enquiry, chooses a department and staff owner, and moves the enquiry through contact/qualification. Booking converts that enquiry into an appointment. Follow-ups reference an enquiry or appointment and retain a responsible owner and due date. Communications form patient activity history. Managers inspect scoped summaries; administrators inspect operational audit history.

```mermaid
flowchart LR
  Staff[Administrator / Reception / Coordinator / Doctor / Manager] --> UI[React + React Router]
  UI -->|JSON + Bearer JWT| API[Spring MVC controllers]
  API --> Security[Spring Security + current user role]
  API --> Services[Transactional workflow services]
  Services --> JPA[Spring Data JPA repositories]
  JPA --> DB[(PostgreSQL)]
  Services --> Provider[NotificationProvider]
  Provider --> Mock[Mock provider: success or failure]
  Services --> Audit[Audit + notification records]
  Audit --> DB
```

## Deployment topology

During development Vite runs on 5173 and proxies API calls to Spring Boot on 8080. The Docker build compiles React and copies its assets into the Spring Boot application, giving a single application origin and a separate PostgreSQL service. The Render Blueprint provisions a Docker web service and PostgreSQL in the same region. Configuration wires individual database properties to JDBC configuration, avoiding an incompatible `postgres://` URL in the JDBC driver.

## Consistency and failure boundaries

Conversion, appointment creation, stage update, and their audit events share a service transaction. A duplicate `enquiry_id`, occupied doctor slot, or occupied patient slot cannot silently create a second booking. Cancelled appointments keep their row and free their slot. Half-hour alignment is enforced in application code and PostgreSQL.

Notification failure is a business result: the provider exception becomes a persisted FAILED notification with a sanitized message and audit event. Appointment state remains intact. The mock provider never contacts an external email system. A future real integration needs an outbox, bounded retries, timeouts, idempotency, secret configuration, and delivery reconciliation; these are not claimed as implemented.

## Reporting semantics

Active patients means `status=ACTIVE`; new enquiries means `status=NEW`. Scheduled appointment count includes SCHEDULED and CONFIRMED, regardless of a date filter. Overdue means PENDING with `dueAt` earlier than the Asia/Kolkata application clock. Monthly intake uses enquiry creation month. Department summaries count enquiries assigned to that department. Recent activity is the six latest communication records in scope, not all audit actions.

## Design tradeoffs

A modular monolith keeps the demonstration understandable and transactions local. Explicit foreign-key identifiers simplify DTO mapping; relational constraints preserve integrity. Shared service logic makes filters and role scopes consistent. Dashboard aggregation currently loads a small synthetic dataset in memory; database aggregate queries would be needed at larger scale. No fabricated throughput or time-saving numbers are asserted.

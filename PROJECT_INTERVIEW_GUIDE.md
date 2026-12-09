# Interview guide and supported project claims

## Honest project introduction

“I built CareConnect CRM, a synthetic patient-service coordination platform using Java 21, Spring Boot, Spring MVC, React and PostgreSQL. It connects enquiries to appointments and owned follow-ups, with JWT roles, database constraints, mock notifications, audit records and automated workflow tests. The project demonstrates CRM implementation concepts; it is not a Salesforce implementation or a certified healthcare application.”

## Why it was needed

The business scenario is fragmented enquiry and appointment tracking across spreadsheets. A shared workflow makes relationships, ownership, stage, due dates and contact history visible. Explain this as a problem hypothesis and implementation exercise, not a claim that a real clinic used the application or achieved a quantified benefit.

## Technical questions

**Why Java/Spring Boot?** The stack supplies Spring MVC REST routing, validation, transactional services, security filters, JPA repositories and integration-testing support. Separate controllers, DTOs, services, repositories, entities and mappers expose the implementation decisions clearly.

**Why PostgreSQL?** The domain is relational: appointments depend on patients, doctors and departments; follow-ups depend on real parents and owners. Foreign keys and checks enforce that structure, and partial unique indexes prevent duplicate active slots under concurrency.

**How does the workflow work?** Create/find patient → capture enquiry/source/priority → assign owner → qualify → convert into one appointment → create a due activity → record communication and complete the follow-up. Each mutation is audited. Dashboard values are computed from stored rows.

**How does JWT work?** Successful login checks BCrypt and issues a signed one-hour token with user ID subject. Each request verifies signature, issuer and expiry, then reloads the active user and current role. Explain the absence of refresh tokens/MFA and why sessionStorage is a demo tradeoff.

**How do role permissions work?** Admin manages accounts/audit; receptionist operates across departments; coordinator operates within their department; doctor is a scoped reader; manager is an organization-wide reader. URL rules enforce method privileges and service queries enforce row scope. UI hiding alone is not authorization.

**How are conflicts prevented?** Fixed half-hour start validation, a service precheck for useful error messages, and partial unique PostgreSQL indexes for doctor/time and patient/time. Cancellation retains a row and frees the slot. General variable-duration overlap and doctor working hours remain future work.

**How is conversion safe?** Appointment creation, enquiry update and audit writes share a transaction. The unique enquiry_id prevents duplicate concurrent conversion. A rejected booking rolls the transaction back, preserving the original stage.

**How are integration failures handled?** NotificationProvider separates business intent from provider behavior. The default mock can succeed or throw. Failure is saved as a FAILED notification with a sanitized error, while the appointment remains intact. There is no actual email, queue, retry engine or delivery webhook.

**How did you test?** Describe JUnit/MockMvc tests using real PostgreSQL and Flyway, provider tests including Mockito, React Testing Library/Vitest component tests, live HTTP smoke checks and browser review. Refer to the exact current counts in TEST_REPORT. Mention the local-origin CORS defect found only through browser testing and its regression test.

**What would production need?** Authentication hardening, data protection requirements, tenant/access design, optimistic locking, doctor availability, durable notification outbox, query optimization, monitoring, backups, accessibility review and independent security assessment. Do not assert production readiness.

## Transfer to CRM platforms

Enquiries resemble lead/intake records, stage changes resemble configured pipelines, assignments resemble ownership/routing rules, follow-ups resemble tasks/activities, and communications/audit provide record history. Requirements, field/relationship modeling, role design, workflow testing and user training transfer to Salesforce, Microsoft Dynamics, Oracle CX or Zoho implementation work. The project uses none of those products and must not be described as experience configuring them.

## Supported resume bullets

- Built a Java/Spring Boot and React CRM portfolio application connecting synthetic patient enquiries, appointments and follow-up activities through REST APIs and PostgreSQL relationships.
- Implemented JWT authentication, five-role authorization, department scoping, duplicate-contact checks, appointment-slot constraints and auditable workflow changes.
- Developed deterministic relational seed data, automated backend/frontend tests, OpenAPI documentation, user training material, Docker configuration and GitHub Actions verification.

Add a cloud-deployment claim only after the actual deployment URL and verification evidence are recorded. Do not add percentage improvements, user counts, revenue impact, Salesforce experience or healthcare compliance claims.

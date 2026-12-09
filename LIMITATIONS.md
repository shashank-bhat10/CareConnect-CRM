# Known limitations and future improvements

CareConnect is a working synthetic portfolio application for CRM concepts and service coordination. It is not a clinical system, certified healthcare product, Salesforce deployment, or evidence of real hospital business outcomes.

## Functional limits

- Appointment duration is fixed at 30 minutes with exact slot uniqueness. No working hours, leave, variable-duration overlap detection, recurring slots, waitlists, or cross-timezone scheduling.
- Doctors view department records rather than an individual doctor-only calendar. Five roles are fixed; custom permission policies and multiple departments per user are not implemented.
- Enquiry stage changes are validated for conversion but do not implement a fully configurable state machine. A cancelled converted appointment keeps its historical enquiry conversion link.
- Follow-up reminders are manual simulated requests. No scheduler, queue, provider retries, delivery webhook, or real email/SMS adapter exists.
- Communication history is recorded manually; no telephony or inbox synchronization.
- Patient duplicate detection uses exact normalized email/phone matching, not fuzzy demographic matching or merge resolution.
- Directories show paginated tables and date filters; there is no drag-and-drop calendar. Patient history sections return up to 100 records each and do not expose independent UI pagination.

## Technical/operational limits

- Dashboard aggregates load the small synthetic dataset in memory. Production scale requires SQL aggregation, query plans, indexes validated under load, and bounded history reads.
- Local date-time values use one explicit Asia/Kolkata convention. No tenant timezone conversion or daylight-saving model.
- General updates are last-write-wins. Database uniqueness prevents duplicate slots and conversions, but unrelated update races need optimistic locking/version checks.
- No high-availability design, recovery-time targets, performance benchmark, load test, penetration test, or healthcare compliance review has been completed.
- JWT and demo-account security gaps are detailed in `SECURITY_NOTES.md`; audit storage is ordinary editable database storage.
- Local Docker build cannot be claimed without an engine. Cloud deployment requires restored Render authentication, workspace selection and a successful live verification.
- External font loading is optional presentation enhancement; system fonts remain available when network fonts fail.

## Prioritized roadmap

First improve concurrency/versioned updates, login throttling and secret/account provisioning. Then add a transactional notification outbox with idempotent delivery, retry limits and observability; preserve the mock adapter for tests. Add doctor availability and interval-based exclusion constraints before supporting variable appointments. Move reports to database aggregates, add larger-volume integration tests and accessibility review, implement history pagination and record-label lookups, and establish backup/restore and dependency scanning. Only consider real healthcare data after explicit requirements, legal/security assessment and operational controls.

# Use cases

All examples use synthetic records. Preconditions include a running migrated database, demo seed, and an active account with the appropriate role. Every modifying flow either records an audit event in the same transaction or fails without committing the intended change.

| ID | Actor / goal | Main flow | Alternate / acceptance result |
|---|---|---|---|
| UC-01 | Administrator creates a user | Sign in → User management → Add user → enter name, example address, role, active state, password → Save | Missing new password or department for scoped role returns validation error; safe profile returned; password hashed; USER_CREATED audit |
| UC-02 | Receptionist creates patient | Patients → Add patient → enter fictional contacts, demographics, department and status → Save | Duplicate phone/email rejected with 409; invalid age/address rejected; original record preserved |
| UC-03 | Receptionist records enquiry | Enquiries → Add enquiry → choose existing patient, source, service reason, department, owner, priority and NEW status | Missing or invalid patient/owner rejected; successful record appears in directory |
| UC-04 | Coordinator assigns enquiry | Open scoped enquiry → Edit → choose active owner and department-compatible record → Save | Another department's record returns 403; inactive/incompatible owner returns 400 |
| UC-05 | Receptionist books from enquiry | Filter pending enquiry → Convert → choose matching department consultant, date/time and scheduled status → Save | Occupied doctor/patient slot returns 409; failed conversion leaves stage unchanged; second conversion blocked |
| UC-06 | Doctor views appointments | Sign in as doctor → Appointments → select day or week with From/To | Only department-scoped records are returned; write API requests return 403 |
| UC-07 | Staff creates follow-up | Follow-ups → Add → choose patient, enquiry/appointment ID, active owner, due time, channel and notes | Missing parent or parent belonging to another patient returns 400; valid record enters worklist |
| UC-08 | Staff completes follow-up | Filter overdue/today/owner → Complete, or Edit and set COMPLETED | CompletedAt is populated and event audited; task no longer appears in overdue pending work |
| UC-09 | Manager reviews visibility | Overview → inspect counts, department chart, status breakdown, monthly intake, recent communications | Read-only role; metrics derive from database, not fabricated outcome numbers |
| UC-10 | Administrator reviews accountability | Audit history → sort creation time → inspect actor/action/resource | Non-admin access denied; events reference actual staff and resource actions |
| UC-11 | Receptionist handles notification failure | Appointments → Test failure → inspect saved failure response | Appointment remains usable, FAILED notification and error are retained; no external message sent |
| UC-12 | Receptionist records service contact | Patient detail → Record communication → channel and fictional notes → Save | Author uses current account; patient history refreshes |

## Suggested interview demonstration

Start with a dashboard baseline; explain that counts are generated records, not measured business results. Create a patient and intentionally attempt a duplicate. Record a high-priority enquiry, convert it to an available half-hour appointment, attempt a conflict, then reschedule or cancel. Create an overdue follow-up and complete it. Trigger mock failure and inspect history/audit. End by showing a manager or doctor account denied write access. Explain the limitations rather than claiming production readiness.

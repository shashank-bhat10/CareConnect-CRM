# Database design

The schema is normalized around service workflow entities. PostgreSQL 17 and Flyway `V1__schema.sql` provide identity primary keys, referential integrity, uniqueness, allowed statuses, creation/update timestamps, and useful lookup indexes. Every column is documented in `DATA_DICTIONARY.md`.

```mermaid
erDiagram
  departments ||--o{ users : scopes
  departments ||--o{ doctors : contains
  departments ||--o{ patients : assigned
  departments ||--o{ enquiries : preferred
  departments ||--o{ appointments : hosts
  users ||--o| doctors : authenticates
  users ||--o{ enquiries : owns
  users ||--o{ follow_ups : owns
  users ||--o{ communications : records
  users ||--o{ audit_logs : acts
  patients ||--o{ enquiries : raises
  patients ||--o{ appointments : attends
  patients ||--o{ follow_ups : receives
  patients ||--o{ communications : has
  doctors ||--o{ appointments : assigned
  enquiries o|--o| appointments : converts
  enquiries o|--o{ follow_ups : prompts
  appointments o|--o{ follow_ups : prompts
  appointments o|--o{ notifications : confirms
  follow_ups o|--o{ notifications : reminds
```

## Integrity rules

- Patient email and phone are individually unique. API email input is normalized to lower case. Names are not unique, since different synthetic patients can share a name.
- Doctor `id, department_id` is unique and appointments reference that pair, preventing a doctor/department mismatch even through direct SQL.
- Appointment partial unique indexes on `(doctor_id, starts_at)` and `(patient_id, starts_at)` apply when status is not CANCELLED. Completed/missed records also retain occupied historical slots.
- Appointment starts must align to :00 or :30 with zero seconds. The supported duration is a fixed 30-minute slot; arbitrary interval overlap is not implemented.
- `appointments.enquiry_id` is optional and unique. This permits direct booking and one conversion per enquiry.
- A follow-up has an owner, patient, due timestamp, channel and status, plus at least one enquiry/appointment parent. Composite foreign keys ensure both optional parents belong to the same patient.
- Follow-up completion state is equivalent to a non-null completed timestamp. The service sets or clears it on updates.
- Users/owners and other parent rows are protected by foreign keys. Service rules require active, eligible owners with compatible departments.
- Audit `user_id` is a true foreign key; the target `entity_type/entity_id` pair is polymorphic and validated by service-generated actions, not a database foreign key. Seed events reference existing targets.

## Index strategy

Patient/enquiry department and status indexes support directories. Owner indexes support enquiry assignment and follow-up worklists. Appointment time/status supports date views. Communication patient and audit creation-time indexes support history. Unique contacts and appointment slot indexes enforce invariants as well as retrieval.

## Lifecycle

Flyway migrates a fresh empty database at startup; JPA validates the schema rather than creating it. Demo seeding is separate and profile-controlled. Timestamps use timezone-free SQL timestamps with an explicit Asia/Kolkata application convention. This is a deliberate single-timezone limitation; a production design would use offset-aware timestamps and display conversion. Seed reset is restricted to disposable synthetic databases; see the reset command in the synthetic-data guide.

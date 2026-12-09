# CareConnect CRM

**Healthcare Patient Enquiry, Appointment, and Follow-up Management Platform**

A full-stack portfolio project demonstrating CRM workflow implementation and patient-service coordination with Java 21, Spring Boot, Spring MVC, React, TypeScript, and PostgreSQL. Built for discussion of Technology & Transformation / Customer – Sales & Services implementation work.

**All data is fictional.** Contact addresses use `example.com`; phone identifiers use `FAKE-` plus digits. This project does not provide medical diagnosis, clinical decisions, healthcare certification, or a HIPAA compliance claim. It is not Salesforce and does not establish Salesforce implementation experience.

## What works

- JWT login, BCrypt hashing, administrator-created accounts, five roles, and department-scoped access.
- Patient creation, editing, search, status/department filters, duplicate-contact rejection, and activity history.
- Enquiry ownership, channel, priority, notes, status changes, and transactional appointment conversion.
- Fixed 30-minute appointment slots, doctor/department validation, doctor/patient conflict prevention, rescheduling and cancellation.
- Owned follow-ups, due-today and overdue filters, completion timestamps, and communication history.
- Database-derived dashboard counts, department breakdowns, status distribution, monthly intake, and recent activity.
- Mock email provider, simulated confirmations/reminders, saved delivery failures, and audit records.
- Flyway migrations, deterministic seed scripts, REST/OpenAPI, tests, Docker/Compose, Render Blueprint, and GitHub Actions.

## Quick start with Docker

Prerequisites: Git and Docker Engine/Desktop with Compose. From the repository root:

```powershell
Copy-Item .env.example .env
# Edit .env: choose DB_PASSWORD, a random JWT_SECRET of at least 32 bytes,
# and a SEED_PASSWORD containing 12–72 characters. Never commit this file.
docker compose up --build
```

Open [CareConnect](http://localhost:8080). Sign in as `admin1@example.com` with your configured `SEED_PASSWORD`. The demo profile seeds only when the users table is empty. All eight seed staff accounts initially share that configured demo password; use only in a disposable demonstration environment.

## Run without Docker

Install Java 21, Maven 3.9+, Node.js 22+, Python 3.12+, and PostgreSQL 17. Create a dedicated empty database and role, then set these environment variables in a PowerShell terminal:

```powershell
$env:DB_URL='jdbc:postgresql://localhost:5432/careconnect'
$env:DB_USER='careconnect'
$env:DB_PASSWORD=Read-Host 'Local database password'
$env:JWT_SECRET=Read-Host 'Random JWT signing secret, at least 32 bytes'
$env:SEED_PASSWORD=Read-Host 'Demo account password, 12–72 characters'
$env:SPRING_PROFILES_ACTIVE='demo'
mvn -f backend/pom.xml spring-boot:run
```

In another terminal:

```powershell
cd frontend
npm ci
npm run dev
```

Open [the development frontend](http://127.0.0.1:5173). Vite proxies `/api` to port 8080. Both localhost and 127.0.0.1 development origins are accepted by default. Spring Boot does not automatically load a root `.env`; those values are read by Compose or must be exported in your shell.

## Demonstration accounts

| Login | Role | Scope |
|---|---|---|
| admin1@example.com | Administrator | All workflows, accounts, audit |
| receptionist2@example.com | Receptionist | All operational workflows |
| doctor3@example.com | Doctor | Read-only General Medicine scope |
| coordinator4@example.com | Coordinator | General Medicine workflows |
| coordinator5@example.com | Coordinator | Cardiology workflows |
| coordinator6@example.com | Coordinator | Oncology workflows |
| coordinator7@example.com | Coordinator | Optometry workflows |
| manager8@example.com | Manager | Read-only organization overview |

## Verify

Use a **separate empty disposable test database**. Backend integration tests seed it once per invocation. Do not point them at the running demo database. `TEST_PLAN.md` gives complete commands, including the clean-test-database lifecycle.

```powershell
$env:SPRING_PROFILES_ACTIVE='test'
$env:DB_URL='jdbc:postgresql://localhost:5432/careconnect_test'
mvn -f backend/pom.xml verify
cd frontend
npm ci
npm run lint
npm test
npm run build
npm audit --omit=dev --audit-level=high
```

## Data and documentation

The baseline contains 5 departments, 8 users, 10 consultants, 150 patients, 250 enquiries, 180 appointments, 300 follow-ups, 500 communications, 300 audit events, and 250 notifications. Regenerate with `python scripts/generate_seed.py`. The checked-in SQL and JSON are deterministic; BCrypt hashes activated during demo bootstrap are intentionally salted and vary.

Read [Requirements](REQUIREMENTS.md), [System design](SYSTEM_DESIGN.md), [Architecture](ARCHITECTURE.md), [Database and ER diagram](DATABASE_DESIGN.md), [Data dictionary](DATA_DICTIONARY.md), [API guide](API_DOCUMENTATION.md), [Use cases](USE_CASES.md), [Training manual](USER_TRAINING_MANUAL.md), [Synthetic data guide](SYNTHETIC_DATA_README.md), [Test plan](TEST_PLAN.md), [Test report](TEST_REPORT.md), [Defect log](DEFECT_LOG.md), [Deployment](DEPLOYMENT.md), [Security](SECURITY_NOTES.md), [Limitations](LIMITATIONS.md), and [Interview guide](PROJECT_INTERVIEW_GUIDE.md).

## Publication

[Public GitHub repository](https://github.com/shashank-bhat10/CareConnect-CRM). Render configuration is included. A live cloud URL is not claimed until deployment is verified; see `DEPLOYMENT.md` for current status and the deployment link.

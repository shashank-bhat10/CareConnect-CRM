# Test plan

## Scope and approach

JUnit 5 and Spring Boot MockMvc exercise the actual web/security/service/JPA stack against PostgreSQL, including Flyway on an empty database. Tests run transactionally and roll back their mutations. A class-level SQL fixture is loaded once; the disposable test database must be empty before each separate Maven invocation. Mockito and direct provider tests cover the notification abstraction. React Testing Library/Vitest tests cover the login, guards, dashboard states, workflow forms, and empty lists.

## Test environment

Java 21, Maven 3.9+, PostgreSQL 17, Node.js 22+, Python 3.12+. Use a database named `careconnect_test` or a fresh equivalent, never the interactive demo database. GitHub Actions creates a fresh PostgreSQL service for every backend job. Local verification used an isolated PostgreSQL instance on loopback port 55432.

```powershell
# First invocation: create a new disposable test DB using your own local PostgreSQL credentials.
createdb -U careconnect careconnect_test
$env:DB_URL='jdbc:postgresql://localhost:5432/careconnect_test'
$env:DB_USER='careconnect'
$env:DB_PASSWORD=Read-Host 'Test database password'
$env:JWT_SECRET='test-only-disposable-signing-material-at-least-32-bytes'
$env:SPRING_PROFILES_ACTIVE='test'
mvn -B -f backend/pom.xml verify
```

For subsequent invocations, use another fresh test DB name and update DB_URL, or delete/recreate **only** the disposable `careconnect_test` database after disconnecting test clients. Reusing a seeded database without resetting will correctly fail duplicate constraints. The running demo application uses a different database.

```powershell
cd frontend
npm ci
npm run lint
npm test
npm run build
npm audit --omit=dev --audit-level=high
```

## Backend coverage matrix

Login success/failure; JWT required/tampered/expired; manager write denial; receptionist audit denial; doctor department scope; both local development CORS origins; patient field validation and reserved contacts; duplicate handling and audit creation; enquiry creation/status update; conversion and repeat rejection; failed conversion rollback; booking conflict and cancellation/slot reuse; doctor department and half-hour relationships; follow-up creation/completion/parent validation; overdue filters; provider failure retention and reminder success; pagination/filtering/sort restrictions; safe user DTO; database-derived dashboard counts; admin user role changes; patient communication history.

## Manual/live verification

Run backend and Vite locally. Log in through the actual browser; create a fictional patient and enquiry; convert into a booking; create and complete a follow-up; inspect notification failure and role restrictions. Inspect labels, loading/error/empty messages, keyboard access and responsive breakpoints. `scripts/live_smoke.py` exercises live HTTP using an ignored `.local/runtime.json` configuration and leaves clearly labeled synthetic review fixtures. It is a local verification helper, not a general production load test.

## Data checks and release gates

Run `python scripts/verify_repository.py`; regenerate seed twice and compare SHA-256 of SQL/JSON; apply migration plus seed to two empty disposable databases and compare ordered table exports; verify constraints reject invalid relationships. Inspect all documentation and repository diffs. Build Docker when an engine is available; otherwise record the limitation. Verify remote public visibility, pushed commit, and CI results. Treat cloud status as unverified until a live deploy and HTTP checks succeed.

There is no claimed coverage percentage, performance benchmark, penetration test, healthcare compliance test, or production reliability measurement.

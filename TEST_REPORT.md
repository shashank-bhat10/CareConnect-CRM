# Test report

Verification date: **10 December 2026**, Asia/Kolkata. This report records observed results, not projected outcomes. Local Java 21/Maven tooling and an isolated PostgreSQL 17 database were used. The existing machine Java 11 installation was preserved.

| Check | Observed result |
|---|---|
| Initial Maven suite | 31 passed: 28 PostgreSQL integration tests plus 3 provider tests; 0 failures/errors/skips |
| Frontend Vitest | 13 passed; login, protected routes, form actions, dashboard loading/error/counts, empty lists |
| TypeScript lint | Passed `tsc --noEmit` |
| Frontend production build | Passed Vite build |
| Frontend runtime dependency audit | Zero known vulnerabilities from `npm audit --omit=dev --audit-level=high` |
| Live HTTP workflow | 12 checks passed; actual server, synthetic patient/enquiry/booking/follow-up/cancellation/history/audit/role checks |
| Fresh database migration | Flyway successfully applied V1 on an empty PostgreSQL database; Hibernate schema validation succeeded |
| Browser login and patient/enquiry creation | Verified against running frontend/API after fixing local-origin CORS mismatch |
| Render Blueprint structure | Validated against Render public JSON Schema |
| Cloud deployment | Pending Primary Render connection reauthentication; no live URL claimed |
| Local Docker engine/build | Docker unavailable on PATH; local container build not claimed |

## Findings and retest

Browser verification found an origin mismatch between localhost and 127.0.0.1. The CORS allowlist now accepts both development origins and is configurable; an integration regression test was added. Date-time input handling was hardened after a browser conversion attempt exposed a value synchronization issue. The final verification results below supersede the initial count when rerun after those changes.

## Interpretation

Passing workflow tests establish behavior in the tested synthetic environment. They do not demonstrate a measured reduction in missed contacts, production throughput, external email delivery, healthcare compliance, or operational adoption. Runtime dashboard figures change with the clock and demo interactions; the baseline export remains deterministic.

Raw Maven reports are generated under ignored `backend/target/surefire-reports/`; CI uploads them as artifacts. Frontend test/build output can be reproduced with `TEST_PLAN.md`. Open production gaps are documented in `LIMITATIONS.md` and `DEFECT_LOG.md`.

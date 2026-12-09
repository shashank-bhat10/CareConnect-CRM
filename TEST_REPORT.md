# Test report

Verification date: **10 December 2026**, Asia/Kolkata. This report records observed results, not projected outcomes. Local Java 21/Maven tooling and an isolated PostgreSQL 17 database were used. The existing machine Java 11 installation was preserved.

| Check | Observed result |
|---|---|
| Final Maven suite | 32 passed: 29 PostgreSQL integration tests plus 3 provider tests; 0 failures/errors/skips |
| Frontend Vitest | 13 passed; login, protected routes, form actions, dashboard loading/error/counts, empty lists |
| TypeScript lint | Passed `tsc --noEmit` |
| Frontend production build | Passed Vite build |
| Frontend runtime dependency audit | Zero known vulnerabilities from `npm audit --omit=dev --audit-level=high` |
| Live HTTP workflow | 12 checks passed; actual server, synthetic patient/enquiry/booking/follow-up/cancellation/history/audit/role checks |
| Fresh database migration | Flyway successfully applied V1 on an empty PostgreSQL database; Hibernate schema validation succeeded |
| Full browser workflow | Login → patient → enquiry → appointment conversion → follow-up creation/completion verified; desktop and 390px mobile layouts inspected |
| Render Blueprint structure | Validated against Render public JSON Schema |
| Cloud deployment | Pending Primary Render connection reauthentication; no live URL claimed |
| Local Docker engine/build | Docker unavailable on PATH; local container build not claimed |
| Deterministic generation | Repeated SQL and JSON generation produced identical SHA-256 hashes |
| Deterministic database reseed | Two empty PostgreSQL schema/seed imports matched across all 10 ordered tables; counts and database doctor/department constraint verified |

## Findings and retest

Browser verification found an origin mismatch between localhost and 127.0.0.1. The CORS allowlist now accepts both development origins and is configurable; an integration regression test passed. Date-time input handling was hardened after a browser conversion attempt exposed a value synchronization issue. Retesting successfully saved the conversion and a dated follow-up through the actual browser. A Mockito service test verifies persistence/auditing after a provider exception and prevents provider-private details leaking into the response.

Ordered PostgreSQL reseed checksum: `3c42b0acd5500182743bc51ecc1d4248c21422527b009606e33b9912afb70521`. SQL export checksum: `e00ed3cb4f299994200c66ae4e7825a2a48103a3eeeea975cf3fdcf45337c77f`. JSON export checksum: `012135a9da8ccf94bbe09d5d5953fd9d989b148c7e1080187fcd7f9c7c519d51`.

## Interpretation

Passing workflow tests establish behavior in the tested synthetic environment. They do not demonstrate a measured reduction in missed contacts, production throughput, external email delivery, healthcare compliance, or operational adoption. Runtime dashboard figures change with the clock and demo interactions; the baseline export remains deterministic.

Raw Maven reports are generated under ignored `backend/target/surefire-reports/`; CI uploads them as artifacts. Frontend test/build output can be reproduced with `TEST_PLAN.md`. Open production gaps are documented in `LIMITATIONS.md` and `DEFECT_LOG.md`.

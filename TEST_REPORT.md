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
| GitHub Actions container build | Root multi-stage Dockerfile successfully built on GitHub's Linux runner; backend, frontend and repository jobs also passed |
| Deterministic generation | Repeated SQL and JSON generation produced identical SHA-256 hashes |
| Deterministic database reseed | Two empty PostgreSQL schema/seed imports matched across all 10 ordered tables; counts and database doctor/department constraint verified |

## Findings and retest

Browser verification found an origin mismatch between localhost and 127.0.0.1. The CORS allowlist now accepts both development origins and is configurable; an integration regression test passed. Date-time input handling was hardened after a browser conversion attempt exposed a value synchronization issue. Retesting successfully saved the conversion and a dated follow-up through the actual browser. A Mockito service test verifies persistence/auditing after a provider exception and prevents provider-private details leaking into the response.

Ordered PostgreSQL reseed checksum: `d09fc7eda4ac93143e188ff36ccad79649a6c6ab5310ea10df90d6bde839b4a5`. SQL export checksum: `b597a1da3d35d78aa318bebf325497aabb8dcb211aa130085df3e1414b19a12f`. JSON export checksum: `3fe084c5f76ee70b43b8c96d6f6e2906fcfc59e231bf23f654c23c735be480f2`. Export files use explicit LF endings for cross-platform repeatability.

GitHub Actions evidence: [successful workflow including Docker build](https://github.com/shashank-bhat10/CareConnect-CRM/actions/runs/48388972928). Final source commits may have newer verification runs; inspect the main branch checks for the current release.

## Interpretation

Passing workflow tests establish behavior in the tested synthetic environment. They do not demonstrate a measured reduction in missed contacts, production throughput, external email delivery, healthcare compliance, or operational adoption. Runtime dashboard figures change with the clock and demo interactions; the baseline export remains deterministic.

Raw Maven reports are generated under ignored `backend/target/surefire-reports/`; CI uploads them as artifacts. Frontend test/build output can be reproduced with `TEST_PLAN.md`. Open production gaps are documented in `LIMITATIONS.md` and `DEFECT_LOG.md`.

# Architecture and engineering decisions

## Repository layout

| Path | Responsibility |
|---|---|
| backend/src/main/java/com/careconnect/controller | Spring MVC REST adapters and SPA fallback |
| backend/.../service | Transactions, workflow invariants, dashboard, mock integration, demo bootstrap |
| backend/.../repository | Spring Data JPA CRUD and Specifications |
| backend/.../entity | Persistence models; no entity responses |
| backend/.../dto | Bean-validated requests and ResourceDto response envelope |
| backend/.../mapper | Explicit safe output mapping; password hashes excluded |
| backend/.../security | JWT verification, roles, CORS, OpenAPI bearer scheme |
| backend/.../exception | Consistent validation/domain/constraint error translation |
| backend/src/main/resources/db/migration | Flyway schema history |
| backend/src/main/resources/db/demo | Generated disposable synthetic seed SQL |
| frontend/src | Router, dashboard, resource forms/tables, detail views, API client, CSS and tests |
| scripts / data | Seed generation, repository checks, live smoke fixtures, JSON export |

## Request lifecycle

Spring Security validates the signed JWT and issuer/expiry, loads the subject user, checks active status, and obtains their current role. URL authorization gates reads, writes, audit access, and user administration. Controllers bind DTOs and trigger Bean Validation. Services validate related records and department scope, perform mutations, write audit events, and return explicitly mapped DTOs. Exceptions become structured errors without SQL text or stack traces.

## Selected decisions

1. **Java 21 + Spring Boot:** typed domain rules, transactions, Spring MVC routing, JPA persistence, validation, and mature test tools.
2. **PostgreSQL:** foreign keys, checks, partial unique indexes, and SQL migrations express the appointment and parent-child integrity rules.
3. **JWT with database lookup:** stateless token transport with current role/active-state enforcement. Tokens expire after one hour. There is no refresh-token service.
4. **React + TypeScript:** route-based UI and reusable resource forms keep the end-to-end workflow consistent; server errors remain visible to the user.
5. **DTO envelope:** `{id, fields}` intentionally differs from persistence entities and never includes `passwordHash`.
6. **Fixed slots:** a simple exact slot rule supports an honest conflict-prevention demonstration. Variable-length overlaps and availability calendars are future work.
7. **Mock provider:** isolates external integration concerns without sending real patient data or requiring a real email account.

## Boundaries and extension points

Controllers do not save repositories directly except authentication/lookup/read adapters. WorkflowService centralizes state mutation and audit recording. NotificationProvider can gain a real adapter; no such adapter is shipped. Add Flyway `V2__...sql` for schema changes after deployment rather than rewriting a deployed V1. The scaffold script is a development generator, not a runtime dependency, and rerunning it can overwrite generated models; review its diff.

Concurrency relies on database constraints for duplicate slots and conversions. General updates use last-write-wins; optimistic version checks, event queues, distributed locking, tenant isolation, and immutable audit storage are not implemented. These tradeoffs are disclosed for interview discussion.

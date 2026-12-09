# Security notes

## Implemented controls

- Passwords are hashed with BCrypt. API DTOs explicitly exclude password hashes; no self-service public registration exists.
- JWTs use an external secret of at least 32 bytes, include issuer/subject/expiry, and expire after one hour. Signature and expiration are verified on every authenticated request.
- The subject user is loaded from PostgreSQL for each request. Disabled accounts are rejected; role changes apply immediately to subsequent requests.
- Spring Security URL rules gate methods and administration. Service-level checks enforce doctor/coordinator department scope. Client navigation is a convenience, not the security boundary.
- Bean Validation constrains request payloads, age/status enums and fictional contacts. JPA uses parameterized operations; sorting is restricted to public model fields.
- PostgreSQL unique/check/foreign-key constraints defend against malformed relationships and concurrent duplicate contacts/bookings.
- Mutation and audit writes share transactions. Notification errors are sanitized and saved without returning provider internals.
- CORS allows configured exact origins. The default permits only the two local development origins. The application uses bearer headers and stateless security, so CSRF is disabled for this API design.
- Docker runtime uses a non-root account. `.env`, local runtime configuration, build artifacts and dependency directories are ignored.

## Synthetic-data boundary

The generator contains no patient information from a real source. Patient emails must use example.com and phones must use clearly fake identifiers. The mock provider only accepts synthetic recipients and never contacts an external system. Staff entry forms should also use synthetic names and email addresses. This system has not been assessed or certified for healthcare privacy regulation and makes no HIPAA or production healthcare compliance claim.

## Threats and remaining work

Tokens are held in browser sessionStorage and are readable by same-origin JavaScript; XSS remains a threat. The project does not implement MFA, login throttling, account lockout, refresh tokens, password reset, server-side token revocation, tenant isolation, immutable audit storage, encrypted sensitive-field storage, or a complete production security-header policy. General record updates have no optimistic concurrency version. Password values use character-length validation; a production password policy should also handle BCrypt's byte-length boundary explicitly.

Do not use demo seed passwords for real accounts. All eight seed users share the configured initial demo password by design, and initial bootstrap only happens on an empty database. Disable demo seeding and provision controlled credentials for any environment with broader exposure. API docs are public for portfolio use; gate them if deploying a restricted application.

## Dependency and secret hygiene

GitHub Actions runs a frontend runtime-dependency audit and repository hygiene checks. A passing audit is not a penetration test or assurance of no vulnerabilities. Backend transitive dependency security scanning and signed image/SBOM policy are future improvements. Do not commit JWT signing material, database passwords, provider keys, deploy hooks, root `.env`, or connection URLs with credentials. CI test-only credentials are disposable fixtures scoped to ephemeral services and must never be reused outside tests.

# Defect and limitation log

This log distinguishes defects discovered during implementation from explicit scope limitations. No unobserved defect counts or resolution statistics are asserted.

| ID | Finding | Status / treatment | Verification |
|---|---|---|---|
| D-001 | Browser origin 127.0.0.1 rejected while localhost was allowed | Fixed: configurable comma-separated allowlist defaults to both local development origins | Added CORS integration test; browser login succeeded |
| D-002 | All-uppercase status labels rendered with spaces between every letter | Fixed: normalize enum labels before camel-case formatting | Actual dashboard and directory inspected |
| D-003 | Singular enquiry action label read “enquirie” | Fixed: explicit enquiry singular label | Source correction and final build |
| D-004 | Browser date-time entry could be lost when form state rerendered | Fixed: input event handling and submit-time FormData read | Browser conversion and dated follow-up successfully retested |
| D-005 | Initial synthetic appointment statuses correlated directly with department | Fixed: deterministic shuffled status distribution | Generator preserves 36 of each status and valid relationships |
| D-006 | Seed timestamps could precede related patient/parent creation | Fixed: parent-aware synthetic timestamps | Export and deterministic relationship checks |
| L-001 | No real mail adapter, retry queue, delivery webhook or scheduled reminder runner | Known scope limit | Mock provider disclosed in UI/API/docs |
| L-002 | No variable-duration overlap/availability calendar | Known scope limit | Fixed half-hour rule and database uniqueness |
| L-003 | No MFA, refresh tokens, throttling or self-service password reset | Known production gap | Security notes |
| L-004 | Dashboard loads small dataset in memory; history sections capped at 100 per response | Known scalability/usability gap | API/documentation |
| L-005 | Last-write-wins updates and editable database audit rows | Known production gap | No optimistic concurrency or tamper-proof storage claimed |
| ENV-001 | Primary Render connection requires reauthentication | External blocker | Workspace discovery returned UNAUTHORIZED; no resources created |
| ENV-002 | Docker command not installed on local PATH | Verification gap | Dockerfile supplied; local container build not claimed |

Future defects should include reproduction inputs, expected/actual behavior, affected version, severity, fix reference, and retest evidence. Keep patient examples fictional and never paste credentials into this log.

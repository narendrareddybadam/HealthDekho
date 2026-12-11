# Adversarial Architecture Review — HealthDekho Seams

## Verdict

**Not seam-complete for independent implementation.** The spine and companion establish useful architectural invariants, but several deliberately pending or underspecified contracts still allow two teams to obey every adopted AD and produce incompatible behavior or data. This is a review of those divergence paths, not a recommendation to resolve decisions that the architecture explicitly leaves open.

## Scope and method

Reviewed `ARCHITECTURE-SPINE.md` and its companion `ARCHITECTURE-DESIGN.md` through the configured adversarial lens. Each finding describes a concrete divergence between independently built units and a contract or guard that would close it. No architecture or application source files were changed.

## Top findings (summary)

- REST DTO fields, error envelopes, status values, and search semantics are not frozen as shared contracts.
- The seven-table model leaves relationship actions, identifier types, and some data ownership boundaries open.
- `BigDecimal`/`NUMERIC(19,2)` and Java Time/SQL date types do not by themselves define wire formats, rounding, or clock semantics.
- Payment immutability is stated, but database-level mutation protections, status transitions, and retry/concurrency behavior are not fully specified.
- Authentication transport, role boundaries, and deployment configuration remain open, leaving SPA/API and environment seams to be independently interpreted.

## Findings

### Adversarial

1. **Shared REST DTO shape is not frozen**
   - **Location:** `ARCHITECTURE-SPINE.md` — AD-8; `ARCHITECTURE-DESIGN.md` — §§4, 7
   - **Trigger condition:** If the React team models a missing value as an omitted field while a backend controller expects `null` (or the teams choose different field names, enum spellings, or validation rules), both can use DTOs and still fail to integrate.
   - **Guard snippet:** Define a versioned contract for each endpoint with field names, types, nullability, enum values, formats, constraints, and examples; generate or contract-test both client and server against it.
   - **Potential consequence:** Requests are rejected, fields silently default, or client states cannot represent server responses.

2. **Error responses can diverge across controllers**
   - **Location:** `ARCHITECTURE-SPINE.md` — AD-8 and “Consistency Conventions”; `ARCHITECTURE-DESIGN.md` — §§5, 7
   - **Trigger condition:** If one controller returns a validation-error list and another returns a single message, or equivalent missing-record/provider failures use different status codes, both implementations still provide “explicit” errors.
   - **Guard snippet:** Specify one error envelope and a shared mapping from failure category to HTTP status, stable machine-readable code, message, and optional field violations; add API contract tests for each category.
   - **Potential consequence:** Axios/UI handling becomes endpoint-specific, and retries or user feedback behave differently across features.

3. **Foreign-key actions and record-retention semantics are open**
   - **Location:** `ARCHITECTURE-DESIGN.md` — §6, “Relationships, keys, constraints, and indexes”
   - **Trigger condition:** If one migration uses restrictive deletes for referenced products/customers while another uses cascades or nullable references, both can preserve the listed tables and FKs but produce different history and deletion behavior.
   - **Guard snippet:** Specify `ON DELETE`/`ON UPDATE` behavior and retention rules for every FK, including whether referenced customer/product records may be deleted and how historical policy, payment, and recommendation records are retained.
   - **Potential consequence:** One environment rejects an operation while another erases or detaches records needed for audit and history.

4. **Shared-record write ownership is not completely assigned**
   - **Location:** `ARCHITECTURE-SPINE.md` — AD-1, AD-2, AD-5; `ARCHITECTURE-DESIGN.md` — §§3, 5, 10
   - **Trigger condition:** If policy registration owns installment creation but payment processing owns installment balance/status updates, independently built services can disagree about which component may change those fields or apply a future correction.
   - **Guard snippet:** Add a per-table/per-field ownership matrix naming the sole write-owning service, permitted mutations, and read-only consumers; direct all writes through that owner.
   - **Potential consequence:** Business rules are duplicated or updates race, leaving payment, installment, and policy views inconsistent despite the modular-monolith topology.

5. **Identifier family and external representation are pending**
   - **Location:** `ARCHITECTURE-SPINE.md` — “Consistency Conventions”; `ARCHITECTURE-DESIGN.md` — §6
   - **Trigger condition:** If one unit selects UUID and another selects BIGINT, or one serializes identifiers as JSON strings and another as numbers, both satisfy the stated instruction to choose one consistently within their implementation.
   - **Guard snippet:** Record one identifier type for all seven tables and define its REST/path/JSON representation before independent schema or client work begins.
   - **Potential consequence:** Foreign keys, route parameters, generated DTOs, seed data, and client comparisons are incompatible.

6. **Money scale, rounding, and JSON precision are unspecified**
   - **Location:** `ARCHITECTURE-SPINE.md` — AD-5; `ARCHITECTURE-DESIGN.md` — §§4, 6, 10
   - **Trigger condition:** If one service rounds each installment before summing and another rounds only the total, or the API serializes `BigDecimal` as a JSON number consumed as a JavaScript `Number` rather than a decimal string, both still use `BigDecimal` and `NUMERIC(19,2)`.
   - **Guard snippet:** Specify accepted scale, rounding mode and point for each calculation, overflow/range behavior, and a lossless wire representation; test boundary and round-trip values across Java, PostgreSQL, JSON, and React.
   - **Potential consequence:** Displayed totals, payment validation, persisted values, or comparisons differ by cents or lose precision.

7. **Business dates lack a shared wire and clock contract**
   - **Location:** `ARCHITECTURE-SPINE.md` — AD-5 and OQ-15; `ARCHITECTURE-DESIGN.md` — §§6, 10, 13
   - **Trigger condition:** If a backend maps `DATE` to `LocalDate` but the SPA parses `YYYY-MM-DD` as a UTC instant, or two services use different clock zones/reference instants for age, due dates, or grace-period boundaries, both can use Java Time and the declared SQL types.
   - **Guard snippet:** Define ISO date-only formats for business dates, timestamp/timezone formats for audit fields, one authoritative business timezone and injectable clock, and common boundary tests for age and due/grace dates.
   - **Potential consequence:** A displayed date shifts by a day or eligibility/payment status changes at different boundaries between environments.

8. **Append-only payment history is not enforced at every persistence path**
   - **Location:** `ARCHITECTURE-SPINE.md` — AD-5; `ARCHITECTURE-DESIGN.md` — §§6, 10, 11
   - **Trigger condition:** If one implementation blocks update/delete only in REST controllers while another also prevents repository, cascade, or administrative application paths from mutating posted rows, both can claim there is no payment update/delete API.
   - **Guard snippet:** Define immutability across all application write paths, disable cascading mutation/deletion of posted rows, and add persistence-level integration tests proving update/delete attempts are rejected; document any database enforcement selected.
   - **Potential consequence:** Payment history can be altered through a non-HTTP path, or one implementation rejects an operation that another permits.

9. **Payment retries and concurrency can produce different outcomes**
   - **Location:** `ARCHITECTURE-SPINE.md` — AD-5 and OQ-08/OQ-09; `ARCHITECTURE-DESIGN.md` — §§6, 10, 11, 13
   - **Trigger condition:** If concurrent requests read the same outstanding balance, or a retry arrives after a timeout, one implementation serializes/recognizes the operation while another creates an additional payment; the architecture explicitly leaves allocation, idempotency, and concurrency semantics pending.
   - **Guard snippet:** Before enabling payment writes, specify the idempotency key and replay response, transaction-reference scope, allocation rules, locking/isolation strategy, and concurrent-overpayment behavior; verify with PostgreSQL integration tests.
   - **Potential consequence:** Duplicate charges/ledger entries, overpayment, or divergent installment balances and histories.

10. **Payment and policy status vocabularies/transitions are open**
    - **Location:** `ARCHITECTURE-SPINE.md` — AD-5 and OQ-10; `ARCHITECTURE-DESIGN.md` — §§6, 10, 13
    - **Trigger condition:** If the payment service uses `OVERDUE` while search or UI uses `LATE`, or partial payment moves an installment to a different state in each implementation, both can persist a `payment_status` and keep Java authoritative.
    - **Guard snippet:** Define canonical status codes, allowed transitions, transition triggers, and whether each status is persisted or derived; share the vocabulary in API and database contract tests.
    - **Potential consequence:** Search results, payment eligibility, and UI labels disagree for the same financial state.

11. **SPA/API authentication transport is not a shared contract**
    - **Location:** `ARCHITECTURE-SPINE.md` — AD-7 and OQ-02; `ARCHITECTURE-DESIGN.md` — §§4, 7, 8, 13
    - **Trigger condition:** If one SPA expects a cookie-backed session and another API deployment accepts bearer tokens, both can authenticate configured credentials with Spring Security and derive identity from the principal.
    - **Guard snippet:** Freeze the login/refresh/logout handshake, credential/token or session transport, expiry behavior, CSRF requirements, CORS policy inputs, and unauthenticated response before frontend/backend integration.
    - **Potential consequence:** Login appears successful but subsequent requests fail, or browser security controls differ between deployments.

12. **Customer versus privileged-user authorization scope is unresolved**
    - **Location:** `ARCHITECTURE-SPINE.md` — AD-7 and OQ-02; `ARCHITECTURE-DESIGN.md` — §§3, 7, 8
    - **Trigger condition:** If one implementation treats payment and search as customer-self-service while another includes an authorized cross-customer operator, both can derive customer identity server-side and avoid trusting a browser-supplied owner ID.
    - **Guard snippet:** Define the principal-to-customer mapping, resource ownership checks, allowed roles per endpoint/action, and expected forbidden/not-found behavior for cross-customer access.
    - **Potential consequence:** Legitimate operations are denied in one build, or the API exposes broader customer/payment data than the other build.

13. **Search criteria and paging behavior can differ**
    - **Location:** `ARCHITECTURE-SPINE.md` — AD-8 and OQ-14; `ARCHITECTURE-DESIGN.md` — §§3, 7, 13
    - **Trigger condition:** If one search endpoint combines supplied filters with AND and another treats them as alternatives, or default ordering/page limits differ, both can provide authorized, bounded, paged results.
    - **Guard snippet:** Specify accepted criteria combinations, combination logic, stable sort keys/tie-breakers, page numbering, default/max page size, and empty/no-match response in the shared API contract.
    - **Potential consequence:** The same query returns different records, omissions, or page boundaries across implementations.

14. **Recommendation history after product deactivation is undefined**
    - **Location:** `ARCHITECTURE-SPINE.md` — AD-6 and OQ-13; `ARCHITECTURE-DESIGN.md` — §§6, 9, 13
    - **Trigger condition:** If one unit shows the product facts captured at recommendation time and another resolves the current product row (or hides the item when inactive), both can validate candidates at generation and recheck current eligibility at registration.
    - **Guard snippet:** Define historical recommendation display behavior after deactivation, what product facts are snapshotted versus resolved, and whether registration rejects the item; test the inactive-product case.
    - **Potential consequence:** Persisted recommendations change or disappear, and users receive inconsistent registration outcomes.

15. **Deployment configuration and startup requirements are not pinned**
    - **Location:** `ARCHITECTURE-SPINE.md` — AD-10 and OQ-16; `ARCHITECTURE-DESIGN.md` — §§8, 12, 13
    - **Trigger condition:** If one environment requires Secrets Manager at startup while another reads environment variables, or SPA origins, database timezone, AI provider settings, and missing-secret behavior differ, both can use the proposed Amplify/Elastic Beanstalk/RDS topology and keep secrets out of source.
    - **Guard snippet:** Define a configuration matrix for each environment covering secret sources, required versus optional settings, allowed origins, database connection/timezone, AI provider/egress, startup failure behavior, and which deployment values remain approval-gated.
    - **Potential consequence:** A build works in one environment but fails open, cannot start, or behaves differently after deployment in another.

16. **Cross-boundary contract verification is required but not operationalized**
    - **Location:** `ARCHITECTURE-SPINE.md` — AD-9; `ARCHITECTURE-DESIGN.md` — §§7, 11
    - **Trigger condition:** If backend tests validate DTOs and errors against local assumptions while React tests use separately authored fixtures, both suites can pass without checking compatibility between the independently built units.
    - **Guard snippet:** Require shared contract fixtures or consumer/provider contract tests for DTOs, error mapping, auth flows, identifiers, money/date serialization, and paging in addition to the listed layer tests.
    - **Potential consequence:** Integration failures are discovered only after the SPA and API are combined, despite each unit passing its own tests.

## Machine-readable findings

```json
[
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-8; ARCHITECTURE-DESIGN.md — §§4, 7",
    "trigger_condition": "If the React team models a missing value as an omitted field while a backend controller expects null (or the teams choose different field names, enum spellings, or validation rules), both can use DTOs and still fail to integrate.",
    "guard_snippet": "Define a versioned contract for each endpoint with field names, types, nullability, enum values, formats, constraints, and examples; generate or contract-test both client and server against it.",
    "potential_consequence": "Requests are rejected, fields silently default, or client states cannot represent server responses."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-8 and “Consistency Conventions”; ARCHITECTURE-DESIGN.md — §§5, 7",
    "trigger_condition": "If one controller returns a validation-error list and another returns a single message, or equivalent missing-record/provider failures use different status codes, both implementations still provide explicit errors.",
    "guard_snippet": "Specify one error envelope and a shared mapping from failure category to HTTP status, stable machine-readable code, message, and optional field violations; add API contract tests for each category.",
    "potential_consequence": "Axios/UI handling becomes endpoint-specific, and retries or user feedback behave differently across features."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-DESIGN.md — §6, “Relationships, keys, constraints, and indexes”",
    "trigger_condition": "If one migration uses restrictive deletes for referenced products/customers while another uses cascades or nullable references, both can preserve the listed tables and FKs but produce different history and deletion behavior.",
    "guard_snippet": "Specify ON DELETE/ON UPDATE behavior and retention rules for every FK, including whether referenced customer/product records may be deleted and how historical policy, payment, and recommendation records are retained.",
    "potential_consequence": "One environment rejects an operation while another erases or detaches records needed for audit and history."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-1, AD-2, AD-5; ARCHITECTURE-DESIGN.md — §§3, 5, 10",
    "trigger_condition": "If policy registration owns installment creation but payment processing owns installment balance/status updates, independently built services can disagree about which component may change those fields or apply a future correction.",
    "guard_snippet": "Add a per-table/per-field ownership matrix naming the sole write-owning service, permitted mutations, and read-only consumers; direct all writes through that owner.",
    "potential_consequence": "Business rules are duplicated or updates race, leaving payment, installment, and policy views inconsistent despite the modular-monolith topology."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — “Consistency Conventions”; ARCHITECTURE-DESIGN.md — §6",
    "trigger_condition": "If one unit selects UUID and another selects BIGINT, or one serializes identifiers as JSON strings and another as numbers, both satisfy the stated instruction to choose one consistently within their implementation.",
    "guard_snippet": "Record one identifier type for all seven tables and define its REST/path/JSON representation before independent schema or client work begins.",
    "potential_consequence": "Foreign keys, route parameters, generated DTOs, seed data, and client comparisons are incompatible."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-5; ARCHITECTURE-DESIGN.md — §§4, 6, 10",
    "trigger_condition": "If one service rounds each installment before summing and another rounds only the total, or the API serializes BigDecimal as a JSON number consumed as a JavaScript Number rather than a decimal string, both still use BigDecimal and NUMERIC(19,2).",
    "guard_snippet": "Specify accepted scale, rounding mode and point for each calculation, overflow/range behavior, and a lossless wire representation; test boundary and round-trip values across Java, PostgreSQL, JSON, and React.",
    "potential_consequence": "Displayed totals, payment validation, persisted values, or comparisons differ by cents or lose precision."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-5 and OQ-15; ARCHITECTURE-DESIGN.md — §§6, 10, 13",
    "trigger_condition": "If a backend maps DATE to LocalDate but the SPA parses YYYY-MM-DD as a UTC instant, or two services use different clock zones/reference instants for age, due dates, or grace-period boundaries, both can use Java Time and the declared SQL types.",
    "guard_snippet": "Define ISO date-only formats for business dates, timestamp/timezone formats for audit fields, one authoritative business timezone and injectable clock, and common boundary tests for age and due/grace dates.",
    "potential_consequence": "A displayed date shifts by a day or eligibility/payment status changes at different boundaries between environments."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-5; ARCHITECTURE-DESIGN.md — §§6, 10, 11",
    "trigger_condition": "If one implementation blocks update/delete only in REST controllers while another also prevents repository, cascade, or administrative application paths from mutating posted rows, both can claim there is no payment update/delete API.",
    "guard_snippet": "Define immutability across all application write paths, disable cascading mutation/deletion of posted rows, and add persistence-level integration tests proving update/delete attempts are rejected; document any database enforcement selected.",
    "potential_consequence": "Payment history can be altered through a non-HTTP path, or one implementation rejects an operation that another permits."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-5 and OQ-08/OQ-09; ARCHITECTURE-DESIGN.md — §§6, 10, 11, 13",
    "trigger_condition": "If concurrent requests read the same outstanding balance, or a retry arrives after a timeout, one implementation serializes/recognizes the operation while another creates an additional payment; the architecture explicitly leaves allocation, idempotency, and concurrency semantics pending.",
    "guard_snippet": "Before enabling payment writes, specify the idempotency key and replay response, transaction-reference scope, allocation rules, locking/isolation strategy, and concurrent-overpayment behavior; verify with PostgreSQL integration tests.",
    "potential_consequence": "Duplicate charges/ledger entries, overpayment, or divergent installment balances and histories."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-5 and OQ-10; ARCHITECTURE-DESIGN.md — §§6, 10, 13",
    "trigger_condition": "If the payment service uses OVERDUE while search or UI uses LATE, or partial payment moves an installment to a different state in each implementation, both can persist a payment_status and keep Java authoritative.",
    "guard_snippet": "Define canonical status codes, allowed transitions, transition triggers, and whether each status is persisted or derived; share the vocabulary in API and database contract tests.",
    "potential_consequence": "Search results, payment eligibility, and UI labels disagree for the same financial state."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-7 and OQ-02; ARCHITECTURE-DESIGN.md — §§4, 7, 8, 13",
    "trigger_condition": "If one SPA expects a cookie-backed session and another API deployment accepts bearer tokens, both can authenticate configured credentials with Spring Security and derive identity from the principal.",
    "guard_snippet": "Freeze the login/refresh/logout handshake, credential/token or session transport, expiry behavior, CSRF requirements, CORS policy inputs, and unauthenticated response before frontend/backend integration.",
    "potential_consequence": "Login appears successful but subsequent requests fail, or browser security controls differ between deployments."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-7 and OQ-02; ARCHITECTURE-DESIGN.md — §§3, 7, 8",
    "trigger_condition": "If one implementation treats payment and search as customer-self-service while another includes an authorized cross-customer operator, both can derive customer identity server-side and avoid trusting a browser-supplied owner ID.",
    "guard_snippet": "Define the principal-to-customer mapping, resource ownership checks, allowed roles per endpoint/action, and expected forbidden/not-found behavior for cross-customer access.",
    "potential_consequence": "Legitimate operations are denied in one build, or the API exposes broader customer/payment data than the other build."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-8 and OQ-14; ARCHITECTURE-DESIGN.md — §§3, 7, 13",
    "trigger_condition": "If one search endpoint combines supplied filters with AND and another treats them as alternatives, or default ordering/page limits differ, both can provide authorized, bounded, paged results.",
    "guard_snippet": "Specify accepted criteria combinations, combination logic, stable sort keys/tie-breakers, page numbering, default/max page size, and empty/no-match response in the shared API contract.",
    "potential_consequence": "The same query returns different records, omissions, or page boundaries across implementations."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-6 and OQ-13; ARCHITECTURE-DESIGN.md — §§6, 9, 13",
    "trigger_condition": "If one unit shows the product facts captured at recommendation time and another resolves the current product row (or hides the item when inactive), both can validate candidates at generation and recheck current eligibility at registration.",
    "guard_snippet": "Define historical recommendation display behavior after deactivation, what product facts are snapshotted versus resolved, and whether registration rejects the item; test the inactive-product case.",
    "potential_consequence": "Persisted recommendations change or disappear, and users receive inconsistent registration outcomes."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-10 and OQ-16; ARCHITECTURE-DESIGN.md — §§8, 12, 13",
    "trigger_condition": "If one environment requires Secrets Manager at startup while another reads environment variables, or SPA origins, database timezone, AI provider settings, and missing-secret behavior differ, both can use the proposed Amplify/Elastic Beanstalk/RDS topology and keep secrets out of source.",
    "guard_snippet": "Define a configuration matrix for each environment covering secret sources, required versus optional settings, allowed origins, database connection/timezone, AI provider/egress, startup failure behavior, and which deployment values remain approval-gated.",
    "potential_consequence": "A build works in one environment but fails open, cannot start, or behaves differently after deployment in another."
  },
  {
    "lens": "adversarial",
    "location": "ARCHITECTURE-SPINE.md — AD-9; ARCHITECTURE-DESIGN.md — §§7, 11",
    "trigger_condition": "If backend tests validate DTOs and errors against local assumptions while React tests use separately authored fixtures, both suites can pass without checking compatibility between the independently built units.",
    "guard_snippet": "Require shared contract fixtures or consumer/provider contract tests for DTOs, error mapping, auth flows, identifiers, money/date serialization, and paging in addition to the listed layer tests.",
    "potential_consequence": "Integration failures are discovered only after the SPA and API are combined, despite each unit passing its own tests."
  }
]
```

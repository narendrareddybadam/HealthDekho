---
name: HealthDekho
type: architecture-spine
purpose: build-substrate
altitude: initiative
paradigm: modular monolith with layered boundaries
scope: FR-1 through FR-5, current-scope recommendation and policy management
status: final
created: 2026-11-25
updated: 2026-11-25
binds: [FR-1, FR-2, FR-3, FR-4, FR-5]
sources:
  - ../../../../docs/source/HealthDekho-Capstone-Requirements.docx
  - ../../briefs/brief-HealthDekho-2026-11-24/brief.md
  - ../../prds/prd-HealthDekho-2026-11-24/prd.md
companions: [ARCHITECTURE-DESIGN.md]
---

# Architecture Spine — HealthDekho

## Design Paradigm

Use one deployable modular monolith. Within it, Controller, Service, Repository, Entity/DTO, and AI Integration boundaries are explicit. This is the user-selected system topology; the seven-table relational model and atomic policy/payment workflows remain in one PostgreSQL transaction boundary.

## Invariants & Rules

### AD-1 — Modular monolith and ownership [ADOPTED]

- **Binds:** All current-scope capabilities.
- **Prevents:** Independently deployed services creating conflicting owners for policy, installment, payment, product, or recommendation state.
- **Rule:** Keep the application as one Spring Boot deployment, organized by capability behind the required layers. Do not split runtime services or databases without a new architecture decision.

### AD-2 — Layer and dependency direction [ADOPTED]

- **Binds:** Frontend, REST API, backend, persistence, and AI integration.
- **Prevents:** UI or model code bypassing authorization, validation, or service-owned business logic.
- **Rule:** React → REST/DTO boundary → Controller → Service → Repository/Entity. Services own business rules and transactions. AI Integration is callable by the recommendation service only; it cannot write policy or payment state.

```mermaid
flowchart LR
  UI[React features] --> API[REST DTO boundary]
  API --> C[Spring Controllers]
  C --> S[Application Services]
  S --> R[Spring Data JPA Repositories]
  R --> DB[(PostgreSQL)]
  S --> AI[Spring AI Integration]
  AI --> S
```

### AD-3 — Seven-table relational boundary [ADOPTED]

- **Binds:** Persistence and all FRs.
- **Prevents:** Claim scope or convenience features expanding the current schema, and divergent ownership of shared records.
- **Rule:** The current scope contains exactly `customer`, `insurance_product`, `customer_policy`, `premium_installment`, `premium_payment`, `ai_recommendation_request`, and `ai_recommendation_item`. Use BIGINT consistently for all primary and foreign keys. Use the relationships and constraints in `ARCHITECTURE-DESIGN.md`. Do not add claim tables or other logical tables. The assessment ERD discrepancy remains pending; do not add relationships lacking a supporting FK/field definition.

### AD-4 — Eligibility differs by capability [ADOPTED]

- **Binds:** Product discovery, recommendation, and registration.
- **Prevents:** Discovery hiding products because of age, or registration accepting a stale/ineligible recommendation.
- **Rule:** Discovery returns active products not already registered and applies no age filter. Registration enforces both product age bounds. AI receives only database-retrieved products that are active, not already registered, and eligible under approved age rules; registration rechecks current data. Age boundaries/reference date and duplicate lifecycle remain pending.

### AD-5 — Java owns business and financial state [ADOPTED]

- **Binds:** Registration, installment scheduling, payment, search aggregates, and recommendations.
- **Prevents:** Client or AI output becoming the authority for eligibility, dates, totals, penalties, balances, or payment status.
- **Rule:** Java services perform validation and calculations using `BigDecimal` for money and Java Time for dates. Persist policy plus schedule atomically. Process payment and related installment/balance changes transactionally. Posted payment history is append-only across application persistence paths; the runtime database role must not update/delete `premium_payment` rows. Allocation, penalty, idempotency, and status semantics remain pending OQ-05–OQ-10.

### AD-6 — Recommendations are database-grounded and advisory [ADOPTED]

- **Binds:** FR-2 and registration from recommendations.
- **Prevents:** Hallucinated product facts, AI authority over eligibility, or AI failure creating a policy.
- **Rule:** Deterministic code builds the eligible candidate set from PostgreSQL before invoking Spring AI. Validate returned product references against that set; display product facts from the database, persist accepted request/items with model/prompt metadata, surface unusable/provider failures, and revalidate at registration. Provider, model, input/ranking rules, and exact Spring AI patch remain pending.

### AD-7 — Authorization is server-owned [ADOPTED]

- **Binds:** Authentication, customer data, payment, search, and recommendation operations.
- **Prevents:** Browser-supplied customer identifiers granting access to another customer's records.
- **Rule:** Spring Security authenticates configured credentials; use BCrypt password hashes. Derive customer identity from the authenticated principal and enforce ownership server-side. Do not finalize cross-customer payment/search roles or session/token/CSRF behavior until OQ-02 is resolved.

### AD-8 — REST DTOs are the external contract [ADOPTED]

- **Binds:** React/Axios to Spring Boot integration.
- **Prevents:** JPA schema leakage and frontend calculations becoming authoritative.
- **Rule:** Exchange validated request/response DTOs, not entities. Provide explicit validation/business errors and no-match responses. Concrete paths, payloads, error shape, and paging contract are not frozen until OQ-14/OQ-15 are resolved.

### AD-9 — Verification follows risk boundaries

- **Binds:** Backend, frontend, persistence, authorization, AI, and deployment.
- **Prevents:** Unit-only tests missing data integrity, ownership, or end-to-end failures.
- **Rule:** Test service rules, REST validation/authorization, PostgreSQL constraints and rollback, React forms/states, and end-to-end FR-1–FR-5 flows. Include immutable-payment and candidate-set tests. Framework/tool versions are not pinned.

### AD-10 — AWS deployment is mandatory; high-level target approved in principle [DETAILS PENDING]

- **Binds:** Deployment architecture only.
- **Prevents:** Confusing the mandatory AWS capstone deliverable or in-principle approval of the high-level target with approval of detailed AWS configuration or production operations.
- **Rule:** AWS deployment is mandatory for this capstone. The user has approved in principle the high-level target of React on Amplify Hosting, the Spring Boot Java SE JAR on Elastic Beanstalk, PostgreSQL on RDS, Secrets Manager, CloudWatch, direct browser-to-API HTTPS calls, and private backend-to-database connectivity. These service and path choices are not yet verified and approved for implementation; verify and obtain approval for detailed architecture before selecting/configuring AWS services. Define explicit frontend-origin CORS configuration; CORS is not authorization. Also define least-privilege runtime secret access, versioned release/promotion with smoke checks and application rollback, CloudWatch alert ownership, and backup-restore verification as the operational design. Keep region, environment count/topology, availability, scaling, retention, recovery targets, rotation cadence, and production approval pending OQ-16; OQ-16 does not block basic AWS deployment.

### AD-11 — Shared storage key family [ADOPTED]

- **Binds:** All seven tables, foreign keys, repository boundaries, and future API mapping.
- **Prevents:** Independent modules selecting incompatible identifier widths or types for the same relationship.
- **Rule:** Use BIGINT for every logical table primary key and corresponding foreign key. Keep internal keys distinct from public policy numbers and product codes; whether internal keys appear in API DTOs remains pending OQ-15.

## Consistency Conventions

| Concern | Convention |
| --- | --- |
| Layers | Controller → Service → Repository; DTOs at REST boundaries; AI behind the recommendation service. |
| Data ownership | Authenticated identity is authoritative for customer scope; never trust a client-supplied owner ID. |
| Financial state | Java `BigDecimal`; proposed JSON money representation is an exact decimal string pending OQ-15; all related writes are transactional; payment rows are immutable. |
| Dates | Java Time; proposed `LocalDate` wire representation is ISO-8601 `YYYY-MM-DD`; exact DTO contract remains pending OQ-15. |
| Database | Exactly seven logical tables; BIGINT PK/FK consistently; use PostgreSQL. |
| Errors | Explicit validation, authorization, provider, and persistence failures; do not return success-shaped fallbacks. |
| Scope | FR-1 through FR-5 only; AI-assisted claim assessment and all claim tables are excluded. |

## Stack

| Name | Version / status |
| --- | --- |
| Java | 21 — mandatory |
| Spring Boot | 3.5.7 — mandatory |
| Spring AI | 1.1.x compatibility line for Spring Boot 3.5; exact patch/provider pending |
| React.js / Axios | Mandatory; exact versions not specified |
| Spring Security / Spring Data JPA / Spring Web / Bean Validation | Mandatory; exact versions managed with Spring Boot |
| PostgreSQL | Mandatory; BIGINT keys selected; server version not specified |
| AWS Amplify Hosting / Elastic Beanstalk Java SE / RDS PostgreSQL / Secrets Manager / CloudWatch | High-level target approved in principle; detailed architecture and deployment approval pending |

## Structural Seed

The full system, frontend, backend, REST, security, database, transaction, AI, testing, and proposed AWS views are in `ARCHITECTURE-DESIGN.md`.

## Capability → Architecture Map

| Capability | Lives in | Governed by |
| --- | --- | --- |
| FR-1 dashboard, discovery, registration entry | Customer/Product/Policy modules and React features | AD-2, AD-4, AD-7, AD-8 |
| FR-2 recommendations | Recommendation Service + Spring AI Integration | AD-2, AD-4, AD-6 |
| FR-3 registration | Policy Service + repositories | AD-3, AD-4, AD-5 |
| FR-4 payment management | Payment Service + immutable payment ledger | AD-3, AD-5, AD-7 |
| FR-5 policy search | Search Service + authorized query DTOs | AD-7, AD-8 |
| Cross-cutting verification | Backend, database, UI, and end-to-end test layers | AD-9 |
| Proposed deployment | Amplify, Elastic Beanstalk, RDS, Secrets Manager, CloudWatch | AD-10 |

## Deferred

The following PRD decisions remain pending, not silently resolved: OQ-01 duplicate-registration lifecycle; OQ-02 roles and authentication/session mechanism; OQ-03 age boundaries/reference date; OQ-04 start/maturity dates; OQ-05 installment formula; OQ-06 grace-period boundary; OQ-07 penalty semantics; OQ-08 payment allocation; OQ-09 idempotency/concurrency; OQ-10 policy payment statuses; OQ-11 recommendation inputs/ranking/output handling; OQ-12 DOB/privacy/search matching; OQ-13 deactivated-product recommendation history; OQ-14 pagination/order/filter behavior; OQ-15 seed data, authoritative clock, and DTO/error contracts; OQ-16 operational NFRs and deployment approval. Full descriptions and affected components are in `ARCHITECTURE-DESIGN.md`.

The source assessment's ERD appears to depict recommendation-request-to-installment and installment-to-recommendation-item links that conflict with its textual FKs and relationship description. Keep that discrepancy pending confirmation; the proposed ERD follows the explicit textual FKs and is labeled accordingly in the companion.

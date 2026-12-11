---
title: HealthDekho System Architecture
status: final
created: 2026-11-25
updated: 2026-11-25
purpose: Implementation-ready architecture and design review
audience: HealthDekho capstone implementation team and assessors
altitude: initiative
sources:
  - ../../../../docs/source/HealthDekho-Capstone-Requirements.docx
  - ../../briefs/brief-HealthDekho-2026-11-24/brief.md
  - ../../prds/prd-HealthDekho-2026-11-24/prd.md
companions:
  - ARCHITECTURE-SPINE.md
  - .memlog.md
---

# HealthDekho System Architecture

## 1. Purpose, status, and scope

This architecture is a build-oriented design for the HealthDekho Java full-stack capstone. It covers FR-1 through FR-5 and the seven current-scope logical tables. The requested AWS architecture is a proposed target, not a commitment to deploy. No application source code, migrations, infrastructure templates, or new business rules are included.

The assessment is authoritative. The PRD is marked final, but its final status explicitly does not close business decisions in OQ-01 through OQ-16. The discovered Product Brief's frontmatter says `status: draft`; that metadata discrepancy is not changed here.

### Preserved constraints

- Java 21 is mandatory. Spring Boot 3.5.7, Spring Web, Spring Security, Spring Data JPA, Spring AI, PostgreSQL, React functional components/hooks, Axios, and Bean Validation remain the required stack.
- Keep FR-1 through FR-5. Exclude AI-assisted claim assessment (FE-1), its three future tables, and claim sample data.
- Exactly seven current-scope logical tables are described in §6.
- Discovery shows active products not already registered, without age filtering. Registration applies minimum and maximum entry-age checks. Recommendations use only eligible products retrieved from the database.
- Java services own eligibility, date, and financial calculations. AI is advisory. Persisted payment history is immutable.
- Use DTOs at REST boundaries, layered backend responsibilities, environment-specific configuration, transactions for related writes, and explicit error behavior.

## 2. Decisions and decision status

| ID | Architecture decision | Status |
| --- | --- | --- |
| AD-1 | One modular monolith with the required layered backend; selected after comparing it with microservices. | Adopted |
| AD-2 | React communicates with Spring Boot through REST DTOs; services own rules and transactions. | Adopted |
| AD-3 | PostgreSQL contains exactly the seven current-scope tables, with BIGINT PK/FK identifiers. | Adopted |
| AD-4 | Discovery, recommendation, and registration use distinct product eligibility checks. | Adopted |
| AD-5 | Java owns business/financial calculations; writes are transactional; posted payments are append-only. | Adopted |
| AD-6 | Recommendation candidates are computed before Spring AI; outputs are checked against those candidates. | Adopted |
| AD-7 | Spring Security protects customer data; BCrypt hashes configured credentials; detailed roles/auth transport remain pending. | Partial; OQ-02 |
| AD-8 | Resource-oriented REST families and DTO boundaries; exact paths/contracts remain pending. | Partial; OQ-14/OQ-15 |
| AD-9 | Layered test strategy covers services, API/security, PostgreSQL integrity, React, and end-to-end flows. | Adopted; tool versions unpinned |
| AD-10 | AWS deployment is mandatory for the capstone; Amplify Hosting + Elastic Beanstalk Java SE + RDS PostgreSQL + Secrets Manager + CloudWatch, with direct browser-to-API HTTPS and private backend-to-database connectivity, is approved in principle as the high-level target. | In-principle approval; detailed design verification and implementation approval pending |
| AD-11 | Use BIGINT consistently for every logical table primary and foreign key. | Adopted by user |

The spine records the enforceable invariants in [ARCHITECTURE-SPINE.md](./ARCHITECTURE-SPINE.md). Decision rationale and open questions are retained in [.memlog.md](./.memlog.md).

## 3. Overall system architecture

The system has a React SPA, one Spring Boot API deployment, one PostgreSQL database, and a configured model provider accessed only through the recommendation integration. Within the backend, capability modules share one application and data store while respecting the layer direction.

```mermaid
flowchart LR
  Customer[Customer or authorized user] -->|HTTPS| SPA[React SPA]
  SPA -->|REST JSON / DTOs| API[Spring Boot modular monolith]
  subgraph Backend capabilities
    Auth[Authentication and customer context]
    CustomerModule[Customer and dashboard]
    Product[Product discovery]
    Policy[Policy registration]
    Payment[Premium payments]
    Search[Policy search]
    Recommendation[Recommendation service]
    AI[Spring AI integration]
  end
  API --> Auth
  API --> CustomerModule
  API --> Product
  API --> Policy
  API --> Payment
  API --> Search
  API --> Recommendation
  Recommendation --> AI
  AI -->|configured model request| Model[Configured AI provider]
  Auth --> DB[(PostgreSQL: seven logical tables)]
  CustomerModule --> DB
  Product --> DB
  Policy --> DB
  Payment --> DB
  Search --> DB
  Recommendation --> DB
  AI -->|validated candidate references and rationale| Recommendation
```

### Capability ownership

| Capability | Backend responsibility | Frontend responsibility |
| --- | --- | --- |
| FR-1 dashboard/discovery | Authenticated customer policy view; active unregistered product query without age filtering | Login, dashboard, policy table, product table, empty/loading/error states |
| FR-2 recommendation | Age calculation under approved rules; database candidate set; Spring AI call; candidate validation and persistence | Preference form, recommendation results, rationale and suitability display |
| FR-3 registration | Recheck product state and eligibility; calculate totals/dates/schedule; atomically persist policy and installments | Prefill customer/product data; collect permitted inputs; show confirmation/errors |
| FR-4 payments | Authorized lookup; deterministic amount/penalty/status handling; transactional update; immutable history | Installment view, eligible selection, payment form, balance and history display |
| FR-5 search | Validate permitted criteria; apply caller's authorized scope; query and map DTOs; bounded/paged retrieval | Search form, result table, no-match/loading/error states |

## 4. Frontend architecture

Use the required React functional components and Hooks. Organize by feature responsibility rather than by a single global page component:

- **Authentication:** login and authentication result state.
- **Customer dashboard:** registered-policy summary and links to current capabilities.
- **Product discovery:** active/unregistered catalog results and registration entry.
- **Recommendations:** inputs, loading/provider-failure state, accepted recommendation items.
- **Policy registration:** customer/product prefill, editable inputs only where the finalized rules allow, server confirmation.
- **Premium payments:** policy summary, installment selection, payment submission, payment history.
- **Policy search:** supported search criteria, paged/bounded results, no-match state.
- **Shared UI/API:** Axios client, DTO adapters, common field/error presentation, loading and success states.

The frontend may validate required fields for usability but must not be trusted for authorization, entry-age eligibility, date calculation, totals, penalties, balances, or payment status. Calculated fields are display-only results from the backend. The routing library, state-management library, authentication persistence mechanism, and exact form-validation package are not mandated and are not pinned here.

## 5. Backend layered architecture

Keep a single Spring Boot deployment with internal capability modules. Each capability follows the same direction:

1. **Controller:** Spring Web endpoints; accept request records/DTOs, invoke Bean Validation, map service results to response DTOs.
2. **Service:** authoritative business validation, identity/ownership checks, calculations, orchestration, transaction boundaries, and explicit failure behavior.
3. **Repository:** Spring Data JPA queries and persistence; no business policy in repository methods.
4. **Entity/DTO:** JPA entities stay internal; immutable request/response records cross the API boundary.
5. **AI Integration:** Spring AI adapter called by the recommendation service only; it receives a bounded candidate set and returns untrusted model output for validation.
6. **Exception mapping:** map validation, authorization, missing-record, provider, concurrency, and persistence errors to explicit HTTP responses without leaking sensitive details.

No separate microservice, event bus, payment gateway, product-administration capability, or claim module is introduced. These are outside the approved current scope.

### Table write ownership

| Table | Current-scope application write owner |
| --- | --- |
| `customer` | No current-scope profile-management feature. The application reads configured records; seed/provisioning ownership remains OQ-15. |
| `insurance_product` | Read-only to FR-1 through FR-5; no product-administration endpoint is added. Catalog provisioning remains outside current scope. |
| `customer_policy` | Policy Registration Service creates policy records. Any payment-driven policy-status mutation remains pending OQ-10. |
| `premium_installment` | Policy Registration Service creates schedule rows; Payment Service updates only the settled paid/status summary fields under approved OQ-06–OQ-10 rules. |
| `premium_payment` | Payment Service inserts and reads only. The runtime database role must lack `UPDATE` and `DELETE` privileges for this table; use a separate migration/administrative role if needed. |
| `ai_recommendation_request` | Recommendation Service creates request records. |
| `ai_recommendation_item` | Recommendation Service creates validated items and owns any selected-for-registration state transition, subject to OQ-11. |

### Layer direction

```mermaid
flowchart TD
  React[React + Axios] -->|HTTPS REST DTOs| Controller[Spring Web Controllers]
  Controller -->|validated input| Service[Application Services]
  Service --> Repo[Spring Data JPA Repositories]
  Repo --> Entity[Seven-table JPA model]
  Entity --> DB[(PostgreSQL)]
  Service --> AIAdapter[Spring AI integration adapter]
  AIAdapter --> Provider[Configured model provider]
  Provider --> AIAdapter
  AIAdapter -->|untrusted response| Service
```

## 6. Database architecture

PostgreSQL is the required relational store. The design has exactly these seven logical tables; the schema must not add current-scope claim tables or convenience tables. The user selected BIGINT consistently for all primary and foreign keys, an option permitted by the PRD. External identifier exposure remains part of the pending REST DTO contract.

### Seven-table ER diagram

```mermaid
erDiagram
  CUSTOMER ||--o{ CUSTOMER_POLICY : owns
  INSURANCE_PRODUCT ||--o{ CUSTOMER_POLICY : selected_for
  CUSTOMER ||--o{ AI_RECOMMENDATION_REQUEST : makes
  CUSTOMER_POLICY ||--o{ PREMIUM_INSTALLMENT : schedules
  PREMIUM_INSTALLMENT ||--o{ PREMIUM_PAYMENT : records
  AI_RECOMMENDATION_REQUEST ||--o{ AI_RECOMMENDATION_ITEM : contains
  INSURANCE_PRODUCT ||--o{ AI_RECOMMENDATION_ITEM : recommended

  CUSTOMER {
    bigint customer_id PK
    string email UK
    string password_hash
    string full_name
    date date_of_birth
    string phone
    string status
    timestamptz created_at
    timestamptz updated_at
  }
  INSURANCE_PRODUCT {
    bigint product_id PK
    string product_code UK
    string policy_name
    string policy_type
    int term_months
    string premium_frequency
    decimal premium_amount
    decimal sum_insured
    int min_entry_age
    int max_entry_age
    boolean active
  }
  CUSTOMER_POLICY {
    bigint policy_id PK
    string policy_number UK
    bigint customer_id FK
    bigint product_id FK
    date start_date
    date maturity_date
    string premium_frequency
    decimal premium_amount
    decimal sum_insured
    decimal total_premium_payable
    string status
    timestamptz created_at
  }
  PREMIUM_INSTALLMENT {
    bigint installment_id PK
    bigint policy_id FK
    int installment_number
    date due_date
    date grace_period_end_date
    decimal scheduled_amount
    decimal paid_amount
    string payment_status
  }
  PREMIUM_PAYMENT {
    bigint payment_id PK
    bigint installment_id FK
    string transaction_reference UK
    date payment_date
    decimal amount_paid
    decimal penalty_amount
    string payment_method
    timestamptz created_at
  }
  AI_RECOMMENDATION_REQUEST {
    bigint recommendation_request_id PK
    bigint customer_id FK
    string insurance_goals
    string preferred_term
    string preferred_policy_type
    int calculated_age
    string model_name
    string model_version
    string prompt_version
    timestamptz requested_at
  }
  AI_RECOMMENDATION_ITEM {
    bigint recommendation_item_id PK
    bigint recommendation_request_id FK
    bigint product_id FK
    int rank_order
    string recommendation_reason
    string suitability
    boolean selected_for_registration
  }
```

This diagram follows the explicit table FKs and the assessment's prose description. The embedded assessment Figure 1 appears to draw additional request/installment/item connections that are absent from those FKs and conflict with that prose. Those visual lines are **not adopted as relationships**; confirm the source discrepancy with the assessment owner before treating the relationship diagram as finally reconciled.

### Relationships, keys, constraints, and indexes

| Table | Required key/relationship/constraint design |
| --- | --- |
| `customer` | BIGINT PK; unique email; DOB cannot be in the future; index status. Stores password hash, never a plaintext credential. |
| `insurance_product` | BIGINT PK; unique product code; positive premium and sum insured; active index; retain minimum/maximum entry ages. |
| `customer_policy` | BIGINT PK; unique policy number; BIGINT FKs to customer and product; unique `(customer_id, product_id)` as specified by the source. Index customer and status. OQ-01 blocks changing the rule for ended policies. |
| `premium_installment` | BIGINT PK; BIGINT FK to policy; unique `(policy_id, installment_number)`; dates, scheduled/paid amounts, and payment status. Enforce `0 <= paid_amount <= scheduled_amount + applicable_penalty`; the penalty basis/representation and resulting check expression remain pending OQ-07. |
| `premium_payment` | BIGINT PK; BIGINT FK to installment; unique transaction reference; positive amount; index installment and payment date. Posted transaction rows are immutable; runtime database permissions must reject updates/deletes. OQ-09 affects multi-installment reference/idempotency behavior. |
| `ai_recommendation_request` | BIGINT PK; BIGINT FK to customer; retain permitted preferences, calculated age, model/prompt metadata, request time; index customer and request time. |
| `ai_recommendation_item` | BIGINT PK; BIGINT FKs to request and product; unique `(recommendation_request_id, product_id)`; product must be active at generation. Index and rank choices can follow query needs without changing the table count. |

Use `NUMERIC(19,2)` for money, `DATE` for business dates, and `TIMESTAMP WITH TIME ZONE` for audit timestamps. Keep product master facts in `insurance_product`; policy records retain the relevant registered values specified by the PRD. Add no table to store computed totals or AI context unless a source/owner-approved change explicitly revises the seven-table constraint.

The product-to-policy uniqueness constraint is carried as written, with its lifecycle implication left pending OQ-01. Enforce referential and uniqueness constraints in PostgreSQL as well as validating in services. Preserve the required paid-amount bound while keeping its final check expression dependent on the OQ-07 penalty representation; do not silently substitute a different bound.

## 7. REST API architecture

Expose a JSON REST API through Spring Web. Keep resource families aligned to the PRD capabilities:

| API family | Responsibility |
| --- | --- |
| Authentication | Authenticate configured credentials and return an explicit success/failure response. Session, token, and CSRF semantics remain OQ-02. |
| Customer/dashboard | Return the authenticated customer's profile-safe dashboard and registered policies. |
| Product discovery | Return active products not already registered by the authenticated customer; intentionally do not filter by age. |
| Recommendations | Accept permitted preference inputs; return and persist only validated database candidate products. |
| Policy registration | Accept client-entered inputs only; calculate/validate authoritative values in Java and atomically save policy plus schedule. |
| Policy/payment lookup | Retrieve policy and installment/payment summaries within the caller's authorized scope. |
| Payment recording | Validate and process a payment transactionally; never update/delete a posted payment record. |
| Policy search | Accept only the specified criteria combinations and return bounded/paged DTO results in authorized scope. |

Versioned routes (for example an `/api/v1` namespace), exact URI/method shapes, request fields, error envelope, paging defaults, and authentication handshake are proposed contract work—not source requirements—and remain subject to OQ-02, OQ-14, and OQ-15. Proposed wire representations for a contract review are ISO-8601 `YYYY-MM-DD` for `LocalDate`, offset-bearing ISO-8601 timestamps for audit instants, and exact decimal strings for monetary values to avoid binary floating-point loss in browser clients. These are proposals, not a ratified DTO schema. Never expose JPA entities or accept browser-calculated financial totals as authoritative.

## 8. Spring Security architecture

Use Spring Security for configured customer authentication and authorization. Passwords are stored as BCrypt hashes. The security boundary should:

- establish an authenticated principal from the configured credential source;
- derive customer identity from that principal for dashboard, recommendation, and registration operations;
- authorize every policy/payment/search query and mutation server-side;
- reject unauthorized access without disclosing protected customer or payment details;
- keep password hashes, model keys, and database credentials out of DTOs, logs, and source control.

The exact authentication mechanism, session/token choice, CSRF posture, role model for payment/search users, and any privileged-user provisioning remain pending OQ-02. Until then, the architecture makes no assumption that a customer can see or mutate another customer's data. Configure API CORS with explicit, environment-specific frontend origins and only the methods/headers the API needs; handle required browser preflight requests without weakening authentication or authorization for actual requests. Credential settings depend on the OQ-02 authentication choice. CORS is not an authorization mechanism, and allowed-origin values are deployment configuration, not hard-coded policy.

## 9. Spring AI recommendation architecture

```mermaid
sequenceDiagram
  participant UI as React
  participant API as Recommendation Controller
  participant S as Recommendation Service
  participant DB as PostgreSQL
  participant AI as Spring AI Adapter
  participant M as Configured Model
  UI->>API: Preference DTO
  API->>S: Validated request + authenticated customer
  S->>DB: Load active products and existing registrations
  S->>S: Calculate age and filter eligible candidates under approved rules
  S->>AI: Candidate facts + permitted preferences
  AI->>M: Recommendation request
  M-->>AI: Untrusted product references, rationale, suitability
  AI-->>S: Untrusted response
  S->>S: Validate all product references against candidate IDs
  S->>DB: Persist request and accepted items
  S-->>API: Database-backed result DTO or explicit failure
  API-->>UI: Results or actionable error
```

The Java service retrieves active products and existing registrations before model invocation. Candidate construction applies the required active, unregistered, and age-eligibility rules. Since age boundaries/reference date and DOB precedence remain open, do not claim eligibility when it cannot be established. The model may provide rationale and suitability; it cannot invent product facts, decide age eligibility, calculate premium/date values, or register a policy.

Validate model product identifiers against the candidate set before display or persistence. Reject unknown, ineligible, or duplicate product references as specified. If provider failure or invalid output leaves no valid items, return a recommendation failure rather than a success-shaped empty recommendation. Persist request/item metadata against the customer and re-check current product state and eligibility on registration. Provider/model, retries/partial-result handling, and ranking/output rules remain pending OQ-11 through OQ-13.

The latest Spring AI 2.0 line targets Spring Boot 4.x; the official Spring AI 1.1 documentation states support for Boot 3.4.x/3.5.x. Therefore this architecture retains the **Spring AI 1.1 compatibility line** with required Boot 3.5.7. The exact patch release and model/provider must be pinned and build-verified when project dependencies are introduced.

## 10. Transaction and financial-calculation boundaries

### Policy registration

The Policy Service is the only authority for entry-age checks, date logic, totals, policy identifier handling, duplicate checks, and installment schedule generation. It uses `BigDecimal` for money and Java Time for date/age calculations. Persist the policy and its complete generated schedule in one PostgreSQL transaction; validation or persistence failure must not leave a partial policy.

The policy start default, maturity convention, age reference date/boundary, installment count, due-date formula, and rounding/proration are pending OQ-03 through OQ-05. Do not select formulas from illustrative sample records.

### Payment processing

The Payment Service performs authorization, outstanding-amount and payment validation, calculation, and status updates. A successful operation writes a new `premium_payment` row and updates the related installment/payment summary within one transaction. A posted payment row is append-only; do not expose update/delete operations for payment history. Database uniqueness and transaction boundaries supplement service checks.

The 10% late penalty requirement is retained, but its exact basis, timing, repeat behavior, and partial-payment representation remain OQ-06/OQ-07. Multi-installment allocation, retry/idempotency, concurrency/locking, and policy-level status transitions remain OQ-08 through OQ-10. Do not finalize a constraint or algorithm that depends on those unresolved meanings.

## 11. Testing architecture

```mermaid
flowchart TD
  Unit[Service unit tests: deterministic rules and DTO mapping]
  Web[Controller/API tests: validation, HTTP errors, security scope]
  DB[PostgreSQL integration tests: JPA, constraints, transactions]
  UI[React component/form tests: required states and interactions]
  E2E[End-to-end flows: FR-1 through FR-5]
  Unit --> Web --> DB --> E2E
  UI --> E2E
```

Test layers and required behaviors:

- **Service unit tests:** eligibility boundaries once OQ-03 is resolved; discovery without age filtering; calculations only after OQ-04/OQ-05 decisions; candidate-set validation; no success fallback on AI failure.
- **Controller/security tests:** authentication failures, server-derived customer ownership, forbidden cross-customer access, supported search criteria, and explicit error responses. Role-specific payment/search assertions depend on OQ-02.
- **PostgreSQL integration tests:** all seven tables and their declared FKs/unique constraints; atomic policy-plus-schedule writes; atomic payment/installment updates; duplicate/overpayment/concurrent payment handling after OQ-07–OQ-09. Verify the runtime database role and every application persistence path reject updates/deletes of posted payment history.
- **React tests:** login/dashboard/discovery/recommendation/registration/payment/search forms, prefill, client usability validation, loading, empty, success, and error states. Confirm client values do not override backend calculations.
- **End-to-end tests:** customer sign-in and own-data restriction; no-age-filter discovery; eligible recommendation; registration; payment lifecycle; allowed search criteria. Exclude claim flows and claim records.

No testing framework or test-library versions are prescribed by the source; select and pin them with the implementation build. Tests that require an unresolved business rule must remain pending or assert only the already-settled behavior.

## 12. Proposed AWS deployment architecture

AWS deployment is mandatory for this capstone. The user has approved this high-level target in principle; the service and request-path choices remain subject to detailed verification and approval before implementation. This is not authorization to deploy.

```mermaid
flowchart LR
  Amplify[AWS Amplify Hosting: React SPA] -->|HTTPS: serves static SPA assets| Browser[Browser running React SPA]
  Browser -->|Direct HTTPS REST API calls| LB[Elastic Beanstalk API endpoint / load balancer]
  subgraph VPC[Proposed application VPC]
    LB --> App[Elastic Beanstalk Java SE: Spring Boot JAR on Corretto 21]
    App -->|private database connection| RDS[(Amazon RDS for PostgreSQL)]
    Secrets[AWS Secrets Manager] -. runtime secrets .-> App
    App --> CW[Amazon CloudWatch logs and metrics]
  end
  App -->|outbound model request; provider pending| Provider[Configured AI provider]
```

### Proposed component mapping

- **Frontend:** Amplify Hosting serves the React SPA through its managed CDN and supports React single-page applications. Build/deployment branch policy is not specified.
- **Backend:** Elastic Beanstalk Java SE runs the Spring Boot executable JAR. AWS currently lists a Corretto 21 Java SE platform. Environment capacity, load balancing, subnets, instance sizing, and deployment strategy are not fixed.
- **Database:** Amazon RDS for PostgreSQL is the proposed managed relational database. Keep database access private to the application environment; exact VPC, subnet, Multi-AZ, backup, retention, and recovery design remains pending OQ-16.
- **Network/DNS/TLS and CORS:** Amplify Hosting serves the static React SPA; the React application running in the browser calls the Elastic Beanstalk API directly over HTTPS. Configure API CORS for the exact Amplify origin(s) in each environment, with only required methods and headers, and respond to required preflight requests. Credential handling depends on the authentication mechanism still pending OQ-02. CORS is a browser policy, not authentication or authorization; enforce identity and customer-data access on every API request. Keep RDS private and allow database ingress only from the backend environment. Exact origins, domain/DNS, certificate ownership, VPC/subnet topology, and outbound egress rules remain pending OQ-16.
- **Secrets:** AWS Secrets Manager is the proposal for database credentials and any configured model-provider key. The backend runtime role gets least-privilege read access; required missing secrets/configuration must fail startup/readiness rather than silently fall back. Do not place secrets in source, frontend assets, or logs. Rotation schedule and ownership require OQ-16.
- **Observability:** CloudWatch is the proposed destination for application/platform logs, metrics, and alarms. Thresholds, retention, tracing, access, and alert ownership require OQ-16.
- **AI connectivity:** the Spring AI adapter calls a configured provider; provider selection, network egress, regional/data handling, and model credentials remain pending. No Bedrock dependency is assumed.
- **App Runner:** excluded from the proposed baseline because AWS documentation currently states the service is no longer open to new customers.

AWS is not prescribed by the capstone assessment. Region, cost envelope, environment count, domain/TLS, high availability, scaling, backup objectives, recovery targets, log retention, and operational responsibilities are not requirements and must not be represented as settled.

### Proposed release and operating lifecycle

This lifecycle is a deployment proposal, not a CI/CD product selection:

1. Build and test a versioned React bundle and Spring Boot JAR; do not release an artifact that has not passed the applicable automated test layers.
2. Deploy the frontend through the selected Amplify branch/build path and the backend JAR through Elastic Beanstalk. The pipeline vendor, branch policy, and environment count remain undecided.
3. Promote the same versioned artifacts through owner-approved environments. Run health and post-deploy smoke checks for the affected FR flows; do not treat a healthy process check as business-flow verification.
4. On application release failure, redeploy the previous application artifact. Database migration/rollback compatibility is not defined and must be designed before schema changes are deployed.
5. Route platform/application logs and metrics to CloudWatch. Configure useful alarms, access, retention, and alert ownership only after the OQ-16 operational decisions.
6. Before production use, verify that a database backup can be restored and the seven-table data remains consistent. Restore test cadence, retention, RTO/RPO, and operational owner remain pending OQ-16.

## 13. Pending decisions — PRD OQ-01 through OQ-16

These are preserved from the PRD and remain unresolved. They are architecture and implementation dependencies, not implied defaults.

| ID | Pending decision | Architecture affected |
| --- | --- | --- |
| OQ-01 | Whether a customer/product pair remains unique after maturity, lapse, ending, or cancellation. | `customer_policy` uniqueness and discovery/registration |
| OQ-02 | Payment/search roles, cross-customer access, privileged-user provisioning, and authentication/session mechanism. | Spring Security, API authorization, privacy |
| OQ-03 | Inclusive age bounds, age reference date, and backdated start allowance. | Recommendation candidates and registration |
| OQ-04 | Start-date editability and maturity/month-end convention. | Policy/date calculations |
| OQ-05 | Installment count, first due date, divisibility, rounding, and proration. | Schedule schema and registration transaction |
| OQ-06 | Grace-period calendar-month and end-date boundary semantics. | Payment rules and due/grace dates |
| OQ-07 | Penalty one-time/recalculation basis, partial-payment interaction, and paid-balance representation. | Payment algorithm and database checks |
| OQ-08 | Allocation across selected, partial, or overdue installments and transaction-to-installment shape. | Payment DTOs, transaction boundaries, payment history |
| OQ-09 | Retry/idempotency and transaction-reference semantics, including concurrency handling. | API, payment constraints, service concurrency |
| OQ-10 | Policy-level payment statuses/transitions and penalty settlement. | Policy/payment state model and search projections |
| OQ-11 | Recommendation inputs, matching, rank/order/result limits, suitability, and invalid/partial model output handling. | AI prompt/output validation and API |
| OQ-12 | DOB precedence, name/DOB precision, and data visibility per role. | Recommendation and search privacy |
| OQ-13 | Historical recommendation behavior after product deactivation. | Recommendation persistence and UI |
| OQ-14 | Pagination defaults/limits/order and combined filter behavior. | Search API and indexes |
| OQ-15 | Seed-data policy, authoritative clock/timezone, and exact DTO/error contracts. PostgreSQL remains the mandatory DB technology. | Configuration, schema validation, API |
| OQ-16 | Performance/accessibility targets and deployment, availability, retention, recovery, logging/monitoring, and operations targets. | AWS proposal and nonfunctional architecture |

### Additional source inconsistency

The assessment's textual schema and relationship description support `ai_recommendation_request` → `ai_recommendation_item`, but its embedded Figure 1 appears to draw `ai_recommendation_request` → `premium_installment` and `premium_installment` → `ai_recommendation_item`. Those extra links have no corresponding declared foreign keys. The ER diagram above follows the explicit textual FKs; confirm the discrepancy with the assessment owner before treating the image as reconciled.

## 14. Deviations and source reconciliation

- **No PRD functional scope or business rule is changed.** FR-1 through FR-5 remain in scope, and FE-1/claims remain excluded.
- **AWS:** deployment is mandatory for this capstone. The high-level service and request-path proposal has in-principle user approval; detailed AWS architecture verification and deployment-owner approval are still required before implementation. This requirement does not originate in the assessment.
- **Topology:** modular monolith is the user-selected technical architecture, not a new business capability.
- **Spring AI compatibility:** the PRD does not pin Spring AI. The 1.1 compatibility line is recommended because its official documentation supports Spring Boot 3.5; the exact patch/provider remains open.
- **ERD:** the proposed diagram follows explicit textual foreign keys and marks the conflicting assessment figure pending; it does not invent the figure's unsupported links.
- **Input status:** the Product Brief file is labeled `draft` even though the request calls it approved. This architecture leaves the brief unchanged.
- **No application source code, SQL migrations, build files, or AWS infrastructure templates were generated.**

## 15. Technology and AWS references

- [Spring Boot 3.5.7 release](https://github.com/spring-projects/spring-boot/releases/tag/v3.5.7)
- [Spring Boot 3.5 system requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html) — current 3.5 documentation reports Java 17+ through Java 25; Java 21 is compatible.
- [Spring AI 1.1 Getting Started](https://docs.spring.io/spring-ai/reference/1.1/getting-started.html) — supports Spring Boot 3.4.x and 3.5.x.
- [AWS Amplify Hosting](https://docs.aws.amazon.com/amplify/latest/userguide/welcome.html) — supports React SPAs and CDN hosting.
- [Elastic Beanstalk Java SE](https://docs.aws.amazon.com/elasticbeanstalk/latest/dg/java-se-platform.html) and [supported platforms](https://docs.aws.amazon.com/elasticbeanstalk/latest/platforms/platforms-supported.html) — JAR deployment and Corretto 21 platform.
- [Amazon RDS](https://docs.aws.amazon.com/AmazonRDS/latest/UserGuide/Welcome.html) — managed PostgreSQL option.
- [AWS Secrets Manager](https://docs.aws.amazon.com/secretsmanager/latest/userguide/intro.html) — application/database credentials and API keys.
- [Amazon CloudWatch](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/WhatIsCloudWatch.html) — logs, metrics, dashboards, and alarms.
- [AWS App Runner availability](https://docs.aws.amazon.com/apprunner/latest/dg/what-is-apprunner.html) — no longer open to new customers.

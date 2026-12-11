---
title: "HealthDekho Product Requirements Document"
status: final
created: 2026-11-24
updated: 2026-11-24
---

# HealthDekho Product Requirements Document

## 1. Purpose, vision and objectives

This PRD defines the current capstone implementation for HealthDekho, an insurance service provider replacing fragmented manual customer, policy, premium, discovery and search processes with a centralized web application. It is intended for assessment, implementation planning, design and testing. Final document status does not mean unconditional implementation approval: authorization, eligibility and payment decisions in section 11 block affected work and acceptance. The [original assessment](../../../../docs/source/HealthDekho-Capstone-Requirements.docx) is authoritative; the [approved product brief](../../briefs/brief-HealthDekho-2026-11-24/brief.md) supplies approved context. Specific user instructions in this PRD clarify the discovery, registration and recommendation boundaries. If an interpretation conflicts with the assessment, resolve it with the business owner before implementation.

Objectives are to give customers a secure view of their policies and available products; support database-grounded recommendations and controlled registration; record and monitor premium obligations and payments; and enable authorized policy search. Completion is demonstrated by satisfying the source-mapped acceptance criteria, including negative paths. Numerical adoption, performance and business-outcome targets are not specified and require agreement rather than invention.

### Scope and non-goals

- **Current scope:** FR-1 through FR-5, their cross-cutting authentication, persistence, API, validation and UI requirements, and the seven current-scope tables in section 7.
- **Explicitly excluded:** AI-assisted claim assessment (the assessment's future enhancement FE-1), its three claim tables and related sample records. The future specification also does not require actual document upload, storage or content analysis.
- Payment-gateway charging, customer self-registration, password reset, product administration, notifications, migration and production operations are not defined as current-scope capabilities. Recording a payment must not be presented as proof of external payment-gateway settlement.

## 2. Users, roles and glossary

| Persona / stakeholder | Need and permissions |
|---|---|
| Authenticated customer | Sign in, see their own dashboard, discover products, request recommendations and register a policy. Customer-specific dashboard information is limited to that customer. |
| Payment and search user | Find policies and manage or inspect premiums. The assessment calls this actor a user but does not define whether it is the customer, an operations user or both, or grant cross-customer access. Do not infer a privileged role. See OQ-02. |
| HealthDekho business owner | Owns business rules, approves resolution of open questions and provides product and credential data; not an invented application role. |
| Capstone implementation and assessment team | Implements and verifies the specified behavior. |

**Product:** an insurance offering in the product master. **Policy:** a customer's registered instance of a product, with a unique policy identifier. **Installment:** a scheduled premium obligation for a policy. **Payment:** a recorded payment against an installment, including any applicable penalty. **Outstanding:** the amount remaining under the applicable, as-yet-unresolved allocation and penalty rules. **Recommendation:** an advisory, AI-generated suggestion tied to a database product; it is not approval or registration. **Eligible product:** one satisfying the relevant active, duplicate and entry-age checks when eligibility can be established. **Grace period:** the specified one-month period after the installment due date, with boundary details pending.

## 3. Functional requirements, user stories and acceptance criteria

Each story is in current scope. An acceptance criterion referencing an open rule cannot be signed off until its named decision is resolved; tests must not silently choose a business rule. Unless explicitly stated otherwise, success and failure apply to authorized requests and backend checks remain authoritative.

### FR-1: Customer dashboard, policy discovery and registration entry

**US-01 — Customer sign-in.** As a customer, I want to sign in so I can use my personal dashboard.
- **AC-01:** Given configured valid customer credentials, sign-in authenticates with Spring Security and opens the customer dashboard.
- **AC-02:** Given invalid credentials, the login view displays an error and does not open the authenticated dashboard.
- **AC-03:** An unauthenticated request cannot obtain customer-specific dashboard information; an authenticated customer cannot obtain another customer's dashboard data.

**US-02 — View registered policies.** As a customer, I want to see all my registered policies.
- **AC-04:** The dashboard returns only policies belonging to the authenticated customer and shows Policy Identifier, Policy Name, Policy Type, Policy Term, Policy Start Date, Policy Maturity Date, Premium Frequency, Premium Amount, Sum Insured and Policy Status.
- **AC-05:** When no policies exist for that customer, the dashboard displays an appropriate empty state.

**US-03 — Discover available products.** As a customer, I want to see active products I have not registered for.
- **AC-06:** The product list includes **all active products not already registered by the customer**, including products outside the customer's entry-age range; no age filter is applied to discovery.
- **AC-07:** Inactive products and already-registered products are excluded under the assessment's customer/product uniqueness constraint; the treatment of ended policies is subject to OQ-01.
- **AC-08:** Each listed row shows Product Code, Policy Name, Policy Type, Policy Term, Sum Insured, Premium Frequency, Premium Amount and a Register action; an empty result is communicated.

**US-04 — Start registration from discovery.** As a customer, I want to register for a listed product.
- **AC-09:** Selecting Register opens the registration form pre-populated with the selected product; this action alone does not create a policy.
- **AC-10:** The registration submission rechecks relevant server-side rules rather than treating visibility in discovery as eligibility.

### FR-2: AI insurance recommendation

**US-05 — Supply recommendation preferences.** As a customer, I want recommendations tailored to information I supply.
- **AC-11:** The dashboard offers recommendations and accepts one or more of Date of Birth, Insurance Goals and Preferences, Preferred Policy Term and Insurance Type where applicable.
- **AC-12:** The backend calculates age using Java Time, retrieves active products and the customer's registered policies, and excludes already-availed products before recommendation. DOB conflict and age reference date are governed by OQ-03 and OQ-12.

**US-06 — Receive grounded recommendations.** As a customer, I want suggestions only for products for which I am eligible.
- **AC-13:** Spring AI uses a configured model and only database-retrieved products satisfying the active, unregistered and applicable minimum/maximum entry-age checks may be returned as recommendations; product facts are sourced from the database, not invented by the model.
- **AC-14:** The Java backend validates model output against the candidate set before display or persistence; unknown, ineligible or duplicate product references are not accepted as valid recommendations. If eligibility cannot be established, the system does not present an unverified product as eligible.
- **AC-15:** For each accepted recommendation, show Product Code, Policy Name, Policy Type, Policy Term, Sum Insured, Premium Frequency, Premium Amount, Recommendation Reason, Suitability and a Register action.
- **AC-16:** When there are no eligible candidates, the UI communicates that none are available; it does not invent a recommendation.

**US-07 — Use and retain recommendations.** As a customer, I want to start registration from a recommendation and have recommendations recorded.
- **AC-17:** A generated recommendation request and its accepted product items are persisted against the customer, including model/prompt metadata, rank, reason, suitability and selection-for-registration information where applicable.
- **AC-18:** Register on a recommendation opens the selected product in the pre-populated registration form; submission rechecks active status, duplicate registration and entry age against current data.
- **AC-19:** Model/provider failure or invalid model output is surfaced to the customer as a recommendation failure without claiming successful generation, fabricating products or creating a policy. If no valid item remains from model output, report the failure rather than a successful recommendation.

### FR-3: Insurance policy registration

**US-08 — Review pre-populated registration.** As a customer, I want to review the customer and product details for my selected product.
- **AC-20:** The form displays Customer Name, Date of Birth and Contact Information from the logged-in customer's profile, and Policy Type, Policy Name, Policy Term, Premium Payment Frequency, Premium Amount and Sum Insured from the selected product.
- **AC-21:** Policy Start Date defaults to the current date; Policy Maturity Date and Total Premium Payable are calculated from the policy term and premium/frequency/term respectively. Editability and calculation conventions remain OQ-04 and OQ-05.

**US-09 — Validate eligibility and policy details.** As a customer, I want invalid or ineligible registrations prevented.
- **AC-22:** The backend validates mandatory fields, rejects a future Date of Birth, requires positive premium, sum insured and term, and checks logical consistency of start and maturity dates.
- **AC-23:** Registration enforces both the selected product's minimum and maximum entry ages. Out-of-range customers cannot register, even if discovery showed the product; exact boundary and reference-date treatment remains OQ-03.
- **AC-24:** Registration rejects a duplicate customer/product combination and a product that is no longer active; it identifies validation or business-rule failures without creating a policy or installments.

**US-10 — Register a policy.** As a customer, I want a completed registration with a payment schedule.
- **AC-25:** The backend generates a unique policy identifier, calculates total premium payable and creates the policy and its installment schedule using approved conventions, persisting both in PostgreSQL as one transaction.
- **AC-26:** On success the UI shows confirmation and the unique policy identifier; after a database failure it shows an error and no partial policy/schedule is committed.
- **AC-27:** Financial calculations and business validation are performed by Java services, not by AI or client-supplied calculated totals; amounts use BigDecimal.

### FR-4: Insurance premium payment management

**US-11 — Find a policy for payment.** As an authorized payment user, I want to locate a policy by its unique identifier.
- **AC-28:** A permitted lookup shows Policy Identifier, Customer Name, Policy Name, Policy Term, Policy Start Date, Policy Maturity Date, Total Premium Payable, Total Premium Paid and Total Remaining Premium Amount.
- **AC-29:** An unknown policy identifier produces a clear no-match response; access to a policy outside the user's authorization is denied without exposing its customer or payment details.

**US-12 — Inspect premium installments.** As an authorized payment user, I want to see the premium schedule and select eligible installments.
- **AC-30:** The installment table shows Installment Number, Premium Amount, Due Date, Grace Period End Date, Payment Status and Payment Selection.
- **AC-31:** Installment status supports PAID, PENDING, PARTIALLY_PAID and OVERDUE; one or multiple eligible pending installments can be selected. Selection/payment treatment of partially paid and overdue installments requires OQ-08.

**US-13 — Record premium payment.** As an authorized payment user, I want payments recorded and balances updated.
- **AC-32:** For an accepted payment, record amount, payment date and transaction details; update the affected installment status and outstanding amount, and retain an immutable payment transaction history. A posted payment record cannot be altered or deleted.
- **AC-33:** The backend rejects a duplicate payment against an installment and any amount above the applicable outstanding amount; a fully paid installment cannot be paid again. Partial payments are supported wherever applicable, subject to OQ-07 and OQ-08.
- **AC-34:** Apply a 10% penalty on outstanding premium when payment occurs after the one-month grace period; boundary, basis and repeat application require OQ-06 and OQ-07.
- **AC-35:** A policy is fully paid only when every applicable installment is paid. Allocation, policy-level status and penalty settlement are subject to OQ-08 and OQ-10.
- **AC-36:** Payment records and related installment/balance changes commit atomically; validation, concurrency or persistence failures do not leave partial updates or report success. Retry and transaction-reference semantics require OQ-09.

### FR-5: Customer insurance policy search

**US-14 — Search for policies.** As an authorized search user, I want to search using supported criteria.
- **AC-37:** The form provides Customer Name, Policy Identifier and Date of Birth; permitted criteria are Policy Identifier alone, Customer Name alone, or Policy Identifier plus Date of Birth.
- **AC-38:** Missing or unsupported combinations, including Date of Birth alone, are rejected with a clear validation message; matching precision and other combination behavior require OQ-12 and OQ-14.
- **AC-39:** The backend uses Spring Data JPA queries, applies the caller's authorized data scope, and supports pagination or bounded retrieval where appropriate.

**US-15 — Inspect matching policies.** As an authorized search user, I want to see policy and payment information for matching records.
- **AC-40:** Results show Policy Identifier, Customer Name, Date of Birth, Policy Name, Policy Type, Policy Start Date, Policy Maturity Date, Total Premium Payable, Premium Payment Status, Total Premium Paid and Remaining Premium.
- **AC-41:** All matching records within the caller's authorized scope are accessible, subject to pagination or bounded retrieval; when no authorized match exists, the UI displays a no-match message.

## 4. Business rules and validation

| ID | Rule and decision boundary |
|---|---|
| BR-01 | Discovery is active and not already registered, **without age filtering**. Registration must separately enforce both product age bounds; do not mistake discovery for eligibility. |
| BR-02 | Customer/product uniqueness is required by the source schema, including `UNIQUE(customer_id, product_id)`. Whether ended policies permit a later registration conflicts with the practical effect of that constraint and requires OQ-01 before changing it. |
| BR-03 | Registration requires mandatory fields, a non-future DOB, positive premium/sum insured/term, a valid date sequence and a unique policy identifier. Entry-age boundary inclusivity, effective date and backdating remain open (OQ-03). |
| BR-04 | Start date defaults to current date. Maturity date, total premium and installment schedule derive from term, premium and frequency using deterministic backend calculations; exact conventions remain OQ-04 and OQ-05. No example date or payment is normative. |
| BR-05 | Apply 10% to outstanding premium after a one-month grace period, prohibit duplicate payments and overpayment, permit partial payments where applicable, and mark a policy fully paid only when all applicable installments are paid. Define calendar boundaries, penalty basis, allocation and transitions before implementation (OQ-06–OQ-10). |
| BR-06 | AI is advisory: recommendations must be active, unregistered, age-eligible database products. The backend checks output against its candidate set and revalidates registration. Matching, ordering, limits, DOB conflict and selection handling remain OQ-11–OQ-13. |
| BR-07 | Only the specified FR-5 search combinations are supported; authorization and name/DOB matching precision remain OQ-02 and OQ-12. |

## 5. Authentication and authorization

- Use Spring Security to authenticate configured customer credentials; store credential hashes securely, with BCrypt replacing sample password placeholders. Never expose password hashes or credential secrets to the frontend.
- Restrict customer dashboard, registration and recommendation data and operations to the authenticated customer's identity; do not rely on a customer ID supplied by the browser for authorization.
- Require authorization for payment and search operations and apply it server-side to every retrieved or modified policy and related data. OQ-02 blocks final role design and cross-customer access; do not assume that authentication grants unrestricted search or payment access.
- Reject unauthorized operations without disclosing protected policy, customer or payment details. The precise authentication/session mechanism and privileged-user provisioning are not specified.

## 6. Required platform, APIs and frontend interaction

- **Mandatory technology:** Java 21; Spring Boot 3.5.7; Spring Web, Spring Security, Spring Data JPA and Spring AI; PostgreSQL; React.js and Axios.
- Use a layered Controller, Service, Repository, Entity/DTO and AI Integration design. Services own business logic; use DTOs between frontend and backend and do not expose JPA entities through REST.
- Provide REST interactions for login, customer dashboard and available products, recommendations, registration, policy lookup, payment and search. Define concrete paths and request/response/error contracts during design; they are not specified by the source.
- Use immutable Java record request/response DTOs where specified; Java Time/LocalDate for dates and age, YearMonth where appropriate for payment periods, BigDecimal for money, Optional for single-record lookups, Stream/collection operations for filtering and mapping, switch expressions or pattern matching where appropriate for status handling, and `instanceof` pattern matching wherever appropriate. For policy search, use Stream-based entity-to-DTO transformation and `Collectors.groupingBy()` or another suitable collector. Use Bean Validation, appropriate exception handling and HTTP status codes.
- React uses functional components and Hooks, forms and validation, Axios for REST, tables, search/filter interactions, loading indicators, success messages and error handling. Client validation helps usability but cannot replace backend authorization, validation or calculations.
- Configure environments and model/provider credentials securely. A configured AI provider and a PostgreSQL database are dependencies; avoid putting credentials into source code.

## 7. Database and data integrity requirements

PostgreSQL is the intended system of record [ASSUMPTION: confirmation requested in OQ-15]. Keep product master data separate from policy transactions; normalize relationships; use primary, foreign-key and unique constraints and appropriate indexes. Use UUID or BIGINT consistently for identifiers, `NUMERIC(19,2)` for money, `DATE` for dates and `TIMESTAMP WITH TIME ZONE` for audit timestamps. Apply Spring Data JPA and transactions to related writes.

Exactly the following **seven current-scope logical tables** are specified; future claim tables are excluded.

| Table | Required fields and constraints |
|---|---|
| `customer` | `customer_id` PK, unique email, `password_hash`, full name, DOB, phone, status, created/updated timestamps. DOB not in the future; index status. |
| `insurance_product` | `product_id` PK, unique product code, policy name/type, term in months, premium frequency/amount, sum insured, minimum/maximum entry age, active. Premium and sum insured positive; index active. |
| `customer_policy` | `policy_id` PK, unique policy number, customer/product FKs, start/maturity dates, frequency, premium amount, sum insured, total payable, status, creation timestamp; unique customer/product; index customer and status. |
| `premium_installment` | Installment ID PK, policy FK, installment number, due date, grace-period end date, scheduled amount, paid amount, payment status; unique policy/installment number. Paid amount is between zero and scheduled amount plus applicable penalty; OQ-07 defines penalty representation. |
| `premium_payment` | Immutable payment transaction history: payment ID PK, installment FK, unique transaction reference, payment date, amount paid, penalty amount, method, created timestamp; amount positive; index installment and payment date. OQ-09 addresses references when multiple installments are selected. |
| `ai_recommendation_request` | Request ID PK, customer FK, goals, preferred term/type, calculated age, model name/version, prompt version and request time; index customer and request time. |
| `ai_recommendation_item` | Item ID PK, request/product FKs, rank, reason, suitability and selected-for-registration flag; unique request/product. Referenced product exists and is active at generation. |

One customer has many policies and recommendation requests; a policy has many installments; an installment has many payments; a request has many recommendation items; policies and recommendation items refer to products. Protect uniqueness and relational integrity against concurrent requests at the database as well as in services. Resolve source naming variations for recommendation IDs in design without changing their meaning. Source sample records are illustrative; whether and how to seed is OQ-15.

## 8. Spring AI, errors and edge cases

- The backend fetches current active products and the customer's existing registrations, applies eligibility checks, and passes the resulting candidate information plus permitted preference context to Spring AI. Model suggestions are constrained and validated against that candidate set; it may provide reasons and suitability but cannot invent product facts or make the final eligibility, financial or registration decision.
- If an entry-age decision cannot be made from reliable data under approved rules, do not assert eligibility; surface the unresolved input or failure. The interaction of provided DOB and profile DOB requires OQ-12, and does not justify silently replacing one with the other.
- If the provider times out, is unavailable or returns malformed, unknown, ineligible or otherwise unusable results, show an actionable failure; no policy is registered and no fabricated recommendation is shown. Accepted items must be persisted only as valid items. Whether to retry, return partial valid results, and deduplicate model output needs OQ-11.
- Recheck product status, duplicate registration and eligibility on registration submission to handle stale discovery/recommendation data. A product deactivated after recommendation cannot be newly registered; historical recommendation handling remains OQ-13.
- On validation failure, identify the problem without committing state. On database failure, return an appropriate error and roll back related writes. On missing policy, empty products, empty recommendations or no search matches, provide the applicable no-match/empty state. Avoid exposing sensitive errors or treating a failure as success.
- Reject future DOB, invalid dates, nonpositive financial values, duplicate registrations, already-paid installments, overpayments and unauthorized access; unresolved partial-payment, penalty and concurrency rules must not be filled in by the model or the frontend.

## 9. Non-functional requirements and verification

| ID | Requirement / verification |
|---|---|
| NFR-01 Security and privacy | Verify authentication, secure password hashing, server-side ownership/authorization, and absence of protected data in unauthorized responses. The business owner must approve FR-4/FR-5 access boundaries before release. |
| NFR-02 Integrity and consistency | Verify foreign-key/unique/check constraints, immutable posted payment history and transaction rollback for policy plus schedule and payment plus balances; test concurrent duplicate attempts and overpayment rejection. |
| NFR-03 Financial precision | Verify deterministic Java BigDecimal calculations against business-approved frequency, rounding, grace and penalty examples; these examples and conventions remain open. |
| NFR-04 AI safety and traceability | Verify candidate-set validation, no ineligible or invented recommendations, persisted customer-linked recommendation and model/prompt metadata, and explicit failure reporting. |
| NFR-05 Usability | Verify the specified form/table fields, loading indicators, empty states, success and error messages and navigation for each source flow. Accessibility standard and measurable thresholds are not specified. |
| NFR-06 Query efficiency | Use indexed constraints and Spring Data JPA queries; support pagination or bounded retrieval where appropriate. Numerical latency, capacity and page-size targets are not specified. |
| NFR-07 Maintainability | Verify the prescribed layers, DTO boundaries, environment-specific configuration, Java idioms and relevant automated tests. Deployment, availability, backup/restore, retention, observability and recovery targets require owner agreement. |

**Outcome measures:** successful end-to-end execution of the five specified flows and rejection of the negative cases in section 3 are assessment measures, not invented production KPIs. Countermeasure: successful payment counts must not conceal duplicate, unauthorized or overpaid transactions; recommendation counts must not reward ineligible suggestions.

## 10. Requirements traceability matrix

The assessment's section references are source anchors; the stories and cross-cutting sections together cover the original current-scope requirements. The separate future enhancement is preserved as an explicit exclusion, not implemented.

| Source requirement | PRD coverage | Verification / disposition |
|---|---|---|
| Assessment §3 FR-1 A: customer login, security and dashboard | US-01; §5–6 | AC-01–03 |
| §3 FR-1 B: registered policy list and fields | US-02 | AC-04–05 |
| §3 FR-1 C: active, unregistered product list, fields and registration action | US-03–04; BR-01 | AC-06–10; no age filter per user clarification |
| §3 FR-2 D: recommendation input, age, database candidates and model | US-05–06; §8 | AC-11–16; age eligibility additionally required by user |
| §3 FR-2 E: recommendation fields, registration and persistence | US-06–07; §7–8 | AC-15, AC-17–19 |
| §3 FR-3 A: pre-populated registration and calculations | US-08; BR-04 | AC-20–21, AC-27 |
| §3 FR-3 B: mandatory, age, date and value validation; duplicates | US-09; BR-02–03 | AC-22–24 |
| §3 FR-3 C: unique identifier, schedule, persistence, confirmation and failures | US-10; §7 | AC-25–27 |
| §3 FR-4 A–B: policy lookup, balances and installments | US-11–12 | AC-28–31 |
| §3 FR-4 C–D: payment, partials, 10% penalty, balances and history | US-13; BR-05 | AC-32–36; OQ-06–10 |
| §3 FR-5 A–D: criteria, result fields, validation, queries and no match | US-14–15 | AC-37–41 |
| Assessment §§1–2 and §3 Java/frontend expectations | §5–6; NFR-07 | Stack, architecture, DTOs, Java Time, BigDecimal, Optional, Streams/collectors, `instanceof` pattern matching and UI requirements |
| Assessment §5.1–5.3: database principles, seven tables, relationships and constraints | §7; NFR-02–03; AC-32 | Schema, relational and immutable-payment-history verification |
| Assessment §5.5: illustrative seed data and password placeholders | §5, §7; OQ-15 | Examples are not business rules; BCrypt required for credentials |
| Assessment §4 FE-1 and §5.4–5.5.8: future claim enhancement, tables and samples | §1 scope | Explicitly excluded from current implementation per assessment and user |
| Approved brief: objectives, context and known ambiguities | §1–2, §4–10, §11 | Context retained; conflicts and open rules surfaced |

## 11. Unresolved decisions and assumptions

These are not new rules. **Owner for all:** HealthDekho business owner, with security/technical input where applicable. **Revisit:** before implementing or accepting the affected behavior; authorization, age eligibility, premium calculations and payment semantics are implementation/acceptance blockers. Unresolved items prevent unconditional sign-off of the affected criteria, not documentation of the source requirements.

| ID | Decision needed | Affected behavior |
|---|---|---|
| OQ-01 | Does a customer/product pair remain unique after a policy matures, ends, lapses or is cancelled, or can it be registered again? The source's unconditional unique constraint currently prevents re-registration. | AC-07, AC-12, AC-18, AC-24; database |
| OQ-02 | Which roles can search, view and pay policies, and when may they access another customer's data? How are any privileged users provisioned? | FR-4, FR-5, §5 |
| OQ-03 | Are age limits inclusive? Is age measured at registration or policy start? Are backdated starts allowed? | AC-12–14, AC-23 |
| OQ-04 | Is policy start date editable? What month-addition and maturity-date convention applies, including month-end cases? | AC-21–22, AC-25 |
| OQ-05 | How do payment frequency and term determine installment count, first due date, divisibility, rounding and any proration? | AC-21, AC-25, AC-30 |
| OQ-06 | How is one calendar month calculated, including month ends, timezone/time of day and payment on the grace-end date? | AC-30, AC-34 |
| OQ-07 | Is the 10% penalty one-time or recalculated, what precisely is the outstanding basis, how do partial payments affect it, and is it included in the installment's paid balance? | AC-32–35; installment constraints |
| OQ-08 | How are amounts allocated across selected installments, including partially paid and overdue installments, and can one transaction cover multiple installments? | AC-31–35 |
| OQ-09 | What are payment retry/idempotency semantics and how does one transaction reference relate to multiple selected installments given its unique constraint? | AC-33, AC-36; payment table |
| OQ-10 | Which policy-level payment statuses and transitions apply, including late payment and penalty settlement? | AC-35, AC-40 |
| OQ-11 | Which input combinations and matching semantics, result limits, suitability values and ordering apply? How should omitted, duplicate or partially invalid model items and retry/partial results be handled? | AC-11, AC-14–19 |
| OQ-12 | Which DOB is authoritative if input conflicts with the stored profile? How precise are name and DOB matching, and which result fields may each authorized role see? | AC-11–14, AC-37–41 |
| OQ-13 | How should historical recommendation items be displayed or retained if a product is deactivated after generation? Registration must still revalidate active status. | AC-17–18; §8 |
| OQ-14 | What pagination limits, defaults and ordering apply, and how should unsupported combined filters be handled? The three stated search combinations remain mandatory. | AC-37–41 |
| OQ-15 | Confirm PostgreSQL as system of record, whether illustrative seed data may be used, authoritative clock/timezone and the agreed DTO/error contracts. | §6–7; date-sensitive flows |
| OQ-16 | Define measurable performance, accessibility, availability, retention, recovery and operational targets if needed beyond this assessment. | §9 |

**Assumptions index:** The only explicitly tagged assumption is PostgreSQL as system of record (§7, OQ-15). The brief also proposes, but does not settle, profile DOB precedence (OQ-12), use of illustrative seed data (OQ-15), and advisory recommendations with registration rechecks; the latter rechecks are explicitly required here as a safety and integrity constraint, not a resolution of the remaining age and deactivation questions.

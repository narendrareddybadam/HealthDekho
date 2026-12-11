---
status: draft
stepsCompleted: [1, 2, 3]
inputDocuments:
  - docs/source/HealthDekho-Capstone-Requirements.docx
  - _bmad-output/planning-artifacts/briefs/brief-HealthDekho-2026-11-24/brief.md
  - _bmad-output/planning-artifacts/prds/prd-HealthDekho-2026-11-24/prd.md
  - _bmad-output/planning-artifacts/architecture/architecture-HealthDekho-2026-11-25/ARCHITECTURE-SPINE.md
  - _bmad-output/planning-artifacts/architecture/architecture-HealthDekho-2026-11-25/ARCHITECTURE-DESIGN.md
---

# HealthDekho - Epic Breakdown

## Overview

This draft records the user-approved requirements inventory, epic structure, and story set for the HealthDekho current-scope implementation. It uses only the five source documents listed in `inputDocuments`. Final validation found implementation-readiness gates open under OQ-01–OQ-16 and the assessment ERD discrepancy; no unresolved business rule has been closed. AWS deployment is a mandatory capstone deliverable; OQ-16 does not block the basic deployment.

## Requirements Inventory

### Functional Requirements

- **FR-1 — Customer dashboard, policy discovery, and registration entry:** Authenticate configured customers and restrict dashboard data to the authenticated customer. Display their policies and active products not already registered, with the specified fields and empty states. Discovery must not age-filter products. Allow registration entry from discovery with product details pre-populated; revalidate on submission.
- **FR-2 — AI insurance recommendation:** Accept one or more applicable customer inputs (DOB, goals/preferences, preferred term, insurance type); calculate age using Java Time; form candidates from active, unregistered database products that meet applicable entry-age rules; use Spring AI for advisory explanations/suitability only; validate model references against candidates, persist accepted request/items and model/prompt metadata, and surface provider or unusable-output failures without fabricating a recommendation or registering a policy.
- **FR-3 — Insurance policy registration:** Pre-populate customer and product details; default the start date to the current date; validate mandatory fields, DOB, eligibility, positive values and date consistency; generate a unique policy identifier; calculate dates, totals and installment schedule using approved conventions; atomically persist policy and installments in PostgreSQL; show confirmation or explicit failure.
- **FR-4 — Insurance premium payment management:** Find and display a policy and its installments for an authorized user; support eligible installment selection and applicable partial/full payments; retain immutable payment history; reject duplicate and excessive payments; apply the required 10% late penalty after the one-month grace period; update balances/status transactionally. Allocation, penalty boundaries, idempotency/concurrency, and some status semantics remain governed by OQ-06–OQ-10.
- **FR-5 — Customer insurance policy search:** Support only policy identifier, customer name, or policy identifier plus DOB; validate criteria; apply caller authorization; use Spring Data JPA; return all authorized matching policy/payment fields with no-match handling and bounded/paginated retrieval where appropriate.

### NonFunctional Requirements

- **NFR-01 — Security and privacy:** Authenticate securely, hash credentials with BCrypt, enforce server-side ownership/authorization, and prevent unauthorized responses from exposing protected data. Final payment/search access boundaries depend on OQ-02.
- **NFR-02 — Integrity and consistency:** Enforce relational constraints and immutable posted-payment history; verify atomic policy/schedule and payment/balance transactions, rollback, and concurrency controls. Rule-dependent checks await OQ-01 and OQ-06–OQ-10.
- **NFR-03 — Financial precision:** Use deterministic Java `BigDecimal` calculations and verify against business-approved frequency, rounding, grace and penalty examples; the conventions remain open.
- **NFR-04 — AI safety and traceability:** Restrict recommendations to validated database candidates, persist customer-linked request/item and model/prompt metadata, and report failures explicitly.
- **NFR-05 — Usability:** Provide specified forms/tables, loading indicators, empty states, success/error messages and navigation. Accessibility standards and measurable thresholds are not set.
- **NFR-06 — Query efficiency:** Use indexed constraints and Spring Data JPA queries, with pagination or bounded retrieval where appropriate. Numerical latency, capacity and page-size targets are not set.
- **NFR-07 — Maintainability:** Preserve prescribed architecture layers, DTO boundaries, environment-specific configuration, Java idioms and relevant automated tests. AWS deployment is mandatory; AWS service selection and architecture details require verification. Measurable deployment/operations targets remain under OQ-16 and do not block the basic deployment.

### Additional Requirements

#### Scope and exclusions

- Current scope is FR-1 through FR-5 and the seven current-scope logical tables below.
- Explicitly exclude FE-1, all claim-related functionality, claim tables and claim sample data. Do not add claim capabilities or tables.
- Payment-gateway charging, customer self-registration, password reset, product administration, notifications and migration are not defined current-scope capabilities. Production operating targets remain open under OQ-16; this does not remove the mandatory AWS deployment deliverable.
- Examples and sample records are illustrative, not normative business rules.

#### Mandatory AWS deployment deliverable

- Deploying the HealthDekho application to AWS is mandatory for the capstone submission. This is a project deliverable in addition to FR-1 through FR-5, not a new functional requirement number.
- AWS service selection and deployment architecture details currently documented elsewhere are not treated as verified by this requirement. Verify those choices before environment-specific configuration or deployment; do not assume or add services/configuration in this breakdown.
- A cross-cutting deployment milestone with verifiable acceptance criteria is defined in the Epic List as DEP-1; documenting the milestone does not mean deployment is complete.
- OQ-16 remains open for measurable performance, accessibility, availability, backup, recovery, retention and operational targets. These targets do not block the basic requirement to deploy to AWS.

#### Required stack and architecture

- Preserve Java 21; Spring Boot 3.5.7; Spring Web, Spring Security, Spring Data JPA, Bean Validation and Spring AI; React functional components/hooks and Axios; PostgreSQL.
- Spring AI remains on the 1.1 compatibility line for Spring Boot 3.5. Exact Spring AI patch, provider and model remain open.
- Use one deployable modular monolith with explicit Controller → Service → Repository/Entity boundaries, DTOs at REST boundaries, and AI integration callable by recommendation service only.
- Services own authorization, validation, business/date/financial calculations and transactions. Use Java Time for dates, `BigDecimal` for money, and never trust frontend or AI calculations as authoritative.
- The database has exactly these seven logical tables: `customer`, `insurance_product`, `customer_policy`, `premium_installment`, `premium_payment`, `ai_recommendation_request`, and `ai_recommendation_item`. Use BIGINT consistently for primary/foreign keys as selected in the architecture.
- Preserve database relationships, uniqueness and constraints described by the PRD/architecture, while leaving any constraint whose meaning depends on an OQ unresolved. Posted `premium_payment` history is append-only; runtime persistence must not update/delete those rows.
- Discovery returns active products not already registered and applies no age filter. Registration and recommendation eligibility checks remain distinct; recommendations are advisory and database-grounded.
- Concrete REST paths, request/response/error shapes, paging defaults and exposure of internal IDs are not fixed until OQ-02, OQ-14 and OQ-15 are resolved.
- Test service rules, API validation/authorization, PostgreSQL integrity and rollback, React states, AI candidate validation, payment immutability and end-to-end FR-1–FR-5 flows. Do not invent tests for unsettled business rules.
- AWS deployment is mandatory. The AWS service layout and configuration details described in the architecture are unverified and must be checked before use; this breakdown does not select or add AWS services. OQ-16 governs measurable operational targets, not whether basic AWS deployment proceeds.
- The assessment ERD image appears inconsistent with its textual foreign-key relationships for recommendation records. Do not invent the additional diagrammed links; retain the discrepancy for owner confirmation.

#### Unresolved business-owner decisions — preserve without resolution

All questions below remain open. Stories that depend on an answer must explicitly cite the relevant OQ and be marked blocked for implementation/acceptance until resolved; stories must not choose defaults.

- **OQ-01:** Does a customer/product pair remain unique after a policy matures, ends, lapses or is cancelled, or can it be registered again?
- **OQ-02:** Which roles can search, view and pay policies; when may they access another customer's data; how are privileged users provisioned; and what authentication/session mechanism applies?
- **OQ-03:** Are age limits inclusive; is age measured at registration or policy start; are backdated starts allowed?
- **OQ-04:** Is policy start date editable; what month-addition and maturity-date convention applies, including month-end cases?
- **OQ-05:** How do payment frequency and term determine installment count, first due date, divisibility, rounding and proration?
- **OQ-06:** How is one calendar month calculated, including month ends, timezone/time of day and payment on the grace-end date?
- **OQ-07:** Is the 10% penalty one-time or recalculated; what is the outstanding basis; how do partial payments affect it; is it included in the installment paid balance?
- **OQ-08:** How are amounts allocated across selected installments, including partially paid and overdue installments; can one transaction cover multiple installments?
- **OQ-09:** What are payment retry/idempotency semantics; how does one transaction reference relate to multiple selected installments given its unique constraint; what concurrency behavior applies?
- **OQ-10:** Which policy-level payment statuses and transitions apply, including late payment and penalty settlement?
- **OQ-11:** Which recommendation input combinations, matching semantics, result limits, suitability values and ordering apply; how are omitted, duplicate, partially invalid model items and retry/partial results handled?
- **OQ-12:** Which DOB is authoritative if input conflicts with the stored profile; how precise are name/DOB matches; which result fields may each authorized role see?
- **OQ-13:** How are historical recommendation items displayed or retained if a product is deactivated after generation? Registration must still revalidate active status.
- **OQ-14:** What pagination limits, defaults and ordering apply; how are unsupported combined filters handled? The three stated search combinations remain mandatory.
- **OQ-15:** Confirm PostgreSQL as system of record, whether illustrative seed data may be used, authoritative clock/timezone, and agreed DTO/error contracts.
- **OQ-16:** Define measurable performance, accessibility, availability, backup, recovery, retention and operational targets if needed beyond the assessment. This remains open and does not block the basic mandatory AWS deployment.

#### Implementation-readiness partition

- **Potentially implementable without deciding an OQ:** repository/module and layer scaffolding; DTO/service/repository patterns; non-business UI shells and shared loading/error states; tests for settled invariants; isolated behavior explicitly settled by FR/architecture (for example discovery has no age filter, AI cannot invent product facts, and payment history is append-only); and DEP-1's mandatory basic AWS deployment once its service selection and architecture details have been verified. OQ-16 targets are not a prerequisite for basic deployment.
- **Decision-gated:** final authentication/role and cross-customer access behavior (OQ-02); duplicate lifecycle/schema enforcement (OQ-01); age/DOB eligibility and recommendation candidate rules (OQ-03, OQ-11–OQ-13); policy dates/schedules (OQ-04–OQ-05); payment algorithms/state transitions (OQ-06–OQ-10); search contract and matching/paging (OQ-02, OQ-12, OQ-14); seed/clock/API contracts (OQ-15); measurable operating targets (OQ-16, which do not block basic deployment); and verification of AWS service selection/architecture before environment-specific deployment configuration.
- This partition is preliminary: final implementable/blocked status must be attached to each proposed story and its acceptance criteria during story creation.

### UX Design Requirements

No separate UX design contract is among the five confirmed source documents. UI requirements from the PRD and assessment remain included under FR-1–FR-5 and NFR-05; no additional UX-DRs are inferred.

### FR Coverage Map

FR-1: Epic 1 - Dashboard, policy list, discovery and prefilled registration entry (AC-01–AC-09); Epic 3 - server-side recheck on registration submission (AC-10).
FR-2: Epic 2 - Recommendation inputs, candidates, model validation, persistence and display (AC-11–AC-17, AC-19); Epic 3 - current-state recheck when registering from a recommendation (AC-18).
FR-3: Epic 3 - Prefill, validation, policy creation, calculations and atomic schedule persistence (AC-20–AC-27).
FR-4: Epic 4 - Policy/installment lookup, payment processing, balances, status and immutable history (AC-28–AC-36).
FR-5: Epic 5 - Supported search criteria, authorized results and no-match handling (AC-37–AC-41).
Mandatory AWS deployment (not a new FR): Cross-cutting capstone deliverable with acceptance criteria DEP-01–DEP-05 in DEP-1; verify AWS service selection and architecture details before environment-specific implementation. OQ-16 targets do not block basic deployment.

## Epic List

### Epic 1: See My Policies and Discover Insurance Products
Customers securely view their own policies and discover active products not already registered, without an age filter.
**FRs covered:** FR-1.
**Implementation dependencies:** Authentication and catalog access must respect the authenticated customer boundary. Product discovery itself has no age filter.
**Decision gates:** OQ-01, OQ-02, OQ-15.

### Epic 2: Receive Grounded Insurance Recommendations
Customers submit applicable preferences and receive advisory recommendations drawn only from validated database candidates, with explicit failure behavior and persisted request/item metadata.
**FRs covered:** FR-2.
**Dependencies:** Builds on the authenticated customer and catalog foundation in Epic 1. Registration from a recommendation uses the shared registration entry in Epic 3; discovery-based registration does not depend on this epic.
**Decision gates:** OQ-03, OQ-11, OQ-12, OQ-13, OQ-15.

### Epic 3: Register an Eligible Policy
Customers review prefilled data and register a policy with an authoritative identifier and atomic policy/schedule persistence using business-approved rules.
**FRs covered:** FR-3.
**Dependencies:** Builds on the customer/catalog foundation in Epic 1 and accepts product selection from discovery; it can be used without the recommendation feature in Epic 2.
**Decision gates:** OQ-01, OQ-03, OQ-04, OQ-05, OQ-12, OQ-15.

### Epic 4: Track and Record Premium Payments
An authorized user inspects installments, records applicable payments, and sees reconciled balances and immutable payment history for existing permitted policies.
**FRs covered:** FR-4.
**Dependencies:** Uses the customer/policy data foundation; remains independently useful for existing permitted policy records.
**Decision gates:** OQ-02, OQ-06, OQ-07, OQ-08, OQ-09, OQ-10, OQ-15.

### Epic 5: Find Authorized Policy Records
An authorized user searches by the three supported criteria and inspects permitted results with no-match and bounded retrieval behavior.
**FRs covered:** FR-5.
**Dependencies:** Uses the customer/policy data foundation; does not require a future epic and can query existing permitted records.
**Decision gates:** OQ-02, OQ-12, OQ-14, OQ-15.

**Cross-cutting NFRs:** NFR-01 through NFR-07 are mapped into the relevant vertical stories. Shared stack, layer, and test foundations are included where needed by user-value stories, not as a standalone technical epic.

### Cross-Cutting Deployment Milestone (DEP-1): Deploy HealthDekho to AWS

Deploy the HealthDekho application to AWS for the capstone submission. This is a mandatory project deliverable, not a new functional requirement or sixth epic; it cross-cuts the five FR epics. All five epics and their 17 existing stories remain unchanged.

**Traceability:** Mandatory AWS capstone deliverable; NFR-07. This milestone adds deployment verification criteria without changing FR-1 through FR-5 or resolving any business-owner question.
**Dependencies:** AWS preparation and verification of the AWS service selection and deployment architecture may take place during development; verification is required before environment-specific deployment configuration or deployment. Do not create AWS infrastructure resources for application deployment until FR-1 through FR-5 are implemented, local unit and integration tests are completed, the complete application has passed local testing, and identified blocking defects are fixed. Actual AWS deployment may begin only after this local gate has passed and the AWS service selection and deployment architecture have been verified. The React frontend, Spring Boot backend and PostgreSQL connectivity must be verifiable in the deployed environment. OQ-16 operational targets are not prerequisites for this basic deployment milestone; other OQs remain open for their affected business behavior.
**Implementation status:** AWS preparation and architecture verification may proceed during development. After the local gate passes and the AWS service selection and deployment architecture are verified, deploy the completed application and verify all DEP-01–DEP-05 acceptance checks. This document defines acceptance, not a completed deployment, service selection, or configuration.

**Acceptance Criteria:**

- **DEP-01 — Running in AWS:** **Given** the AWS service selection and deployment architecture have been verified, **when** the application release is deployed, **then** the HealthDekho application is running in an AWS environment; a plan or provisioned-but-not-running resources do not satisfy this criterion.
- **DEP-02 — Frontend and backend access:** **Given** the deployed application is running, **when** the React frontend is accessed through the verified deployment architecture and its architecture-defined backend reachability check is made, **then** the frontend is accessible and the check reports a successful Spring Boot backend response. Use no invented URL or business API contract.
- **DEP-03 — PostgreSQL connectivity:** **Given** the deployed Spring Boot backend is configured for the required PostgreSQL connection, **when** a non-mutating database connectivity check runs, **then** the backend successfully connects to PostgreSQL and completes the check.
- **DEP-04 — Externalized configuration and secrets:** **Given** the source, frontend build and deployed runtime configuration are reviewed, **when** deployment settings are checked, **then** required environment-specific configuration and secrets are provided externally rather than hardcoded in source code; required secrets are available to the deployed runtime and absent from the source and frontend build.
- **DEP-05 — Deployed smoke test:** **Given** the application is deployed, **when** the basic post-deployment smoke test checks frontend access, backend reachability and PostgreSQL connectivity, **then** the test passes and its result identifies the tested deployed application environment. The smoke test does not assert unresolved business rules or OQ-16 targets.

**Scope boundary:** FE-1, all claim functionality, claim tables, and claim sample data remain excluded.

## Epic 1: See My Policies and Discover Insurance Products

Customers securely view their own policies and discover active products not already registered, without an age filter.

### Story 1.1: Sign In and Establish My Customer Context

As a configured customer,  
I want to sign in securely,  
So that I can access my own HealthDekho dashboard.

**Requirement traceability:** PRD FR-1 / US-01 / AC-01–AC-03; assessment FR-1.A; NFR-01 and NFR-07.  
**Implementation status:** **BLOCKED for final acceptance** until OQ-02 resolves authentication/session and role details and OQ-15 confirms credential provisioning. Mechanism-neutral Spring Security/BCrypt scaffolding may proceed without choosing the unresolved mechanism.

**Acceptance Criteria:**

- **Given** a configured customer with valid credentials and the approved authentication/session contract, **When** they submit the credentials, **Then** Spring Security authenticates them and opens the customer dashboard using that approved contract.
- **Given** invalid credentials, **When** the customer attempts to sign in, **Then** the login view displays an explicit authentication error and grants no authenticated access.
- **Given** an unauthenticated request or an authenticated customer requesting another customer's dashboard data, **When** the request is processed, **Then** customer identity is derived server-side from the authenticated principal and unauthorized data is denied without disclosure.
- **Given** credentials are stored or checked, **When** authentication occurs, **Then** password values are handled as BCrypt hashes and are never exposed in frontend responses.

### Story 1.2: View My Registered Policies

As an authenticated customer,  
I want to see the policies registered to me,  
So that I can review my current insurance coverage.

**Requirement traceability:** PRD FR-1 / US-02 / AC-04–AC-05; assessment FR-1.B; NFR-01, NFR-05.  
**Dependencies:** Story 1.1's authenticated customer context.  
**Implementation status:** **BLOCKED for secured end-to-end acceptance** until OQ-02 confirms the access/authentication contract. The policy list and empty-state presentation can be developed against a mechanism-neutral authenticated principal; OQ-15 also governs exact API/error contract and data provisioning.

**Acceptance Criteria:**

- **Given** an authenticated customer has registered policies, **When** they open the dashboard, **Then** the table shows all and only that customer's policies with policy identifier, name, type, term, start date, maturity date, premium frequency, premium amount, sum insured, and status.
- **Given** an authenticated customer has no registered policies, **When** they open the dashboard, **Then** the UI displays an appropriate empty state.
- **Given** a request for the policy list is made, **When** the server determines the data scope, **Then** it derives customer identity from the authenticated principal and does not trust a browser-supplied customer identifier.
- **Given** the policy data service fails, **When** the dashboard loads, **Then** the UI reports an explicit error and does not present the failure as an empty policy list.

### Story 1.3: Discover Active Products Without an Age Filter

As a customer,  
I want to browse active insurance products I have not registered for,  
So that I can explore available coverage.

**Requirement traceability:** PRD FR-1 / US-03 / AC-06–AC-08 and BR-01; assessment FR-1.C; NFR-05, NFR-06.  
**Dependencies:** Story 1.1 customer context and Story 1.2's registered-policy lookup.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** Active-only filtering, the no-age-filter rule, display fields, and empty state can proceed. Final duplicate filtering for matured/ended/lapsed/cancelled policies is **BLOCKED by OQ-01**; data provisioning/system-of-record/API details remain subject to OQ-15. No default lifecycle interpretation will be added.

**Acceptance Criteria:**

- **Given** active and inactive catalog products, **When** the customer opens discovery, **Then** only active products are returned.
- **Given** an active product that is not already registered by the customer, **When** discovery is requested, **Then** the product is included even if the customer's age is outside its configured entry-age range; discovery applies no age filter.
- **Given** products are displayed, **When** the table renders, **Then** each row shows product code, policy name, policy type, policy term, sum insured, premium frequency, premium amount, and a Register action.
- **Given** no products qualify for display, **When** discovery completes, **Then** the UI shows an appropriate empty state.
- **Given** a product has an existing customer policy whose lifecycle is mature, ended, lapsed, or cancelled, **When** duplicate filtering is evaluated, **Then** the approved OQ-01 rule is applied; this case remains blocked from implementation acceptance until OQ-01 is resolved.

### Story 1.4: Open a Prefilled Registration Form from Discovery

As a customer,  
I want the selected product's details prefilled in the registration form,  
So that I can begin registration without re-entering product information.

**Requirement traceability:** PRD FR-1 / US-04 / AC-09; assessment FR-1.C; NFR-05. FR-1 AC-10 (server-side recheck at submission) will be covered with the actual registration submission story in Epic 3, so this Epic 1 story does not depend on that future capability.  
**Dependencies:** Story 1.3's product listing.  
**Implementation status:** **IMPLEMENTABLE for navigation, review, and prefill.** Exact API/DTO details remain subject to OQ-15. Actual submission, eligibility, duplicate and active-state rechecks are explicitly outside this story and remain gated by OQ-01/OQ-03–OQ-05/OQ-15 in Epic 3.

**Acceptance Criteria:**

- **Given** a product is shown in discovery, **When** the customer selects its Register action, **Then** the registration form opens with the selected product's name, type, term, premium frequency, premium amount and sum insured prefilled from the selected catalog record.
- **Given** the registration form is opened from discovery, **When** it first renders, **Then** opening the form alone does not create a policy or installment.
- **Given** the customer details are displayed in the form, **When** they are prefilled, **Then** the displayed customer context comes from the authenticated customer profile and is not accepted as a browser-supplied policy owner.
- **Given** an API/selection failure prevents required product data from loading, **When** the form opens, **Then** the UI reports an explicit error and does not present an incomplete form as ready to submit.

## Epic 2: Receive Grounded Insurance Recommendations

Customers submit applicable preferences and receive advisory recommendations drawn only from validated database candidates, with explicit failure behavior and persisted request/item metadata.

### Story 2.1: Provide Recommendation Preferences

As an authenticated customer,  
I want to provide my relevant insurance preferences,  
So that recommendations can reflect my needs.

**Requirement traceability:** PRD FR-2 / US-05 / AC-11–AC-12; assessment FR-2.D; NFR-04, NFR-05.  
**Dependencies:** Epic 1 authenticated customer context.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** The preference-form fields can be built. Accepted input combinations are **BLOCKED by OQ-11**; authoritative DOB precedence and age reference/boundaries are **BLOCKED by OQ-12/OQ-03.** Do not accept client-computed age as authority.

**Acceptance Criteria:**

- **Given** an authenticated customer opens recommendations, **When** the preference form is displayed, **Then** it offers DOB, insurance goals/preferences, preferred policy term and insurance type as applicable inputs.
- **Given** the customer submits one or more preferences, **When** input combinations are validated, **Then** the backend applies only the business-owner-approved combinations; until OQ-11 is resolved, no combination is silently declared valid or invalid.
- **Given** DOB is supplied or conflicts with the profile, **When** an age is calculated, **Then** Java Time uses the approved DOB source, reference date and boundary rules from OQ-03/OQ-12; no client-supplied age is trusted.
- **Given** inputs are invalid under the approved contract, **When** submission is rejected, **Then** the API/UI returns an explicit validation message without claiming a recommendation was generated.

### Story 2.2: Prepare Eligible Database Candidates

As a customer,  
I want recommendations to be based only on products available and suitable for me,  
So that AI cannot suggest invented or ineligible insurance products.

**Requirement traceability:** PRD FR-2 / US-05–US-06 / AC-12–AC-13 and BR-06; assessment FR-2.D; architecture AD-4/AD-6; NFR-04.  
**Dependencies:** Story 2.1's approved preference input and Epic 1's customer/catalog context.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** Active-product retrieval and the candidate-set boundary can be scaffolded. Final duplicate filtering for ended policy lifecycles is **BLOCKED by OQ-01**; age eligibility is **BLOCKED by OQ-03/OQ-12.** Do not equate discovery's no-age-filter rule with recommendation eligibility.

**Acceptance Criteria:**

- **Given** an authenticated customer's preferences and catalog data, **When** recommendation candidates are prepared, **Then** only active products from PostgreSQL are considered and products already registered by the customer are excluded according to the approved OQ-01 lifecycle rule.
- **Given** the approved DOB source, age reference date and boundaries are available, **When** candidate eligibility is evaluated, **Then** Java services apply the approved minimum/maximum entry-age rules; client and AI calculations are not authoritative.
- **Given** age eligibility cannot be established because required DOB or rule decisions are unresolved, **When** candidates are prepared, **Then** the affected product is not represented as eligible and the caller receives an explicit unresolved-input/failure outcome.
- **Given** candidate products are prepared for Spring AI, **When** the request is assembled, **Then** it contains only validated database candidate facts and does not allow the model to add catalog products.
- **Given** there are no eligible candidates or candidate retrieval fails, **When** the service responds, **Then** it returns an explicit empty/failure outcome without fabricating a candidate or reporting successful recommendation generation.

### Story 2.3: Generate and Validate Spring AI Suggestions

As a customer,  
I want Spring AI to explain products from the approved candidate set,  
So that recommendations are personalized without inventing products or facts.

**Requirement traceability:** PRD FR-2 / US-06 / AC-13–AC-14 and US-07 / AC-19; assessment FR-2.D; architecture AD-6; NFR-04.  
**Dependencies:** Story 2.2's validated candidate set and an approved Spring AI provider/model configuration.  
**Implementation status:** **BLOCKED for final recommendation behavior** until OQ-11 settles matching, ranking, suitability and malformed/duplicate/partial-output handling, and a provider/model is selected. The Spring AI adapter boundary and controlled test fixtures can proceed; no provider or fallback behavior is assumed.

**Acceptance Criteria:**

- **Given** a non-empty validated candidate set and an approved configured provider/model, **When** recommendation generation is requested, **Then** Spring AI receives only permitted preference context and the candidate facts supplied by the backend.
- **Given** the model returns product references, **When** its output is validated, **Then** only references belonging to the candidate set can be accepted; product facts displayed later must come from the database, not model text.
- **Given** the model omits, duplicates, partially invalidates, or returns malformed items, **When** the response is processed, **Then** the approved OQ-11 handling is applied; until that decision exists, no such item is accepted by an invented default.
- **Given** the provider is unavailable or output is unusable, **When** generation fails, **Then** the customer receives an actionable failure, no fabricated recommendation is shown, and no policy is created.
- **Given** no eligible candidates exist, **When** the recommendation service is called, **Then** it reports no eligible candidates without making the model invent products or claiming recommendation generation succeeded.

### Story 2.4: Persist Accepted Recommendation Records

As a customer,  
I want accepted recommendations and their provenance recorded,  
So that recommendation results are traceable to my request and the model configuration.

**Requirement traceability:** PRD FR-2 / US-07 / AC-17; assessment FR-2.D; architecture AD-3/AD-6; NFR-02, NFR-04.  
**Dependencies:** Story 2.3's validated model output; the existing seven-table schema.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** The customer/request/item relationships and persistence of valid output can be implemented within the fixed seven-table model. Exact ranking/suitability and partial-failure persistence rules remain **BLOCKED by OQ-11**; deactivated-product history by OQ-13; seed/clock/API and metadata contract by OQ-15.

**Acceptance Criteria:**

- **Given** a valid recommendation request with accepted candidate references, **When** generation completes successfully, **Then** the request and its accepted items are persisted against the authenticated customer in `ai_recommendation_request` and `ai_recommendation_item` with the required model/prompt metadata.
- **Given** model output contains an unknown or ineligible product reference, **When** persistence is attempted, **Then** that item is not stored as an accepted recommendation.
- **Given** a request contains duplicate references to the same product, **When** accepted items are persisted, **Then** no duplicate request/product item is stored; handling of partial output follows OQ-11 and remains blocked until decided.
- **Given** a referenced product is later deactivated, **When** historical recommendation retention/display is determined, **Then** the system follows OQ-13; this lifecycle behavior is not inferred by this story.
- **Given** persistence fails, **When** the recommendation response is finalized, **Then** the API/UI reports failure explicitly and does not claim that the recommendation was successfully recorded.

### Story 2.5: Review Recommendations and Start Registration

As a customer,  
I want to review grounded product recommendations and open registration for a selected product,  
So that I can act on a suitable suggestion.

**Requirement traceability:** PRD FR-2 / US-06 / AC-15–AC-16 and US-07 / AC-18; assessment FR-2.D; NFR-04, NFR-05.  
**Dependencies:** Stories 2.3–2.4 for validated, persisted recommendations; Epic 3 owns policy submission and final revalidation.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** The UI can show database product facts, accepted rationale, empty state and open a prefilled registration form. Suitability/ranking/output display details remain subject to OQ-11; deactivated-product history is **BLOCKED by OQ-13**; exact API/DTO contracts by OQ-15. Registration submission must recheck current eligibility/status under Epic 3 and is not completed here.

**Acceptance Criteria:**

- **Given** accepted recommendation items exist, **When** the customer views them, **Then** each displays product code, policy name/type/term, sum insured, premium frequency/amount, recommendation reason, suitability and a Register action, with product facts sourced from the database.
- **Given** there are no eligible candidates, **When** the recommendation view is shown, **Then** the UI clearly communicates that none are available and does not invent a recommendation.
- **Given** the customer selects Register for an accepted recommendation, **When** the registration handoff opens, **Then** the selected product is prefilled and no policy is created merely by opening the form.
- **Given** the product has become inactive since recommendation generation, **When** history or registration handoff behavior is applied, **Then** the approved OQ-13 behavior is followed and registration cannot bypass Epic 3's current-state revalidation.
- **Given** the recommendation data cannot be loaded, **When** the view renders, **Then** it shows an explicit error rather than a success-shaped empty result.

## Epic 3: Register an Eligible Policy

Customers review prefilled data and register a policy with an authoritative identifier and atomic policy/schedule persistence using business-approved rules.

### Story 3.1: Review Prefilled Registration Details

As a customer,  
I want to review my customer details and the selected product before registration,  
So that I can verify the information used for my policy.

**Requirement traceability:** PRD FR-3 / US-08 / AC-20–AC-21; FR-1 / US-04 / AC-09; FR-2 / US-07 / AC-18; assessment FR-3.A. NFR-05, NFR-07.  
**Dependencies:** Epic 1 discovery handoff or Epic 2 recommendation handoff; authenticated customer context.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** Customer/product field prefill can proceed. Approved clock/timezone and exact DTO/error contract are **BLOCKED by OQ-15**; maturity-date convention by OQ-04; total/schedule calculation convention by OQ-05; profile/auth context by OQ-02. Do not invent dates or totals.

**Acceptance Criteria:**

- **Given** a customer starts registration from discovery or an accepted recommendation, **When** the form opens, **Then** it shows customer name, DOB and contact information from the authenticated profile and product type, name, term, frequency, premium amount and sum insured from the selected catalog record.
- **Given** the form initializes, **When** the start date is populated, **Then** it defaults to the current date using the approved authoritative clock/timezone (OQ-15).
- **Given** maturity date and total premium are displayed, **When** they are calculated, **Then** the approved OQ-04/OQ-05 conventions are used; until decided, no illustrative example or guessed formula is used.
- **Given** required profile or product data cannot be retrieved, **When** the form is prepared, **Then** it reports an explicit error and does not present incomplete data as ready for registration.

### Story 3.2: Validate Registration and Recheck Current Eligibility

As a customer,  
I want invalid or no-longer-eligible registrations rejected by the server,  
So that only valid policies can be created.

**Requirement traceability:** PRD FR-3 / US-09 / AC-22–AC-24; FR-1 / US-04 / AC-10; FR-2 / US-07 / AC-18; assessment FR-3.B; NFR-01, NFR-02.  
**Dependencies:** Story 3.1's reviewed form; server-derived customer context.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** Required fields, non-future DOB, positive values, active-product recheck, server-side ownership and no-write-on-validation-failure are settled. Duplicate lifecycle is **BLOCKED by OQ-01**; age inclusivity/reference date/backdating by **OQ-03**; DOB precedence by **OQ-12**; exact clock/API contract by **OQ-15**. A blocked rule must not be replaced by an invented default.

**Acceptance Criteria:**

- **Given** a registration request is submitted, **When** mandatory fields, DOB, premium, sum insured and term are validated, **Then** missing fields, a future DOB, or non-positive values are rejected with explicit validation errors and no policy/installment is created.
- **Given** the product was active when selected but has since become inactive, **When** registration is submitted, **Then** the server rechecks current product status and rejects the registration without creating records.
- **Given** the customer/product pair has a prior policy, **When** duplicate registration is evaluated, **Then** the approved OQ-01 lifecycle rule is applied; ended/matured/lapsed/cancelled cases remain blocked until that rule is decided.
- **Given** a customer is evaluated against product entry-age limits, **When** eligibility is checked, **Then** the approved OQ-03 boundary/reference-date rules and OQ-12 DOB source are used; unresolved cases are not treated as eligible.
- **Given** client-supplied customer identity, eligibility, or calculated financial values are present, **When** the server validates the request, **Then** authoritative identity and business checks come from the authenticated principal and server-side data, not browser claims.
- **Given** any validation or business-rule check fails, **When** the request ends, **Then** no partial policy or installment state is committed and the error is surfaced explicitly.

### Story 3.3: Register a Policy with Its Approved Schedule

As a customer,  
I want my valid registration and premium schedule saved together,  
So that I receive a complete policy record without partial state.

**Requirement traceability:** PRD FR-3 / US-10 / AC-25–AC-27; assessment FR-3.B/C; architecture AD-3/AD-5; NFR-02, NFR-03, NFR-07.  
**Dependencies:** Stories 3.1–3.2 and business-owner-approved eligibility/date/schedule rules.  
**Implementation status:** **BLOCKED for final calculation/acceptance** until OQ-04 (date convention), OQ-05 (schedule/rounding), and OQ-15 (authoritative clock, PostgreSQL system-of-record confirmation, data/API contract) are resolved. Spring Data JPA transaction structure, `BigDecimal`/Java Time use, and unique-identifier handling can be scaffolded, but no formula or identifier format is invented.

**Acceptance Criteria:**

- **Given** a valid registration and approved OQ-04/OQ-05 conventions, **When** the customer confirms registration, **Then** Java services calculate maturity date, total premium and installment count/amounts/due dates using Java Time and `BigDecimal` under those conventions.
- **Given** all required calculations succeed, **When** the registration is persisted, **Then** one unique policy identifier is generated and the policy plus its complete installment schedule are saved atomically in PostgreSQL using the fixed seven-table model.
- **Given** policy and installment persistence succeeds, **When** the response is returned, **Then** the UI displays the generated policy identifier and a confirmation; recording a policy is not represented as a payment-gateway charge.
- **Given** calculation, validation or database persistence fails, **When** the transaction ends, **Then** neither a partial policy nor partial schedule remains and the customer receives an explicit error.
- **Given** totals or schedule values are produced, **When** the browser displays them, **Then** the authoritative values come from the Java backend and no client/AI-calculated amount is used.

## Epic 4: Track and Record Premium Payments

An authorized user inspects installments, records applicable payments, and sees reconciled balances and immutable payment history for existing permitted policies.

### Story 4.1: Find a Policy and Inspect Its Installments

As an authorized payment user,  
I want to find a policy and inspect its premium obligations,  
So that I can determine which payments may be recorded.

**Requirement traceability:** PRD FR-4 / US-11 / AC-28–AC-29 and US-12 / AC-30–AC-31; assessment FR-4.A/B; NFR-01, NFR-05, NFR-06.  
**Dependencies:** Existing policy/installment data and an approved caller authorization scope.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** Lookup/display and no-match behavior can be scaffolded. Final access rules are **BLOCKED by OQ-02**; grace-period date semantics by OQ-06 (and schedule convention OQ-05); selection of partially paid/overdue installments by OQ-08; policy statuses by OQ-10; API/data contract by OQ-15.

**Acceptance Criteria:**

- **Given** a caller is authorized under the approved OQ-02 policy and supplies a policy identifier, **When** lookup succeeds, **Then** the response shows policy identifier, customer name, policy name, term, start/maturity dates, total payable, total paid and remaining amount.
- **Given** no policy matches, **When** lookup completes, **Then** a clear no-match response is shown without exposing another policy's data.
- **Given** a permitted policy has installments, **When** its schedule is displayed, **Then** each row shows installment number, amount, due date, grace-period end date, payment status and selection control.
- **Given** an installment is partially paid or overdue, **When** its payment-selection eligibility is determined, **Then** the approved OQ-08 rule is applied; until decided, eligibility is not guessed.
- **Given** a caller is unauthorized, **When** lookup is attempted, **Then** access is denied without disclosing protected customer or payment details.

### Story 4.2: Record an Applicable Premium Payment

As an authorized payment user,  
I want to record payment against eligible installments,  
So that premium balances and payment status reflect the approved rules.

**Requirement traceability:** PRD FR-4 / US-13 / AC-32–AC-36 and BR-05; assessment FR-4.C; architecture AD-5; NFR-01–NFR-03.  
**Dependencies:** Story 4.1's policy/installment lookup and approved caller authorization.  
**Implementation status:** **BLOCKED for payment behavior and acceptance** until OQ-02 (who can pay/access), OQ-06/OQ-07 (grace/penalty mechanics), OQ-08 (allocation), OQ-09 (idempotency/reference/concurrency), OQ-10 (status transitions), and OQ-15 (clock/API contract) are decided. Transaction scaffolding and append-only payment-table controls can proceed separately; no algorithm is assumed.

**Acceptance Criteria:**

- **Given** an authorized user selects installments permitted by the approved OQ-08 rules, **When** they submit payment amount/date/transaction details under the approved contract, **Then** the backend records the payment and recalculates affected balances using the approved allocation rules.
- **Given** a payment would duplicate a prohibited payment or exceed the applicable outstanding amount, **When** it is validated, **Then** the backend rejects it without changing payment or installment state; partial-payment behavior follows OQ-07/OQ-08.
- **Given** payment occurs after the grace period, **When** penalty is calculated, **Then** the required 10% is applied using the approved OQ-06/OQ-07 boundary and outstanding-basis rules; no boundary or recalculation behavior is guessed.
- **Given** payments settle installments, **When** policy-level status is recalculated, **Then** the approved OQ-10 transitions are applied and the policy is fully paid only when every applicable installment is paid.
- **Given** a payment operation fails validation, concurrency control, or persistence, **When** it completes, **Then** payment and related balance/status changes remain atomic, no partial success is reported, and the error is explicit; retry behavior follows OQ-09.

### Story 4.3: Review Immutable Payment History

As an authorized payment user,  
I want to inspect a policy's recorded payments,  
So that I can reconcile payment activity with its premium balance.

**Requirement traceability:** PRD FR-4 / US-13 / AC-32 and AC-36; assessment FR-4.C; architecture AD-5; NFR-01, NFR-02.  
**Dependencies:** Story 4.1's authorized policy lookup and payment records created under Story 4.2.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** Append-only storage/read-only history controls are settled. Who may view another customer's payment history is **BLOCKED by OQ-02**; transaction-reference behavior across multiple installments/retries is **BLOCKED by OQ-09**.

**Acceptance Criteria:**

- **Given** a caller is authorized for a policy under the approved OQ-02 scope, **When** they view payment history, **Then** they can inspect the complete recorded transactions with payment date, amount, penalty amount, transaction reference and payment method.
- **Given** a payment has been posted, **When** application persistence paths or the runtime database role attempt to alter or delete it, **Then** the operation is rejected; posted `premium_payment` rows remain append-only.
- **Given** a caller is unauthorized, **When** they request payment history, **Then** access is denied without exposing customer or transaction details.
- **Given** history cannot be loaded, **When** the view responds, **Then** it reports an explicit error and does not show a success-shaped empty history.

## Epic 5: Find Authorized Policy Records

An authorized user searches by the three supported criteria and inspects permitted results with no-match and bounded retrieval behavior.

### Story 5.1: Search Using Supported Criteria

As an authorized search user,  
I want to search policies using supported criteria,  
So that I can find records within my permitted access scope.

**Requirement traceability:** PRD FR-5 / US-14 / AC-37–AC-39 and BR-07; assessment FR-5.A/C; NFR-01, NFR-06.  
**Dependencies:** Policy/customer data and an approved caller authorization scope.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** The input fields and three allowed combinations are explicit. Cross-customer authorization is **BLOCKED by OQ-02**; name/DOB matching precision and visibility by **OQ-12**; pagination/order/combined-filter behavior by **OQ-14**; exact API/error contract and data setup by **OQ-15**.

**Acceptance Criteria:**

- **Given** an authorized search user opens policy search, **When** the form is displayed, **Then** it offers customer name, policy identifier and DOB fields.
- **Given** the user submits policy identifier alone, customer name alone, or policy identifier plus DOB, **When** criteria are validated, **Then** only the three specified combinations are accepted and Spring Data JPA queries use the approved matching behavior.
- **Given** the user submits no criteria, DOB alone, or another unsupported combination, **When** validation runs, **Then** the request is rejected with a clear validation message and no broad/unbounded search is issued.
- **Given** a query is executed, **When** the server determines result scope, **Then** it applies the caller's approved authorization scope before returning records; cross-customer access is not inferred.
- **Given** matching precision, combined-filter behavior, or pagination is needed, **When** the query is finalized, **Then** the approved OQ-12/OQ-14 decisions are applied; until then, affected behavior remains blocked.

### Story 5.2: Inspect Matching Policy Results

As an authorized search user,  
I want to inspect matching policy and payment information,  
So that I can review records returned by my search.

**Requirement traceability:** PRD FR-5 / US-15 / AC-40–AC-41; assessment FR-5.B/C; NFR-01, NFR-05, NFR-06.  
**Dependencies:** Story 5.1's validated search and approved authorization scope.  
**Implementation status:** **PARTIALLY IMPLEMENTABLE.** The required result fields and no-match behavior are specified. Result visibility depends on **OQ-02/OQ-12**; ordering, page bounds and combined-filter behavior on **OQ-14**; exact DTO/error contract on **OQ-15**.

**Acceptance Criteria:**

- **Given** a search returns authorized matches, **When** results are displayed, **Then** each record shows policy identifier, customer name, DOB, policy name/type, start/maturity dates, total payable, payment status, total paid and remaining premium.
- **Given** no authorized record matches, **When** results are displayed, **Then** the UI shows an appropriate no-record message without disclosing whether an unauthorized record exists.
- **Given** results exceed the approved bound, **When** they are retrieved, **Then** the approved OQ-14 pagination/order behavior is applied; no page size or default ordering is invented.
- **Given** a result field is restricted for the caller's role, **When** the response is constructed, **Then** the approved OQ-02/OQ-12 visibility rule is enforced server-side.
- **Given** the search service fails, **When** results are rendered, **Then** an explicit error is shown instead of a success-shaped no-match state.

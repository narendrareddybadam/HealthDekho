---
title: "HealthDekho Product Brief"
status: draft
created: 2026-11-24
updated: 2026-11-24
---

# HealthDekho Product Brief

## Executive Summary

HealthDekho is an insurance service provider seeking to replace fragmented, manual management of customers, policy registration, premium collection, product discovery, recommendations, and policy search with a centralized web application. The current processes create operational inefficiency, weak visibility into premium compliance, limited customer insight, and slower insurance operations.

The proposed **HealthDekho Insurance Management System** is a secure, full-stack customer application for viewing registered policies, discovering active insurance products not already registered, receiving explainable AI-assisted product recommendations, registering policies, managing premium payments, and searching policy records. Spring AI is limited to recommendations over products already held in the application database; deterministic service-layer rules continue to control eligibility, financial calculations, dates, and payment validation.

## Source and Decision Basis

**Authoritative source:** `docs/source/HealthDekho-Capstone-Requirements.docx`  
**Purpose:** Define the current-scope product for the HealthDekho Java Full-Stack with AI capstone assessment.

The source DOCX was fully read: all 782 Word text nodes (24,544 characters), all tables, document metadata, relationships, and the embedded entity-relationship diagram were extracted and reviewed. The package contains no comments, footnotes, headers, or footers. No source content was unreadable. Statements below are requirements where the assessment is explicit; open interpretations are listed as unresolved rather than filled with invented behavior.

## Business Problem and Project Vision

HealthDekho currently depends on manual processes for:

- customer information management;
- insurance policy registration;
- premium collection and compliance tracking;
- insurance product and customer-policy search;
- personalized insurance recommendations; and
- insurance claim processing.

These processes reduce operational efficiency, make premium compliance difficult to track, provide limited customer insight, and delay claim assessment. HealthDekho's vision is a single enterprise-oriented web system that makes policies and premium obligations easier to access, register, track, and search while maintaining auditable records and consistent business rules. The current release addresses the first four operational domains and policy recommendations; claim processing remains a future enhancement.

## Business Objectives

1. Give authenticated customers a reliable view of the policies registered to them.
2. Help customers discover all active products not already registered; enforce minimum and maximum entry-age eligibility during policy registration.
3. Produce explainable, database-bounded AI recommendations from customer goals and preferences.
4. Make policy registration deterministic, validated, and capable of generating accurate dates, totals, identifiers, and installment schedules.
5. Track premium installments, partial or full payments, penalties, payment history, and outstanding amounts accurately.
6. Enable policy lookup by the specified customer and policy criteria.
7. Demonstrate enterprise practices: layered architecture, secure access, validated DTO boundaries, relational integrity, transaction management, useful error handling, and frontend-backend integration.

## Target Users and Stakeholders

- **Primary user: authenticated customer** — reviews registered policies, explores products, requests recommendations, and registers eligible policies.
- **Policy/payment user** — uses the required policy-identifier payment view and customer-policy search interface. The assessment does not define whether this role is the customer, an authorized operations user, or both; access rules therefore require clarification.
- **HealthDekho** — owns the insurance service, product catalog, customer and policy data, operational processes, and business rules.
- **Capstone implementation and assessment team** — implements and demonstrates compliance with the prescribed stack and functional requirements.
- **Configured AI-service provider/model** — supports Spring AI recommendation generation; the source does not prescribe a provider or model.

## Proposed Solution

Build a web application with a React frontend and Spring Boot REST backend. Customers authenticate through Spring Security and use a personalized dashboard to reach FR-1 through FR-5. PostgreSQL persists customer, catalog, policy, installment, payment, and AI recommendation data. Spring AI generates recommendation rationale and suitability only after deterministic code supplies the active database products, existing registrations, customer inputs, and the calculated age.

The backend must separate Controller, Service, Repository, Entity/DTO, and AI Integration layers. REST interfaces use DTOs rather than exposed JPA entities; Bean Validation, explicit exceptions/HTTP statuses, transactions, and database constraints protect business and data integrity. Frontend flows provide forms, search/filtering, tables, pre-population, loading indicators, and clear success and error states.

## Core Capabilities

### FR-1 — Customer Dashboard, Policy Discovery, and Registration

- Authenticate configured customer credentials with Spring Security and restrict customer-specific data to the authenticated customer.
- Redirect successful logins to a dashboard; show invalid-credential errors.
- Display all registered policies with policy identifier, name, type, term, start and maturity dates, frequency, premium amount, sum insured, and status; show an appropriate empty state when none exist.
- Display all active database products not already registered by the customer, without an age-eligibility filter during discovery, including product code, policy name/type/term, sum insured, premium frequency/amount, and a Register action.
- Pre-populate the registration interface from a selected available product.

### FR-2 — AI Insurance Recommendation

- Accept one or more of DOB, insurance goals/preferences, preferred term, and insurance type where applicable.
- Calculate age with the Java Time API, retrieve active products and existing registrations, and exclude products already availed by the customer.
- Use configured Spring AI to recommend and explain eligible database products only; return product details plus rationale and suitability.
- Allow registration from each recommendation and persist recommendation requests and items, including prompt/model metadata and generated rationale.
- AI recommendations must not replace deterministic eligibility checks, financial calculations, or date validations.

### FR-3 — Insurance Policy Registration

- Pre-populate customer identity/contact details and selected product details; default the start date to the current date.
- Calculate maturity date, total premium payable, and a premium installment schedule from the selected product and supplied rules.
- Validate mandatory fields, non-future DOB, product minimum/maximum entry age, logical dates, positive term/premium/sum insured, unique policy identifier, and duplicate registration by customer and product.
- Persist the policy and installments using Spring Data JPA; after success, display the generated policy identifier and confirmation.

### FR-4 — Insurance Premium Payment Management

- Search a policy by unique identifier and show customer, product, term, dates, total payable, total paid, and remaining amount.
- Display each installment's number, amount, due date, grace-period end date, status, and eligible selection control.
- Support selecting one or multiple pending installments and recording full or applicable partial payments, dates, and transaction details.
- Enforce no duplicate payment for an installment, no payment above the outstanding amount, a 10% penalty on the outstanding premium when payment occurs after the one-month grace period, recalculation of the outstanding amount, and complete payment history.
- Mark a policy fully paid only when all applicable installments are paid. Supported statuses are `PAID`, `PENDING`, `PARTIALLY_PAID`, and `OVERDUE`.

### FR-5 — Customer Insurance Policy Search

- Search by policy identifier, customer name, or policy identifier plus DOB.
- Validate criteria, use efficient Spring Data JPA queries, and return all matches with customer, policy, date, payable/paid/remaining, and premium-payment status fields.
- Show an appropriate no-record message and support pagination or bounded retrieval where appropriate.

## Technology Constraints

### Mandatory backend stack

- **Java 21**
- **Spring Boot 3.5.7**
- Spring Web for REST APIs
- Spring Security for authentication and authorization
- Spring Data JPA for persistence
- PostgreSQL for relational storage
- Spring AI for current-scope policy recommendations
- Bean Validation, explicit exception handling, and appropriate HTTP status codes

### Mandatory frontend stack

- React.js functional components and hooks
- Form handling and validation
- Axios for REST integration
- Search, filtering, and tabular presentation
- Loading, success, and error states

### Implementation constraints

- Use BigDecimal for financial values, LocalDate/Java Time for dates, YearMonth for premium periods where applicable, records for request/response DTOs, Optional for lookups, Stream/collection operations, and suitable Java 21 switch or pattern-matching constructs.
- Use environment-specific configuration properties and transactional service operations where required.
- Apply layered separation; keep business logic in services and avoid exposing entities directly.
- Persist request and item records for auditable AI recommendations.
- Normalize relational storage with explicit keys, relationships, unique constraints, and indexes. Use UUID or BIGINT consistently, `NUMERIC(19,2)` for money, `DATE` for dates, and `TIMESTAMP WITH TIME ZONE` for audit timestamps.
- Keep product master data separate from policy transactions rather than duplicating master business rules.

## Current-Scope Data Model

The following seven logical tables support FR-1 through FR-5:

| Table | Purpose |
|---|---|
| `customer` | Authenticated customer profile, credentials, status, and audit fields. |
| `insurance_product` | Active product catalog, policy terms/frequency, premium, coverage, and entry-age range. |
| `customer_policy` | A registered policy owned by a customer; uniquely associates the customer and product under the specified duplicate rule. |
| `premium_installment` | Scheduled obligations, amounts, due/grace dates, and payment status for each policy. |
| `premium_payment` | Immutable payment transactions linked to installments, including unique transaction reference, payment/penalty amounts, method, and audit timestamp. |
| `ai_recommendation_request` | One recommendation interaction, including customer goals/preferences, calculated age, and model/prompt metadata. |
| `ai_recommendation_item` | Products returned for a request, with rank, rationale, suitability, and registration-selection state. |

The entity relationships are: one customer has many policies and recommendation requests; one policy has many installments; one installment has many payment transactions; one recommendation request has many recommendation items; and each policy or recommendation item references one insurance product. Products referenced by recommendations must exist and be active at generation time.

## Scope and Exclusions

### In current scope

FR-1 through FR-5, the seven current-scope tables, deterministic business rules, REST/React integration, and the prescribed enterprise practices described above.

### Explicitly excluded

- **FE-1: AI-assisted claim assessment and approval is excluded from the current implementation and assessment.**
- Claim registration, assessment, approval/rejection, and the future `insurance_claim`, `claim_assessment`, and `claim_decision` tables are not required.
- Claim-related sample data must not be loaded unless the future capability is implemented.
- Actual claim document upload, document storage, and document-content analysis are not required by the excluded future specification.
- No requirements are added for payment-gateway charging, customer self-registration, password reset, product administration, notifications, migration from the existing manual system, or production operations because the assessment does not define them.

## Success Criteria

The product is complete for the assessment when:

1. All behaviors in FR-1 through FR-5 are demonstrable through the React interface and Spring REST API.
2. Authentication prevents access to another customer's dashboard data.
3. Product availability and recommendation results exclude already registered customer/product pairs and recommendation items reference only active database products.
4. Policy registration validates eligibility, creates a unique policy, calculates totals/dates, and atomically persists the policy and installment schedule.
5. Financial calculations use BigDecimal and produce totals, penalties, paid amounts, and balances that reconcile with transaction history.
6. Duplicate/overpayments are rejected, partial payments remain supported where applicable, and a policy is fully paid only after all installments are settled.
7. Searches validate the permitted criteria, return all matches in the required presentation, and handle no-match results and bounded retrieval.
8. AI requests/items are persisted with model, prompt, rationale, suitability, and selected-product state, while deterministic rules remain authoritative.
9. The implementation uses the mandatory technology and architectural constraints and provides clear validation, error, loading, and success behavior.
10. No claim capability or claim-table dependency is introduced into the current implementation.

## Risks, Assumptions, and Dependencies

### Principal risks

| Risk | Consequence | Required control |
|---|---|---|
| Financial/date rule ambiguity | Incorrect totals, installments, maturity, grace dates, or penalties | Resolve the ambiguity register before implementation; isolate rules and test boundary cases. |
| Concurrent payment requests | Duplicate or over-applied payments despite validation | Use database constraints and transactional locking/idempotency appropriate to the chosen API design. |
| AI hallucination or catalog drift | A recommendation could name an invalid or inactive product | Pass only eligible database products to AI and map outputs back to active product IDs before display/persistence. |
| AI service unavailability | Recommendation generation fails | Return explicit errors without allowing AI failure to alter deterministic policy or registration behavior. |
| Sensitive customer and financial data exposure | Privacy/security breach | Enforce Spring Security, data ownership/role checks, DTO boundaries, secure credential hashing, and safe errors. |
| Search access ambiguity | Unauthorized name/DOB disclosure or unclear result visibility | Define user role and authorization rules before exposing cross-customer search. |
| Technology/model configuration drift | Non-reproducible builds or recommendation runs | Pin the required versions, use environment configuration, and persist model/prompt metadata. |

### Assumptions requiring confirmation

These are planning assumptions, not additional requirements:

- Exactly one active or historical policy is allowed per customer/product pair, as represented by the current table's `UQ(customer_id, product_id)` constraint.
- Customer profile DOB is authoritative when recommendation input DOB conflicts with stored customer data.
- A generated recommendation remains advisory until the registration endpoint reruns product-active, age, and duplicate checks.
- PostgreSQL remains the system of record, and the configured AI service can access only the product and context supplied by the application.
- Illustrative seed records may be used for demonstrations; placeholder passwords must be replaced by BCrypt hashes.

### Dependencies

- An available PostgreSQL database and seed data for customers, active insurance products, and permitted demonstrations.
- A configured customer credential store using secure password hashes.
- A configured Spring AI model with model, version, and prompt metadata available for audit persistence.
- Agreed frontend/backend DTO and error contracts.
- Authoritative system time/date and timezone configuration for age, dates, due dates, payment dates, and audit timestamps.
- Business-owner decisions on the unresolved rules below.

## Unresolved Business-Rule Ambiguities

No invented resolution is applied in this brief.

1. **Duplicate registration:** The table design interprets the rule as one `customer_id + product_id` combination forever, but the narrative does not say whether an ended, matured, cancelled, or lapsed policy permits a later registration.
2. **User roles for payment/search:** FR-4 and FR-5 say "users," while FR-1 is explicitly customer-specific. The assessment does not state who may view or change another customer's records.
3. **Age boundary:** It does not define whether minimum/maximum product age is inclusive, measured on registration date or start date, or whether a backdated start date is allowed.
4. **Start and maturity dates:** It says start defaults to current date and maturity is calculated, but not whether the user can change the start date, how months are added, or whether maturity is term-end minus one day.
5. **Premium installment count and formula:** Frequency-to-installment-count mapping is implied by Monthly, Quarterly, Half-Yearly, and Yearly, but rounding, proration, term divisibility, first due date, and a term not evenly divisible by frequency are unspecified.
6. **Grace-period date rule:** A one-month grace period is stated without defining calendar-month behavior for month ends, time-of-day/timezone, or whether a payment on the grace end date is penalty-free.
7. **Ten-percent penalty mechanics:** The base is "outstanding premium amount," but the source does not define whether the penalty is added once, recalculated on each late payment, included in the paid installment balance, or how multiple partial payments affect it.
8. **Partial-payment allocation:** Selection of multiple installments is allowed, but payment allocation across installments, handling a transaction smaller/larger than selected totals, and whether one payment transaction may cover multiple installments are not defined.
9. **Duplicate-payment identity:** A unique transaction reference exists, but client idempotency-key requirements, retry behavior, and the relationship between transaction reference and installment selection are unspecified.
10. **Policy payment status:** The source requires a fully-paid condition but does not define the exact aggregate policy status set or transitions after late payment and penalty settlement.
11. **Recommendation inputs and ranking:** It does not define required input combinations, matching semantics for preferred term/type, minimum/maximum results, suitability values, or handling a model result that omits or duplicates eligible products.
12. **DOB consistency and privacy:** The assessment permits DOB as a recommendation input and search criterion but does not define conflict handling with stored DOB, matching precision, or authorization for name/DOB search results.
13. **Product lifecycle:** It requires active products at retrieval and recommendation generation but does not state what happens if a recommended product becomes inactive before registration.
14. **Pagination/default bounds:** Pagination or bounded retrieval is "wherever appropriate," but no page size, maximum results, ordering, or combined-filter behavior is specified.

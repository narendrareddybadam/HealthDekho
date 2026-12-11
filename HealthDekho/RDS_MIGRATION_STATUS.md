# HealthDekho RDS migration delivery status

**Target contract:** The trainer-provided `docs/rds-migration/trainer-schema.sql` is authoritative.

## Completed in the current working copy

- Preserved the original uploaded ZIP separately.
- Kept the trainer's schema and dummy-data scripts as supplied.
- Updated JPA table/column mappings for `insurance_products`, `customer_policies`, `premium_installments`, and `premium_payments`.
- Added `policy_term_years` to customer-policy persistence and retained a months-based compatibility getter for the current API.
- Added `HALF_YEARLY` support to policy calculation.
- Added the `InsuranceClaim` entity and repository for `insurance_claims`.
- Compiled all backend main Java sources successfully with `javac` against the dependency jars extracted from the original executable JAR.

## Not yet completed / deployment blockers

- `Customer` still maps to the legacy `customer` table because the trainer's `customers` table has no `password_hash` or `status`, while the current login service requires both. Database credentials in Elastic Beanstalk are separate and do not solve customer login credentials.
- AI recommendations still use the legacy `ai_recommendation_request` and `ai_recommendation_item` entities. They must be consolidated into `policy_recommendations` and corresponding read/write logic adapted.
- Payment processing needs a coordinated update: trainer schema enforces globally unique `transaction_reference`, while current multi-installment payment creates multiple rows using one reference. Installment `amount_paid` and `penalty_amount` semantics also need to be aligned with the supplied seed SQL.
- Full test suite, frontend build, PostgreSQL integration tests, and AWS deployment verification have not been run.

**Do not deploy this working copy to shared RDS yet.** Java compilation alone does not certify runtime database compatibility.

## Recommendation migration update (2026-11-27)

- Replaced the legacy `AiRecommendationRequest` and `AiRecommendationItem` entities with `PolicyRecommendation`, mapped to the trainer's `policy_recommendations` table and exact column names.
- Replaced both legacy repositories with `PolicyRecommendationRepository`.
- Updated recommendation persistence to save one row per recommended product using `customer_goal`, `customer_age`, `recommendation_reason`, `suitability_description`, and `ai_model`.
- Updated the recommendation API response to return `recommendationIds` instead of a request ID (the trainer schema has no recommendation-request parent record).
- Updated the frontend result heading to display the saved recommendation IDs.
- Updated recommendation persistence unit tests for the consolidated entity/repository.
- Removed the old request/item entity and repository source files so Hibernate does not expect those legacy tables.

### Verification for this update

- All backend main Java sources compile successfully with `javac` using the dependency JARs already present in the original executable package.
- Maven tests could not be run: Maven Wrapper could not download Maven 3.10.1 because the environment could not fetch the distribution.
- Frontend Vite build could not be run: the supplied `node_modules` is missing the platform-specific Rolldown native binding (`@rolldown/binding-linux-x64-gnu`).
- The trainer schema has no columns for recommendation rank, a separate suitability enum, or selected-for-registration state. Suitability is retained as descriptive text; rank and selection state are not persisted because adding columns would violate the trainer's exact schema.

## Premium payment compatibility audit (2026-11-27)

The payment entity column mappings already match the trainer's `premium_payments` table (`receipt_number`, `premium_paid`, `penalty_paid`, `payment_method`, and unique `transaction_reference`). The installment entity maps to the trainer's `premium_installments` columns.

Two material behavior conflicts were confirmed by comparing the capstone assessment with the trainer SQL and seed data:

1. The capstone explicitly requires selecting one or multiple installments for a payment. The current service creates one `premium_payments` row per selected installment but assigns the same external transaction reference to each row. The trainer schema makes `transaction_reference` globally unique, so multi-installment payment in one transaction will violate the database constraint. The trainer schema has no payment-batch/group identifier to represent one external transaction across several installment rows. The migration must not fabricate unique gateway references or weaken the trainer's unique constraint. This requires the trainer to decide whether to (a) allow a separate payment transaction/reference per installment, (b) add a payment-batch design/column/table, or (c) change the unique-reference requirement.
2. The trainer's seed SQL computes installment `amount_paid` as `SUM(premium_paid + penalty_paid)` and stores total penalty separately in `penalty_amount`. The current application treats installment `paid_amount` as premium-only. A correct change must update every outstanding-balance, status, dashboard, and claim-compliance calculation to derive premium paid as `amount_paid - penalty_amount`; changing only the write path would misstate outstanding premiums and claims compliance.

No unsafe workaround was applied for these conflicting behaviors. This is a deployment blocker pending the trainer's decision on the transaction-reference design. The existing payment source mappings compile, but payment runtime behavior is not certified against the trainer's seed schema.


## Entity-to-schema contract pass (2026-11-27)

- Corrected `CustomerPolicy.policy_number` mapping length from 50 to the trainer schema's `VARCHAR(40)`.
- Corrected `CustomerPolicy.premium_frequency` mapping length from 30 to the trainer schema's `VARCHAR(20)`.
- Tightened `total_premium_payable` validation to require a value greater than zero, matching the trainer schema's `CHECK (total_premium_payable > 0)`.
- Rechecked the seven entity table mappings. Six application entities map to trainer table names (`insurance_products`, `customer_policies`, `premium_installments`, `premium_payments`, `policy_recommendations`, `insurance_claims`). `Customer` remains on the legacy `customer` table because authentication still depends on `password_hash` and `status`, neither of which exists in the trainer's `customers` table.
- This is a static source-mapping review, not a PostgreSQL integration test. Customer migration and runtime verification remain blocked pending the trainer's authentication design.

## 2026-11-27 – Shared customer password decision applied

Trainer clarified that there is no password column in the shared RDS schema. Every registered customer email uses the same password held in the Elastic Beanstalk environment secret. The screenshot shows the environment variable name `INSURANCE_ADMIN_PASSWORD`; the application reads that value through `security.customer.shared-password`.

Changes applied in this working copy:
- `Customer` now maps to the trainer's `customers` table and its seven supplied columns (`customer_id`, `customer_name`, `date_of_birth`, `email`, `phone_number`, `address`, `created_at`).
- Removed customer `password_hash`, `status`, and `updated_at` persistence mappings.
- `CustomerDetailsService` verifies that the submitted email exists in RDS and supplies the same BCrypt-encoded environment password to Spring Security for each customer.
- `application.properties` and `application-prod.properties` resolve the secret from `INSURANCE_ADMIN_PASSWORD`; no password value is committed to source control.

Security/operational note: this is a shared credential by explicit trainer direction. Every customer account has the same password. Keep the environment secret private and rotate it if exposed. Configure `INSURANCE_ADMIN_PASSWORD` in the Elastic Beanstalk environment before enabling login.

Verification limitation: Maven compilation could not be rerun in this environment because the Maven wrapper attempted to download Maven 3.10.1 and network access to Maven Central was unavailable. No successful build is claimed for this change.

## 2026-11-27 – Removed unsupported policy-number sequence dependency

- Confirmed the trainer-provided schema does not create `policy_number_seq` (or any custom sequence object).
- Replaced `PolicyNumberGenerator`'s native `SELECT nextval('policy_number_seq')` call with a year-prefixed UUID-derived suffix. This avoids requiring an unprovided database object and fits `customer_policies.policy_number VARCHAR(40)`.
- Rewrote `PolicyNumberGeneratorTest` to verify the generated format, column-length compatibility, and uniqueness across separate calls.
- Searched backend production sources for other `nextval`, `currval`, or custom `_seq` dependencies; none remain.
- Verification: Maven is not installed in this execution environment, so the updated unit test and full suite have not been run. This is a source-level correction, not proof of runtime or AWS compatibility.

## 2026-11-27 – Frontend and build-tool verification checkpoint

- Rechecked the frontend build using the project's installed Node.js 22.16.0 and npm 10.9.2.
- `npm run build` could not start because the checked-in `node_modules/.bin/vite` launcher is not executable in this environment (`Permission denied`).
- Invoking Vite directly with Node confirmed the deeper dependency issue: the platform-specific optional package `@rolldown/binding-linux-x64-gnu` is missing. The build therefore remains unverified; no generated frontend bundle is being claimed as current.
- Rechecked backend Maven execution. `mvnw` itself is not executable, and invoking it through `sh` attempts to download Maven 3.10.1 from Maven Central. The download failed in this environment, so Maven tests remain unrun.
- Reviewed the payment workflow against the trainer schema and seed-data accounting. The application currently stores premium-only paid totals in `premium_installments.amount_paid`, while the trainer's seed script sets `amount_paid = SUM(premium_paid + penalty_paid)` and separately stores total `penalty_amount`. This affects all outstanding-balance and compliance calculations. A coordinated change is required across payment processing, installment schedule/history, dashboard/search, and claim-compliance logic; no partial write-only change was made.
- The globally unique `premium_payments.transaction_reference` still conflicts with the capstone's single external transaction spanning multiple selected installments. This remains a trainer decision, not something the migration should bypass by fabricating references.

## Current verification boundary

- Source-level entity mapping and earlier `javac` main-source compilation are recorded above.
- No successful current Maven test run, Vite production build, PostgreSQL integration test, or AWS Elastic Beanstalk/RDS deployment test is available.
- Do not deploy until the payment transaction design is resolved and the application is tested against a disposable PostgreSQL database initialized from the exact trainer schema and seed SQL.

## Premium installment accounting implementation update (2026-11-27)

- Updated `PremiumInstallment` so the persisted trainer-schema `amount_paid` value represents total collected (premium plus penalty), while persisted `penalty_amount` represents cumulative penalty.
- `getPaidAmount()` now returns premium principal paid (`amount_paid - penalty_amount`) for outstanding-premium, completion, and schedule calculations. `getAmountPaid()` exposes the raw persisted total.
- Added `applyPayment(premiumPayment, penaltyPayment)` to update both persisted totals consistently; retained a premium-only overload for existing callers/tests.
- Updated `PremiumPaymentProcessingService` to calculate the penalty before applying the installment update and to persist the premium and penalty portions separately in `premium_payments`.
- Compiled all backend main Java sources successfully with `javac` against the dependency JARs extracted from the supplied executable JAR.
- Maven tests and PostgreSQL integration tests remain unrun. The global unique `transaction_reference` conflict for a single transaction covering multiple installments remains unresolved and must not be bypassed with fabricated references.

## JPA nullability contract correction (2026-11-27)

- Compared `PremiumPayment` field validation with the trainer's `premium_payments` DDL.
- The DDL declares `transaction_reference VARCHAR(100) UNIQUE` without `NOT NULL`; PostgreSQL therefore permits NULL references while enforcing uniqueness for non-NULL values. Removed the Java `nullable=false` and `@NotBlank` requirements so the entity does not reject values allowed by the schema.
- The DDL declares `payment_method VARCHAR(30)` without `NOT NULL`; removed the Java `@NotBlank` and constructor requirement for this optional field.
- This change aligns nullability with the supplied DDL; it does not resolve the business-level issue of one external transaction covering multiple installment rows when the same non-NULL reference is reused.
- Maven/JPA runtime validation and PostgreSQL integration tests remain pending.

## PostgreSQL TIMESTAMP Java type alignment (2026-11-27)

- Trainer DDL uses PostgreSQL `TIMESTAMP` (without time zone) for `created_at` fields and `insurance_claims.decision_timestamp`.
- Changed `CustomerPolicy.createdAt`, `PremiumPayment.createdAt`, `InsuranceClaim.createdAt`, and `InsuranceClaim.decisionTimestamp` from `Instant` to `LocalDateTime`, including lifecycle initialization and getters.
- `Customer.createdAt` and `PolicyRecommendation.createdAt` were already `LocalDateTime` and remain unchanged.
- Searched backend Java sources for non-entity callers of the affected getters; no direct usages were found in the inspected source tree.
- This aligns Java temporal types with the supplied PostgreSQL `TIMESTAMP` semantics. Maven compilation, serialization regression tests, and PostgreSQL integration validation remain pending; no runtime compatibility claim is made.


## JPA nullable/default metadata alignment (2026-11-27)

Applied in this writable delivery copy:
- `CustomerPolicy.policy_status` and `created_at`: removed `nullable=false`, matching the trainer schema's nullable columns with defaults.
- `InsuranceProduct.min_entry_age` and `max_entry_age`: removed Bean Validation `@NotNull` while retaining range checks; `active` no longer declares `nullable=false`.
- `PremiumInstallment.penalty_amount`, `amount_paid`, and `payment_status`: removed JPA `nullable=false` and Bean Validation `@NotNull` for the trainer's nullable/defaulted columns. Application constructor still initializes amount paid to zero and status to `PENDING`.
- `PremiumPayment.penalty_paid` and `created_at`: removed JPA `nullable=false` and Bean Validation `@NotNull`; the constructor continues to initialize created_at and requires a nonnegative penalty value for application-created payment records.

Verification:
- Compared these mappings directly with `healthdekho-backend/src/main/resources/schema.sql`, which is the trainer-provided schema copy.
- Compiled all 85 backend main Java source files successfully using `javac` with dependency JARs extracted from the supplied executable JAR. The only compiler output was a deprecation note in `PremiumPaymentProcessingService`.
- Maven test suite, frontend production build, and live PostgreSQL/RDS integration tests have not been run.
- The global unique `transaction_reference` versus multi-installment single-transaction design remains unresolved. Do not deploy until the trainer confirms the intended payment design and integration tests pass.

## 2026-11-27 – Payment flow aligned to trainer RDS uniqueness

Trainer direction was to follow the shared RDS schema as supplied. The application payment flow has therefore been narrowed to one installment per payment request/reference:

- Backend rejects requests containing anything other than exactly one installment. The request DTO also validates a maximum list size of one.
- Frontend installment selection now uses single-select radio controls, removes the select-all action, and explains that each installment requires its own payment transaction/reference.
- The existing `premium_payments.transaction_reference` uniqueness is preserved. No synthetic/fabricated transaction references, schema changes, or payment-batch columns/tables were introduced.
- Payment accounting follows the trainer seed convention: `premium_installments.amount_paid` accumulates premium plus penalty, while `penalty_amount` accumulates the penalty portion. Premium paid for outstanding-balance calculations is derived as `amount_paid - penalty_amount`.
- Removed the no-op policy `FULLY_PAID` update path. `customer_policies.policy_status` remains within the trainer schema's allowed values; payment completion is derived from installment balances.
- Added a service test for rejecting multiple installment IDs under one transaction reference and updated existing payment tests to no longer expect a policy-status transition.

### Verification after payment-flow change

- All 85 backend main Java source files compile successfully with `javac` against the dependency JARs extracted from the supplied executable package.
- Frontend build remains unverified: `npm run build` cannot execute the local Vite launcher (`Permission denied`), and direct Node invocation confirms the checked-in dependencies are missing the platform-specific Rolldown native binding `@rolldown/binding-linux-x64-gnu`.
- Maven/JUnit suite remains unrun because Maven 3.10.1 cannot be downloaded in this environment. PostgreSQL integration and AWS deployment checks remain outstanding.
- The original uploaded ZIP remains untouched. The updated ZIP is a source/package migration artifact, not a claim of completed live RDS deployment certification.

## Follow-up verification pass (2026-11-27)

- Confirmed `Customer` now maps to `customers` with exactly the seven supplied columns; it no longer persists password, status, or updated-at fields.
- Confirmed all seven trainer table names are represented by the current entities: `customers`, `insurance_products`, `customer_policies`, `premium_installments`, `premium_payments`, `policy_recommendations`, and `insurance_claims`.
- Confirmed backend `schema.sql` is byte-for-byte identical to `docs/rds-migration/trainer-schema.sql`, and backend `data.sql` is byte-for-byte identical to `docs/rds-migration/trainer-dummy-data.sql`.
- Confirmed production profile uses `ddl-auto=none` and external environment variables for RDS credentials, JWT secret, frontend origin, Bedrock model, and shared customer password.
- Confirmed the payment page uses a single-choice radio control and the backend rejects any payment request containing other than exactly one installment ID. This is the compatible behavior for a globally unique transaction reference when the schema has no payment-batch identifier.
- Confirmed installment principal paid is calculated as raw `amount_paid - penalty_amount`; schedule, search, outstanding-balance and payment-status paths use the principal-paid getter. The raw getter remains available for the trainer-schema `amount_paid` value.
- Replaced the stale RDS migration README, which previously described the old schema mapping as unfinished, with the current status and deployment verification checklist.

### Remaining verification boundary

- Backend Java main-source compilation was previously successful with `javac` against the dependency JARs extracted from the supplied executable JAR. Repeat after any further source edits.
- Maven tests, frontend production build, disposable PostgreSQL integration tests, and AWS deployment checks remain unverified. The frontend dependency tree supplied in the ZIP lacks its Linux Rolldown native binding; Maven wrapper download was unavailable in the prior environment.
- The shared customer password is trainer-directed but is a security tradeoff: every customer email uses the same password. It must be stored only in Elastic Beanstalk environment configuration/secret management, not in the ZIP or source control.
- Refined the payment UI copy to clearly state that one installment is selected and paid per transaction.
- Re-ran `javac` after the source migration pass: all 85 backend main Java files compile successfully against the dependency JARs from the supplied executable package.
- Re-ran `npm run build`; it remains blocked because the supplied `node_modules/.bin/vite` launcher returns `Permission denied`. This is an environment/dependency packaging issue, not a successful frontend build.
- Rebuilt the complete project ZIP and verified all archive entries (`testzip()` returned no corrupt entry).

**Functional trade-off to disclose:** the original capstone FR-4 allows selecting one or multiple installments. The trainer's exact RDS schema has a globally unique payment transaction reference but no payment-batch relationship. This build follows the trainer's RDS constraint by limiting one payment request to one installment. If the assessment requires multi-installment selection to remain unchanged, the trainer must approve a schema-level batch/group design; the application must not simulate one external transaction as several fabricated references.

## 2026-11-27 – Disposable PostgreSQL verification harness prepared

- Added `docker-compose.rds-test.yml` to launch an isolated PostgreSQL 16 database on localhost port 55432. It initializes only from the exact trainer schema and dummy-data SQL files.
- Added `scripts/rds-postgres-smoke-test.sql` to assert the seven-table contract, expected trainer seed counts (5 customers, 4 products, 3 policies, 3 payments), the unique transaction-reference constraint, and installment accounting consistency.
- Added `scripts/run-rds-local-smoke-test.sh` and `RDS_LOCAL_TESTING.md` with safe local run/cleanup instructions. The harness explicitly warns against connecting to shared/production RDS.
- Confirmed `schema.sql` and `data.sql` in backend resources are byte-for-byte identical to the trainer-provided SQL files.
- Confirmed all seven JPA entity table annotations map to the seven trainer table names.
- Recompiled all 85 backend production Java source files successfully using the dependency jars already extracted from the original executable package.
- The PostgreSQL smoke test could not be executed in this environment because Docker, Docker Compose, and PostgreSQL client/server binaries are unavailable. The script correctly stops with an explicit prerequisite error; no PostgreSQL runtime pass is claimed.

### Current verification boundary

The schema/seed byte comparison, entity table-name inspection, Java source compilation, and test-harness shell syntax check passed. The disposable PostgreSQL smoke test, Hibernate schema validation, Maven test suite, frontend production build, full API integration tests, and AWS deployment test remain unexecuted. Continue to treat deployment as pending until those checks are completed in an environment with PostgreSQL/Docker and the required build tooling.

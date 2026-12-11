# HealthDekho – Trainer RDS Schema Migration Audit

## Source of truth

The supplied `schema 1.sql` is the target database contract. The supplied `data 1.sql` is the trainer's sample-data script. The existing project ZIP and its `docs/source/HealthDekho-Capstone-Requirements.docx` describe the current implementation and original assessment contract.

The trainer schema defines **7 tables**:

1. `customers`
2. `insurance_products`
3. `customer_policies`
4. `premium_installments`
5. `premium_payments`
6. `policy_recommendations`
7. `insurance_claims`

## Current project inventory

- Backend: Spring Boot / Spring Data JPA, with entities for `Customer`, `InsuranceProduct`, `CustomerPolicy`, `PremiumInstallment`, `PremiumPayment`, `AiRecommendationRequest`, and `AiRecommendationItem`.
- Current entity table names are singular for the first five tables and use two AI recommendation tables.
- No insurance-claim entity or claim-processing feature is present.
- `src/main/resources/schema.sql` is empty.
- `src/main/resources/data.sql` inserts into the old singular table names and old recommendation tables.
- Production profile reads RDS credentials from `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`; this configuration can remain external to the schema.

## Table and column mapping

### `customer` → `customers`

| Current project | Trainer schema | Required change |
|---|---|---|
| `customer` | `customers` | Rename mapped table |
| `full_name` | `customer_name` | Rename column; trainer length is 100 |
| `phone` | `phone_number` | Rename column; trainer length is 15 and NOT NULL |
| no field | `address` | Add optional address field |
| `created_at` | `created_at` | Keep column; align timestamp mapping/default |
| `password_hash` | no equivalent | Authentication blocker; cannot query credentials from this table |
| `status` | no equivalent | Remove from persistent mapping or obtain a separately approved source |
| `updated_at` | no equivalent | Remove from persistent mapping |

Trainer table columns: `customer_id`, `customer_name`, `date_of_birth`, `email`, `phone_number`, `address`, `created_at`.

### `insurance_product` → `insurance_products`

| Current project | Trainer schema | Required change |
|---|---|---|
| `insurance_product` | `insurance_products` | Rename table |
| `term_months` | `policy_term_years` | Change storage and all calculations/API fields from months to years |
| `product_code` length 50 | length 30 | Align length |
| `policy_name` length 200 | length 150 | Align length |
| `premium_frequency` length 30 | length 20 | Align length |
| numeric precision 19,2 | 15,2 | Align precision |

Trainer table columns: `product_id`, `product_code`, `policy_name`, `policy_type`, `policy_term_years`, `sum_insured`, `premium_frequency`, `premium_amount`, `min_entry_age`, `max_entry_age`, `active`.

### `customer_policy` → `customer_policies`

| Current project | Trainer schema | Required change |
|---|---|---|
| `customer_policy` | `customer_policies` | Rename table |
| `start_date` | `policy_start_date` | Rename column |
| `maturity_date` | `policy_maturity_date` | Rename column |
| no field | `policy_term_years` | Add persisted term |
| `status` | `policy_status` | Rename and enforce allowed values `ACTIVE`, `LAPSED`, `MATURED` |
| existing unique `(customer_id, product_id)` | same | Keep constraint |
| numeric precision 19,2 | 15,2 | Align precision |

Important: current `markFullyPaid()` writes `FULLY_PAID`, which is not permitted by the trainer's `policy_status` CHECK constraint. Payment completion must be represented separately (derived from installments) unless the trainer changes the schema.

### `premium_installment` → `premium_installments`

| Current project | Trainer schema | Required change |
|---|---|---|
| `premium_installment` | `premium_installments` | Rename table |
| `scheduled_amount` | `premium_amount` | Rename column |
| `paid_amount` | `amount_paid` | Rename column and align semantics with trainer seed/update SQL |
| no field | `penalty_amount` | Add field |
| existing installment uniqueness | same | Keep `(policy_id, installment_number)` |

Trainer allowed statuses: `PENDING`, `PARTIALLY_PAID`, `PAID`, `OVERDUE`.

### `premium_payment` → `premium_payments`

| Current project | Trainer schema | Required change |
|---|---|---|
| `premium_payment` | `premium_payments` | Rename table |
| no field | `receipt_number` | Add required receipt generation |
| `amount_paid` | `premium_paid` | Rename column |
| `penalty_amount` | `penalty_paid` | Rename column |
| `transaction_reference` composite unique with installment | unique by itself | Align to global unique constraint |
| `created_at` | `created_at` | Keep; use database default or compatible mapping |

Important: current payment processing can split one submitted payment across multiple installments while reusing one transaction reference. The trainer schema requires that reference to be globally unique per payment row. This behavior needs an explicit mapping decision (for example, one unique reference per installment allocation or restricting a request to one installment).

### `ai_recommendation_request` + `ai_recommendation_item` → `policy_recommendations`

The two current entities/repositories must be replaced by the trainer's single table. The target table stores one row per customer/product recommendation with: `recommendation_id`, `customer_id`, `product_id`, `customer_goal`, `customer_age`, `recommendation_reason`, `suitability_description`, `ai_model`, `created_at`.

The trainer table does not contain equivalents for current request/item fields such as `preferred_term`, `preferred_policy_type`, `model_version`, `prompt_version`, `rank_order`, `suitability` as a separate enum-like field, or `selected_for_registration`. These cannot be persisted exactly without adding columns or using a separately approved storage design. Recommendation response ordering can still be returned from the live AI response, but historical rank/selection metadata is not represented in the target schema.

### New `insurance_claims`

The trainer schema adds `insurance_claims`, but the current project has no corresponding entity, repository, service, controller, or UI. The supplied capstone assessment document labels claims as a future enhancement sample and says those future sample records should not be loaded for the current assessment unless the claim capability is implemented. The trainer's current RDS schema nevertheless includes this table. A JPA entity can map the table without adding an unrequested claim workflow/UI.

## Configuration and scripts

- `application-prod.properties` already reads `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` externally. Keep this pattern; never hardcode production RDS credentials.
- `application.properties` contains local development defaults and can remain local-only; do not use it for production deployment.
- Replace the empty project `schema.sql` with the trainer's exact DDL, and replace/update the old `data.sql` so it no longer inserts into obsolete table names. Keep sample-data loading opt-in for local/test environments, not production RDS startup.

## Blocking decisions / risks before a deployment-ready ZIP

1. **Customer authentication:** `CustomerDetailsService` currently authenticates by reading `Customer.passwordHash`. The trainer's `customers` table has no password column. The RDS password supplied through Elastic Beanstalk is only the database login credential; it is not a customer's login password. Authentication needs a separate approved credential store/provider (for example, a separate identity table/service or identity provider) or a trainer-approved schema change. No secure working solution can be inferred from the supplied files.
2. **Payment reference semantics:** a unique `transaction_reference` per payment row conflicts with the current one-reference/multiple-installment allocation behavior.
3. **Recommendation metadata:** the single target recommendation table cannot preserve all fields from the current two-table recommendation model.
4. **Policy completion status:** `FULLY_PAID` is invalid in the trainer's `policy_status` constraint and must not be persisted there.

## Build verification limitation during this audit

The project includes Java 21 and a Maven wrapper, but the wrapper attempted to download Maven 3.10.1 and the download was unavailable in this environment. There is no system `mvn` executable. A fresh Maven build/test therefore could not be run during this audit. This must be retried in an environment with Maven/dependency access before calling the ZIP build-verified.

# HealthDekho – Trainer AWS RDS schema migration

## Current status: schema-aligned source package; deployment verification still pending

The trainer-provided `trainer-schema.sql` is the authoritative database contract and defines exactly seven tables:

1. `customers`
2. `insurance_products`
3. `customer_policies`
4. `premium_installments`
5. `premium_payments`
6. `policy_recommendations`
7. `insurance_claims`

The backend resource scripts are byte-for-byte copies of the trainer-supplied files:

- `healthdekho-backend/src/main/resources/schema.sql` matches `docs/rds-migration/trainer-schema.sql`.
- `healthdekho-backend/src/main/resources/data.sql` matches `docs/rds-migration/trainer-dummy-data.sql`.

Production Hibernate schema mutation is disabled (`spring.jpa.hibernate.ddl-auto=none`). Apply the trainer DDL and sample data only through an approved database process. Do not run the sample-data script against shared/production RDS unless the trainer approves it.

## Application alignment

- Customer persistence maps to `customers`; the shared login password is read from the `INSURANCE_ADMIN_PASSWORD` environment variable and is not stored in RDS.
- Product, policy, installment, payment and recommendation persistence map to the corresponding trainer tables and column names.
- Recommendations are stored as one `policy_recommendations` row per customer/product result. Fields not represented by the trainer table are not persisted as invented columns.
- `InsuranceClaim` maps the supplied `insurance_claims` table. This mapping does not claim that a complete claims workflow is implemented.
- Policy term persistence uses `policy_term_years`; compatibility API logic may expose a months-based value where existing frontend contracts require it.
- Installment accounting follows the trainer seed convention: `amount_paid` is total collected (premium plus penalty), and `penalty_amount` is the cumulative penalty portion. Premium principal paid is derived as `amount_paid - penalty_amount`.
- `policy_status` is kept within the trainer's allowed values. Payment completion is derived from installment records rather than writing an unsupported `FULLY_PAID` value.

## Payment transaction rule

The trainer schema makes `premium_payments.transaction_reference` globally unique and provides no payment-batch table or group identifier. Accordingly, the application accepts exactly one installment per payment request. Each installment payment must have its own genuine transaction reference from the payment source. The UI uses single selection, and the backend rejects requests containing zero or multiple installment IDs. The unique constraint is not weakened and references are not fabricated.

## Customer shared-password configuration

The trainer explicitly confirmed that all registered customer emails use one shared customer login password supplied through the environment. Configure `INSURANCE_ADMIN_PASSWORD` in the Elastic Beanstalk environment. This is separate from the RDS connection password (`DB_PASSWORD`) and the JWT signing secret (`HEALTHDEKHO_JWT_SECRET`). Because all customer emails share one login password, keep it private and rotate it if exposed.

## Production environment variables

Configure these values in the Elastic Beanstalk environment or the approved secret/configuration mechanism; never commit actual secret values:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `HEALTHDEKHO_JWT_SECRET`
- `INSURANCE_ADMIN_PASSWORD`
- `FRONTEND_URL`
- `BEDROCK_CONVERSE_MODEL`

The AWS region for Bedrock is currently configured as `ap-south-1` in the production properties file; verify that this matches the deployment account and model availability.

## Verification still required before deployment

- Run the complete Maven test suite in an environment with the Maven distribution available.
- Run the frontend production build after installing dependencies for the target OS/architecture.
- Start a disposable PostgreSQL instance, apply the exact trainer schema and dummy data, then run Hibernate validation and end-to-end API tests against it.
- Verify customer login, recommendations, registration, installment generation, partial payment, late penalty, payment history and authorization behavior against seeded records.
- Verify Elastic Beanstalk environment variables, RDS network access/security groups, Bedrock permissions/model availability and frontend CORS.

A successful Java source compilation and ZIP integrity check are not substitutes for these runtime tests. Do not label the package production-ready until they pass.

## Disposable PostgreSQL verification

A local-only PostgreSQL 16 smoke-test harness is included at the project root. With Docker Compose v2 installed, run `./scripts/run-rds-local-smoke-test.sh`. It uses a disposable local database, loads the exact trainer SQL files, and verifies the seven tables, expected sample row counts, unique payment reference constraint, and seeded installment accounting. It does not contact AWS. See `RDS_LOCAL_TESTING.md` for details. This harness has been prepared but was not executable in the packaging environment because Docker/PostgreSQL tools were unavailable.

# HealthDekho Development Audit Status

Audit baseline: uploaded `HealthDekho(1).zip`, the included `docs/source/HealthDekho-Capstone-Requirements.docx`, and trainer-provided `schema 1.sql` / `data 1.sql` files.

## Scope reviewed

- Frontend React routes and customer pages: login, dashboard, available products, recommendations, policy registration, policy search, and premium payments.
- Backend REST controllers and service/repository/entity layers for authentication, customer profile/dashboard, products, recommendations, policy registration/search, and premium payment processing.
- Seven trainer-schema entity mappings and production/development configuration.
- SQL seed files and the local PostgreSQL smoke-test harness.

## Checks performed in this environment

| Check | Result | Notes |
|---|---|---|
| Original ZIP integrity | PASS | `zipfile.testzip()` returned no corrupt member. |
| Trainer schema/resource comparison | PASS | `schema.sql` is byte-identical to `docs/rds-migration/trainer-schema.sql`. |
| Trainer data/resource comparison | PASS | `data.sql` is byte-identical to `docs/rds-migration/trainer-dummy-data.sql`. |
| Java main-source compilation | PASS | 85 Java source files compiled with Java 21 and the available application dependency JARs. |
| Frontend ESLint | PASS after fixes | ESLint reported no issues after removing an unused variable and correcting the policy-search effect. |
| Frontend Vite production build | BLOCKED | This Linux environment lacks the optional `@rolldown/binding-linux-x64-gnu` native package. Re-run `npm ci` and `npm run build` on the development machine. |
| Maven/JUnit test suite | NOT RUN | Maven is not installed and the Maven wrapper could not download Maven 3.10.1 in this network-restricted environment. |
| PostgreSQL schema/data runtime test | NOT RUN | Docker/PostgreSQL binaries are unavailable in this environment. Use the included local Docker smoke-test harness. |
| Browser/manual end-to-end test | NOT RUN | Requires the user's local browser, backend, PostgreSQL and (for live AI) AWS Bedrock credentials. |

## Important specification alignment notes

1. The assessment specifies FR-1 through FR-5 as current scope and identifies claim assessment/approval as future enhancement FE-1. The trainer's later RDS schema includes `insurance_claims`; the project maps that table, but this does not mean a claims workflow is part of the current assessment scope.
2. The assessment's payment requirement describes selecting one or multiple installments. The trainer schema gives each `premium_payments` row one globally unique `transaction_reference` and has no payment-batch table. The current implementation therefore accepts one installment per payment request/reference. This preserves the trainer's database constraint but is a specification trade-off to confirm with the trainer if multi-installment single-transaction support is still expected.
3. The trainer-directed shared customer password is supplied through `INSURANCE_ADMIN_PASSWORD`; no customer password column is added to RDS. This is distinct from `DB_PASSWORD` (database login) and `HEALTHDEKHO_JWT_SECRET` (token signing secret).
4. The trainer schema persists recommendation output in `policy_recommendations`; it does not contain the separate recommendation-request and recommendation-item tables described in the assessment's illustrative logical design.

## Current conclusion

The package is prepared for the user's local development verification, but it is **not certified fully tested**. A successful Java source compile and frontend lint do not replace Maven tests, a Vite production build, PostgreSQL integration tests, live Bedrock verification, or browser-based end-to-end testing. Complete the manual checklist in `DEVELOPMENT_TESTING_GUIDE.md` and resolve every failure before starting deployment.

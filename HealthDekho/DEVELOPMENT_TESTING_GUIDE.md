# HealthDekho — Local Development Testing Guide

This guide is for development verification only. Do not point the test harness at the trainer's shared RDS or any production database.

## 1. Prerequisites

- Java 21 JDK
- Node.js 22 LTS (22.12+ recommended) and npm
- Maven 3.10.1 (or use the included Windows Maven wrapper after network access is available)
- PostgreSQL 16, or Docker Desktop with Docker Compose v2
- AWS credentials and access to the configured Bedrock model only when testing live AI recommendations

## 2. Prepare a local PostgreSQL database

### Option A — Docker (recommended)

From the project root, run in Git Bash or WSL:

```bash
bash scripts/run-rds-local-smoke-test.sh
```

The harness starts a disposable PostgreSQL 16 database on `localhost:55432`, applies the exact trainer schema and seed scripts, runs read-only assertions, and removes the container/volume afterwards. To keep the local test database for application testing:

```bash
KEEP_RDS_TEST_DB=1 bash scripts/run-rds-local-smoke-test.sh
```

Never enter shared RDS credentials into this local harness.

### Option B — Existing local PostgreSQL

Create a local development database named `healthdekho_db`, then execute these files in order:

1. `healthdekho-backend/src/main/resources/schema.sql`
2. `healthdekho-backend/src/main/resources/data.sql`

Use only a disposable local database. The seed script is designed for the trainer schema and should not be executed against a shared or production database without the trainer's approval.

## 3. Configure backend environment

The backend uses `application.properties` for local development. Set these environment variables before starting it:

- `HEALTHDEKHO_JWT_SECRET`: a long random development-only secret.
- `INSURANCE_ADMIN_PASSWORD`: the shared customer password supplied by your trainer.
- `BEDROCK_CONVERSE_MODEL`: the Bedrock model identifier configured for your AWS account. Live recommendation requests also require valid AWS credentials and access in `ap-south-1`.

PowerShell example (replace the placeholder values locally; do not commit them):

```powershell
$env:HEALTHDEKHO_JWT_SECRET = "replace-with-a-long-random-local-secret"
$env:INSURANCE_ADMIN_PASSWORD = "the-trainer-provided-shared-password"
$env:BEDROCK_CONVERSE_MODEL = "your-configured-bedrock-model-id"
```

The local datasource defaults in `application.properties` are `jdbc:postgresql://localhost:5432/healthdekho_db`, username `postgres`, password `postgres`. Change them to match your local PostgreSQL installation if needed. Backend local port: `8081`.

## 4. Start and verify backend

From `healthdekho-backend` in PowerShell:

```powershell
.\mvnw.cmd test
```

If Maven 3.10.1 is already installed, use:

```powershell
mvn test
```

Then start the application:

```powershell
.\mvnw.cmd spring-boot:run
```

Or with installed Maven:

```powershell
mvn spring-boot:run
```

Confirm the startup log reports the application listening on port 8081 and that JPA starts without schema/column errors.

## 5. Start and verify frontend

Open a second terminal in `healthdekho-frontend`:

```powershell
npm ci
npm run lint
npm run build
npm run dev
```

The frontend `.env` points to `http://localhost:8081/api`. Vite normally starts at `http://localhost:5173`.

## 6. Manual functional test checklist

Use the trainer's local seed customer email addresses and the trainer-provided shared password. Do not write the password into source files or screenshots.

### FR-1 — Authentication, dashboard and product discovery

- [ ] Login succeeds for a seeded customer with the correct shared password.
- [ ] Invalid password and unknown email show a safe, understandable error.
- [ ] Successful login redirects to the dashboard.
- [ ] Refreshing a protected page behaves correctly when the token is present/expired.
- [ ] Dashboard shows only the signed-in customer's policies.
- [ ] A customer with no policies sees a clear empty state.
- [ ] Available products include only active products.
- [ ] Products already registered by the customer are excluded.
- [ ] Register action opens the registration form with the chosen product prefilled.

### FR-2 — AI recommendations

- [ ] Recommendation form accepts the supported goals/preferences and optional term/type inputs.
- [ ] Customer age is calculated from DOB on the backend.
- [ ] Products already owned or inactive are excluded.
- [ ] AI output can reference only products supplied from the database.
- [ ] Recommendation reasons and suitability are displayed clearly.
- [ ] Generated recommendations are persisted in `policy_recommendations`.
- [ ] Register action from a recommendation prepopulates the chosen product.
- [ ] AI provider failure is shown clearly and does not create fabricated recommendations.

### FR-3 — Policy registration

- [ ] Product details are prefilled and customer details come from the authenticated profile.
- [ ] Start date defaults correctly and maturity date is calculated.
- [ ] Future DOB, ineligible age, invalid dates, zero/negative money and invalid terms are rejected.
- [ ] Duplicate customer/product registration is rejected according to the trainer's unique constraint.
- [ ] Total premium payable is correct for each frequency (MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY).
- [ ] Policy and all installments are persisted together; a failure rolls back the transaction.
- [ ] Success screen displays the generated policy identifier.

### FR-4 — Premium payments

- [ ] Policy lookup shows policy/customer details and totals.
- [ ] Installment schedule shows due date, grace date, amount and status.
- [ ] Partial payments are accepted and outstanding balance is recalculated.
- [ ] Payment above the outstanding premium is rejected.
- [ ] A late payment after the grace date applies the 10% penalty as implemented.
- [ ] Reusing a transaction reference is rejected.
- [ ] Payment history is updated and the installment status is correct.
- [ ] Multiple installments are paid using separate requests/references. The trainer schema has one unique transaction reference per payment row and no payment-batch table.
- [ ] A policy is considered fully paid only when all applicable installments are paid; do not expect a `FULLY_PAID` value in `customer_policies.policy_status`.

### FR-5 — Customer policy search

- [ ] Search by policy identifier returns the matching policy.
- [ ] Search by customer name returns all matching policies, paginated.
- [ ] Search by policy identifier plus DOB returns a result only when both match.
- [ ] Invalid/empty criteria show validation feedback.
- [ ] No matches show a clear empty state.
- [ ] Results show the required policy and premium summary fields.

### Cross-cutting and responsive checks

- [ ] Customer A cannot view or pay Customer B's policy by changing an identifier.
- [ ] API calls without a valid JWT are rejected.
- [ ] Loading, success, empty and error states are understandable.
- [ ] Navigation works across all pages and logout/session expiry is handled.
- [ ] Test at desktop, tablet and mobile viewport sizes.
- [ ] Browser console has no uncaught errors and network requests have expected status codes.

## 7. Before deployment

Do not move to deployment until Maven tests pass, `npm run lint` and `npm run build` pass, PostgreSQL smoke tests pass, all applicable manual checks pass, live AI is verified if required, and unresolved trainer decisions are documented and approved.

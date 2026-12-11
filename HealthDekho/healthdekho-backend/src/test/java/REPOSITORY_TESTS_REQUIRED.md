# Repository tests still required — PostgreSQL test database

The seven Spring Data repositories are:
- CustomerRepository
- InsuranceProductRepository
- CustomerPolicyRepository
- PremiumInstallmentRepository
- PremiumPaymentRepository
- AiRecommendationRequestRepository
- AiRecommendationItemRepository

These require `@DataJpaTest` against an isolated PostgreSQL database because the application uses PostgreSQL-specific sequence and pessimistic-locking behavior. The current backend POM does not include H2 or Testcontainers, so adding fake Mockito tests for repository interfaces would not verify SQL, JPQL, constraints, relationships or locking.

## Required repository scenarios

### CustomerRepository
- `findByEmailIgnoreCase` matches case-insensitively and returns empty when absent.
- `existsByEmailIgnoreCase` returns true/false correctly.
- Unique email constraint rejects duplicates.
- Customer fields and date-of-birth mapping persist correctly.

### InsuranceProductRepository
- `findByActiveTrue` returns only active products.
- `findByProductCodeIgnoreCase` matches case-insensitively.
- `existsByProductCodeIgnoreCase` returns expected values.
- Unique product code constraint rejects duplicates.

### CustomerPolicyRepository
- Lookup by policy number is case-insensitive.
- Lookup by policy number and customer ID enforces ownership.
- `findByCustomer_CustomerId` returns only that customer's policies.
- Duplicate customer/product pair is rejected by the unique constraint (OQ-01 affects re-registration semantics).
- DOB and customer-name queries return correct matches.
- Pageable customer-name query returns correct page and eagerly fetches customer/product graph.

### PremiumInstallmentRepository
- Policy installments are returned ordered by installment number.
- `findSelectedInstallmentsForUpdate` filters by both selected IDs and policy ID.
- Pessimistic write lock query executes against PostgreSQL.
- `findAllForPolicies` returns only rows for supplied policy IDs.
- Unique policy/installment-number constraint rejects duplicates.

### PremiumPaymentRepository
- Payment history queries return newest-first order.
- Policy-level history query returns only payments for that policy.
- Transaction-reference lookup is case-insensitive.
- Unique transaction-reference constraint rejects duplicates (OQ-09 affects multi-installment transaction semantics).

### AiRecommendationRequestRepository
- Request persists and is linked to its customer.
- Customer request history is ordered newest-first.
- Foreign-key constraint rejects missing customer.

### AiRecommendationItemRepository
- Items are returned ordered by rank.
- Request/product existence lookup works.
- Unique request/product pair rejects duplicates.
- Foreign-key constraints reject missing request/product.

## Database constraints and entity integration
- Verify exactly the seven current-scope tables and their foreign keys.
- Verify money precision, date mapping and non-null/check constraints from the actual schema.
- Verify policy registration transaction rollback across policy and installments.
- Verify payment transaction rollback across payment rows, installments and policy status.
- Do not create or require future claim tables for this assessment scope.

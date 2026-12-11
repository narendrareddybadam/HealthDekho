# Entity migration matrix

| Existing persistence model | Trainer target | Current state | Remaining work / risk |
|---|---|---|---|
| `Customer` / `customer` | `customers` | Not migrated | Trainer table lacks `password_hash` and `status`; customer authentication design must be approved before this entity can be mapped without breaking login. |
| `InsuranceProduct` / `insurance_product` | `insurance_products` | Table and column mapping updated; policy duration is stored in years | Current API compatibility getter still exposes months. Verify frontend/API expectations and all duration rules. |
| `CustomerPolicy` / `customer_policy` | `customer_policies` | Table and target columns mapped; `policy_term_years` added | `FULLY_PAID` is not an allowed policy status; completion must be derived from installments. |
| `PremiumInstallment` / `premium_installment` | `premium_installments` | Table and amount columns mapped; penalty field added | Align `amount_paid`, penalty accumulation, and status transitions with trainer seed SQL. |
| `PremiumPayment` / `premium_payment` | `premium_payments` | Table and amount columns mapped; receipt number added; transaction-reference uniqueness changed to global | Multi-installment transactions currently reuse one reference; payment processing must generate unique row references or change its transaction model. |
| `AiRecommendationRequest` + `AiRecommendationItem` | `policy_recommendations` | Not migrated | Consolidate into one row per customer/product recommendation and adapt persistence/read logic. |
| No current entity | `insurance_claims` | Entity and repository added | Claims workflow/controllers are not part of the existing implemented feature set; decide whether entity-only integration is sufficient for this capstone. |

The trainer SQL remains the target contract. This matrix distinguishes source-code changes from items still requiring integration and runtime verification.

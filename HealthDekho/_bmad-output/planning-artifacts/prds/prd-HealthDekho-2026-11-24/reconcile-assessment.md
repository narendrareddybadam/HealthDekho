# Input reconciliation assessment — HealthDekho PRD

**Authoritative input:** `docs/source/HealthDekho-Capstone-Requirements.docx`  
**Compared artifact:** `_bmad-output/planning-artifacts/prds/prd-HealthDekho-2026-11-24/prd.md`  
**Assessment date:** 2026-11-24

## Method and scope

Read the DOCX locally from its ZIP package and extracted the document XML paragraphs and tables, including the functional-requirement field tables, current/future schema tables, and sample-data tables. Compared the complete source against the PRD’s functional requirements and acceptance criteria, platform/frontend/Java expectations, database requirements, sample-data disposition, future-scope handling, and source-to-PRD traceability. The source assessment is authoritative. This is an input reconciliation, not a general PRD quality review; the PRD was not edited.

## Findings

### 1. Payment transaction immutability is not carried through — Medium

**Source:** §5.2, `premium_payment` purpose: “Immutable premium payment transaction history.” §5.1 also requires relational integrity and auditability.  
**PRD:** §7 defines the `premium_payment` fields, unique transaction reference, positive amount, and indexes, but does not state that payment records are immutable/append-only. AC-32 requires recording and retaining payment history; AC-36 addresses atomicity, but neither prevents alteration or deletion of an already-recorded transaction.

**Impact:** A mutable payment row can undermine the source’s explicit historical/audit guarantee even if balances and writes are transactionally consistent.  
**Traceability gap:** The §10 row for assessment §§5.1–5.3 claims schema and relational verification, but does not identify a verification or disposition for immutable payment history.  
**Suggested reconciliation:** Carry the immutable-history requirement into §7 and verification (e.g. prohibit updates/deletes of posted payment records and represent corrections as separate auditable transactions), or explicitly record an owner-approved disposition. This does not prescribe a payment-correction business rule.

### 2. Java 21 expectation coverage is generalized; traceability overstates completeness — Medium

**Source:** §3 FR-2.E requires `Pattern matching with instanceof wherever appropriate`; FR-5.D calls for Stream-based entity-to-DTO transformation, `Collectors.groupingBy()` or another suitable collector, and `Optional` for single-record lookups. The source also names DTO records, Java Time/LocalDate, BigDecimal, YearMonth, switch/pattern matching, and pagination across the relevant flows.  
**PRD:** §6 captures records, Java Time/LocalDate, YearMonth, BigDecimal, Optional, Stream/collection filtering and mapping, and switch expressions or pattern matching for status handling. It does not explicitly preserve the `instanceof` expectation, collector requirement, or FR-5 entity-to-DTO transformation. The §10 traceability row says the Java expectations are covered by “Java idioms” without identifying these gaps.

**Impact:** An implementation could satisfy the PRD’s generalized language while omitting several assessable Java 21 expectations from the capstone.  
**Suggested reconciliation:** Name the applicable FR-2.E and FR-5.D expectations in §6 or flow-specific criteria, and narrow the §10 coverage claim to the expectations actually represented. Retain the source’s “wherever appropriate” qualification rather than requiring artificial use of a language feature.

## Coverage and disposition notes

- FR-1 through FR-5 are substantially and accurately represented: customer-scoped dashboard fields, product discovery and registration entry, recommendation inputs/output/persistence, registration validations/calculations/schedule, payment lookup/schedule/penalty/history, and search criteria/results/validation/pagination all have PRD counterparts. The PRD also appropriately keeps unresolved business-rule boundaries open rather than silently choosing them.
- Frontend expectations and the main platform, architecture, DTO, validation, transaction, and database requirements are covered at a useful level. Source sample records are correctly treated as illustrative/optional for seeding and demonstration; no source requirement mandates loading the literal examples. The password-placeholder-to-BCrypt treatment is retained.
- The future claim-assessment capability, its three claim tables, and its related samples are intentionally excluded in the PRD. This matches the source’s explicit future-only scope note and is not an omission.
- No other substantive source-to-PRD omission, distortion, or unsupported business-rule assertion was identified in the reviewed material. Age-filtered recommendations are represented as eligibility behavior; discovery remains active/unregistered and is not age-filtered as clarified in the PRD.

## Overall assessment

The PRD is a strong, substantially traceable reconciliation of the authoritative capstone assessment. Resolve the two medium findings above—particularly the explicit immutable-payment-history requirement—and make the traceability row precise before treating source coverage as complete.

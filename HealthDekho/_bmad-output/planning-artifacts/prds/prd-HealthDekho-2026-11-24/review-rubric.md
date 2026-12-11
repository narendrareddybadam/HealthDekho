# PRD Quality Review — HealthDekho Product Requirements Document

## Overall verdict
The PRD is a strong, unusually concrete capstone specification: it supplies detailed user stories and acceptance criteria, traceability to the assessment, a mandated technology stack, and an explicit inventory of unresolved rules rather than inventing answers. It is suitable for scoped design and planning, but not an unconditional implementation sign-off: authorization and payment decisions block sensitive flows, and the consumer experience lacks source-grounded end-to-end user journeys.

## Decision-readiness — adequate
Sections 1, 4 and 11 make the current scope and decision boundaries unusually clear. Each open item names an owner, affected behavior and revisit point, and §3 explicitly prevents sign-off of criteria dependent on open rules. This gives a business owner a useful decision agenda without presenting guesses as requirements.

The PRD still cannot authorize implementation or acceptance of all five flows. In particular, OQ-02 leaves the actors and cross-customer scope for payment and search unresolved, while OQ-06–10 defer core payment semantics. The API paths and request/response/error contracts are also deferred to design in §6/OQ-15. These are appropriately preserved as unknowns, but must remain explicit gates.

### Findings
- **high** Authorization boundary blocks FR-4/FR-5 sign-off (§§2, 5; AC-28–29, AC-37–41; OQ-02) — “authorized payment/search user” and “caller's authorized scope” do not identify which roles may view, search, or pay for which customers' policies. This is a material privacy and acceptance boundary, not just an implementation detail. *Fix:* keep the flow gated and have the business/security owners decide a role-by-operation/data-scope matrix and provisioning approach; add role-specific positive and denial criteria without assuming a privileged role.
- **high** Payment behavior remains decision-dependent (§§3–4, 7; AC-31–36; OQ-06–10) — installment selection, allocation, partial-payment and penalty calculations, idempotency, and policy status cannot yet be implemented or tested deterministically. The PRD correctly names these unknowns, but their concentration means FR-4 is not ready for unconditional build acceptance. *Fix:* retain these as explicit owner decisions; before sign-off, resolve each affected OQ and add approved examples/boundaries to the relevant ACs and schema constraints. Do not select conventions in implementation.

## Substance over theater — strong
Most content is specific to the capstone rather than template filler: discovery explicitly has no age filter while registration does (§§3–4), recommendations are bounded by database candidates and backend validation (§§3, 8), and the future claims scope is expressly excluded (§1). The platform and data requirements are concrete, and NFRs identify verification actions while acknowledging missing thresholds (§§6–9). The assessment outcome measures are also correctly distinguished from production KPIs (§9).

### Findings
No substantive finding.

## Strategic coherence — adequate
The through-line in §1 is coherent: replace fragmented manual insurance processes with a centralized application covering customer policies, product discovery, recommendations, registration, premiums and search. FR-1 through FR-5 track that scope, and the source-mapped traceability matrix (§10) explains why the capabilities belong. The PRD appropriately resists inventing adoption or business-outcome targets.

The strategy is framed as assessment delivery rather than a market thesis, which fits the stated purpose. It does not explain relative sequencing or dependencies among the five flows; this is acceptable for a capstone scope list but leaves implementation planning to derive ordering from technical dependencies and the open-rule gates.

### Findings
No finding requiring a change to the PRD; retain the stated assessment scope and avoid inventing a prioritization rationale.

## Done-ness clarity — adequate
The 15 stories and AC-01–AC-41 provide detailed, mostly testable success and failure behavior, including authorization checks, atomic writes, stale-product revalidation, and invalid AI output. Several calculations and state transitions are explicitly blocked on named rules instead of receiving arbitrary examples, which is the right treatment for the supplied requirements.

Some criteria still use subjective or unbounded language independent of those business-rule decisions. For example, AC-05 says “appropriate empty state,” AC-24 and AC-38 require a “clear” message, AC-19 asks for an “actionable failure,” and AC-39 allows pagination or bounded retrieval “where appropriate.” NFR-05/06 further acknowledge that accessibility and performance thresholds are unspecified. These phrases do not yet define repeatable acceptance checks.

### Findings
- **medium** Several UI and retrieval criteria are not observable enough to test (§3, AC-05, AC-19, AC-24, AC-38–39; §9, NFR-05–06) — Empty/error states and the “where appropriate” retrieval behavior have no minimum observable condition; thresholds are openly deferred but not all of these ambiguities are tied to an OQ. *Fix:* specify the required state/content/action or add an owner decision for each genuinely unresolved behavior; define retrieval bounds and accessibility/performance targets only if the assessment requires them. Do not invent copy or numerical thresholds.

## Scope honesty — strong
The PRD distinguishes current scope from future claims functionality, and §1 names several likely-but-unsupported capabilities as non-goals. Section 11 assigns all open decisions to an owner and gives affected behavior and revisit timing; §3 says dependent criteria cannot be signed off. The sole tagged assumption (PostgreSQL as system of record, §7) appears in the Assumptions Index and is tied to OQ-15. Unresolved age, payment, search, role, and model rules are called out rather than silently resolved.

### Findings
No substantive finding.

## Downstream usability — adequate
The PRD is readily source-extractable for implementation planning: globally continuous FR/story/AC numbering, a glossary, concrete technology and seven-table requirements, and a source-to-PRD-to-verification matrix are all present (§§2–3, 6–7, 10). Unresolved requirements are linked to affected criteria, which should help downstream teams avoid treating them as decided.

The traceability is primarily requirement-level, not a fully buildable interface contract: §6 defers endpoint paths, payloads and error contracts, and the OQs block decisions affecting data and authorization. More notably for UX handoff, the stories are atomic and generic (“As a customer”), rather than end-to-end journeys carrying a named protagonist and context.

### Findings
- **medium** Consumer journeys are not captured as end-to-end flows (§§2–3) — The PRD has useful atomic stories but no named protagonist or narrated journey linking discovery/recommendation, registration, and later policy/payment tasks. The rubric treats journeys as load-bearing for meaningful consumer UX; generic role labels do not establish sequence, motivation, or cross-screen context. *Fix:* capture source-backed journeys with named protagonists and ordered steps, or document why the assessment's story format is the intended substitute. Do not fabricate personas or journey details.

## Shape fit — thin
The capability and story structure fits a capstone implementation specification, and omitting unsupported claim features is appropriate. However, HealthDekho is a customer-facing insurance application with multiple meaningful flows and an unresolved operations/payment actor. Under the rubric's consumer-product guidance, the absence of user journeys with named protagonists weakens the fit for UX and downstream design. The detailed stories do not fully replace journey context.

### Findings
- **medium** Missing source-grounded user journeys for a consumer product (§§2–3) — All stories use generic actors and stop at individual capabilities, so the document does not show how a real customer traverses discovery, recommendation, registration, and subsequent policy use. *Fix:* obtain and capture one or more actual journey narratives from the capstone source/owner, or explicitly record that journey discovery was outside the assignment. Preserve uncertainty rather than inventing protagonists or behaviors.

## Mechanical notes
- IDs are continuous and unique across FR-1–FR-5, US-01–US-15, AC-01–AC-41, BR-01–BR-07, NFR-01–NFR-07 and OQ-01–OQ-16. The traceability matrix's coverage and verification references are generally resolvable.
- The glossary's “Outstanding” is not explicitly aligned with the result labels “Total Remaining Premium Amount” (§3, AC-28) and “Remaining Premium” (§3, AC-40). Also, “Premium Frequency” and “Premium Payment Frequency” vary across tables and ACs (§§2–3, 7). Standardize or define these as aliases before data/API design.
- Assumptions Index roundtrip is complete for the one explicitly tagged assumption. Mandatory Java/Spring/PostgreSQL/React/Axios technology is stated in §6.

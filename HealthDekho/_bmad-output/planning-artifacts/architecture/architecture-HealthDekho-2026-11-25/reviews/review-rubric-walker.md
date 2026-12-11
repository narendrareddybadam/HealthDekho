# Architecture Spine Rubric Walker Review

**Verdict:** **CONDITIONALLY ACCEPTABLE; implementation is gated by the listed open decisions.**  
The spine is mechanically clean and broadly covers FR-1 through FR-5. It should not become a deployment or implementation baseline until OQ-16 and the deployment/operations gaps below are explicitly resolved or deliberately deferred.

**Review scope**

- `ARCHITECTURE-SPINE.md`
- `ARCHITECTURE-DESIGN.md`
- Companion `.memlog.md`
- PRD and Product Brief for source reconciliation
- Deterministic spine lint result: `0` findings

## Gate findings

### Critical

No critical finding is currently present: the architecture does not silently approve deployment, invent closed business rules, or contradict the seven-table scope.

### High

1. **Operations/deployment coverage is incomplete even though the artifact is at initiative altitude.**  
   **Location:** `ARCHITECTURE-DESIGN.md` §12, and `ARCHITECTURE-SPINE.md` AD-10 / Deferred.  
   **Finding:** The deployment view names Amplify, Elastic Beanstalk, RDS, Secrets Manager, and CloudWatch, but does not decide or deferringly enumerate the release pipeline, environment promotion, schema migration strategy, rollback, DNS/TLS certificate ownership, secret rotation, network/egress controls, backup restore verification, or operational ownership. OQ-16 is broad enough to cover some targets, but it does not explicitly name these needed envelopes.  
   **Disposition:** `DEFER to Deferred/open items` for OQ-16 or split the missing operational items into explicit sub-decisions. Until then, deployment is proposal-only and no target topology should be provisioned.

2. **Several enforceable invariants are broader than the rules needed to implement them because implementation contracts remain pending.**  
   **Location:** AD-7, AD-8, AD-10; §7–§8, §12–§13.  
   **Finding:** AD-7 and AD-8 establish strong server-side principles, but their exact enforceability depends on OQ-02, OQ-14, and OQ-15 (roles, session/token/CSRF, routes, payloads, error envelopes, paging). These dependencies are disclosed, not hidden. However, “enforce ownership server-side” and “explicit error responses” need concrete API/security ownership rules before tests can prove cross-customer denial.  
   **Disposition:** `DISCUSS / DEFER` as open implementation contracts; add acceptance tests only after resolution, as the document already directs.

3. **Deployment choices still appear in a structural diagram while some of their supporting decisions are not owned.**  
   **Location:** §12 “Proposed AWS deployment architecture.”  
   **Finding:** The diagram proposes a load balancer, VPC, private database connection, Secrets Manager, CloudWatch, and provider egress. It does not specify environment boundaries, subnet placement, CIDR, public/private exposure, certificate/DNS ownership, or whether a single or HA application/database tier exists. These are not invented, but they also are not assigned a complete owner or deferred record.  
   **Disposition:** `DEFER to OQ-16` and keep the deployment view non-normative until explicitly approved.

### Medium

4. **No explicit migration/seed/runtime promotion rule is present.**  
   **Location:** §12–§13; OQ-15.  
   **Finding:** OQ-15 defers seed policy and authoritative clock, while §14 excludes migrations as current scope. That exclusion is consistent for generated artifacts, but a deployable implementation still needs schema initialization/migration ownership and a repeatable promotion procedure.  
   **Disposition:** `DISCUSS` whether excluded from architecture scope or add a concise migration/seed convention to Deferred.

5. **The source reconciliation finding is complete in substance but remains an owner-confirmed open discrepancy.**  
   **Location:** `ARCHITECTURE-DESIGN.md` §6/§13/§14; `ARCHITECTURE-SPINE.md` Deferred.  
   **Finding:** The textual FKs and relationships are consistently adopted, and the unsupported Figure 1 request/installment/item links are not invented. The document correctly leaves owner confirmation open rather than silently changing the ERD.  
   **Disposition:** `DEFER to source owner`; no implementation change is required until confirmation.

6. **Brief status reconciliation is explicit but not closed.**  
   **Location:** §1 and §14, `.memlog.md` version/source facts.  
   **Finding:** The architecture states that the Product Brief frontmatter says `draft` while the PRD calls it approved. It leaves the brief unchanged and treats the assessment/PRD as authoritative. This avoids scope drift, but the document set still has a visible source-status conflict.  
   **Disposition:** `DISCUSS` with the document owner; reconcile metadata or record the PRD as the only approved source.

7. **AD-10 is a proposed decision rather than an enforceable implementation rule.**  
   **Location:** `ARCHITECTURE-SPINE.md` AD-10.  
   **Finding:** The Rule is enforceable for documentation (“document this AWS proposal”) and explicitly forbids representing it as a requirement. It prevents deployment assumptions, but it does not prevent a future builder from treating the proposed components as approved. The status and approval sentence in §12 provide a compensating guard.  
   **Disposition:** `PRESERVE`; require deployment-owner approval in a release gate.

8. **Some open decisions can affect concrete schema choices that are not fully isolated.**  
   **Location:** AD-5, AD-3, §6, §10.  
   **Finding:** OQ-07 can affect the paid-amount check and penalty representation; OQ-01 affects the customer/product uniqueness lifecycle; OQ-08–OQ-10 affect allocation and status. The design does not choose final algorithms or constraints, and it explicitly marks the pending expressions. This is good divergence control, but an implementation could prematurely add a partial paid/balance column or status enum.  
   **Disposition:** `DEFER`; prohibit final check expressions and state enum meanings until OQ-01 and OQ-06–OQ-10 resolve.

9. **Recommendation and registration behavior has several hidden timing boundaries but the architecture identifies and guards them.**  
   **Location:** AD-6, §9, §10.  
   **Finding:** Candidate-set construction, model validation, persistence, and revalidation are covered. Provider timeout/retry semantics, partial model output, deactivation races, and historical-item behavior remain pending OQ-11–OQ-13. The design avoids success-shaped fallback behavior, but does not define retry or race handling.  
   **Disposition:** `DEFER` with OQ-11–OQ-13; the “no valid items means failure” rule remains enforceable.

10. **The database model includes some details that depend on open source interpretation.**  
   **Location:** §6 ERD and relationship table.  
   **Finding:** The explicit `(customer_id, product_id)` uniqueness and paid-amount bound are defensible only with OQ-01 and OQ-07 respectively. The text correctly does not silently resolve those meanings.  
   **Disposition:** `PRESERVE pending dependencies`; do not alter the source constraint or invent a final penalty/check expression.

11. **Search contract boundaries are intentionally deferred but are too broad for testability today.**  
   **Location:** AD-8, §7, OQ-12, OQ-14.  
   **Finding:** Supported search combinations and authorized scope are stated, but exact matching, combined filters, pagination, ordering, and payload/error contracts are not fixed. Test cases can validate the settled combinations only and must not assert unresolved precision or paging behavior.  
   **Disposition:** `DEFER` to OQ-12, OQ-14, and OQ-15.

12. **The operational and test strategies omit a deployment-specific rollback or smoke-test stage.**  
   **Location:** §11 and §12.  
   **Finding:** Testing covers unit, API/security, database, React, and E2E flows, but no release smoke test, migration rollback, infrastructure drift check, or post-deploy observability verification is specified.  
   **Disposition:** `DEFER` into OQ-16 / deployment design, or add a deployment gate when deployment is approved.

## Structural rubric assessment

### FR coverage

The architecture covers all five functional requirements:

| FR | Spine / design coverage | Status |
|---|---|---|
| FR-1 | AD-2, AD-4, AD-7, AD-8; dashboard/discovery ownership and frontend states | Covered; auth and exact API contracts pending OQ-02/OQ-15 |
| FR-2 | AD-2, AD-4, AD-6; database-grounded candidate flow and AI validation | Covered; ranking/provider/input handling pending OQ-11–OQ-13 |
| FR-3 | AD-3, AD-4, AD-5; atomic policy plus schedule | Covered; dates/ages/schedule pending OQ-03–OQ-05 |
| FR-4 | AD-3, AD-5, AD-7; immutable payment history and transactions | Covered; allocation/penalty/idempotency/status pending OQ-06–OQ-10 |
| FR-5 | AD-7, AD-8; authorized search and DTO/bounded retrieval | Covered; role, matching, pagination, payload contracts pending OQ-02/OQ-12/OQ-14/OQ-15 |

The capability map is complete and the source scope excludes claim assessment and future claim tables consistently.

### AD Rule enforceability

- **AD-1:** Enforceable: one Spring Boot JAR/process and one PostgreSQL store; no service split without a new decision.
- **AD-2:** Enforceable: dependency direction and ownership are explicit.
- **AD-3:** Enforceable: exact seven-table set and explicit relationship rule.
- **AD-4:** Enforceable in principle; age boundary values are correctly pending.
- **AD-5:** Enforceable for authority, types, transactions, and immutability; allocation/status algorithms remain pending.
- **AD-6:** Enforceable for candidate construction, validation, persistence, and failure behavior; provider/ranking details remain pending.
- **AD-7:** Enforceable for identity derivation and ownership; authentication mechanics and roles remain pending.
- **AD-8:** Enforceable for DTO boundaries and explicit failures; exact contracts remain pending.
- **AD-9:** Enforceable for test boundaries and required risk coverage.
- **AD-10:** Enforceable for proposal-only AWS documentation; operational approval and targets remain pending.

No AD’s Rule silently contradicts another adopted Rule.

### Deferred/open-item completeness

All 16 PRD OQ items are represented consistently in the spine, companion design, and memlog. OQ-16 does preserve the operational envelope at a broad level, but it should explicitly enumerate the release/migration/rollback and environment-promotion items identified above. The ERD discrepancy is also represented. No missing FR or open OQ is apparent.

### Pending-rule dependencies

- AD-4 and AD-6 depend on OQ-03, OQ-11–OQ-13.
- AD-5 depends on OQ-01 and OQ-05–OQ-10.
- AD-7 depends on OQ-02.
- AD-8 depends on OQ-14–OQ-15.
- AD-10 depends on OQ-16.

The artifact explicitly prevents these pending meanings from being silently invented. This is its strongest safe-implementation property.

### Diagram validity

- **Spine AD-2 diagram:** valid Mermaid flowchart syntax and dependency direction.
- **Design overall architecture diagram:** valid Mermaid flowchart syntax, with clear subgraph and external-provider edges.
- **Backend layer diagram:** valid Mermaid flowchart syntax.
- **Database ERD:** valid Mermaid `erDiagram` syntax. Relationships follow explicit textual FKs and the explicit source/FK reconciliation.
- **Recommendation sequence:** valid Mermaid sequence syntax.
- **Test flow:** valid Mermaid flowchart syntax.
- **AWS deployment:** valid Mermaid flowchart syntax.

No empty, placeholder, or malformed Mermaid graph was found.

### Source reconciliation

- The architecture does not change FR-1–FR-5 or add excluded claim scope.
- It adopts the assessment/PRD seven-table model and avoids the unsupported assessment-figure relationships.
- It preserves the mandatory technology constraints.
- It distinguishes the assessment-authoritative source from the draft Product Brief frontmatter.
- It clearly labels AWS as proposed rather than required.
- It carries external technology references to the memlog and design.

The remaining reconciliation asks are source/owner decisions, not accidental divergences.

### Technology and stack

Mechanical lint found no placeholder or missing AD fields. Java 21 and Spring Boot 3.5.7 are explicit mandatory versions; Spring AI 1.1 is an explicit compatibility line with an exact patch/provider pending. React/Axios and infrastructure platform versions are not falsely pinned. The architecture does not claim a brownfield codebase; it is correctly greenfield.

## Editorial structure findings

The document structure is fit for an implementation/design review. The repeated open-item summaries and source reconciliation calls reinforce rather than merely duplicate critical dependencies.

The one high-value structural improvement is to add a short release/operations decision block before or in §12:

1. environment and promotion model;
2. schema migration and rollback;
3. secret lifecycle;
4. DNS/TLS/egress;
5. backup and restore verification;
6. deployment smoke test;
7. ownership and alert response.

This would make OQ-16 mechanically actionable instead of placing all operational gaps in one umbrella item.

## Tail

Plus the standard lint pass: no mechanical AD, Rule, Bind, Prevent, placeholder, or stack-pin failures; no malformed Mermaid graph found.

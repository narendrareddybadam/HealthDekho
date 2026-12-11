---
title: 'HealthDekho implementation sequence and deployment plan'
type: 'feature'
created: '2026-11-25'
status: 'draft'
route: 'dispatch'
review_loop_iteration: 0
context:
  - '{project-root}/_bmad-output/planning-artifacts/epics.md'
  - '{project-root}/_bmad-output/planning-artifacts/prds/prd-HealthDekho-2026-11-24/prd.md'
  - '{project-root}/_bmad-output/planning-artifacts/architecture/architecture-HealthDekho-2026-11-25/ARCHITECTURE-SPINE.md'
  - '{project-root}/_bmad-output/planning-artifacts/architecture/architecture-HealthDekho-2026-11-25/ARCHITECTURE-DESIGN.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** HealthDekho has a user-approved FR-1–FR-5 scope and story breakdown, but needs a reviewable implementation sequence that includes mandatory AWS deployment without settling unresolved business or infrastructure decisions. The epic breakdown and this specification remain drafts while OQs are open.

**Approach:** Build and test the complete application locally across the five existing epics and 17 stories. AWS architecture preparation, design review and deployment configuration planning may proceed during development. After the complete application passes local testing, create the required AWS resources, deploy the completed application and complete DEP-1's five AWS deployment checks. Keep AWS service selection blocked until the deployment architecture is verified and approved; this specification does not select services.

## Boundaries & Constraints

**Always:** Preserve FR-1–FR-5, the five existing epics, all 17 stories, Java 21, Spring Boot 3.5.7, React, Axios, PostgreSQL, Spring AI and exactly seven logical tables: `customer`, `insurance_product`, `customer_policy`, `premium_installment`, `premium_payment`, `ai_recommendation_request`, `ai_recommendation_item`. Keep OQ-01–OQ-16 unresolved in this plan; their affected work/acceptance remains gated until the appropriate decisions are documented. AWS deployment is mandatory; OQ-16 targets do not block basic deployment. AWS architecture preparation, verification and deployment configuration planning may occur during development. Verify and approve the design before AWS service selection or applying AWS-specific deployment configuration. Do not create AWS infrastructure resources for application deployment or deploy until the complete application passes local testing. Use externalized, environment-appropriate local configuration and do not commit secrets throughout development.

**During this planning/review step:** Do not add FE-1/claims, business rules, tables, AWS services, URLs, credentials, deployment configuration or operational targets. Do not generate application code, migrations or infrastructure, or claim deployment is complete. Do not modify the source assessment, brief, PRD, architecture or epics. These planning boundaries do not prohibit later implementation after explicit authorization and verified decisions; do not choose AWS services or configuration until the architecture is verified and approved.

</frozen-after-approval>

## Code Map

- `docs/source/HealthDekho-Capstone-Requirements.docx` — authoritative assessment: FR-1–FR-5, stack, seven tables, FE-1 exclusion.
- `_bmad-output/planning-artifacts/briefs/brief-HealthDekho-2026-11-24/brief.md` — product context; its frontmatter says `draft`, while the PRD describes the brief as approved.
- `_bmad-output/planning-artifacts/prds/prd-HealthDekho-2026-11-24/prd.md` — current scope, acceptance criteria, NFRs and OQ-01–OQ-16.
- `_bmad-output/planning-artifacts/architecture/architecture-HealthDekho-2026-11-25/ARCHITECTURE-SPINE.md` and `ARCHITECTURE-DESIGN.md` — adopted stack/layers/data constraints; AWS view is proposed, not verified.
- `_bmad-output/planning-artifacts/epics.md` — user-approved five-epic, 17-story breakdown and DEP-1 criteria; artifact remains draft while OQs are open.
- `_bmad-output/implementation-artifacts/spec-add-cross-cutting-aws-deployment-milestone.md` — prior approved scope for DEP-1.

## Tasks & Acceptance

**Execution sequence:**

- [ ] Establish the local source layout and select build/test tooling as an initial project-foundation task; this workspace currently has no Java/React sources or build manifests. Create the React frontend, Spring Boot backend and PostgreSQL connectivity locally. Externalize local configuration, use environment-appropriate settings and keep secrets out of Git, source and frontend artifacts. Do not deploy to AWS.
- [ ] During local development, AWS architecture preparation, verification, design review and deployment configuration planning may proceed. Obtain the required design approval before AWS service selection or applying AWS-specific deployment configuration; do not create AWS infrastructure resources for application deployment before the full-local-pass gate.
- [ ] `epics.md` Stories 1.1–1.4 — establish customer context, policy view, product discovery and prefilled registration entry.
- [ ] `epics.md` Stories 2.1–2.5 and 3.1–3.3 — build recommendation and registration flows after the Epic 1 foundation; keep the recommendation-to-registration handoff dependent on Epic 3's shared entry. Final rules remain gated by their OQs.
- [ ] `epics.md` Stories 4.1–4.3 and 5.1–5.2 — deliver payments/history and authorized search after customer/policy foundations; do not enable blocked behavior before its OQ decisions. Epics 4 and 5 may proceed in parallel after their shared customer/policy foundation, subject to their separate OQ gates.
- [ ] Complete local unit, feature, integration and applicable end-to-end testing for FR-1–FR-5; fix blocking defects and rerun affected tests until the complete application passes. Obtain and document decisions needed to complete and accept OQ-gated behavior; until then the full-local-pass gate remains blocked.
- [ ] After the full-local-pass gate and required AWS design approval, create the required AWS resources, deploy the completed application to AWS and pass all `epics.md` DEP-01–DEP-05 checks; remediate and retest any failures.

**Acceptance Criteria:**

- Given implementation is sequenced, when stories are taken into development, then all 17 story IDs remain in their five epics and dependency order is respected: Epic 1 → Epic 2/3 foundations → Epic 4/5; Epic 2's registration handoff uses Epic 3.
- Given a story depends on an unresolved business rule, when it is implemented or accepted, then that behavior remains blocked until its cited OQ is answered; no default is inferred.
- Given an OQ is answered, when affected work is to resume, then the business-owner decision is documented against that OQ and the affected story acceptance criteria and gates are updated before that work is unblocked.
- Given a feature slice is completed, when it is verified, then applicable service/unit, API/security, PostgreSQL integration, React and end-to-end checks pass without changing the seven-table model.
- Given local development is underway, when configuration is supplied, then environment-appropriate settings and secrets are externalized, secrets are not committed or hardcoded, and no secret is included in frontend artifacts; applying AWS-specific deployment configuration remains blocked until design approval.
- Given any FR-1–FR-5 implementation, local unit, integration or applicable end-to-end acceptance check is incomplete or failing, or an identified blocking defect remains, including work blocked by unresolved decisions, when release readiness is assessed, then the full-local-pass gate remains closed and AWS infrastructure resources for application deployment are not created and deployment does not start.
- Given AWS architecture preparation, design review or deployment configuration planning during local development, when the AWS deployment design is verified and finalized, then the required approval is obtained before AWS service selection or applying AWS-specific configuration and no alternative service is assumed.
- Given implementation is authorized in a workspace with no application source or manifests, when the foundation is completed, then the source layout and build/test commands are recorded and a clean baseline build/test run passes before feature stories depend on them.
- Given the full application has passed local testing and the AWS design is verified and approved, when DEP-1's acceptance checks run after deployment, then HealthDekho is running in AWS, React and Spring Boot are reachable through the verified and approved architecture, PostgreSQL connectivity works, required configuration/secrets are externalized and absent from source and frontend build, and the basic deployed smoke test passes with its result identifying the tested environment. The smoke test does not assert unresolved business rules or OQ-16 targets; PostgreSQL connectivity does not resolve OQ-15's system-of-record question.
- Given repository contents, commit history, source code and frontend build artifacts are reviewed for DEP-1, when the security verification is performed, then AWS credentials and secrets are not committed to Git, hardcoded in source code or present in frontend build artifacts; runtime secrets are externalized.
- Given any DEP-1 acceptance check fails, when the result is recorded, then DEP-1 remains open until the failure is remediated and the affected check passes on retest.
- Given only this specification is reviewed, when the document is approved, then no application code, migration or AWS deployment is represented as completed.

## Implementation Notes

## Design Notes

### Dependency-aware sequence

1. **Local foundation:** establish and verify the source tree/build/test approach, including a clean baseline build/test run. Create the React frontend, Spring Boot backend and PostgreSQL connectivity locally. Use externalized, environment-appropriate configuration without committed secrets; do not deploy to AWS.
2. **Implement FR-1–FR-5 locally:** complete all five epics and 17 stories, subject to their decision gates:
   - **Epic 1:** 1.1 → 1.2 → 1.3 → 1.4. Stories 1.2/1.3 require the authenticated customer context; 1.3 uses registered-policy data, and 1.4 depends on discovery. Authentication details remain gated by OQ-02/OQ-15.
   - **Epics 2 and 3:** proceed after customer/catalog foundations. Epic 2: 2.1 (authenticated inputs) → 2.2 (candidate set from 2.1 and Epic 1) → 2.3 (configured provider/model and compatible Spring AI version) → 2.4 (validated output) → 2.5 (2.3/2.4 plus Epic 3 registration entry). Epic 3: 3.1 (Epic 1 discovery or Epic 2 handoff) → 3.2 (server revalidation) → 3.3 (atomic persistence after approved rules). Discovery-based registration does not require Epic 2.
   - **Epics 4 and 5:** after customer/policy data foundations, Epic 4: 4.1 (authorized lookup) → 4.2 (payment decisions and processing) → 4.3 (history). Epic 5: 5.1 (criteria, matching and authorization) → 5.2 (permitted results). They may proceed in parallel after the shared customer/policy foundation; OQ-02 and each story's other cited OQs gate affected behavior separately.
3. **Full local verification:** complete local tests, integration tests and end-to-end acceptance for FR-1–FR-5; fix defects and rerun affected tests until all pass. OQ-gated work requires documented decisions before completion and acceptance; unresolved blockers prevent this gate from passing. OQ-16's operational targets do not block basic deployment.
4. **AWS design:** preparation, design review, architecture verification and deployment configuration planning may proceed during local development, in parallel with steps 1–3. Obtain approval before selecting AWS services or applying AWS-specific deployment configuration.
5. **DEP-1 deployment:** only after the full local pass and AWS design approval, create the required AWS resources, deploy the completed application and verify DEP-01–DEP-05, including the Git/source/frontend secret-exposure check. Remediate and retest failed checks. For later releases, rerun applicable deployment and smoke checks.

### Testing approach

Use the layers in the architecture: service/unit tests for settled rules, candidate-set validation and explicit AI provider/model failure behavior; API validation and security tests; PostgreSQL integration tests for all seven tables, constraints, transactions, rollback and append-only payments; React interaction/state tests; and local end-to-end coverage for FR-1–FR-5. Fix failures and rerun affected tests before the full local pass. Test payment retry/idempotency and concurrency only after OQ-09 decisions; keep other tests requiring unresolved OQs pending or limited to settled invariants until the relevant decisions are documented. Pending required acceptance tests prevent the full local pass; they are not waived for deployment. After deployment, run DEP-1's smoke test. The architecture pins no test tools. Do not test guessed business behavior.

### Preserved decision gates

All remain open as recorded in `prd.md` and `epics.md`:

| OQ | Unresolved decision |
|---|---|
| OQ-01 | Duplicate lifecycle |
| OQ-02 | Roles and authentication |
| OQ-03 | Age boundaries and reference date |
| OQ-04 | Date conventions |
| OQ-05 | Installment schedule |
| OQ-06 | Grace-period boundary |
| OQ-07 | Penalty semantics |
| OQ-08 | Payment allocation |
| OQ-09 | Payment retry/idempotency, transaction references and concurrency |
| OQ-10 | Payment statuses |
| OQ-11 | Input combinations, matching semantics, result limits, suitability values and ordering; handling of omitted, duplicate or partially invalid model items, retries and partial results |
| OQ-12 | Authoritative DOB, name/DOB matching precision and role-based data visibility |
| OQ-13 | History when a product is deactivated |
| OQ-14 | Pagination limits/defaults/order and unsupported filter combinations |
| OQ-15 | Confirm PostgreSQL as system of record; seed data; authoritative clock/timezone; DTO/error contracts |
| OQ-16 | Measurable performance, accessibility, availability, backup, recovery, retention and operational targets |

None is answered here. A successful DEP-1 PostgreSQL connection verifies connectivity only; it does not confirm PostgreSQL's system-of-record role under OQ-15.

### AWS deployment approach

AWS deployment is mandatory under DEP-1, not a new FR. The architecture's AWS layout remains proposed and unverified; this plan neither adopts nor replaces it. AWS preparation, design review, verification of the architecture and request/data paths, and deployment configuration planning may occur during local development; record approval with the responsible owner. Until approval, AWS service selection and application of AWS-specific deployment configuration remain blocked; do not choose a fallback service. Local environment-specific configuration and secret handling are required from foundation onward and are not blocked by AWS approval. After approval and the complete local application pass, create the required AWS resources, build/test versioned frontend and backend artifacts, provide environment configuration/secrets outside Git, source code and frontend build artifacts, establish PostgreSQL connectivity according to the approved design, deploy the completed application to AWS and run DEP-01–DEP-05 checks. Verify that AWS credentials and secrets are absent from Git contents and commit history, hardcoded source and frontend build artifacts. The smoke-test result must identify the tested environment. A failed check keeps DEP-1 open until remediation and retest. Connectivity does not resolve OQ-15's system-of-record question. Do not add services, endpoints, credentials, URLs or operational targets here. OQ-16 remains open but does not gate basic deployment; DEP-1 is complete only after deployment checks pass, not when this plan is approved.

## Verification

**Manual checks:**
- Confirm the five epics, 17 stories, seven table names and all OQ-01–OQ-16 remain unchanged in `epics.md`.
- Confirm DEP-1's five acceptance checks are included and OQ-16 does not gate basic AWS deployment.
- Confirm AWS preparation and design verification may occur during local development, but all FR-1–FR-5 work and full local testing pass before AWS resources for application deployment are created or deployment begins; unresolved required decisions block rather than waive that gate.
- Confirm proposed sequencing, dependencies, testing layers, local security requirements, AWS verification gate and no-code boundary are clear; no source files, migrations or infrastructure are generated.

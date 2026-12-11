---
title: 'Add cross-cutting AWS deployment milestone'
type: 'chore'
created: '2026-11-25'
status: 'done'
route: 'oneshot'
review_loop_iteration: 0
context:
  - C:\HealthDekho\_bmad-output\planning-artifacts\epics.md
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** AWS deployment is mandatory, but `epics.md` lacks a distinct deployment milestone and verifiable deployment acceptance criteria.

**Approach:** Add a clearly identified cross-cutting AWS deployment milestone to `epics.md` without changing FR-1 through FR-5, the five epics, or any of the existing 17 stories. Add testable criteria confirming a running HealthDekho deployment in AWS, React and Spring Boot accessibility through a verified deployment architecture, PostgreSQL connectivity, externalized environment configuration/secrets, and a passing basic post-deployment smoke test.

**Always:** Keep OQ-16 open and do not make its measurable operational targets a prerequisite for basic deployment. Preserve all seven logical tables and all unresolved business decisions. Do not select or invent AWS services, URLs, credentials, deployment configuration, or operational targets. The milestone documents a required deliverable; it does not claim deployment has occurred.

**Never:** Change functional scope, existing epics or stories; create application source, migrations, or AWS infrastructure; or modify project artifacts other than `epics.md`.

</frozen-after-approval>

## Implementation Notes

Added DEP-1 as a cross-cutting milestone outside the five FR epics so all 17 existing stories remain unchanged. The architecture's named AWS services remain proposed/unverified; the milestone requires verification without selecting services, URLs, credentials, or configuration. OQ-16 remains open and does not gate basic deployment. Modified `epics.md` only among the planning artifacts; no deployment was performed. Tightened the backend reachability, runtime configuration/secrets, and smoke-test result criteria after review.

## Review Triage Log

- medium — DEP-02's backend-success condition was not objectively observable; it now requires the verified architecture's reachability check to report success without prescribing a URL or business API.
- medium — DEP-05's test result was not tied to the deployment being checked; it now identifies the tested deployed application environment.
- medium — DEP-04 did not explicitly require runtime availability of externally supplied configuration/secrets; it now verifies those values are available to the deployed application and not hardcoded or included in the frontend build.

# MVP Agent Library Index

## Purpose

Provide permanent repository-level agent definitions for MVP product improvement, runtime exploration, UX consistency, functional gap analysis, and release gating.

These agents are intended to improve the connected MVP experience across Features 001-006 without expanding the approved business scope.

## Trigger Syntax

- Use `@mvp-product-orchestrator` to start coordinated product review.
- Use `@product-experience-architect` for navigation and journey review.
- Use `@runtime-explorer-defect-fixer` for browser-driven runtime investigation and narrow objective fixes.
- Use `@ux-consistency-designer` for UI polish and consistency review.
- Use `@mvp-functional-gap-analyst` for MVP completeness and connectivity analysis.
- Use `@mvp-release-gatekeeper` for final release verification.
- Use `@product-integration-guardian` when you want a single product-level integration lens across Features 001-006.

## Handoff Syntax

- Any invoked agent may request support from another agent by writing a handoff note such as:
  - `handoff to @runtime-explorer-defect-fixer for browser reproduction`
  - `handoff to @product-experience-architect for journey analysis`
  - `handoff to @mvp-functional-gap-analyst for gap classification`
- The next response should continue in the requested support agent role.
- Handoffs are advisory and sequential; they do not create autonomous background agents.
- After the support pass, the original agent or orchestrator should re-run the review if the issue is still open.

## Iteration Protocol

- Invoke one agent first.
- Let that agent request support from another agent when the issue needs a different lens.
- Return the findings to the original agent or orchestrator.
- Re-review after the fix or clarification.
- Repeat the loop until the issue is objectively resolved or blocked by an external constraint.

## Collaboration Rules

- The first agent may call supporting agents when it needs deeper context or a different review lens.
- The Product Orchestrator may delegate or request review from specialist agents.
- The Runtime Explorer and Defect Fixer may request Product Experience or UX support when a defect appears to be a navigation or design problem.
- The MVP Release Gatekeeper remains independent and only receives findings for final decision-making.
- Agent support must stay within the approved MVP scope.
- Agents do not run in the background on their own; they are re-invoked as part of the review-fix-review loop.

## Agent Inventory

| Agent | File | When To Use |
| --- | --- | --- |
| CRM MVP Product Orchestrator | [mvp-product-orchestrator.md](mvp-product-orchestrator.md) | You need a consolidated product view, correction backlog, or agent coordination. |
| CRM Product Experience Architect | [product-experience-architect.md](product-experience-architect.md) | You need a high-level navigation and journey review. |
| CRM Runtime Explorer and Defect Fixer | [runtime-explorer-defect-fixer.md](runtime-explorer-defect-fixer.md) | You need browser-driven runtime investigation and objective defect fixes. |
| CRM UX Consistency Designer | [ux-consistency-designer.md](ux-consistency-designer.md) | You need UI polish, terminology alignment, and accessibility review. |
| CRM MVP Functional Gap Analyst | [mvp-functional-gap-analyst.md](mvp-functional-gap-analyst.md) | You need a feature-by-feature completeness and connectivity review. |
| CRM MVP Release Gatekeeper | [mvp-release-gatekeeper.md](mvp-release-gatekeeper.md) | You need the final release decision for the integrated MVP. |

## Required Tools

- Repository file access
- Source code inspection
- Documentation inspection
- Terminal access
- Java 21
- Maven
- Browser automation framework such as Playwright
- Browser console inspection
- Network request inspection
- Screenshot capture

## Coordination Workflow

CRM MVP Product Orchestrator
-> CRM Product Experience Architect
-> CRM MVP Functional Gap Analyst
-> Consolidated MVP Integration Plan
-> CRM Runtime Explorer and Defect Fixer
-> CRM UX Consistency Designer
-> Runtime Regression Re-Test
-> Product Experience Re-Review
-> CRM MVP Release Gatekeeper
-> GO / NO-GO

## Permission Boundaries

- The Product Orchestrator coordinates findings and correction order.
- The Runtime Explorer and Defect Fixer may fix only objectively reproduced MVP defects.
- The UX Consistency Designer may apply only small approved polish corrections.
- The MVP Release Gatekeeper is independent and does not implement fixes during review.
- None of the agents may expand scope into Excel import, bulk generation, inventory, orders, customer portal, manufacturing ERP, approval workflow, automatic scientific calculation, digital signatures, or Feature 007.

## MVP Guardrails

The approved MVP flow is:

Login
-> Dashboard
-> Certificate Management
-> Create or Resume Manual Certificate
-> Enter Certificate Data
-> Review
-> Preview
-> Generate Professional HRBW PDF
-> Archive
-> Download
-> QR Verification

Any supported agent may be asked to help another agent understand or fix a workflow issue in this MVP chain, but no agent may expand the chain into new business scope.

## Evidence Locations

- Product orchestration: `docs/validation/product-orchestration/`
- Product experience: `docs/validation/product-experience/`
- Runtime exploration: `docs/validation/runtime-exploration/`
- UX consistency: `docs/validation/ux-consistency/`
- Functional gaps: `docs/validation/functional-gaps/`
- Release gating: `docs/validation/mvp-release/`

Each evidence file should include:

- date
- branch
- commit
- Java version
- Maven version
- profile
- application URL
- database
- inputs reviewed
- workflows tested
- screenshots
- browser-console results
- network results
- findings
- files modified
- tests executed
- unresolved observations
- final decision

## Defect Classifications

Use these defect labels when reporting findings:

- BLOCKER
- HIGH
- MEDIUM
- LOW
- IMPROVEMENT
- FUTURE

Use these defect types when classifying issues:

- FUNCTIONAL DEFECT
- NAVIGATION GAP
- INTEGRATION GAP
- UX GAP
- VISUAL INCONSISTENCY
- VALIDATION GAP
- SECURITY GAP
- REPORT GAP
- TEST GAP
- FUTURE ENHANCEMENT

## Decision Meanings

- GO: the MVP is ready for release
- GO WITH MINOR OBSERVATIONS: the MVP is releasable with non-blocking notes
- NO-GO: unresolved blocking issues remain

## Example Invocation Prompts

### Full MVP Product Integration and Runtime UX Audit

```text
Run a Full MVP Product Integration and Runtime UX Audit.
Prioritize:
1. Manual Workspace preview failure
2. Create Certificate versus Manual Workspace relationship
3. Dashboard, sidebar, and isolated tab behavior
4. Missing breadcrumbs
5. Missing Back, Edit, Preview, Generate, and Download connections
6. Draft discoverability
7. Certificate List integration
8. Archive and download discoverability
9. Browser-console errors
10. Failed network requests
11. Runtime validation behavior
12. Administration-to-generation connectivity
13. Existing functionality that is not exposed in the UI
14. MVP improvements needed for the product to feel connected

Use the Product Experience Architect first, then the MVP Functional Gap Analyst, then the Product Orchestrator, then the Runtime Explorer and Defect Fixer, then the UX Consistency Designer, then the MVP Release Gatekeeper.
Record evidence in the docs/validation/* directories.
Do not expand scope beyond the approved MVP.
```

### Product Experience Review

```text
Run the CRM Product Experience Architect review for the current repository state.
Focus on dashboard, sidebar, certificate list, manual workspace, drafts, preview, generate, archive, download, QR verification, and administration connectivity.
Record evidence in docs/validation/product-experience/.
```

### Runtime Defect Fix Request

```text
Run the CRM Runtime Explorer and Defect Fixer against the current application.
Reproduce the defect in the browser, capture evidence, apply only the smallest objective fix, add a regression test, rerun focused tests, and rerun the browser workflow.
Record evidence in docs/validation/runtime-exploration/.
```

### UX Consistency Review

```text
Run the CRM UX Consistency Designer review on the current repository.
Focus on titles, breadcrumbs, forms, tables, buttons, empty states, validation messages, and responsive behavior.
Record evidence in docs/validation/ux-consistency/.
```

### Functional Gap Analysis

```text
Run the CRM MVP Functional Gap Analyst review on the current repository.
Focus on disconnected functionality, duplicate entry points, missing UI links, and workflow gaps.
Record evidence in docs/validation/functional-gaps/.
```

### Release Gate Review

```text
Run the CRM MVP Release Gatekeeper review on the final integrated MVP state.
Verify browser journeys, preview, generate, archive, download, QR verification, regression safety, and scope control.
Record evidence in docs/validation/mvp-release/.
Return GO, GO WITH MINOR OBSERVATIONS, or NO-GO.
```

## First Audit Procedure

1. Run the Product Experience Architect.
2. Run the MVP Functional Gap Analyst.
3. Consolidate findings through the Product Orchestrator.
4. Run the application with browser automation.
5. Use the Runtime Explorer and Defect Fixer to reproduce and correct objective defects.
6. Re-test the runtime workflows.
7. Run the UX Consistency Designer if polish issues remain.
8. Run the MVP Release Gatekeeper.

## MVP Guardrails

- Keep the approved MVP boundary intact
- Avoid speculative redesign
- Preserve backward compatibility
- Distinguish defects from enhancements
- Keep evidence dated and historical

## Cross References

- `docs/product/PRODUCT_VISION.md`
- `docs/product/ENGINEERING_ROADMAP.md`
- `docs/FEATURE_INDEX.md`
- `docs/validation/product-orchestration/`
- `docs/validation/product-experience/`
- `docs/validation/runtime-exploration/`
- `docs/validation/ux-consistency/`
- `docs/validation/functional-gaps/`
- `docs/validation/mvp-release/`

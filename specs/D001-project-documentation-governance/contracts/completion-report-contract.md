# Completion Report Contract

## Purpose

Standardize feature completion reports for D001-governed documentation outcomes.

## Scope

This contract applies to completion reports generated for repository features and documentation governance artifacts.

It defines structure, evidence expectations, review criteria, and approval criteria for completion reports only.

## Definitions

- Completion Report: the governed artifact that summarizes the final outcome of a feature or documentation effort.
- Evidence: verifiable supporting material for a reported outcome.
- Definition of Done: the approved criteria that determine completion.
- Final GO Decision: the approved outcome of the final review.

## Normative Requirements

### Required Sections

- Every completion report SHALL include the following sections:
  - Feature Summary
  - Business Objective
  - Scope
  - Architecture
  - Major Components
  - Runtime Flow
  - Database Changes
  - Security
  - Audit
  - Testing Summary
  - Regression Summary
  - Definition of Done
  - Lessons Learned
  - Final GO Decision
  - Repository Impact
  - Cross References
  - Validation

### Optional Sections

- A completion report MAY include optional sections when they improve clarity.
- Optional sections SHALL NOT replace mandatory sections.

### Evidence Requirements

- Each completion report SHALL contain evidence sufficient for an independent review.
- Evidence SHOULD reference approved documentation artifacts and review outcomes.
- Evidence SHALL support the final GO Decision.

### Completion Criteria

- The completion report SHALL summarize what was delivered and what remains unchanged.
- The completion report SHALL identify any repository impact relevant to downstream work.
- The completion report SHALL remain consistent with the approved feature documentation set.

### Review Criteria

- The completion report SHALL be reviewable without consulting runtime code.
- The completion report SHOULD align with the approved specification, plan, research, data model, contracts, and tasks.

### Approval Criteria

- The completion report SHALL not be approved unless the referenced feature documentation is complete.
- The final GO Decision SHALL be explicit.

## Validation Rules

- Every mandatory section SHALL be present.
- The report SHALL identify the feature, outcome, and evidence.
- The report SHALL not contradict any approved feature artifact.

## Compliance Requirements

- Completion reports SHALL provide a stable summary of completed work.
- Completion reports SHALL preserve historical integrity after approval.
- Completion reports SHOULD be suitable for future feature discovery.

## Violations

The following are contract violations:

- a missing mandatory section;
- a completion report with no evidence;
- a completion report with no final decision;
- a report that contradicts the approved D001 model or approved feature artifacts.

## Extension Rules

- Additional sections MAY be added if they remain optional.
- Future features MAY reuse this contract without changing its mandatory core.
- Extensions SHALL not remove or rename mandatory sections without approved governance.

## Backward Compatibility

- Existing completion reports SHALL remain valid if they contain the mandatory sections.
- Historical completion reports SHALL remain readable after contract refinement.
- Feature-specific summaries SHALL remain comparable across repository history.

## Cross References

- See [documentation-lifecycle-contract.md](documentation-lifecycle-contract.md)
- See [documentation-traceability-contract.md](documentation-traceability-contract.md)
- See [documentation-ownership-contract.md](documentation-ownership-contract.md)
- See [prompt-library-contract.md](prompt-library-contract.md)
- See [../data-model.md](../data-model.md)

## Review Criteria

- Mandatory sections are present.
- Evidence is sufficient and reviewable.
- The report is aligned with the approved documentation set.

## Approval Criteria

- The report contains a clear final GO Decision.
- The report preserves historical integrity.
- The report remains documentation-only and implementation-independent.

## Repository Impact

Completion reports provide the stable summary layer that feeds the Feature Index and preserves approved project outcomes for future contributors.

## Examples

- A feature completion report captures architecture, security, testing, and regression summaries.
- A documentation completion report captures governance outcomes and lessons learned.

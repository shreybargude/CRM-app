# Documentation Lifecycle Contract

## Purpose

Define the lifecycle contract for governed documentation artifacts in D001.

## Scope

This contract applies to repository documentation artifacts that participate in the D001 governance model, including:

- Specification
- Plan
- Research
- Data Model
- Contracts
- Tasks
- Completion Report
- Prompt
- Review
- Decision
- Lessons Learned

It does not define runtime behavior, storage behavior, or production lifecycle rules.

## Definitions

- Draft: an artifact under initial preparation.
- Under Review: an artifact being validated.
- Approved: an artifact accepted as authoritative.
- Superseded: an artifact replaced by a newer approved version.
- Archived: an artifact retained for historical reference only.

## Normative Requirements

### Lifecycle States

- Each governed documentation artifact SHALL have exactly one current lifecycle state.
- The approved lifecycle states SHALL be Draft, Under Review, Approved, Superseded, and Archived.
- The lifecycle state SHALL be recorded consistently across the repository documentation set.

### Allowed Transitions

- Draft SHALL be allowed to transition to Under Review.
- Under Review SHALL be allowed to transition to Approved.
- Under Review SHALL be allowed to transition back to Draft when revision is required.
- Approved SHALL be allowed to transition to Superseded.
- Superseded SHALL be allowed to transition to Archived.
- Approved MAY transition directly to Archived when an approved artifact is retired without replacement.

### Prohibited Transitions

- Approved SHALL NOT transition to Draft.
- Archived SHALL NOT transition to Draft.
- Archived SHALL NOT transition to Under Review.
- Archived SHALL NOT transition to Approved.
- Superseded SHALL NOT transition to Draft.

### Lifecycle Ownership

- Lifecycle governance SHALL be controlled by repository documentation roles, not by runtime systems.
- Lifecycle approval SHALL follow the approved ownership model in the D001 information model.

### Publication Rules

- Only Approved artifacts SHALL be treated as authoritative for downstream documentation use.
- Draft and Under Review artifacts SHOULD be treated as in-progress.
- Superseded and Archived artifacts SHALL remain available for historical traceability.

### Archive Rules

- Archived artifacts SHALL preserve historical integrity.
- Archived artifacts SHALL NOT be edited in place except through a new governed version.
- Archived artifacts MAY remain discoverable for reference and review.

### Supersession Rules

- A newer Approved artifact SHALL identify the artifact it supersedes.
- Supersession SHALL preserve traceability to prior versions.
- Superseded artifacts SHALL remain readable as historical records.

## Validation Rules

- The current lifecycle state SHALL be valid for the artifact type.
- Transition history SHALL not contain prohibited transitions.
- The latest Approved artifact SHALL be identifiable for each governed artifact family.
- Archived artifacts SHALL retain their historical reference links.

## Compliance Requirements

- Every governed documentation artifact SHALL conform to the lifecycle model in this contract.
- Repository reviews SHOULD verify lifecycle state and transition history.
- Approval evidence SHALL support any state change into Approved.

## Violations

The following are contract violations:

- an artifact with no lifecycle state;
- an artifact with multiple simultaneous lifecycle states;
- a prohibited lifecycle transition;
- editing an archived artifact in place;
- losing traceability to a superseded version.

## Extension Rules

- Additional lifecycle states SHOULD NOT be introduced without approved governance.
- New artifact families MAY reuse this lifecycle contract if they are documentation-only and governed by D001.
- Any future lifecycle extension SHALL preserve historical integrity and traceability.

## Backward Compatibility

- Existing D001 documentation artifacts SHALL continue to use the approved lifecycle states.
- Approved artifacts SHALL remain valid even if newer documentation introduces additional supporting metadata.
- Historical artifacts SHALL remain readable after contract refinement.

## Cross References

- See [documentation-traceability-contract.md](documentation-traceability-contract.md)
- See [documentation-ownership-contract.md](documentation-ownership-contract.md)
- See [completion-report-contract.md](completion-report-contract.md)
- See [prompt-library-contract.md](prompt-library-contract.md)
- See [../data-model.md](../data-model.md)

## Review Criteria

- The lifecycle state for each governed artifact is explicit.
- The permitted transitions are clear and testable.
- Prohibited transitions are unambiguous.
- Historical integrity is preserved.

## Approval Criteria

- The lifecycle model matches the approved D001 information model.
- The contract contains no runtime or production behavior.
- The contract is non-overlapping with the traceability, ownership, completion report, and prompt contracts.

## Repository Impact

This contract standardizes how repository documentation moves through governance states and how those states are interpreted by contributors, reviewers, and maintainers.

## Examples

- A specification moves from Draft to Under Review while being reviewed.
- An approved plan is superseded by a newer approved plan.
- An archived completion report remains available for historical reference.

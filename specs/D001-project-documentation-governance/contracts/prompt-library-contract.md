# Prompt Library Contract

## Purpose

Govern prompt management for the repository documentation domain in D001.

## Scope

This contract applies to prompt documents used to generate, refine, review, and summarize repository documentation artifacts.

It defines categories, lifecycle, versioning, review, approval, deprecation, and reuse.

## Definitions

- Prompt Category: a documented purpose grouping for prompts.
- Prompt Version: a tracked revision of a prompt.
- Prompt Deprecation: the controlled retirement of a prompt.
- Prompt Reuse: use of an approved prompt for a similar documentation task.

## Normative Requirements

### Prompt Categories

- The Prompt Library SHALL support prompt categories for:
  - specification generation
  - plan generation
  - research generation
  - data model generation
  - contract generation
  - task generation
  - review generation
  - completion report generation
  - maintenance and refinement

### Prompt Ownership

- Every prompt SHALL have one primary owner.
- Prompt ownership SHALL use repository roles, not individuals.
- Prompt ownership SHALL align with the documentation ownership contract.

### Prompt Lifecycle

- Prompts SHALL use a documented lifecycle.
- Prompts SHOULD follow the same conceptual lifecycle model as other governed documentation artifacts when practical.
- Deprecated prompts SHALL remain available for historical reference unless explicitly retired.

### Prompt Versioning

- Prompt versions SHALL be identifiable.
- Prompt revisions SHALL preserve prior approved versions where practical.
- The current prompt version SHALL be distinguishable from historical versions.

### Prompt Review and Approval

- Prompts SHALL be reviewable before approval.
- Only approved prompts SHOULD be used for governed documentation generation.
- Prompts SHALL include clear input and output expectations.

### Prompt Deprecation and Replacement

- A deprecated prompt SHALL identify its replacement when one exists.
- Replacements SHALL preserve backward compatibility where practical.
- Deprecated prompts SHALL remain traceable to their successors.

### Prompt Discoverability and Reuse

- Prompts SHALL be organized so contributors can find them by category.
- Approved prompts SHOULD be reusable across compatible documentation tasks.
- Reuse SHALL not override prompt-specific scope or validation rules.

## Validation Rules

- Prompt categories SHALL be documented and stable.
- Prompt versions SHALL be explicit.
- Deprecated prompts SHALL not be mistaken for current prompts.
- Prompt outputs SHALL remain consistent with the approved documentation model.

## Compliance Requirements

- The Prompt Library SHALL preserve repository knowledge.
- Prompts SHALL support governance and traceability rather than ad hoc generation.
- Prompt usage SHOULD be reviewable and auditable through documentation artifacts.

## Violations

The following are contract violations:

- a prompt without an owner;
- a prompt without a category;
- an unversioned prompt where versioning is required;
- an approved prompt with no replacement or deprecation context when it has been retired;
- a prompt that contradicts the approved documentation model.

## Extension Rules

- New prompt categories MAY be added if they support documentation governance.
- Future prompts SHOULD reuse the same ownership and review expectations.
- Prompt extension SHALL preserve backward compatibility for approved prompt consumers.

## Backward Compatibility

- Existing approved prompts SHALL remain valid.
- Historical prompts SHALL remain available for reference.
- New prompt categories SHALL not invalidate the current prompt library structure.

## Cross References

- See [documentation-lifecycle-contract.md](documentation-lifecycle-contract.md)
- See [documentation-traceability-contract.md](documentation-traceability-contract.md)
- See [documentation-ownership-contract.md](documentation-ownership-contract.md)
- See [completion-report-contract.md](completion-report-contract.md)
- See [../data-model.md](../data-model.md)

## Review Criteria

- Prompt categories are clearly defined.
- Versioning and deprecation are explicit.
- Ownership and approval are reviewable.
- The contract remains documentation-only.

## Approval Criteria

- The Prompt Library aligns with the approved D001 information model.
- The contract does not overlap lifecycle, traceability, ownership, or completion report responsibilities.
- The contract is independently reviewable.

## Repository Impact

The Prompt Library contract enables consistent prompt governance, reuse, and retirement across repository documentation work.

## Examples

- A research generation prompt may be versioned and later deprecated in favor of a more current prompt.
- An approved completion report prompt can be reused for future feature completion summaries.

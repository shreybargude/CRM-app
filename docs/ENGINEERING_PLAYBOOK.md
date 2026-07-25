# Engineering Playbook

## Purpose

This document captures repeatable engineering and documentation practices for the repository.

## Audience

- Feature owners
- Engineering Lead
- Documentation Steward
- Reviewers
- Future contributors

## Scope

This playbook is operational guidance for repository work. It is not policy and does not replace approved contracts or the D001 information model.

## Repository Principles

- Preserve the source of truth.
- Prefer references over duplication.
- Keep artifacts concise and reviewable.
- Maintain additive evolution whenever practical.
- Preserve historical integrity.

## Feature Workflow

```text
Specification
  ->
Plan
  ->
Research
  ->
Data Model
  ->
Contracts
  ->
Tasks
  ->
Implementation
  ->
Review
  ->
Completion Report
```

## Documentation Workflow

- Start from approved source artifacts.
- Reuse existing repository patterns before introducing new ones.
- Keep documentation aligned across spec, plan, research, data model, contracts, and tasks.
- Publish only approved and reviewable artifacts.

## SDD Workflow

Specification-driven development means the repository documentation should be created and maintained in a traceable sequence:

1. Define the problem in the specification.
2. Plan the delivery strategy.
3. Research the decisions and constraints.
4. Model the information domain.
5. Define contracts.
6. Break work into tasks.
7. Implement or document the approved scope.
8. Review the result.
9. Capture the completion report.

## Best Practices

- Use approved artifacts as references.
- Avoid duplicated ownership statements.
- Keep terminology consistent across documents.
- Preserve existing approved decisions.
- Make review evidence easy to find.

## Naming Conventions

- Use clear, descriptive names for repository documentation files.
- Use feature-relative paths under `specs/`.
- Use `docs/` for repository-wide shared documentation.

## Repository Organization

- `docs/` for repository-wide guidance and navigation.
- `specs/` for feature-specific approved documentation.
- Completion reports and lessons learned belong in governed repository documentation locations.

## Review Cadence

- Review whenever a document reaches a governance milestone.
- Review when a source artifact changes.
- Review completion reports when a feature closes.

## Lessons Learned Integration

- Capture lessons from approved completion reports.
- Reuse lessons in future plans, research, and playbooks.
- Keep lessons grounded in approved evidence.

## Prompt Usage Guidance

- Use approved prompts from the prompt library.
- Match the prompt category to the artifact being created.
- Keep prompt outputs consistent with the D001 governance model.

## Future Feature Guidance

- Reuse the established documentation lifecycle.
- Keep future features aligned to the information model and contracts.
- Preserve the feature index as the main navigation entry point.

## Cross References

- [D001 Specification](../specs/D001-project-documentation-governance/spec.md)
- [D001 Data Model](../specs/D001-project-documentation-governance/data-model.md)
- [D001 Contracts](../specs/D001-project-documentation-governance/contracts/)
- [Feature Index](FEATURE_INDEX.md)

## Summary

This playbook provides practical guidance for working in the repository while preserving the approved governance model.

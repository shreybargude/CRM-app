# Development Workflow

## Purpose

This document defines the repository documentation workflow for approved features and governance artifacts.

## Documentation Lifecycle

```text
Draft
  ->
Under Review
  ->
Approved
  ->
Superseded
  ->
Archived
```

## Definition of Ready

A documentation artifact is ready to begin when:

- the source specification is approved;
- the scope is clear;
- the owning role is identified;
- related contracts or guidance exist;
- traceability requirements are known;
- the artifact can be reviewed independently.

## Definition of Done

A documentation artifact is done when:

- the deliverable exists;
- the content satisfies approved requirements;
- cross references are correct;
- traceability is complete;
- review evidence exists;
- the artifact is approved or explicitly superseded.

## Review Process

```text
Draft
  ->
Review
  ->
Feedback
  ->
Revision
  ->
Approval
```

- Review should verify purpose, scope, ownership, traceability, and consistency.
- Reviewers should confirm that approved sources are referenced instead of duplicated.

## Approval Process

- Only approved artifacts are authoritative.
- Approval should be recorded in the artifact history or associated completion report.
- Approval should confirm that the artifact is aligned with the frozen source documents.

## Supersession

- A newer approved artifact supersedes the previous version.
- Supersession should preserve historical integrity.
- Superseded artifacts remain readable and traceable.

## Archive Rules

- Archived artifacts are retained for history.
- Archived artifacts should not be edited in place.
- Archive status should be explicit and discoverable.

## Change Requests

- Changes to approved artifacts should follow the repository's documented change control process.
- Changes should preserve traceability and ownership clarity.
- Change requests should reference the affected artifact and the reason for the change.

## Documentation Update Workflow

```text
Approved source artifact
  ->
Draft update
  ->
Review
  ->
Approval
  ->
Publish / reference update
  ->
Historical record preserved
```

## Review Cadence

- Review should occur whenever an artifact reaches a governance milestone.
- Review should also occur when a source artifact changes or is superseded.
- Completion reports should trigger retrospective review and lessons-learned capture.

## GO / NO-GO Workflow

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
  ->
GO / NO-GO Decision
```

- GO means the artifact or feature is approved for the next governance stage.
- NO-GO means the artifact requires correction or additional evidence.
- The workflow should remain documentation-only and role-aware.

## Cross References

- [D001 Specification](../specs/D001-project-documentation-governance/spec.md)
- [D001 Plan](../specs/D001-project-documentation-governance/plan.md)
- [D001 Research](../specs/D001-project-documentation-governance/research.md)
- [D001 Data Model](../specs/D001-project-documentation-governance/data-model.md)
- [D001 Contracts](../specs/D001-project-documentation-governance/contracts/)
- [D001 Tasks](../specs/D001-project-documentation-governance/tasks.md)

## Summary

This workflow defines how documentation moves from draft to approved state, how changes are reviewed, and how repository knowledge is preserved over time.

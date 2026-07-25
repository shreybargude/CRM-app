# Architecture

## Repository Documentation Philosophy

Repository documentation is treated as a governed knowledge system. Each artifact should have a clear purpose, a single source of truth, defined ownership, and traceable relationships to related artifacts.

## Documentation Hierarchy

```text
docs/
  ->
Repository-wide documentation
  ->
Feature documentation in specs/
  ->
Approved feature artifacts
```

- `docs/` is the discovery layer for repository-wide guidance.
- `specs/` is the source of truth for feature-specific documentation.
- Approved artifacts in `specs/` are referenced by `docs/` rather than duplicated.

## SDD Lifecycle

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

This lifecycle is documented in D001 and applies to governed documentation artifacts across the repository.

## Relationship Between `docs/` and `specs/`

- `docs/` provides repository navigation, shared guidance, and long-lived reference material.
- `specs/` stores feature-scoped documentation artifacts and approved governance models.
- `docs/` should link to `specs/` when referencing authoritative feature content.
- `specs/` should not duplicate repository-wide documentation when a shared document already exists in `docs/`.

## Documentation Ownership Overview

Repository documentation ownership is role-based and not person-based. The approved D001 information model defines ownership responsibilities using engineering roles such as Architecture Owner, Documentation Steward, Engineering Lead, Reviewer, Release Coordinator, and Feature Owner.

## Traceability Overview

Traceability flows from specification through implementation, review, and completion reporting. The approved documentation chain is:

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
Feature Index
```

## Cross-Reference Strategy

- Prefer links to approved artifacts over copied summaries.
- Use feature-relative links when a document lives inside `specs/`.
- Keep references authoritative and avoid duplicated ownership statements.
- Preserve historical links when artifacts are superseded or archived.

## Knowledge Preservation Strategy

Approved decisions, completion reports, lessons learned, and prompts preserve repository knowledge for future features. Documentation should make prior outcomes easy to discover and reuse without reintroducing implementation details.

## Documentation Information Model Overview

The D001 information model defines the repository documentation domain in terms of:

- Project
- Project Documentation
- Documentation Feature
- Product Feature
- Completion Report
- Prompt
- Review
- Decision
- Lessons Learned
- Repository Document

These are conceptual documentation entities only. They do not model runtime behavior.

## Repository Knowledge Graph

```text
Repository
  ->
Project Documentation
  ->
Feature Documentation
  ->
Completion Reports
  ->
Lessons Learned
  ->
Engineering Playbook
  ->
Prompt Library
  ->
Future Features
```

## Extension Principles

- Additive change is preferred.
- Approved artifacts should remain authoritative.
- New documentation should preserve traceability to prior work.
- Future features should reuse the same documentation lifecycle and ownership model where practical.
- Repository documentation should remain concise, reviewable, and discoverable.

## Summary

This architecture describes the repository documentation system only. It does not document production architecture, runtime services, or application behavior.

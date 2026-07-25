# Review Guidelines

## Purpose

This document standardizes documentation and feature reviews across the repository.

## Audience

- Reviewers
- Feature owners
- Documentation Steward
- Engineering Lead

## Scope

These guidelines apply to repository documentation artifacts and approved feature documentation. They do not define runtime testing procedures.

## Review Objectives

- Verify that the artifact has a clear purpose.
- Verify that scope is accurate and complete.
- Verify that the artifact aligns with approved sources.
- Verify traceability and cross references.
- Verify that the artifact can stand on its own for review.

## Reviewer Responsibilities

- Review the artifact against approved specifications, contracts, and supporting documents.
- Confirm that approved sources are referenced instead of duplicated.
- Record evidence, findings, and resolution status.
- Escalate unresolved conflicts or missing approvals.

## Evidence Requirements

- Source artifact references
- Cross-reference checks
- Traceability links
- Review notes
- Approval or escalation outcome

## Review Checklist

### General Checklist

- Purpose is clear.
- Scope is defined.
- Ownership is identifiable.
- Terminology is consistent.
- Cross references are present.
- Source of truth is preserved.

### Traceability Review

- Upstream dependencies are identified.
- Downstream consumers are identified.
- The artifact fits the approved traceability model.
- Broken or missing references are resolved or flagged.

### Contract Compliance Review

- Required contract sections are present.
- Normative requirements are testable.
- Violations and extension rules are clear.
- Backward compatibility expectations are stated where required.

### Cross-Reference Validation

- Links point to approved artifacts.
- Referenced paths are current and accurate.
- Historical references remain understandable.

### Definition of Done Validation

- Deliverables exist.
- Acceptance criteria are met.
- Review evidence exists.
- The artifact is ready for approval or supersession.

## GO / NO-GO Criteria

- GO: the artifact is approved, traceable, and aligned with governing documentation.
- NO-GO: the artifact is missing evidence, contains unresolved conflicts, or fails compliance review.

## Review Outcomes

- Approved
- Requires Revision
- Superseded
- Archived

## Escalation Process

1. Document the issue and the affected artifact.
2. Identify the conflicting source or missing evidence.
3. Escalate to the owning role defined by the D001 ownership model.
4. Resolve the issue before approval or mark the artifact appropriately.

## Reusable Review Checklist

```text
Purpose
Scope
Source of Truth
Traceability
Contract Compliance
Cross References
Definition of Done
GO / NO-GO
Evidence
Outcome
```

## Cross References

- [D001 Documentation Lifecycle Contract](../specs/D001-project-documentation-governance/contracts/documentation-lifecycle-contract.md)
- [D001 Documentation Traceability Contract](../specs/D001-project-documentation-governance/contracts/documentation-traceability-contract.md)
- [D001 Documentation Ownership Contract](../specs/D001-project-documentation-governance/contracts/documentation-ownership-contract.md)
- [D001 Completion Report Contract](../specs/D001-project-documentation-governance/contracts/completion-report-contract.md)

## Summary

These guidelines provide a reusable, documentation-only review process for repository artifacts and approved feature documentation.

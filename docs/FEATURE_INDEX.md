# Feature Index

## Project Overview

This repository contains the CRM Certificate Management System and the approved documentation governance framework. The documentation set is organized to support repeatable feature delivery, review, traceability, and long-term maintenance.

## Repository Structure

```text
docs/
specs/
src/
```

- `docs/` contains repository-wide documentation.
- `specs/` contains approved feature specifications and related artifacts.
- `src/` contains application source code and runtime assets.

## Documentation Categories

- Architecture
- Development workflow
- Feature specifications
- Plans
- Research
- Data models
- Contracts
- Tasks
- Completion reports
- Prompt library
- Lessons learned
- Decisions
- Changelog

## Feature Index

| Feature | Status | Primary Documentation |
| --- | --- | --- |
| Feature 001 | Approved | [Specification](../specs/001-crm-certificate-management/spec.md), [Plan](../specs/001-crm-certificate-management/plan.md), [Research](../specs/001-crm-certificate-management/research.md), [Data Model](../specs/001-crm-certificate-management/data-model.md), [Contracts](../specs/001-crm-certificate-management/contracts/http-endpoints.md), [Tasks](../specs/001-crm-certificate-management/tasks.md) |
| Feature 002 | Approved | [Specification](../specs/002-certificate-ui-enhancement/spec.md), [Plan](../specs/002-certificate-ui-enhancement/plan.md), [Tasks](../specs/002-certificate-ui-enhancement/tasks.md) |
| Feature 003 | Approved | [Specification](../specs/003-professional-laboratory-certificate-engine/spec.md), [Plan](../specs/003-professional-laboratory-certificate-engine/plan.md), [Research](../specs/003-professional-laboratory-certificate-engine/research.md), [Data Model](../specs/003-professional-laboratory-certificate-engine/data-model.md), [Contracts](../specs/003-professional-laboratory-certificate-engine/contracts/report-contract.md), [Tasks](../specs/003-professional-laboratory-certificate-engine/tasks.md), [Report Design V2](../specs/003-professional-laboratory-certificate-engine/report-design-v2.md) |
| Feature 004 | Approved | [Specification](../specs/004-administration-master-data-management/spec.md), [Plan](../specs/004-administration-master-data-management/plan.md), [Research](../specs/004-administration-master-data-management/research.md), [Data Model](../specs/004-administration-master-data-management/data-model.md), [Contracts](../specs/004-administration-master-data-management/contracts/admin-contract.md), [Tasks](../specs/004-administration-master-data-management/tasks.md) |
| Feature 005 | Approved | [Specification](../specs/005-professional-report-content-management/spec.md), [Plan](../specs/005-professional-report-content-management/plan.md), [Research](../specs/005-professional-report-content-management/research.md), [Data Model](../specs/005-professional-report-content-management/data-model.md), [Contracts](../specs/005-professional-report-content-management/contracts/report-content-contract.md), [Tasks](../specs/005-professional-report-content-management/tasks.md), [Completion Report](../specs/005-professional-report-content-management/completion-report.md) |
| D001 | Approved | [Specification](../specs/D001-project-documentation-governance/spec.md), [Plan](../specs/D001-project-documentation-governance/plan.md), [Research](../specs/D001-project-documentation-governance/research.md), [Data Model](../specs/D001-project-documentation-governance/data-model.md), [Contracts](../specs/D001-project-documentation-governance/contracts/), [Tasks](../specs/D001-project-documentation-governance/tasks.md) |
| Future Features | Placeholder | Future features will follow the same documentation lifecycle and traceability model. |

## Documentation Status

- Approved and frozen artifacts are the source of truth for each feature.
- Active work should be tracked in the relevant feature folder under `specs/`.
- Repository-level documentation in `docs/` should reference approved source artifacts rather than duplicate them.

## Completion Report Index

| Feature | Completion Report |
| --- | --- |
| Feature 005 | [Completion Report](../specs/005-professional-report-content-management/completion-report.md) |
| D001 | Completion reports are governed by the D001 completion-report contract and will be added when approved. |

## Prompt Library Index

| Prompt Category | Repository Location |
| --- | --- |
| Specification Prompt | `docs/prompts/specification-prompt.md` |
| Plan Prompt | `docs/prompts/plan-prompt.md` |
| Research Prompt | `docs/prompts/research-prompt.md` |
| Data Model Prompt | `docs/prompts/data-model-prompt.md` |
| Contracts Prompt | `docs/prompts/contracts-prompt.md` |
| Tasks Prompt | `docs/prompts/tasks-prompt.md` |
| Review Prompt | `docs/prompts/review-prompt.md` |
| Completion Report Prompt | `docs/prompts/completion-report-prompt.md` |

## Cross References

- [Repository Architecture](ARCHITECTURE.md)
- [Development Workflow](DEVELOPMENT_WORKFLOW.md)
- [D001 Specification](../specs/D001-project-documentation-governance/spec.md)
- [D001 Data Model](../specs/D001-project-documentation-governance/data-model.md)
- [D001 Contracts](../specs/D001-project-documentation-governance/contracts/)

## Discoverability

This index is the authoritative starting point for repository documentation. Contributors should use it to locate feature artifacts, completion reports, and prompt references without duplicating content across files.

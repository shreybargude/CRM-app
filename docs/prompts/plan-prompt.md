Prompt Name

Plan Prompt

Prompt ID

D001-T016

Version

1.0.0

Status

Approved

Owner

Documentation Governance

Purpose

Standardize implementation planning for repository documentation features.

Inputs

- approved specification
- approved contracts
- approved repository baseline
- phase boundaries
- governance constraints

Outputs

- implementation phases
- task breakdown
- dependencies
- review gates
- exit criteria

Related Contracts

- [Prompt Library Contract](../../specs/D001-project-documentation-governance/contracts/prompt-library-contract.md)
- [Documentation Lifecycle Contract](../../specs/D001-project-documentation-governance/contracts/documentation-lifecycle-contract.md)
- [Documentation Traceability Contract](../../specs/D001-project-documentation-governance/contracts/documentation-traceability-contract.md)

Related Documents

- [D001 Plan](../../specs/D001-project-documentation-governance/plan.md)
- [D001 Specification](../../specs/D001-project-documentation-governance/spec.md)
- [D001 Tasks](../../specs/D001-project-documentation-governance/tasks.md)

## Scope

Plan documentation work in phases with reviewable deliverables.

## Constraints

- preserve approved scope
- keep phases independently reviewable
- do not introduce production implementation tasks

## Expected Deliverables

- phased plan
- deliverables per phase
- dependency map
- validation gates

## Validation Checklist

- phases are balanced
- dependencies are explicit
- exit criteria are reviewable
- scope remains documentation-only

## Common Mistakes

- merging unrelated tasks into one phase
- omitting dependencies
- creating implementation work instead of documentation planning

## Success Criteria

- the plan can be executed without inventing major decisions
- the plan remains traceable to the approved specification

## Review Checklist

- phase boundaries are clear
- review gates are included
- exit criteria are defined
- backward compatibility is preserved

## Backward Compatibility Considerations

- preserve earlier phase decisions
- keep the plan additive
- avoid restructuring approved documentation artifacts

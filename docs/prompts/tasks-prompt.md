Prompt Name

Tasks Prompt

Prompt ID

D001-T020

Version

1.0.0

Status

Approved

Owner

Documentation Governance

Purpose

Standardize task generation for documentation features.

Inputs

- approved specification
- approved plan
- approved research
- approved data model
- approved contracts

Outputs

- phased task list
- dependencies
- deliverables
- acceptance criteria
- verification methods

Related Contracts

- [Prompt Library Contract](../../specs/D001-project-documentation-governance/contracts/prompt-library-contract.md)
- [Documentation Traceability Contract](../../specs/D001-project-documentation-governance/contracts/documentation-traceability-contract.md)

Related Documents

- [D001 Tasks](../../specs/D001-project-documentation-governance/tasks.md)

## Scope

Generate atomic, independently reviewable documentation tasks.

## Constraints

- tasks must be documentation-only
- tasks must remain traceable
- tasks must not create implementation work

## Expected Deliverables

- task identifiers
- task descriptions
- dependencies
- acceptance criteria
- verification guidance

## Validation Checklist

- tasks are atomic
- dependencies are explicit
- deliverables are reviewable
- traceability is preserved

## Common Mistakes

- making tasks too broad
- omitting dependencies
- mixing documentation and production work

## Success Criteria

- the task list can guide approved documentation work end to end
- each task can be independently verified

## Review Checklist

- tasks align with the specification
- dependencies are valid
- acceptance criteria are measurable
- backward compatibility is preserved

## Backward Compatibility Considerations

- keep tasks additive
- preserve prior approved task sets
- avoid renumbering unless required by governance

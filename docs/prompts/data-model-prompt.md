Prompt Name

Data Model Prompt

Prompt ID

D001-T018

Version

1.0.0

Status

Approved

Owner

Documentation Governance

Purpose

Standardize data model generation for runtime entities and documentation information models.

Inputs

- approved specification
- approved research
- approved contracts
- domain boundaries
- integrity rules

Outputs

- entity model
- relationships
- cardinality
- constraints
- extension points

Related Contracts

- [Prompt Library Contract](../../specs/D001-project-documentation-governance/contracts/prompt-library-contract.md)
- [Documentation Traceability Contract](../../specs/D001-project-documentation-governance/contracts/documentation-traceability-contract.md)

Related Documents

- [D001 Data Model](../../specs/D001-project-documentation-governance/data-model.md)
- [D001 Specification](../../specs/D001-project-documentation-governance/spec.md)
- [D001 Research](../../specs/D001-project-documentation-governance/research.md)

## Scope

Model governed documentation data and any required runtime information model with clear boundaries.

## Constraints

- preserve approved architecture
- keep entities and relationships explicit
- avoid unnecessary duplication

## Expected Deliverables

- conceptual data model
- relationship diagrams or tables
- constraints and invariants
- validation notes

## Validation Checklist

- entities are named clearly
- relationships are traceable
- cardinality is explicit
- invariants are documented

## Common Mistakes

- mixing runtime and documentation models without boundaries
- omitting constraints
- introducing unnecessary new entities

## Success Criteria

- the model supports approved documentation and runtime requirements
- the model remains stable and reviewable

## Review Checklist

- scope is correct
- relationships are complete
- constraints are present
- backward compatibility is considered

## Backward Compatibility Considerations

- extend existing structures where possible
- preserve stable identifiers
- avoid breaking approved downstream consumers

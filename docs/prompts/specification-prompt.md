Prompt Name

Specification Prompt

Prompt ID

D001-T015

Version

1.0.0

Status

Approved

Owner

Documentation Governance

Purpose

Standardize specification generation for repository documentation features.

Inputs

- approved feature objective
- approved repository baseline
- documentation scope
- cross references
- governance constraints

Outputs

- specification document
- functional requirements
- non-functional requirements
- assumptions
- risks
- out of scope
- traceability

Related Contracts

- [Prompt Library Contract](../../specs/D001-project-documentation-governance/contracts/prompt-library-contract.md)
- [Documentation Traceability Contract](../../specs/D001-project-documentation-governance/contracts/documentation-traceability-contract.md)
- [Documentation Ownership Contract](../../specs/D001-project-documentation-governance/contracts/documentation-ownership-contract.md)

Related Documents

- [D001 Specification](../../specs/D001-project-documentation-governance/spec.md)
- [D001 Plan](../../specs/D001-project-documentation-governance/plan.md)
- [D001 Research](../../specs/D001-project-documentation-governance/research.md)

## Scope

Generate one specification artifact for an approved documentation feature.

## Constraints

- Do not invent implementation details.
- Do not duplicate approved contract language.
- Do not introduce new scope.

## Expected Deliverables

- specification with traceable requirements
- explicit out-of-scope section
- cross references to approved repository artifacts

## Validation Checklist

- specification purpose is clear
- requirements are traceable
- scope is bounded
- terminology is consistent

## Common Mistakes

- mixing implementation and documentation scope
- omitting traceability
- introducing speculative requirements

## Success Criteria

- the specification can guide downstream plan, research, data model, contracts, and tasks
- the specification remains documentation-only

## Review Checklist

- inputs are identified
- outputs are explicit
- constraints are respected
- related documents are cited

## Backward Compatibility Considerations

- preserve approved terminology
- keep documentation outcomes additive
- do not invalidate earlier approved specs

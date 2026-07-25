Prompt Name

Review Prompt

Prompt ID

D001-T020R

Version

1.0.0

Status

Approved

Owner

Documentation Governance

Purpose

Standardize evidence-based documentation reviews.

Inputs

- approved specification
- approved plan
- approved research
- approved data model
- approved contracts
- approved tasks
- repository evidence

Outputs

- review findings
- task status
- contract compliance assessment
- GO / NO-GO recommendation

Related Contracts

- [Prompt Library Contract](../../specs/D001-project-documentation-governance/contracts/prompt-library-contract.md)
- [Documentation Traceability Contract](../../specs/D001-project-documentation-governance/contracts/documentation-traceability-contract.md)
- [Documentation Lifecycle Contract](../../specs/D001-project-documentation-governance/contracts/documentation-lifecycle-contract.md)

Related Documents

- [D001 Review Guidelines](../REVIEW_GUIDELINES.md)

## Scope

Review documentation artifacts using objective repository evidence.

## Constraints

- use evidence only
- do not assume implementation
- do not redesign approved artifacts

## Expected Deliverables

- status matrix
- findings
- evidence summary
- final decision

## Validation Checklist

- evidence is explicit
- scope is respected
- cross references are checked
- compliance is determined objectively

## Common Mistakes

- relying on assumptions
- treating undocumented behavior as approved
- conflating review with implementation

## Success Criteria

- the review can be reproduced from repository evidence
- the output supports a clear GO / NO-GO decision

## Review Checklist

- requirements are traceable
- contract compliance is verified
- scope leakage is checked
- historical accuracy is preserved

## Backward Compatibility Considerations

- preserve approved documentation history
- avoid altering approved artifacts during review
- keep review outcomes additive and auditable

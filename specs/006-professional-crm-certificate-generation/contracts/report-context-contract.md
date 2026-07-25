# Report Context Contract: Professional CRM Certificate Generation

## Purpose

Define the conceptual responsibilities of the Report Context Builder for Feature 006.

## Scope

This contract covers the inputs, outputs, lifecycle, validation, and immutability of the report context used for rendering.

## Definitions

- **Certificate-specific data**: values entered for a single certificate.
- **Governed reusable content**: approved wording managed through report-content governance.
- **Master data**: organization, branding, signatory, accreditation, standards, and certificate type data reused from existing domains.
- **Report Context**: the transient rendering context built before JasperReports rendering.

## Responsibilities

- combine certificate-specific data, governed content, and master data
- prepare presentation-ready values for rendering
- keep JasperReports presentation-only
- avoid direct dependence on persistence entities

## Inputs

- certificate DTO
- certificate-specific values
- governed content references
- master data references
- rendering hints or section metadata

## Outputs

- resolved report context
- resolved section data
- resolved table data
- resolved signatory and organization values
- render-ready content blocks

## Validation Rules

- required certificate values must be present
- governed content required by the approved report must resolve successfully
- master data references must exist when required
- report context must be complete enough for the approved rendering pipeline

## Error Conditions

- missing certificate-specific data
- missing governed content
- missing required master data
- ambiguous or inconsistent section data
- report context assembly failure

## Constraints

- report context is transient
- report context must not mutate persisted data
- report context must remain deterministic for a given approved input set
- report context must not embed business logic inside JasperReports

## Extension Rules

- future certificate types may add context fields without changing the conceptual contract
- new render types may consume additional context data if approved later

## Backward Compatibility

- the report context must preserve the existing archive, verification, and audit behavior
- the report context must remain compatible with the approved V2 Jasper baseline

## Cross References

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `specs/006-professional-crm-certificate-generation/research.md`
- `specs/006-professional-crm-certificate-generation/data-model.md`
- `specs/005-professional-report-content-management/contracts/report-content-contract.md`

## Review Criteria

- certificate-specific data, governed content, and master data are clearly separated
- report context remains transient
- context behavior is deterministic
- no persistence mutation occurs

## Approval Criteria

- the contract aligns with the approved Feature 006 architecture
- the contract can support later task generation without redesign


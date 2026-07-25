# Preview Contract: Professional CRM Certificate Generation

## Purpose

Define how preview behaves for Feature 006 so that the preview path remains consistent with the final PDF generation path.

## Scope

This contract covers preview inputs, outputs, consistency requirements, and failure behavior.

## Definitions

- **Preview**: a read-only representation of the certificate before PDF generation.
- **Report Context**: the assembled rendering context used by preview and PDF generation.
- **Shared Pipeline**: the same rendering path used by both preview and PDF generation.

## Responsibilities

- provide a read-only certificate preview
- use the same report context as PDF generation
- use the same render pipeline as PDF generation
- avoid persistence mutation

## Inputs

- certificate identifier
- certificate DTO or equivalent conceptual input
- report context
- governed content references
- master data references

## Outputs

- preview render
- preview metadata
- preview warnings or validation feedback

## Validation Rules

- preview must use the same approved content path as final PDF generation
- preview must not activate content
- preview must not publish content
- preview must not mutate the certificate, archive, or governed content

## Error Conditions

- missing report context
- invalid certificate state for preview
- rendering failure
- unauthorized access

## Constraints

- preview is read-only
- preview must not change production state
- preview must not change archival state
- preview must not change governed content state

## Extension Rules

- future preview improvements must continue to share the same rendering path
- future visual refinement must not create a separate business logic path

## Backward Compatibility

- preview must preserve existing security, audit, and archive behavior
- preview must remain aligned with the approved report generation flow

## Cross References

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `specs/006-professional-crm-certificate-generation/research.md`
- `specs/006-professional-crm-certificate-generation/data-model.md`
- `specs/006-professional-crm-certificate-generation/contracts/report-context-contract.md`
- `specs/006-professional-crm-certificate-generation/contracts/report-rendering-contract.md`

## Review Criteria

- preview is read-only
- preview uses the shared rendering pipeline
- preview output is equivalent to final generation content
- preview does not mutate persistence

## Approval Criteria

- preview behavior is consistent with the approved Feature 006 specification
- preview remains implementation-independent


# Validation Contract: Professional CRM Certificate Generation

## Purpose

Define the conceptual validation responsibilities for Feature 006 across the guided workflow, report context, and rendering pipeline.

## Scope

This contract covers validation categories, severity, failure behavior, and extensibility.

## Definitions

- **ERROR**: a condition that prevents preview or PDF generation.
- **WARNING**: a condition that may allow progress but requires review.
- **INFO**: a non-blocking advisory condition.

## Responsibilities

- validate certificate identity and related fields
- validate manual content and table completeness
- validate governed content availability
- validate master data availability where required
- validate report context completeness
- protect safe content rendering

## Inputs

- certificate identity
- material information
- technical data
- physical specification rows
- testing cycle rows
- repeatability rows
- certified values
- governed content
- organization data
- signatory data
- QR data
- report context

## Outputs

- validation success
- field-level errors
- workflow warnings
- contextual advisories

## Validation Rules

### Certificate Identity

- required identity values must be present
- issue date must be valid
- certificate type must exist

### Material Information

- required material fields must be present
- manufacture date must be valid when supplied

### Technical Data

- governed narrative required for mandatory sections must exist
- HRBW terminology must remain consistent

### Physical Specification

- all approved table columns must be present
- row order must be deterministic

### Testing Cycle

- all approved table columns must be present
- row order must be deterministic

### Repeatability

- all repeatability rows must be complete
- row order must be deterministic

### Certified Values

- numeric values must be valid
- summary values must be internally consistent

### Governed Content

- required governed content must be available
- safe content formatting must remain within the approved subset

### Organization

- organization profile must exist when required

### Signatory

- signatory data must exist when required

### QR

- QR data must be resolvable to the existing verification workflow

### Report Context Completeness

- the report context must be complete enough to render the approved three-page logical structure

## Error Conditions

- missing required field
- invalid date
- invalid numeric value
- incomplete table row
- missing governed wording
- missing master data
- unsafe or unsupported content
- render context incompleteness

## Constraints

- validation must remain implementation-independent
- validation must not redesign workflow behavior
- validation must not mutate persistence

## Extension Rules

- later certificate types may add new validated fields
- later features may add more warnings or info-level checks

## Backward Compatibility

- existing security, archive, audit, and verification behavior must remain intact
- validation must preserve completed Features 001-005 behavior

## Cross References

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `specs/006-professional-crm-certificate-generation/research.md`
- `specs/006-professional-crm-certificate-generation/data-model.md`

## Review Criteria

- all required validation categories are covered
- severity levels are clearly defined
- no implementation detail is introduced

## Approval Criteria

- the contract aligns with the approved Feature 006 specification
- the contract supports future task generation


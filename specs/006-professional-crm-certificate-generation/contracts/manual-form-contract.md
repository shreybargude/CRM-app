# Manual Form Contract: Professional CRM Certificate Generation

## Purpose

Define the conceptual guided wizard used to collect certificate data for Feature 006.

## Scope

This contract covers the wizard steps, required inputs, validation expectations, navigation behavior, and autosave recommendation.

## Definitions

- **Wizard**: a logical step-by-step certificate entry workflow.
- **Draft**: incomplete certificate data that may be resumed later.

## Responsibilities

- guide the user through certificate entry in an approved sequence
- keep input grouped by logical stage
- preserve entered values during validation failures
- support review before preview and generation

## Inputs

- certificate identity data
- material information
- certificate content
- technical information
- technical tables
- review state
- preview action
- generate action

## Outputs

- validated certificate draft
- review summary
- preview request
- generation request

## Validation Rules

- each step must validate the fields it owns
- the wizard must preserve entered values on validation failure
- the review step must surface missing or conflicting inputs
- preview and generate steps must require a complete enough context

## Error Conditions

- missing required step data
- invalid step transition
- incomplete table rows
- render-preparation failure

## Constraints

- the wizard is a logical workflow and does not prescribe UI implementation
- autosave is an implementation recommendation, not a business requirement
- the wizard must not introduce approval workflow or lifecycle redesign

## Extension Rules

- future certificate types may reuse the same wizard pattern
- future steps may be added only through approved documentation changes

## Backward Compatibility

- the wizard must preserve existing security, audit, archive, and verification behavior
- the wizard must not redesign completed features or existing certificate flows

## Cross References

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `specs/006-professional-crm-certificate-generation/research.md`
- `specs/006-professional-crm-certificate-generation/data-model.md`

## Wizard Steps

### Step 1 - Certificate Identity

- Purpose: establish the certificate record and required identity values.
- Fields: certificate number, serial number, issue date, certificate type, scale, validity.
- Completion criteria: identity data is valid and complete.

### Step 2 - Material Information

- Purpose: capture the material-specific context.
- Fields: material description, manufacture date, block dimensions, RMP or manufacturer details.
- Completion criteria: material information is valid and complete.

### Step 3 - Certificate Content

- Purpose: capture certificate-specific and governed narrative content.
- Fields: purpose wording, applications wording, measurement method wording, characterization wording, uncertainty value, uncertainty explanation, uncertainty equation text.
- Completion criteria: content data is valid and complete.

### Step 4 - Technical Information

- Purpose: capture technical context and reusable master data references.
- Fields: traceability wording, applicable standards, organization, accreditation, signatory details.
- Completion criteria: technical and master data references are valid and complete.

### Step 5 - Technical Tables

- Purpose: capture structured table inputs.
- Fields: physical-specification rows, testing-cycle rows, repeatability rows, certified values, assigned value, average, range or repeatability, uncertainty display text.
- Completion criteria: table rows are complete and deterministic.

### Step 6 - Review

- Purpose: review the complete certificate before preview.
- Fields: completeness summary, validation warnings, section coverage, draft status.
- Completion criteria: the user can confirm readiness for preview.

### Step 7 - Preview

- Purpose: render the read-only preview.
- Fields: preview action and preview output.
- Completion criteria: preview matches the generation path.

### Step 8 - Generate

- Purpose: generate the final PDF.
- Fields: generate action and final render output.
- Completion criteria: PDF generation succeeds and archive handoff can occur.

## Navigation Behavior

- Previous and Next behavior should preserve entered values.
- The user should be able to move forward only when the current step is sufficiently valid.
- Review should act as the last checkpoint before preview.

## Autosave Recommendation

Autosave is recommended as an implementation optimization to reduce data loss, but it is not a business requirement.

## Review Criteria

- steps are clearly defined
- each step has purpose, fields, validation, navigation, and completion criteria
- autosave remains optional as an implementation choice

## Approval Criteria

- the contract aligns with the approved Feature 006 specification
- the contract remains implementation-independent


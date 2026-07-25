# Renderer Contract: Professional CRM Certificate Generation

## Purpose

Define the responsibilities of the supported renderers used by Feature 006.

## Scope

This contract covers renderer categories, responsibilities, inputs, outputs, validation, failure behavior, and extensibility.

## Definitions

- **Renderer**: a conceptual component that turns a resolved section or table into presentation output.
- **Render Type**: the approved classification used to select a renderer.

## Responsibilities

- accept resolved section data
- produce presentation output only
- preserve section ordering and layout intent
- avoid business logic and persistence concerns

## Inputs

- resolved section
- resolved blocks or row data
- render type
- layout hints

## Outputs

- presentation-ready section output
- render failure signal when required input is invalid

## Validation Rules

- input must match the expected render type
- required content must be present for required sections
- renderer output must not mutate state

## Error Conditions

- unsupported render type
- missing required section content
- invalid row structure
- rendering failure

## Constraints

- renderers must remain presentation-only
- renderers must be selected through the registry
- renderers must not access persistence directly

## Extension Rules

- new renderer categories may be added later through approved contract updates
- renderer behavior must remain compatible with the shared rendering pipeline

## Backward Compatibility

- existing professional report behavior must remain intact
- approved QR, signatory, footer, and table behavior must remain stable

## Cross References

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `specs/006-professional-crm-certificate-generation/research.md`
- `specs/006-professional-crm-certificate-generation/data-model.md`
- `specs/006-professional-crm-certificate-generation/contracts/report-rendering-contract.md`

## Renderer Categories

- Header
- Identity
- Narrative
- Technical Tables
- Summary
- Footer
- QR
- Signatory

## Review Criteria

- each renderer category is clearly separated
- renderers remain presentation-only
- renderer failure behavior is explicit

## Approval Criteria

- the contract aligns with the approved Feature 006 architecture
- the contract supports future renderer extension without redesign


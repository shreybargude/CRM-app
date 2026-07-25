# Report Rendering Contract: Professional CRM Certificate Generation

## Purpose

Define the conceptual rendering flow used to transform the report context into the final PDF.

## Scope

This contract covers section composition, renderer selection, Jasper template responsibilities, table rendering, page sequencing, and professional equivalence expectations.

## Definitions

- **Section Composition**: the deterministic arrangement of resolved report sections.
- **Renderer Registry**: the approved mapping between render types and renderer implementations.
- **Jasper Template**: the presentation layer used to render the final certificate.
- **Professional Equivalence**: objective similarity to the approved HRBW reference in structure and presentation.

## Responsibilities

- consume the report context
- order and compose sections deterministically
- select renderers through the registry
- render tables, narrative blocks, headers, signatories, QR blocks, and footers
- preserve the approved three-page logical structure

## Inputs

- report context
- resolved sections
- resolved render types
- resolved tables and narrative blocks

## Outputs

- preview output
- generated PDF-ready render output

## Validation Rules

- section ordering must be deterministic
- dynamic tables must render with approved approved columns and row order
- required sections must render or fail explicitly when missing content is invalid
- renderer selection must occur through the registry

## Error Conditions

- missing renderer
- renderer failure
- invalid or incomplete report context
- page flow or layout failure
- unresolved required section

## Constraints

- JasperReports remains presentation-only
- report logic remains outside JRXML
- rendering must not mutate persistence
- rendering must preserve archive immutability

## Extension Rules

- future render types may be added through registry extension
- future sections may be added through composition extension
- future certificate types may reuse the same rendering contract

## Backward Compatibility

- the rendering contract must preserve the approved V2 layout baseline
- existing QR, signatory, archive, and audit behaviors must remain intact

## Cross References

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `specs/006-professional-crm-certificate-generation/research.md`
- `specs/006-professional-crm-certificate-generation/data-model.md`
- `specs/006-professional-crm-certificate-generation/contracts/renderer-contract.md`
- `specs/006-professional-crm-certificate-generation/contracts/report-template-contract.md`

## Review Criteria

- report context is rendered through the shared pipeline
- dynamic tables are deterministic
- professional equivalence is preserved
- no business logic is embedded in the template

## Approval Criteria

- the contract aligns with the approved Feature 006 rendering architecture
- the contract remains implementation-independent


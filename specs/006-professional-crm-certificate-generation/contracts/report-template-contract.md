# Report Template Contract: Professional CRM Certificate Generation

## Purpose

Define the contract for the HRBW-style report template used by Feature 006.

## Scope

This contract covers the three-page logical structure, section order, typography, page numbering, QR placement, signatory placement, dynamic page growth, and future extension boundaries.

## Definitions

- **Professional Equivalence**: objective similarity to the approved HRBW reference certificate without requiring pixel-perfect cloning.
- **Dynamic Page Growth**: layout behavior when content expands across pages.

## Responsibilities

- preserve the approved three-page logical structure
- render the HRBW-style certificate layout
- support dynamic section and table rendering
- keep the template presentation-only

## Inputs

- report context
- rendered sections
- rendered tables
- QR data
- signatory data
- organization data
- disclaimer text

## Outputs

- professional certificate page layout
- preview render
- generated PDF output

## Validation Rules

- section order must match the approved logical structure
- typography hierarchy must remain consistent
- QR and signatory placement must remain stable
- tables must render within the approved page flow
- footer and page numbering must remain visible and consistent

## Error Conditions

- layout overflow beyond acceptable page flow
- missing footer or signatory block
- missing QR presentation
- page-sequence failure
- professional equivalence failure

## Constraints

- the template must remain presentation-only
- the template must extend the approved V2 baseline rather than redesigning completed features
- the template must not introduce business logic

## Extension Rules

- future certificate types may reuse the same template architecture
- future layout refinements may be added without changing the approved logical structure

## Backward Compatibility

- the template must preserve existing QR, archive, audit, and security behavior
- the template must remain compatible with the approved report-content governance pipeline

## Cross References

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `specs/006-professional-crm-certificate-generation/research.md`
- `specs/006-professional-crm-certificate-generation/data-model.md`

## Three-Page Logical Structure

- **Page 1**: title, identity, purpose, applications, measurement method, characterization, uncertainty equation
- **Page 2**: metrological traceability, manufacturing, physical-specification table, testing-cycle table, repeatability measurements
- **Page 3**: average, range or repeatability, uncertainty, assigned value, instructions, marking, storage, organization details, signatory, disclaimer

## Review Criteria

- template follows the approved page structure
- typography hierarchy is professional and readable
- page numbering, QR, and signatory placement are stable
- dynamic growth remains compatible with the professional equivalence target

## Approval Criteria

- the contract aligns with the approved Feature 006 specification
- the contract supports future implementation tasks without redesign


# Certificate API Contract: Professional CRM Certificate Generation

## Purpose

Define the conceptual API responsibilities for Feature 006 certificate operations without prescribing implementation code, persistence schema, or controller classes.

## Scope

This contract covers the conceptual operations used to create, read, update, preview, generate, download, list, search, and retrieve archived certificates.

## Definitions

- **Certificate**: the manual professional CRM certificate being created or generated.
- **Draft**: an incomplete certificate that can be resumed later.
- **Preview**: a read-only render of the composed certificate.
- **Generated PDF**: the final immutable output file.
- **Archive Retrieval**: access to previously generated certificate files.

## Responsibilities

- Expose conceptual operations for certificate lifecycle interaction.
- Preserve the existing certificate backend as the source of truth.
- Route preview and generation through the approved rendering pipeline.
- Preserve archive and audit behavior.

## Inputs

- certificate identity data
- material information
- certificate-specific content
- governed reusable content references
- master data references
- certificate identifier
- search and filter criteria

## Outputs

- draft certificate representation
- certificate detail representation
- preview representation
- generated PDF
- downloadable PDF attachment
- certificate list
- search results
- archived file metadata

## Validation Rules

- required certificate identity data must be present
- draft and generated states must remain distinct
- preview must be read-only
- generation must only use approved and valid content
- archive retrieval must only expose stored immutable outputs

## Error Conditions

- missing required certificate fields
- unauthorized access
- invalid certificate identifier
- preview/rendering failure
- generation failure
- no archive file available

## Constraints

- do not redesign certificate issuance
- do not introduce a new authentication model
- do not duplicate certificate persistence concepts already owned by completed features
- do not mutate archived files during preview or generation

## Extension Rules

- future certificate types may add fields without changing the conceptual operation set
- additional search filters may be introduced without changing the core contract
- future lifecycle states may be added only through approved documentation changes

## Backward Compatibility

- existing certificate issuance and archival behavior must remain unchanged
- existing verification and audit behavior must remain unchanged
- existing user-facing certificate workflows must remain functional

## Cross References

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `specs/006-professional-crm-certificate-generation/research.md`
- `specs/006-professional-crm-certificate-generation/data-model.md`
- `specs/005-professional-report-content-management/contracts/report-content-contract.md`

## Review Criteria

- conceptual operations are clearly separated
- preview remains read-only
- archive retrieval is immutable
- certificate source of truth remains unchanged
- security and audit behavior are preserved

## Approval Criteria

- the contract is consistent with the approved Feature 006 specification
- the contract does not introduce new business scope
- the contract supports future task generation without redesign


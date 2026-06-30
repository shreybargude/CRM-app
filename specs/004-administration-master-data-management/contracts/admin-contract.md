# Administration Contract: Administration & Master Data Management

## Scope

This contract defines the administrative interfaces, workflows, and service contracts for Feature 004. It governs master-data and configuration management for the Professional Laboratory Certificate Engine while preserving the completed operational workflows from Features 001-003.

The contract intentionally focuses on administration and governance. It does not redesign certificate issuance, reporting, verification, archival, or UI workflows that are already complete.

## Runtime Entry Points

### GET /admin

- URL: `/admin`
- HTTP Method: `GET`
- Purpose: Display the administration dashboard.
- Request: Authenticated administrator session.
- Response: Dashboard summary cards, recent activity, and shortcuts to master-data domains.

### GET /admin/organization-profile

- URL: `/admin/organization-profile`
- HTTP Method: `GET`
- Purpose: Display the organization profile management screen.
- Request: Authenticated administrator session.
- Response: Organization profile form or detail view.

### POST /admin/organization-profile

- URL: `/admin/organization-profile`
- HTTP Method: `POST`
- Purpose: Create or update organization profile data.
- Request: Organization profile form fields.
- Response: Redirect on success or validation errors on failure.

### GET /admin/branding-assets

- URL: `/admin/branding-assets`
- HTTP Method: `GET`
- Purpose: Display branding asset management.
- Request: Authenticated administrator session.
- Response: Asset list and upload controls.

### POST /admin/branding-assets

- URL: `/admin/branding-assets`
- HTTP Method: `POST`
- Purpose: Upload or update a branding asset.
- Request: Asset upload form and metadata.
- Response: Redirect on success or validation errors on failure.

### GET /admin/certificate-types

- URL: `/admin/certificate-types`
- HTTP Method: `GET`
- Purpose: Display certificate type management.
- Request: Authenticated administrator session.
- Response: List of certificate type definitions.

### POST /admin/certificate-types

- URL: `/admin/certificate-types`
- HTTP Method: `POST`
- Purpose: Create or update certificate type metadata.
- Request: Certificate type form fields.
- Response: Redirect on success or validation errors on failure.

### GET /admin/templates

- URL: `/admin/templates`
- HTTP Method: `GET`
- Purpose: Display template management.
- Request: Authenticated administrator session.
- Response: Template list, activation state, and version summary.

### POST /admin/templates

- URL: `/admin/templates`
- HTTP Method: `POST`
- Purpose: Create or update template governance metadata.
- Request: Template form fields and optional JRXML upload metadata.
- Response: Redirect on success or validation errors on failure.

### GET /admin/templates/{templateCode}/versions

- URL: `/admin/templates/{templateCode}/versions`
- HTTP Method: `GET`
- Purpose: Display template version history.
- Request: Template code path variable.
- Response: Version timeline and active version marker.

### POST /admin/templates/{templateCode}/versions

- URL: `/admin/templates/{templateCode}/versions`
- HTTP Method: `POST`
- Purpose: Create a new template version or publish a versioned template record.
- Request: Version metadata and JRXML content or upload reference.
- Response: Redirect on success or validation errors on failure.

### GET /admin/templates/{templateCode}/preview

- URL: `/admin/templates/{templateCode}/preview`
- HTTP Method: `GET`
- Purpose: Preview a template without changing activation state.
- Request: Template code and optional template version.
- Response: Preview render or preview metadata.

### POST /admin/templates/{templateCode}/preview

- URL: `/admin/templates/{templateCode}/preview`
- HTTP Method: `POST`
- Purpose: Request or refresh a template preview.
- Request: Preview request parameters.
- Response: Redirect to preview view or validation errors on failure.

### GET /admin/standards

- URL: `/admin/standards`
- HTTP Method: `GET`
- Purpose: Display standards library management.
- Request: Authenticated administrator session.
- Response: Standards reference list.

### POST /admin/standards

- URL: `/admin/standards`
- HTTP Method: `POST`
- Purpose: Create or update a standards reference.
- Request: Standards form fields.
- Response: Redirect on success or validation errors on failure.

### GET /admin/signatories

- URL: `/admin/signatories`
- HTTP Method: `GET`
- Purpose: Display signatory management.
- Request: Authenticated administrator session.
- Response: Signatory list and signature asset summary.

### POST /admin/signatories

- URL: `/admin/signatories`
- HTTP Method: `POST`
- Purpose: Create or update a signatory profile.
- Request: Signatory form fields and optional signature upload metadata.
- Response: Redirect on success or validation errors on failure.

### GET /admin/accreditation

- URL: `/admin/accreditation`
- HTTP Method: `GET`
- Purpose: Display accreditation management.
- Request: Authenticated administrator session.
- Response: Accreditation profile details.

### POST /admin/accreditation

- URL: `/admin/accreditation`
- HTTP Method: `POST`
- Purpose: Create or update accreditation data.
- Request: Accreditation form fields.
- Response: Redirect on success or validation errors on failure.

### GET /admin/report-sections

- URL: `/admin/report-sections`
- HTTP Method: `GET`
- Purpose: Display report section configuration.
- Request: Authenticated administrator session.
- Response: Section list with enablement, visibility, and order information.

### POST /admin/report-sections

- URL: `/admin/report-sections`
- HTTP Method: `POST`
- Purpose: Update report section enablement, visibility, or ordering.
- Request: Section configuration form fields.
- Response: Redirect on success or validation errors on failure.

### GET /admin/watermarks

- URL: `/admin/watermarks`
- HTTP Method: `GET`
- Purpose: Display watermark management.
- Request: Authenticated administrator session.
- Response: Watermark list and state information.

### POST /admin/watermarks

- URL: `/admin/watermarks`
- HTTP Method: `POST`
- Purpose: Create or update a watermark definition.
- Request: Watermark form fields and optional asset upload metadata.
- Response: Redirect on success or validation errors on failure.

## Service Contracts

### OrganizationProfileService

Responsible for creating, updating, retrieving, and validating organization profile data.

Operations:

- `getCurrentProfile()`
- `saveProfile(request)`
- `deactivateProfile(id)`
- `validateProfile(request)`

### BrandingService

Responsible for managing branding assets and active presentation assets.

Operations:

- `listAssets()`
- `uploadAsset(request)`
- `activateAsset(id)`
- `deactivateAsset(id)`
- `resolveActiveAssets()`

### CertificateTypeService

Responsible for managing certificate type definitions and their activation state.

Operations:

- `listCertificateTypes()`
- `saveCertificateType(request)`
- `activateCertificateType(id)`
- `deactivateCertificateType(id)`
- `reorderCertificateTypes(request)`

### TemplateService

Responsible for template governance, JRXML upload, activation, deactivation, and version history.

Operations:

- `listTemplates()`
- `saveTemplate(request)`
- `uploadTemplate(request)`
- `activateTemplateVersion(id)`
- `deactivateTemplateVersion(id)`
- `getTemplateVersions(templateCode)`
- `resolvePreview(templateCode, templateVersion)`

### StandardsService

Responsible for standards library management.

Operations:

- `listStandards()`
- `saveStandard(request)`
- `activateStandard(id)`
- `deactivateStandard(id)`

### SignatoryService

Responsible for signatory governance and signature asset management.

Operations:

- `listSignatories()`
- `saveSignatory(request)`
- `uploadSignature(request)`
- `activateSignatory(id)`
- `deactivateSignatory(id)`

### AccreditationService

Responsible for accreditation profile management.

Operations:

- `getAccreditation()`
- `saveAccreditation(request)`
- `activateAccreditation(id)`
- `deactivateAccreditation(id)`

### ReportSectionService

Responsible for section enablement, visibility, and ordering.

Operations:

- `listSections()`
- `saveSections(request)`
- `enableSection(id)`
- `disableSection(id)`
- `reorderSections(request)`

### WatermarkService

Responsible for watermark profile management and activation state.

Operations:

- `listWatermarks()`
- `saveWatermark(request)`
- `uploadWatermark(request)`
- `activateWatermark(id)`
- `deactivateWatermark(id)`

### DashboardService

Responsible for summarizing administrative status and recent activity.

Operations:

- `getDashboardSummary()`
- `getRecentActivity()`
- `getOutstandingConfigurationItems()`

## Upload Contract

### Logos

- Accepted as image files suitable for report branding.
- Must be validated for file type, size, and required metadata.
- Must be associated with a branding asset record or equivalent metadata.

### Headers

- Accepted as image files suitable for report headers.
- Must be validated for file type, size, and required metadata.
- Must support activation and deactivation.

### Footers

- Accepted as image files suitable for report footers.
- Must be validated for file type, size, and required metadata.
- Must support activation and deactivation.

### Signatures

- Accepted as image files suitable for signatory rendering.
- Must be validated for file type, size, and required metadata.
- Must be linked to a signatory profile or equivalent governance record.

### Watermarks

- Accepted as image files or configured presentation assets.
- Must be validated for file type, size, and required metadata.
- Must support document-state-specific presentation metadata.

### JRXML Templates

- Accepted as JRXML files or JRXML content uploads.
- Must be validated before preview or activation.
- Must support versioned template storage and active/inactive governance.

## Validation Contract

Administrative validation should enforce:

- Required field presence for each master-data domain.
- Unique constraints where domain codes must not duplicate.
- File type, file size, and content validation for uploads.
- Safe activation and deactivation rules.
- Reorder validation for sections and type ordering.
- Template validity before activation or preview.
- Role-based authorization checks for mutating actions.

Validation failures should preserve submitted values where practical and return inline messages for the relevant fields.

## Activation / Deactivation Contract

Activation and deactivation should be explicit administrative actions.

Rules:

- A record should not become active implicitly unless the workflow intentionally defines that behavior.
- Deactivation should preserve history and audit traceability.
- Active configuration should be the version or record consumed by downstream workflows.
- Where dependencies exist, deactivation should be blocked or require a safe fallback.
- Template activation should be version-aware and should not disrupt existing operational certificates.

## Versioning Contract

Versioning is required for template governance and may apply to other administrative domains where history matters.

Rules:

- Template versions should be identifiable by template code and version descriptor.
- Prior versions should remain accessible for audit or preview.
- Only one version should be active per governed template scope unless the specification later permits parallel activation.
- Version transitions should be auditable.
- The administration layer should not require certificate CRUD redesign to select a template version.

## Preview Contract

Template preview is a read-oriented administrative action.

Rules:

- Preview must not activate or persist a production template state by itself.
- Preview should render or summarize the currently selected template version.
- Preview requests should be auditable.
- Preview should reject invalid JRXML or incomplete metadata before rendering if possible.
- Preview output should be useful for administrative review without altering completed certificate workflows.

## Audit Contract

Administrative actions should remain auditable using the existing audit mechanism.

Required action categories:

- `VIEW`
- `CREATE`
- `UPDATE`
- `DELETE`
- `ACTIVATE`
- `DEACTIVATE`
- `UPLOAD`
- `PREVIEW`

Audit records should capture:

- actor
- timestamp
- action
- entity type
- entity identifier where applicable
- human-readable details

Audit history should remain viewable from administration screens where appropriate.

## Security Contract

- Only authorized users should be able to access administration endpoints.
- Mutating actions should require appropriate elevated roles.
- Read-only administrative views may be limited by role according to the existing security model.
- Template uploads, activation, preview, and asset uploads should be protected from unauthorized access.
- Security must preserve the completed certificate issuance and reporting workflows.

## Error Handling Contract

Expected administrative failures include:

- Unauthorized access
- Validation failure
- Duplicate record conflict
- Missing required configuration
- Invalid file type or size
- Invalid JRXML content
- Missing active asset
- Preview rendering failure
- Activation failure
- Persistence failure

Errors should be surfaced clearly to administrators without exposing unnecessary internal details.

## Administration Workflow

Every administrative action should follow this sequence:

1. Open administration screen
2. Load current configuration or list data
3. Submit create, update, upload, activate, deactivate, or preview action
4. Validate request
5. Persist or render the requested change
6. Record audit event
7. Return updated view or redirect to the relevant screen

## Runtime Lifecycle

The administration runtime lifecycle should be:

1. Authenticate user
2. Authorize action
3. Load administrative domain data
4. Present editable or read-only view
5. Validate submitted changes
6. Save or upload changes
7. Audit the change
8. Make the updated configuration available to downstream consumers

This lifecycle should apply consistently across all administration domains.

## Extension Points

The contract should allow later extension for:

- additional governance dashboards
- future master-data domains
- richer preview rendering
- asset transformation or storage adapters
- alternative persistence strategies for specific governance entities
- additional approval workflows

These extension points should not require redesign of the completed certificate engine.

## Design Principles

- Reuse the existing Spring Boot architecture.
- Reuse the existing security, audit, reporting, verification, and certificate workflows.
- Do not redesign completed Features 001-003.
- Keep administration independent from certificate issuance.
- Keep contracts metadata-driven.
- Preserve backward compatibility.
- Keep administrative modules focused and testable.
- Make template governance safe and explicit.
- Treat uploads and activation as controlled administrative operations.
- Keep downstream certificate rendering dependent on configuration rather than UI state.


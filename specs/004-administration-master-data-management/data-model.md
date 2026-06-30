# Data Model: Administration & Master Data Management

## Core Domain Reuse

Feature 004 reuses the completed certificate engine as the source of truth for operational certificate data. Administration must not duplicate the same business record in a new persistence model unless it is strictly required for governance metadata or upload management.

### Certificate

Existing certificate record used as a downstream consumer of administration data.

Relevant fields:

- `id`
- `certificateNumber`
- `serialNumber`
- `issueDate`
- `status`
- `certificateTemplate`
- `authorizedSignatoryName`
- `authorizedSignatoryTitle`
- `authorizedSignatorySignaturePath`

### CertificateTemplate

Existing template selector and report resource container reused for template governance.

Relevant fields:

- `id`
- `templateCode`
- `templateName`
- `jrxml`
- `active`
- `createdAt`
- `updatedAt`

### CertificateFile

Existing archival file record reused as a reference point for template previews, uploaded assets where applicable, and governance history.

Relevant fields:

- `id`
- `certificate`
- `fileName`
- `filePath`
- `fileVersion`
- `generatedAt`

### AuditEvent

Existing audit record reused for administration traceability.

Relevant fields:

- `certificate`
- `action`
- `actor`
- `timestamp`
- `details`

### Existing Report Metadata Reused by Administration

The administration feature reuses report-oriented metadata concepts where they already exist in Feature 003.

Relevant reusable concepts:

- `ReportTemplateVersion`
- `ReportSectionDefinition`
- `StandardsReference`
- `BrandingAsset`
- `OrganizationProfile`
- `WatermarkProfile`
- `SignatoryProfile`

## Administrative Master Data

The administration feature introduces governance concepts that may map to existing entities, configuration, or view models. Some of these may be persisted directly, while others may be represented through configuration or existing tables depending on implementation choice.

### OrganizationProfile

Purpose: store laboratory identity and accreditation summary details used by the application and report engine.

Suggested fields:

- `id`
- `laboratoryName`
- `addressLine1`
- `addressLine2`
- `city`
- `state`
- `postalCode`
- `country`
- `phone`
- `email`
- `website`
- `accreditationSummary`
- `active`
- `createdAt`
- `updatedAt`

### BrandingAsset

Purpose: store presentation assets used by templates and administration screens.

Suggested fields:

- `id`
- `assetType`
- `assetName`
- `assetPath`
- `contentType`
- `fileSize`
- `active`
- `displayOrder`
- `createdAt`
- `updatedAt`

Supported asset types:

- `LOGO`
- `HEADER_IMAGE`
- `FOOTER_IMAGE`
- `SIGNATURE`
- `WATERMARK`

### CertificateType

Purpose: define certificate categories and layout-related metadata.

Suggested fields:

- `id`
- `typeCode`
- `typeName`
- `layoutKey`
- `defaultWatermarkState`
- `active`
- `displayOrder`
- `notes`
- `createdAt`
- `updatedAt`

Examples:

- `HV1`
- `HV5`
- `HV10`
- `HV30`
- `HRA`
- `HRB`
- `HRC`
- `HBW`
- `BRINELL`
- `VICKERS`
- `KNOOP`

### StandardsReference

Purpose: manage reusable standards library entries for report and UI consumption.

Suggested fields:

- `id`
- `standardCode`
- `revision`
- `description`
- `standardBody`
- `effectiveDate`
- `active`
- `displayOrder`
- `createdAt`
- `updatedAt`

Examples:

- ISO
- ASTM
- BIS
- Internal Standard

### SignatoryProfile

Purpose: manage multiple signatories and their signature details.

Suggested fields:

- `id`
- `name`
- `title`
- `qualification`
- `signatureAssetPath`
- `approvalStatus`
- `active`
- `displayOrder`
- `createdAt`
- `updatedAt`

### AccreditationProfile

Purpose: manage accreditation authority details used by the certificate engine and reports.

Suggested fields:

- `id`
- `accreditationBody`
- `accreditationNumber`
- `scope`
- `status`
- `active`
- `createdAt`
- `updatedAt`

### WatermarkProfile

Purpose: control document-state watermark presentation.

Suggested fields:

- `id`
- `stateCode`
- `displayText`
- `assetPath`
- `active`
- `displayOrder`
- `createdAt`
- `updatedAt`

Supported states:

- Draft
- Approved
- Archived
- Cancelled
- Confidential
- Internal
- Superseded

### ReportSectionDefinition

Purpose: configure report section enablement, visibility, and ordering.

Suggested fields:

- `id`
- `sectionCode`
- `sectionName`
- `enabled`
- `visibility`
- `displayOrder`
- `templateCode`
- `certificateTypeCode`
- `active`
- `createdAt`
- `updatedAt`

Supported sections:

- Certificate Header
- Certificate Identity
- Certificate Summary
- Product Information
- Purpose
- Application
- Scope
- Traceability
- Manufacturing Information
- Environmental Conditions
- Technical Characteristics
- Technical Specifications
- Measurement Results
- Repeatability Measurements
- Statistical Summary
- Instructions For Use
- Storage Information
- Marking
- Packaging
- General Comments
- Standards
- References
- Verification Information
- Revision Information
- Authorized Signatory
- Footer

### TemplateVersion

Purpose: represent versioned template governance metadata.

Suggested fields:

- `id`
- `templateCode`
- `templateName`
- `version`
- `status`
- `language`
- `orientation`
- `paperSize`
- `jrxmlPath`
- `published`
- `approvalStatus`
- `active`
- `effectiveFrom`
- `effectiveTo`
- `createdAt`
- `updatedAt`

### TemplatePreview

Purpose: represent a preview request or previewable template snapshot without changing production activation.

Suggested fields:

- `id`
- `templateCode`
- `templateVersion`
- `previewRequestedAt`
- `previewRequestedBy`
- `previewStatus`
- `previewPath`
- `notes`

### FileAsset

Purpose: represent uploaded or managed assets used by administration screens.

Suggested fields:

- `id`
- `assetType`
- `assetName`
- `fileName`
- `filePath`
- `contentType`
- `fileSize`
- `checksum`
- `active`
- `createdAt`
- `createdBy`
- `updatedAt`
- `updatedBy`

## Dashboard View Models

These are administration UI concepts, not mandatory persistence tables.

### AdminDashboardSummary

Purpose: aggregate status indicators for the admin dashboard.

Suggested fields:

- `organizationProfileStatus`
- `brandingStatus`
- `certificateTypeStatus`
- `templateStatus`
- `standardsStatus`
- `signatoryStatus`
- `accreditationStatus`
- `sectionStatus`
- `watermarkStatus`
- `recentActivityCount`
- `activeTemplateCount`
- `activeAssetCount`

### AdminActivityItem

Purpose: present recent administrative activity on the dashboard.

Suggested fields:

- `action`
- `entityType`
- `entityId`
- `actor`
- `timestamp`
- `details`

## Configuration View Models

These are structured values used by admin screens and downstream consumers.

### OrganizationProfileView

Purpose: present organization data in forms and summaries.

Suggested fields:

- `laboratoryName`
- `addressLine1`
- `addressLine2`
- `city`
- `state`
- `postalCode`
- `country`
- `phone`
- `email`
- `website`
- `accreditationSummary`

### BrandingAssetView

Purpose: present branding asset metadata and activation state.

Suggested fields:

- `assetType`
- `assetName`
- `assetPath`
- `fileSize`
- `contentType`
- `active`
- `displayOrder`

### TemplateVersionView

Purpose: present template governance information.

Suggested fields:

- `templateCode`
- `templateName`
- `version`
- `status`
- `language`
- `orientation`
- `paperSize`
- `jrxmlPath`
- `published`
- `approvalStatus`
- `active`

### ReportSectionView

Purpose: present section enablement and ordering.

Suggested fields:

- `sectionCode`
- `sectionName`
- `enabled`
- `visibility`
- `displayOrder`
- `active`

### SignatoryView

Purpose: present signatory governance information.

Suggested fields:

- `name`
- `title`
- `qualification`
- `signatureAssetPath`
- `approvalStatus`
- `active`
- `displayOrder`

## Upload Models

These models represent file submissions used by administration workflows.

### AssetUploadRequest

Purpose: receive uploaded branding, signature, watermark, or template files.

Suggested fields:

- `assetType`
- `fileName`
- `contentType`
- `fileSize`
- `fileBlob`
- `notes`

### TemplateUploadRequest

Purpose: receive a JRXML template upload.

Suggested fields:

- `templateCode`
- `templateName`
- `version`
- `jrxmlFileName`
- `jrxmlContent`
- `published`
- `approvalStatus`

### SignatureUploadRequest

Purpose: receive a signatory signature image upload.

Suggested fields:

- `signatoryId`
- `fileName`
- `contentType`
- `fileSize`
- `fileBlob`

### PreviewRequest

Purpose: request template preview rendering.

Suggested fields:

- `templateCode`
- `templateVersion`
- `certificateTypeCode`
- `requestedBy`

## Relationships

- `Certificate` continues to consume organization profile, branding, template, signatory, standards, and section configuration indirectly through the reporting engine.
- `CertificateTemplate` remains the primary selector for certificate issuance and may reference `TemplateVersion` or equivalent metadata.
- `CertificateFile` continues to store generated report output and version history.
- `AuditEvent` records all administrative and operational changes that need traceability.
- `OrganizationProfile`, `BrandingAsset`, `StandardsReference`, `SignatoryProfile`, `AccreditationProfile`, `WatermarkProfile`, and `ReportSectionDefinition` provide presentation and governance input to reporting and administration.
- `TemplateVersion` governs version selection, publication readiness, and preview behavior.
- `TemplatePreview` is a transient or lightweight record used to support preview workflows without changing activation state.
- `FileAsset` is the reusable abstraction for managed files and uploads.
- `AdminDashboardSummary` and `AdminActivityItem` are composed from existing administrative and audit data.

## Validation Rules

- Organization profiles must include required identity and contact fields before activation.
- Branding assets must have supported content types, valid file sizes, and an explicit active state.
- Certificate types must have unique type codes and a usable layout key.
- Standards references must not duplicate the same code and revision combination.
- Signatory profiles must include name, title, qualification, approval status, and a valid signature asset when active.
- Accreditation profiles must include body, number, and scope before activation.
- Watermark profiles must have a valid state code and display text.
- Report sections must have unique codes and consistent display order within a template or certificate type scope.
- Template versions must include a template code, version, JRXML path or content, and a valid publication state.
- Uploaded JRXML content must be validated before activation or preview.
- Deactivation rules must prevent removing required active configuration if downstream dependencies still require it, unless the system explicitly allows a safe fallback.

## State Transitions

### TemplateVersion

- Draft -> Previewed
- Draft -> Active
- Previewed -> Active
- Active -> Inactive
- Active -> Archived
- Inactive -> Active

### BrandingAsset

- Uploaded -> Active
- Active -> Inactive
- Inactive -> Active

### SignatoryProfile

- Draft -> Active
- Active -> Inactive
- Inactive -> Active

### WatermarkProfile

- Draft -> Active
- Active -> Inactive
- Inactive -> Active

### ReportSectionDefinition

- Enabled -> Disabled
- Disabled -> Enabled

### CertificateType

- Draft -> Active
- Active -> Inactive
- Inactive -> Active

## Lifecycle Rules

- Administration data should be editable independently of certificate issuance.
- Activation should be explicit and should not happen implicitly on upload unless the workflow intentionally supports it.
- Deactivated records should remain available for history and audit visibility unless retention policy dictates otherwise.
- Versioned template records should preserve prior versions when a new version becomes active.
- Uploaded files should be retained according to existing storage and audit expectations.
- Any configuration that affects reporting output should be consumable by the report engine without requiring a redesign of the certificate engine.
- Existing operational certificates should continue to reference the configuration that was valid when they were issued, where that behavior is already supported by the system.

## Design Notes

- Prefer configuration-driven administration over hardcoded behavior.
- Keep transactional certificate data separate from administrative configuration data.
- Reuse existing entities when they already model the same concept.
- Use new persistence only when the administration concept cannot be represented safely in the current model.
- Keep reporting independent from administration UI state.
- Keep master data version-aware where versioning affects output or governance.
- Preserve backward compatibility with Features 001-003.
- Keep the model modular so future governance screens can be added without redesigning the certificate engine.
- Keep the administration layer testable by separating dashboard, form, upload, and preview concerns.
- Keep the model metadata-driven so layout, branding, templates, and standards can evolve without code churn.


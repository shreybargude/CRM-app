# Data Model: Professional Report Content Management & Dynamic Section Rendering

## Core Domain Reuse

Feature 005 is additive. It reuses existing completed-feature models and does not duplicate core certificate or administration records.

### Existing Reusable Models

- `Certificate`
- `CertificateTemplate`
- `CertificateFile`
- `AuditEvent`
- `OrganizationProfile`
- `BrandingAsset`
- `CertificateTypeDefinition`
- `ReportSectionDefinition`
- `SignatoryProfile`
- `WatermarkProfile`

## Proposed Feature 005 Models

### ReportContentDefinition

Represents a governed content item for a certificate type and report section.

Suggested fields:

- `id`
- `contentCode`
- `contentName`
- `contentScope`
- `certificateType`
- `reportSection`
- `sectionRequirement`
- `renderType`
- `visible`
- `displayOrder`
- `active`
- `createdAt`
- `createdBy`
- `updatedAt`
- `updatedBy`

Notes:

- `contentCode` is globally unique.
- `contentScope` supports `GLOBAL` and `CERTIFICATE_TYPE`.
- `sectionRequirement` supports `REQUIRED`, `OPTIONAL`, and `SYSTEM`.
- `SYSTEM` sections are rendered only by dedicated renderers and are not editable narrative content.

### ReportContentVersion

Preserves versioned content and publication history.

Suggested fields:

- `id`
- `reportContentDefinition`
- `version`
- `status`
- `contentFormat`
- `approvedBy`
- `effectiveFrom`
- `effectiveTo`
- `publishedAt`
- `approvedAt`
- `title`
- `summary`
- `richTextContent`
- `createdAt`
- `createdBy`

Notes:

- Supported `contentFormat` values are `PLAIN_TEXT` and `STRUCTURED`.
- Active versions are immutable.
- Editing an active version creates a new version rather than mutating the existing one.
- The lifecycle model supports `Draft`, `Review`, `Approved`, `Active`, `Superseded`, and `Archived`.

### ReportContentBlock

Represents an ordered block within a versioned content record.

Suggested fields:

- `id`
- `reportContentVersion`
- `blockType`
- `sequence`
- `textContent`
- `bulletLevel`
- `visible`

Notes:

- Each block belongs to exactly one `ReportContentVersion`.
- `sequence` determines rendering order.
- Supported block types are `PARAGRAPH`, `BULLET_LIST`, `NUMBERED_LIST`, `NOTE`, and `IMAGE`.
- Future block types may be added without redesigning the model.

### ReportContentView

Read model used for administration UI, preview, and report composition.

Suggested fields:

- `definition`
- `version`
- `certificateType`
- `reportSection`
- `renderType`
- `displayOrder`
- `content`
- `visible`
- `required`

Notes:

- This is not persisted.
- It exists only for administration UI, preview, and report composition.

### ComposedReportSection

Transient runtime model produced immediately before Jasper rendering.

Suggested fields:

- `sectionCode`
- `sectionName`
- `renderType`
- `displayOrder`
- `resolvedVersion`
- `resolvedRenderer`
- `resolvedBlocks`
- `resolvedContent`
- `required`
- `visible`

Notes:

- This object is transient.
- It represents the fully resolved section immediately before Jasper rendering.

## Relationships

### Cardinalities

- `CertificateTypeDefinition` 1 → * `ReportContentDefinition`
- `ReportSectionDefinition` 1 → * `ReportContentDefinition`
- `ReportContentDefinition` 1 → * `ReportContentVersion`
- `ReportContentVersion` 1 → * `ReportContentBlock`
- `ReportContentDefinition` 1 → * `ReportContentView`
- `ReportContentView` 1 → 1 `ComposedReportSection`

### Ownership and Lifecycle

- `CertificateTypeDefinition` and `ReportSectionDefinition` are parent references owned by the completed administration and reporting domains.
- `ReportContentDefinition` owns content governance metadata for a certificate-type and section combination.
- `ReportContentVersion` owns historical content state and publication lifecycle.
- `ReportContentBlock` belongs to exactly one version and follows that version’s lifecycle.
- `ReportContentView` is a derived read model and is never persisted.
- `ComposedReportSection` is a transient runtime object built just before Jasper rendering.

## Governance Model

### Status

- `Draft`
- `Review`
- `Approved`
- `Active`
- `Superseded`
- `Archived`

### Render Types

- `PARAGRAPH`
- `BULLET_LIST`
- `NUMBERED_LIST`
- `NOTE`
- `TECHNICAL_SPECIFICATIONS`
- `REPEATABILITY_TABLE`
- `VERIFICATION`
- `SIGNATORY`
- `IMAGE`
- `FOOTER`

Notes:

- Render types are selected through a Renderer Registry, not conditional logic in JRXML.
- `SYSTEM` sections must use dedicated engine renderers.

## Content Resolution Rules

### Resolution Priority

1. Certificate-type-specific content
2. Global content
3. Required / optional rule behavior

### Version Resolution

For production generation, resolve content by:

1. Certificate type
2. Report section
3. `status = ACTIVE`
4. `effectiveFrom <= generation date`
5. `effectiveTo is null OR effectiveTo >= generation date`
6. Highest valid version

If multiple active versions satisfy the same criteria, treat it as a configuration error.

### Preview Behavior

- Production generation uses only active and effective content.
- Administration preview may render draft, active, superseded, or historical versions.
- Preview must never activate content, change production state, or alter archived certificates.

### Missing Content Behavior

- Missing `REQUIRED` content fails generation with a clear configuration error.
- Missing `OPTIONAL` content skips the section.
- Missing `SYSTEM` renderer fails generation.

## Validation Rules

- `contentCode` must be globally unique.
- Certificate type reference must exist.
- Report section reference must exist.
- `displayOrder` must be deterministic where ordering is used.
- `sectionRequirement` must be one of the supported values.
- `renderType` must be one of the supported values.
- `contentScope` must be one of the supported values.
- Required content cannot be activated empty.
- Effective date ranges must not overlap for the same governed scope.
- Active versions cannot be edited.
- `SYSTEM` sections cannot contain editable narrative blocks.

## Database Constraints

Recommended unique constraints:

- `contentCode`
- `(reportContentDefinition, version)`

Recommended referential constraints:

- `ReportContentDefinition.certificateType` → `CertificateTypeDefinition`
- `ReportContentDefinition.reportSection` → `ReportSectionDefinition`
- `ReportContentVersion.reportContentDefinition` → `ReportContentDefinition`
- `ReportContentBlock.reportContentVersion` → `ReportContentVersion`

Recommended temporal constraint:

- Prevent overlapping active effective periods for the same governed content scope.

## Recommended Indexes

Recommended indexes should support lookup and resolution by:

- `certificateType`
- `reportSection`
- `status`
- `effectiveFrom`
- `effectiveTo`
- `displayOrder`
- `contentScope`
- `renderType`

## Domain Invariants

- Only one active effective version may exist for the same governed content scope at a time.
- Archived certificate PDFs are immutable.
- Active versions are immutable.
- `SYSTEM` sections are rendered only through dedicated renderers.
- Required sections cannot become active with empty content.
- Report composition must always produce deterministic section ordering.
- Renderer selection is performed through a Renderer Registry.
- JasperReports remains presentation-only and contains no business logic.
- Existing Features 001-004 remain backward compatible.

## Future Extensibility

The model supports future additions without redesign, including:

- new render types
- multilingual content
- reusable content libraries
- approval workflows
- digital signatures
- additional certificate families

These are architectural capabilities only and are not part of Feature 005 unless separately approved.

## Runtime Pipeline

Persistence Layer
↓
Report Content Resolution Service
↓
Section Composition Service
↓
Renderer Selection Service
↓
Renderer Registry
↓
Specific Renderer
↓
JasperReports
↓
PDF
↓
Archive
↓
Audit

- RendererSelectionService coordinates selection.
- RendererRegistry stores renderer mappings.
- Specific renderers produce presentation-ready output.
- JasperReports remains presentation-only.
- No persistence mutation occurs during resolution, composition, or rendering.

## Implementation Notes

The data model supports the following pipeline:

Persistence Layer  
↓  
Content Resolution  
↓  
Composition  
↓  
Renderer Registry  
↓  
JasperReports  
↓  
PDF  
↓  
Archive  
↓  
Audit

Renderer Selection Service sits between composition and the renderer registry at runtime and is not persisted.

The model supports this pipeline but does not embed business logic.

## Non-Goals

This model does not introduce:

- arbitrary HTML rendering
- arbitrary JRXML authoring
- JavaScript execution
- WYSIWYG page design
- redesign of completed Features 001-004
- changes to report archival
- changes to verification endpoints

## Model Principles

- Keep persistence separate from presentation.
- Reuse existing audit and security infrastructure.
- Prefer additive models over redesigning completed features.
- Keep the data model extensible for future report content types.
- Do not duplicate `Certificate`, `CertificateTemplate`, `CertificateFile`, `AuditEvent`, `CertificateTypeDefinition`, or `ReportSectionDefinition` unnecessarily.

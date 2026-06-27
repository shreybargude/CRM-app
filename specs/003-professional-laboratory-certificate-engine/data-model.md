# Data Model: Enterprise Professional Laboratory Certificate Engine

## Core Domain Reuse

The feature reuses the existing certificate backend as the source of truth. No duplicate CRUD entity is introduced for the same business record.

### Certificate

Existing certificate record used as the primary input to report generation.

Relevant fields:

- `id`
- `certificateNumber`
- `serialNumber`
- `issueDate`
- `assignedValue`
- `uncertainty`
- `diameter`
- `thickness`
- `status`
- `certificateTemplate`
- `authorizedSignatoryName`
- `authorizedSignatoryTitle`
- `authorizedSignatorySignaturePath`
- `repeatabilityMeasurements`

### RepeatabilityMeasurement

Existing child record used for repeatability tables.

Relevant fields:

- `location`
- `diagonalReading`
- `hardnessValue`

### CertificateTemplate

Existing template selector reused for certificate type routing.

Relevant fields:

- `templateCode`
- `templateName`
- `active`

### CertificateFile

Existing archival entity reused for generated PDF storage and version tracking.

Relevant fields:

- `certificate`
- `fileName`
- `filePath`
- `fileVersion`
- `generatedAt`

### AuditEvent

Existing audit record reused for traceability of report generation and archival actions.

Relevant fields:

- `certificate`
- `action`
- `actor`
- `timestamp`
- `details`

## Enterprise Master Data

These concepts support the enterprise reporting engine without duplicating the core certificate record.

### OrganizationProfile

- `id`
- `laboratoryName`
- `address`
- `contactDetails`
- `website`
- `email`
- `accreditationInformation`

### BrandingAsset

- `id`
- `assetType`
- `assetPath`
- `active`
- `displayOrder`

Supported types:

- `LOGO`
- `HEADER_IMAGE`
- `FOOTER_IMAGE`
- `WATERMARK`
- `SIGNATURE`
- `QR`

### CertificateTypeDefinition

- `id`
- `typeCode`
- `typeName`
- `active`
- `layoutKey`
- `defaultWatermarkState`
- `displayOrder`

Examples:

- HV1
- HV5
- HV10
- HV30
- HRA
- HRB
- HRC
- HBW
- Brinell
- Vickers
- Knoop

### MeasurementUnit

- `id`
- `unitCode`
- `unitName`
- `symbol`
- `active`

### StandardsReference

- `id`
- `standardCode`
- `revision`
- `effectiveDate`
- `description`
- `standardBody`
- `active`

Examples:

- ISO
- ASTM
- BIS
- Internal Standard

### SignatoryProfile

- `id`
- `name`
- `title`
- `qualification`
- `signatureImagePath`
- `approvalStatus`
- `active`

### AccreditationProfile

- `id`
- `accreditationBody`
- `certificateNumber`
- `scope`
- `active`

## Report Configuration Model

### ReportTemplateVersion

- `id`
- `templateCode`
- `version`
- `effectiveDate`
- `status`
- `certificateType`
- `language`
- `orientation`
- `paperSize`
- `jrxml`
- `published`
- `approvalStatus`

### ReportSectionDefinition

- `id`
- `sectionCode`
- `sectionName`
- `enabled`
- `displayOrder`
- `visibility`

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
- References
- Verification Information
- Revision Information
- Authorized Signatory
- Footer

### MeasurementGroup

- `id`
- `name`
- `displayOrder`
- `certificateType`

### MeasurementRow

- `id`
- `measurementGroup`
- `parameter`
- `value`
- `unit`
- `tolerance`
- `remarks`

### TechnicalSpecification

- `id`
- `certificateType`
- `specificationName`
- `value`
- `unit`
- `displayOrder`
- `visibility`

### WatermarkProfile

- `id`
- `stateCode`
- `displayText`
- `assetPath`
- `active`

Supported states:

- Draft
- Approved
- Cancelled
- Confidential
- Internal
- Superseded

### RevisionRecord

- `id`
- `certificate`
- `revisionNumber`
- `revisionDate`
- `revisionReason`
- `approvedBy`
- `previousVersionReference`

## Report-Oriented View Models

These are report-context concepts, not duplicate persistence tables.

### CertificateReportContext

Purpose: aggregate all inputs needed to render a professional certificate PDF.

Suggested fields:

- `certificate`
- `organizationProfile`
- `branding`
- `standardsReferences`
- `sectionConfiguration`
- `templateVersion`
- `watermarkState`
- `qrPayload`
- `generatedAt`

### OrganizationProfile

Purpose: provide report branding and organization identity.

Suggested fields:

- `organizationName`
- `logoPath`
- `accreditationText`
- `addressLine1`
- `addressLine2`
- `contactLine`

### BrandingAsset

Purpose: reference logo and signature assets used by the report.

Suggested fields:

- `assetType` (`LOGO`, `SIGNATURE`, `WATERMARK`)
- `assetPath`
- `altText`
- `active`

### StandardsReference

Purpose: describe ISO, ASTM, or related references shown in the report.

Suggested fields:

- `standardCode`
- `standardTitle`
- `standardBody`
- `edition`
- `applicabilityNote`

### CertificateSectionDefinition

Purpose: control which sections appear in a given template or certificate type.

Suggested fields:

- `sectionCode`
- `sectionTitle`
- `enabled`
- `renderOrder`
- `displayMode`

### TemplateVersionDescriptor

Purpose: make template versioning explicit in the report architecture.

Suggested fields:

- `templateCode`
- `templateName`
- `version`
- `effectiveFrom`
- `effectiveTo`
- `status`

## Relationships

- `Certificate` is the parent input for the report.
- `RepeatabilityMeasurement` is rendered as a child table within the report.
- `CertificateTemplate` selects the report layout variant.
- `CertificateFile` stores versioned PDF outputs.
- `AuditEvent` records report generation and archival actions.
- `CertificateReportContext` composes the data needed by JasperReports.
- `OrganizationProfile`, `BrandingAsset`, `StandardsReference`, and `CertificateSectionDefinition` are presentation-oriented concepts that can be supplied through configuration or future persistence.
- `MeasurementGroup`, `MeasurementRow`, and `TechnicalSpecification` support certificate-type-specific data shaping for future layouts.
- `ReportTemplateVersion`, `WatermarkProfile`, `SignatoryProfile`, and `RevisionRecord` support future enterprise governance needs.

## Report Sections

The report should support the following logical sections:

- Certificate Header
- Certificate Summary
- Purpose
- Application
- Standards
- Traceability
- Manufacturing Information
- Technical Specifications
- Measurement Results
- Repeatability Measurements
- Instructions for Use
- Marking
- General Comments
- Verification Information
- Authorized Signatory

## Supported Certificate Types

The report engine should be capable of generating layouts for:

- HV1
- HV5
- HV10
- HV30
- HRA
- HRB
- HRC
- HBW
- Brinell
- Vickers
- Knoop

## Design Notes

- The data model should separate certificate data from presentation configuration.
- Template versioning should not require changes to certificate CRUD entities.
- Standards and branding should be externally configurable where possible.
- Watermarks should be derived from report state rather than stored redundantly in the certificate record.
- Future digital signature support should be modeled as an asset or parameter concern rather than a core certificate field.
- The model should remain extensible so later administration screens can manage master data without changing certificate CRUD behavior.

## Validation Rules

- A report context must include a certificate and a compatible template selection.
- Signatory information should be present for approved or issued certificates.
- Repeatability tables must render gracefully when empty or partially populated.
- Standards references must not break the report when a certificate type has fewer references than expected.
- Report generation should preserve archival metadata such as generated date and file version.

## Model Classification

### Persistent Domain Models

These represent application business entities stored in the database and continue to serve as the system of record.

- Certificate
- CertificateTemplate
- CertificateFile
- RepeatabilityMeasurement
- AuditEvent

### Configuration Models

These represent reusable master or configuration data. They may initially come from configuration files, application properties, or existing entities before dedicated administration modules are introduced.

- OrganizationProfile
- BrandingAsset
- CertificateTypeDefinition
- MeasurementUnit
- StandardsReference
- SignatoryProfile
- AccreditationProfile
- ReportTemplateVersion
- WatermarkProfile

### Transient Report Models

These are runtime-only objects used during report generation. They are not persistence entities and should never become JPA tables.

- CertificateReportContext
- ReportHeader
- ReportSummary
- ReportMeasurementGroup
- ReportMeasurement
- ReportFooter

## Reporting Model Hierarchy

Certificate

↓

CertificateReportContext

├── ReportHeader

├── ReportSummary

├── ReportMeasurementGroups

│   └── ReportMeasurements

├── Standards

├── Verification

├── Signatory

└── ReportFooter

JasperReports should receive only the report context object rather than direct JPA entities.

## Report Context Responsibilities

The report context should aggregate:

- Header Information
- Organization Information
- Branding
- Accreditation
- Certificate Identity
- Certificate Summary
- Technical Specifications
- Measurement Groups
- Repeatability Measurements
- Standards
- Verification Information
- Watermark
- Footer

The report context should completely isolate JasperReports from JPA entities.

## Suggested Report View Models

These models are recommendations only and should not require immediate implementation.

### ReportHeader

Responsible for certificate identity, organization name, branding references, and document metadata.

### ReportSummary

Responsible for the certificate summary block, including the certificate number, serial number, status, issue date, and template information.

### ReportMeasurementGroup

Responsible for grouping measurement-related rows for the certificate type.

### ReportMeasurement

Responsible for an individual measurement row such as parameter, value, unit, tolerance, and remarks.

### ReportFooter

Responsible for footer content, page numbers, verification hints, and archival references.

## Configuration Strategy

Configuration models should evolve from lightweight sources first.

Initially they may come from:

- application.yml
- JSON configuration
- Existing entities

Later they may be managed through administration screens without changing report generation.

## Relationship Classification

### Persistence Relationships

Certificate

↓

RepeatabilityMeasurement

↓

CertificateFile

↓

AuditEvent

### Configuration Relationships

CertificateTypeDefinition

↓

ReportTemplateVersion

↓

BrandingAsset

↓

StandardsReference

### Runtime Relationships

Certificate

↓

CertificateReportContext

↓

ReportHeader

↓

ReportSummary

↓

ReportMeasurementGroup

↓

ReportMeasurement

↓

ReportFooter

## Future Extension Models

The following models are intentionally reserved for future features and are not required for the current implementation scope.

- DigitalSignature
- CustomerBranding
- LanguagePack
- TemplateApproval
- TemplatePublishing
- RevisionHistory
- ReportTheme
- BatchReportRequest

## Design Principles

- Separate persistence from presentation.
- Separate configuration from business entities.
- Keep report models immutable where practical.
- Avoid exposing JPA entities directly to JasperReports.
- Minimize duplication.
- Prefer composition over inheritance.
- Keep the report engine independent of CRUD.
- Design for future certificate types.

## Data Ownership

- Persistent models own business data.
- Configuration models own report configuration.
- Transient report models own rendering data only.

This distinction should remain consistent throughout implementation.

## Implementation Guidance

Implementation should proceed in this order:

1. Persistent models, reused from the existing backend
2. Configuration models
3. Report Context
4. Report View Models
5. Report Builders
6. JasperReports Integration

This order minimizes coupling and prevents future redesign.

## Report Builder Architecture

The report generation process should construct `CertificateReportContext` through dedicated builders.

Recommended architecture:

CertificateReportContextBuilder

├── HeaderBuilder

├── OrganizationBuilder

├── BrandingBuilder

├── SpecificationBuilder

├── MeasurementBuilder

├── RepeatabilityBuilder

├── StandardsBuilder

├── VerificationBuilder

├── SignatoryBuilder

└── FooterBuilder

Each builder should have a single responsibility and together they should assemble the complete report context consumed by JasperReports.

## Report Rendering Pipeline

The runtime rendering flow should follow this sequence:

Certificate

↓

CertificateService

↓

CertificateReportContextBuilder

↓

TemplateResolver

↓

BrandingResolver

↓

SectionBuilder

↓

JasperReports

↓

PDF Generator

↓

CertificateFile

↓

AuditEvent

JasperReports should receive only the completed report context.

## Configuration Ownership

The following table describes recommended ownership of configuration models for future administration modules.

| Model | Owner |
| --- | --- |
| OrganizationProfile | System Administrator |
| BrandingAsset | System Administrator |
| CertificateTypeDefinition | System Administrator |
| StandardsReference | Quality Manager |
| SignatoryProfile | Laboratory Manager |
| WatermarkProfile | Reporting Engine |
| ReportTemplateVersion | Report Administrator |

Ownership is intended for future administration modules and does not require immediate implementation.

## Model Lifecycle

### Persistent Models

- Stored permanently
- Managed through CRUD
- Serve as the system of record

### Configuration Models

- Loaded from configuration or administration
- Shared across reports
- May be cached or refreshed as needed

### Transient Report Models

- Created during report generation
- Never persisted
- Discarded after rendering

## Caching Strategy

Suitable cache candidates:

- ReportTemplateVersion
- BrandingAsset
- OrganizationProfile
- StandardsReference
- CertificateTypeDefinition
- WatermarkProfile

Do not cache:

- CertificateReportContext
- ReportHeader
- ReportSummary
- ReportMeasurementGroup
- ReportMeasurement
- ReportFooter

Transient report models should be regenerated for every report.

## Report Composition Rules

### Always Present

- ReportHeader
- ReportSummary
- ReportFooter

### Conditionally Rendered

- Technical Specifications
- Measurement Groups
- Repeatability Measurements
- Standards
- Revision Information

### Signatory Rules

- Mandatory for Approved or Issued certificates
- Optional for Draft certificates

Optional sections should render gracefully when no data is available.

## Validation Ownership

### Entity Layer

- Business validation

### Configuration Layer

- Configuration validation

### Report Context

- Rendering validation

### JasperReports

- Presentation only

Validation logic should never be implemented inside JRXML templates.

## Design Constraints

- Do not expose JPA entities directly to JasperReports.
- Keep report models immutable where practical.
- Avoid report-specific fields inside persistence entities.
- Keep business logic outside JRXML.
- Prefer composition over inheritance.
- Configuration should drive report behavior whenever possible.
- Maintain backward compatibility with existing CRUD workflows.

## Future Extension Models

The following are future architectural extension points and are not part of the current implementation:

- DigitalSignature
- CustomerBranding
- LanguagePack
- TemplateApproval
- TemplatePublishing
- ReportTheme
- BatchReportRequest
- ReportPreview
- AI-assisted Report Validation

## Recommended Implementation Sequence

Recommended order:

1. Reuse existing persistent entities
2. Implement or configure configuration models
3. Build CertificateReportContext
4. Implement report builders
5. Integrate JasperReports
6. Add template caching
7. Add rendering tests
8. Optimize report performance

This sequence minimizes coupling, avoids duplication, and keeps the reporting engine independent of the business domain.

## Enterprise Design Principles

- Persistence models own business data.
- Configuration models own report configuration.
- Report models own rendering data only.
- Separate persistence from presentation.
- Separate configuration from business logic.
- Design for extensibility.
- Keep report generation modular.
- Favor composition over inheritance.
- Minimize coupling between reporting and CRUD.
- Future certificate types should require configuration rather than code changes.

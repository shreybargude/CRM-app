# Tasks: Enterprise Professional Laboratory Certificate Engine

## Phase 0 - Master Data Foundation

- [X] T001 Define reusable master data concepts for organization profile, branding, certificate types, measurement units, standards library, signatories, and accreditation profile
- [X] T002 Map the enterprise master data concepts to existing backend inputs or configuration sources without redesigning CRUD workflows
- [X] T003 Define report template version and section metadata required for future publishing, preview, and governance
- [X] T004 Define the report input contract and certificate report context for JasperReports using the existing certificate, template, file, audit, and master data inputs

## Phase 1 - Professional Report Foundation

- [X] T005 Create or refine the base professional certificate JRXML layout for A4 output with branded header, summary, and certificate identity sections
- [X] T006 Add reusable report fragments or subreports for measurement results and repeatability tables
- [X] T007 Add report parameters for organization branding, accreditation text, certificate type, standards references, and generated date
- [X] T008 Add page numbers, header/footer structure, and print-optimized spacing for multi-page output

## Phase 2 - Verification and Signatory Experience

- [X] T009 Add QR verification rendering that points to the existing certificate verification workflow
- [X] T010 Implement signatory block rendering with signatory name, title, qualification, approval state, and signature image or placeholder support
- [X] T011 Add watermark support for Draft, Approved, Cancelled, Confidential, Internal, and Superseded report states
- [X] T012 Ensure PDF output remains archival compatible through the existing certificate file versioning flow

## Phase 3 - Technical Certificate Layout

- [X] T013 Expand the report structure to include Certificate Header, Certificate Identity, Certificate Summary, Product Information, Purpose, Application, Scope, Traceability, Manufacturing Information, Environmental Conditions, Technical Characteristics, Technical Specifications, Measurement Results, Repeatability Measurements, Statistical Summary, Instructions For Use, Storage Information, Marking, Packaging, General Comments, References, Verification Information, Revision Information, Authorized Signatory, and Footer sections where configured
- [X] T014 Add certificate-type-specific layout rules for HV1, HV5, HV10, HV30, HRA, HRB, HRC, HBW, Brinell, Vickers, and Knoop
- [X] T015 Refine measurement table formatting for professional page breaks, column widths, repeatability row rendering, and measurement group support
- [X] T016 Add graceful empty-state rendering for missing optional report sections, missing repeatability measurements, or missing measurement groups

## Phase 4 - Template Architecture and Versioning Readiness

- [X] T017 Introduce template metadata resolution for selecting the correct report version from the existing certificate template concept
- [X] T018 Design section configuration support so report sections can be enabled, disabled, or reordered without changing CRUD workflows
- [X] T019 Add standards reference handling so ISO, ASTM, BIS, internal standards, and future standards can be supplied from a reusable standards library concept
- [X] T020 Add branding asset hooks for logo management, footer branding, customer branding, and future signature-management expansion
- [X] T021 Add multilingual template metadata, orientation, paper size, published flag, and approval status support

## Phase 5 - Audit, Security, and Archival Integration

- [X] T022 Ensure report generation, download, print, and view actions continue to emit audit events using the existing audit framework
- [X] T023 Preserve existing security and verification behavior for all report entry points
- [X] T024 Add revision history metadata handling for reissued or superseded certificates

## Phase 6 - Tests and Validation

- [X] T025 Add report rendering tests that validate branding, section presence, QR placement, and repeatability table output
- [X] T026 Add regression tests for certificate-type routing, archival file creation, versioned PDF retrieval, and section configuration
- [X] T027 Add performance-oriented report tests to confirm standard certificate generation remains practical under normal local conditions
- [X] T028 Add architecture verification tests or documentation checks for master data, standards, watermark, and template version concepts

## Dependencies

- T001-T004 establish the master data and report foundation and should complete before layout specialization.
- T005-T008 depend on the base report layout and core report parameters.
- T009-T012 depend on the layout foundation and archival flow.
- T013-T016 depend on the measurement and section architecture.
- T017-T021 depend on the template and standards architecture being in place.
- T022-T024 should run after the report engine and governance metadata are in place.
- T025-T028 should run after the report engine and template selection are in place.

## Notes

- This task set is report-engine focused and intentionally does not redesign CRUD behavior.
- The existing certificate backend remains the single source of truth for certificate data.
- New persistence tables should not be introduced unless a later, separately approved governance feature requires them.
- Where the enterprise scope mentions future administrative capabilities, the plan should prefer configuration, metadata, or existing entities before adding new services.

## Milestones

### Milestone 1 - Reporting Foundation

Complete:

- T001-T004

Deliverable:

- Report Context
- Master Data Mapping
- Template Metadata

### Milestone 2 - Base Certificate Rendering

Complete:

- T005-T008

Deliverable:

- Professional A4 Certificate
- Base JRXML
- Common Parameters

### Milestone 3 - Verification & Branding

Complete:

- T009-T012

Deliverable:

- QR
- Signature
- Watermark
- PDF Versioning

### Milestone 4 - Technical Certificate

Complete:

- T013-T016

Deliverable:

- Professional Measurement Layout
- Dynamic Sections
- Certificate Type Support

### Milestone 5 - Template Architecture

Complete:

- T017-T021

Deliverable:

- Metadata-driven Templates
- Standards
- Branding
- Versioning

### Milestone 6 - Production Readiness

Complete:

- T022-T028

Deliverable:

- Audit
- Security
- Regression Tests
- Performance Validation

## Definition of Done

Feature 003 is complete when:

- Professional laboratory certificates are generated.
- Reports are A4 print-ready.
- QR verification works.
- Signatory rendering works.
- Branding renders correctly.
- Watermarks render correctly.
- Certificate-type layouts are supported.
- Existing CRUD remains unchanged.
- Existing verification remains unchanged.
- Existing security remains unchanged.
- Existing audit behavior remains unchanged.
- Existing file version history remains unchanged.
- Existing search behavior remains unchanged.
- Report rendering tests pass.
- Performance targets are achieved.

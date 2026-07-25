# Feature Specification: Professional CRM Certificate Generation

**Feature Branch**: `006-professional-crm-certificate-generation`  
**Created**: July 25, 2026  
**Status**: Draft  
**Input**: User request: "Create the complete Specification Driven Development (SDD) specification for Feature 006. Use the approved product vision, engineering roadmap, business capability roadmap, and HRBW gap analysis as constraints. The feature must support manual creation of a professional HRBW-style CRM certificate that meets the approved professional equivalence criteria."

## Purpose

Feature 006 delivers the first customer-facing MVP for professional CRM certificate generation. It replaces manual Word and Excel certificate preparation with a guided manual-entry flow that produces a professional HRBW-style CRM certificate using the existing Spring Boot, JasperReports, security, audit, archive, and report-content governance architecture.

The feature is intentionally narrow. It focuses on faithful manual reproduction of the approved HRBW certificate style and content structure, not ERP functionality, automation, bulk processing, or scientific calculation engines.

## Product Context

Feature 006 is constrained by:

- `docs/product/PRODUCT_VISION.md`
- `docs/product/ENGINEERING_ROADMAP.md`
- `docs/product/BUSINESS_CAPABILITY_ROADMAP.md`
- `docs/product/HRBW_CERTIFICATE_GAP_ANALYSIS.md`

Approved repository features 001-005 remain the implementation baseline and must not be redesigned.

## Architecture Overview

The approved runtime model is:

Manual Form -> Certificate DTO -> Report Context Builder -> Report Content Resolution Service -> Section Composition Service -> Renderer Selection Service -> Renderer Registry -> Jasper Template -> Preview -> PDF -> Archive -> Audit

Key boundaries:

- manual certificate values are entered through a guided flow
- the Report Context Builder combines certificate-specific data, governed reusable content, and master data before rendering begins
- governed wording is reused from report-content governance
- organization, signatory, branding, certificate type, and standards data are reused from existing master data
- JasperReports remains presentation-only
- archived PDFs remain immutable
- renderer lookup occurs through the registry rather than conditional JRXML logic

### Content Ownership Model

Feature 006 composes each report from three controlled sources:

- Certificate-specific data:
  - certificate number
  - serial number
  - issue date
  - assigned value
  - measurements
  - repeatability
  - uncertainty value
  - material-specific inputs
- Governed reusable content:
  - purpose
  - applications
  - measurement method
  - traceability
  - storage
  - instructions
  - other approved scientific wording
- Master data:
  - organization
  - branding
  - signatory
  - accreditation
  - standards
  - certificate type

The report is composed from all three sources. Users do not manually rewrite governed wording for every certificate.

### Draft Capability

Certificates may exist in the conceptual states:

Draft -> Preview -> Generated

Draft support allows users to save incomplete work. This does not introduce approval workflow, lifecycle management, or persistence redesign.

### Professional Equivalence

Professional equivalence means the generated output matches the approved HRBW reference certificate in:

- logical section ordering
- information architecture
- table structure
- typography hierarchy
- page flow
- scientific wording
- signatory placement
- footer concept

Professional equivalence does not require pixel-perfect reproduction.

### Render Pipeline

This conceptual rendering pipeline guides the feature design:

Manual Form -> Certificate DTO -> Report Context Builder -> Governed Content Resolution -> Section Composition -> Renderer Registry -> Jasper Template -> Preview -> PDF -> Archive -> Audit

This diagram is conceptual and does not introduce new runtime architecture.

## User Scenarios & Testing

### User Story 1 - Manual Certificate Creation Workflow

As a laboratory operator, I want to create a certificate through a guided manual workflow, so that I can produce a professional HRBW-style certificate without editing Word or Excel files.

**Independent Test**: A tester can complete the guided workflow from login to generate and confirm that a valid PDF is produced.

**Acceptance Scenarios**:

1. Given an authenticated user with permission to generate certificates, when the user opens the certificate flow, then the create certificate workflow is available.
2. Given the user enters the required certificate data, when the form is saved, then validation preserves entered values and highlights missing fields.
3. Given the form is complete, when the user generates the certificate, then a PDF is produced successfully.

### User Story 2 - Professional HRBW-Style Output

As a technical manager, I want the generated certificate to satisfy the approved professional equivalence criteria for the HRBW reference certificate, so that the output is suitable for customer delivery and laboratory use.

**Independent Test**: A tester can generate a PDF and confirm that the output follows the approved three-page logical structure and professional presentation requirements.

**Acceptance Scenarios**:

1. Given a certificate is generated, when the PDF is opened, then the page order matches the approved HRBW structure.
2. Given customer-facing sections are rendered, when the PDF is reviewed, then the header, tables, signatory, footer, and QR elements appear in the expected places.
3. Given content spans multiple sections, when the PDF is rendered, then the layout remains professional and readable.

### User Story 3 - Governed Content and Master Data Reuse

As a system owner, I want certificate wording and master data to be reused from governed sources, so that the feature remains maintainable and does not duplicate existing repository concepts.

**Independent Test**: A tester can confirm that governed wording and existing master data are reused rather than hardcoded or duplicated.

**Acceptance Scenarios**:

1. Given reusable scientific wording exists, when the certificate is generated, then the wording is pulled from governed content where applicable.
2. Given organization and signatory data exist, when the certificate is generated, then the report uses the existing master data values.
3. Given certificate type or standards data are available, when the certificate is generated, then they are reused without introducing duplicate persistence concepts.

### User Story 4 - Safe Tables, Validation, and Deterministic Rendering

As a laboratory operator, I want structured tables and safe validation, so that the certificate renders correctly and remains faithful to the approved HRBW content model.

**Independent Test**: A tester can confirm that the physical-specification, testing-cycle, and repeatability tables render with the approved columns and deterministic ordering.

**Acceptance Scenarios**:

1. Given physical-specification rows exist, when the certificate is generated, then the table renders the approved columns in the correct order.
2. Given testing-cycle rows exist, when the certificate is generated, then the table renders the approved columns in the correct order.
3. Given repeatability rows exist, when the certificate is generated, then the table renders the approved columns in the correct order.

### User Story 5 - Preview, Audit, Archive, and Security

As a system owner, I want preview, audit, archive, and security behavior to remain intact, so that generated certificates are controlled, traceable, and backward compatible.

**Independent Test**: A tester can preview the certificate, verify access control, generate a PDF, and confirm that audit and archive behavior remain in place.

**Acceptance Scenarios**:

1. Given a user has permission to preview, when the preview is opened, then the preview matches the generated content.
2. Given an unauthorized user, when they access the certificate flow, then access is denied according to the existing security model.
3. Given a PDF is generated, when it is archived, then the stored output remains immutable.

### Edge Cases

- What happens when a required manual field is missing?
- What happens when governed wording is unavailable for a section?
- What happens when a repeatability table has no rows?
- What happens when a signatory or branding asset is inactive or missing?
- What happens when a table becomes too large for the available page space?
- What happens when content introduces Vickers-style terminology into an HRBW certificate?
- What happens when the certificate is previewed before all governed values are populated?
- What happens when the generated PDF is reopened after later content changes?

## Requirements

### Functional Requirements

#### Certificate Creation

- **FR-001**: The system MUST provide a guided manual certificate creation workflow that leads the user from data entry to preview and PDF generation.
- **FR-002**: The system MUST support manual certificate entry for the approved HRBW-style certificate without requiring Word, Excel, or direct JRXML editing.

#### Manual Data Entry

- **FR-003**: The system MUST capture all certificate-specific values through a guided form, including identity, material information, standards, purpose, applications, measurement method, characterization, uncertainty, traceability, manufacturing, physical specifications, testing cycle, repeatability measurements, certified values, instructions, storage, organization details, and signatory details.
- **FR-004**: The system MUST preserve entered values on validation failure and display clear field-level validation messages.
- **FR-005**: The system MUST support repeatable row entry for the physical-specification, testing-cycle, and repeatability tables.

#### Professional Report Rendering

- **FR-006**: The system MUST render the certificate as a professional HRBW-style document with an approved three-page logical structure.
- **FR-007**: The system MUST render page 1 with title, certificate identity, purpose, applications, measurement method, characterization, and the uncertainty equation.
- **FR-008**: The system MUST render page 2 with metrological traceability, manufacturing, physical-specification table, testing-cycle table, and repeatability measurements.
- **FR-009**: The system MUST render page 3 with average, range or repeatability, uncertainty, assigned value, instructions, marking, storage, organization details, signatory, and disclaimer.
- **FR-010**: The system MUST remove the customer-visible Report Sections summary table from the final report output.

#### Dynamic Tables

- **FR-011**: The system MUST render the physical-specification table with the approved columns: Parameter, ASTM requirement, ISO/IS requirement, and Actual observed value.
- **FR-012**: The system MUST render the testing-cycle table with the approved columns: Test cycle and Tolerance.
- **FR-013**: The system MUST render the repeatability table with the approved columns: Location and Rockwell HRBW reading.
- **FR-014**: The system MUST render tables in deterministic order and maintain readable layout across the approved three-page certificate structure.

#### Preview

- **FR-015**: The system MUST provide a preview that shows the same content that will be generated in the final PDF.
- **FR-016**: The preview MUST be read-only and MUST NOT change certificate state, archive state, or governed content state.

#### PDF Generation

- **FR-017**: The system MUST generate a PDF from the approved certificate data and rendered content using the existing report engine.
- **FR-018**: The generated PDF MUST be suitable for customer delivery and archival storage.

#### Validation

- **FR-019**: The system MUST validate required fields, valid dates, numeric values, repeatable row completeness, and safe rich content before generating the PDF.
- **FR-020**: The system MUST reject unsafe or unsupported content such as arbitrary HTML, JavaScript, executable content, and unapproved external resources.
- **FR-021**: The system MUST enforce HRBW-compatible units, standards, fields, and terminology and MUST not mix incompatible Vickers diagonal fields, HV units, ISO 6507, or ASTM E384 terminology unless a governed source explicitly requires it.

#### Report Content Reuse

- **FR-022**: The system MUST reuse governed scientific wording from report-content governance where applicable.
- **FR-023**: The system MUST allow certificate-specific values to come from the manual form rather than from hardcoded report text.

#### Organization Reuse

- **FR-024**: The system MUST reuse organization profile data for organization name, address, accreditation references, website, email, and contact details.

#### Signatory Reuse

- **FR-025**: The system MUST reuse signatory master data for name, title, qualification, approval status, and signature presentation.

#### QR Reuse

- **FR-026**: The system MUST preserve the existing QR verification behavior and reuse the existing verification workflow.

#### Audit Reuse

- **FR-027**: The system MUST preserve audit logging for preview, generation, and relevant content usage events using the existing audit mechanism.

#### Archive Reuse

- **FR-028**: The system MUST preserve immutable archive behavior so that previously generated PDFs do not change when content changes later.

#### Security and Backward Compatibility

- **FR-029**: The system MUST preserve the existing security model so that only authorized users can create, preview, and generate certificates.
- **FR-030**: The system MUST remain backward compatible with Features 001-005 and MUST not redesign completed workflows.

### Requirement Traceability

| FR | Capability Area | Primary Architectural Concern | Verification Focus |
| --- | --- | --- | --- |
| FR-001 | Certificate Creation | Guided certificate flow | End-to-end manual creation |
| FR-002 | Manual Data Entry | Form-driven entry | No Word or Excel dependency |
| FR-003 | Manual Data Entry | Complete field coverage | All target fields present |
| FR-004 | Manual Data Entry | Validation behavior | Values preserved on error |
| FR-005 | Manual Data Entry | Repeatable rows | Row completeness |
| FR-006 | Professional Report Rendering | Three-page logical structure | HRBW fidelity |
| FR-007 | Professional Report Rendering | Page 1 content | Title and introduction blocks |
| FR-008 | Professional Report Rendering | Page 2 content | Traceability and technical tables |
| FR-009 | Professional Report Rendering | Page 3 content | Summary and closing blocks |
| FR-010 | Professional Report Rendering | Customer-facing output | Transitional table removed |
| FR-011 | Dynamic Tables | Table schema | Approved columns |
| FR-012 | Dynamic Tables | Table schema | Approved columns |
| FR-013 | Dynamic Tables | Table schema | Approved columns |
| FR-014 | Dynamic Tables | Deterministic ordering | Stable rendering |
| FR-015 | Preview | Read-only preview | No state mutation |
| FR-016 | Preview | Read-only preview | No state mutation |
| FR-017 | PDF Generation | Existing report engine | Successful PDF output |
| FR-018 | PDF Generation | Archival-ready output | Customer delivery readiness |
| FR-019 | Validation | Field and data validation | Safe input handling |
| FR-020 | Validation | Safe content rendering | Rejected unsafe input |
| FR-021 | Validation | HRBW terminology | Domain consistency |
| FR-022 | Report Content Reuse | Governed wording | Reuse verification |
| FR-023 | Report Content Reuse | Manual values | Source-of-truth clarity |
| FR-024 | Organization Reuse | Master data reuse | Organization data output |
| FR-025 | Signatory Reuse | Master data reuse | Signatory data output |
| FR-026 | QR Reuse | Existing verification flow | QR presence |
| FR-027 | Audit Reuse | Existing audit mechanism | Audit event coverage |
| FR-028 | Archive Reuse | Immutable PDF archive | Historical stability |
| FR-029 | Security and Backward Compatibility | Existing access control | Unauthorized access denied |
| FR-030 | Security and Backward Compatibility | Existing workflows | Regression protection |

### Non-Functional Requirements

- **NFR-001**: The guided certificate flow SHOULD remain usable on desktop and tablet devices.
- **NFR-002**: Preview and generation SHOULD remain practical for normal operator workflows under local development conditions.
- **NFR-003**: Rendering order SHOULD be deterministic for a given approved data set.
- **NFR-004**: The generated certificate SHOULD remain visually professional and suitable for customer delivery.
- **NFR-005**: The feature SHOULD keep report logic modular and maintainable through service-layer orchestration and reusable rendering components.
- **NFR-006**: The feature SHOULD avoid arbitrary HTML, JavaScript, and executable content in customer-facing certificate text.
- **NFR-007**: The generated PDF SHOULD remain archival-compatible and immutable once stored.
- **NFR-008**: The feature SHOULD remain backward compatible with Features 001-005.
- **NFR-009**: The feature SHOULD remain compatible with Java 21 and Spring Boot 3 runtime constraints.
- **NFR-010**: The report layout SHOULD remain print-compatible for A4 PDF output.
- **NFR-011**: Security, authorization, and audit behavior SHOULD continue to follow the existing repository model.

## Data Model Expectations

Feature 006 should be described using conceptual, not implementation-specific, data concerns. The eventual implementation must support these ideas without duplicating existing business concepts.

Expected concepts include:

- Certificate entry or draft
- Manual form section groups
- Certificate identity values
- Material information values
- Governed narrative content references
- Physical-specification rows
- Testing-cycle rows
- Repeatability rows
- Certified-value summary values
- Organization snapshot
- Signatory snapshot
- Rendered preview view
- Generated PDF archive record

The feature must reuse existing organization, signatory, certificate type, standards, branding, audit, archive, and report-content concepts wherever possible.

## Architecture Principles

- Reuse the existing Spring Boot application and completed feature baseline wherever possible.
- Do not duplicate certificate master data or administration workflows.
- Keep JasperReports presentation-only and free of business rules.
- Use governed report content for reusable wording and manual entry for certificate-specific values.
- Preserve the existing report generation, archive, verification, audit, and security behavior.
- Keep the HRBW certificate as a three-page logical document for customer-facing output.
- Maintain deterministic section ordering and stable rendering behavior.
- Extend existing renderers and templates rather than replacing them.
- Keep the implementation modular so future feature work can extend the certificate model without redesign.

## Guided Wizard

The guided wizard is a logical workflow. It does not prescribe UI implementation.

### Step 1 - Certificate Identity

- Purpose: establish the certificate record and required identity values.
- Primary fields: certificate number, serial number, issue date, certificate type, scale, validity.
- Validation responsibility: required-field checks, date validation, certificate-type lookup, format validation.
- Expected outcome: a valid certificate identity baseline exists for the remaining steps.

### Step 2 - Material Information

- Purpose: capture the material-specific context of the certificate.
- Primary fields: material description, manufacture date, block dimensions, RMP or manufacturer details.
- Validation responsibility: required-field checks and valid date/format validation.
- Expected outcome: the certificate has the material context required for report rendering.

### Step 3 - Certificate Content

- Purpose: capture the certificate-specific content that may vary by issue.
- Primary fields: purpose wording, applications wording, measurement method wording, characterization wording, uncertainty value, uncertainty explanation, uncertainty equation text.
- Validation responsibility: required narrative checks, numeric uncertainty validation, and safe formatting checks.
- Expected outcome: the certificate has the governed and certificate-specific narrative needed for the report.

### Step 4 - Technical Information

- Purpose: capture governed technical context and supporting master data references.
- Primary fields: traceability wording, applicable standards, organization name, organization address, organization website, organization email, organization contacts, accreditation body, accreditation number, signatory name, signatory title, signatory qualification.
- Validation responsibility: required narrative checks, master-data reference checks, and role-aware access checks for reused values.
- Expected outcome: the report context includes the technical and master-data inputs needed for the customer-facing certificate.

### Step 5 - Technical Tables

- Purpose: capture repeatable technical rows for the report tables.
- Primary fields: physical-specification rows, testing-cycle rows, repeatability rows, assigned value, average, range or repeatability, uncertainty display text.
- Validation responsibility: row completeness checks, deterministic ordering checks, and numeric validation where required.
- Expected outcome: the report has structured table data ready for renderer selection.

### Step 6 - Review

- Purpose: let the user review all entered data before previewing or generating the PDF.
- Primary fields: completeness summary, validation warnings, section coverage, draft status.
- Validation responsibility: confirm required fields are complete and highlight any missing or conflicting inputs.
- Expected outcome: the user can confirm the certificate is ready for preview.

### Step 7 - Preview

- Purpose: render a read-only preview of the certificate.
- Primary fields: preview action and rendered report output.
- Validation responsibility: ensure preview uses the same approved content that will be generated.
- Expected outcome: the user can inspect the professional HRBW-style certificate before PDF generation.

### Step 8 - Generate PDF

- Purpose: generate the final customer-facing PDF.
- Primary fields: generate action and final report output.
- Validation responsibility: final preflight checks, security checks, archive handoff, and audit capture.
- Expected outcome: the PDF is generated, archived, and available for downstream use.

### Supporting Field Inventory

- Physical-specification rows:
  - Parameter
  - ASTM requirement
  - ISO/IS requirement
  - Actual observed value
- Testing-cycle rows:
  - Test cycle
  - Tolerance
- Repeatability rows:
  - Location
  - Rockwell HRBW reading

## Report Requirements

The generated report MUST:

- follow the approved three-page logical structure
- meet the professional equivalence criteria defined above
- preserve professional typography
- support all required report sections
- support dynamic tables
- support editable governed wording
- support certificate-specific values
- preserve the existing QR, signatory, archive, and audit behaviors

### Page 1 Content

- title
- certificate identity
- purpose
- applications
- measurement method
- characterization
- uncertainty equation

### Page 2 Content

- metrological traceability
- manufacturing
- physical-specification table
- testing-cycle table
- repeatability measurements

### Page 3 Content

- average
- range or repeatability
- uncertainty
- assigned value
- instructions
- marking
- storage
- organization details
- signatory
- disclaimer

### Exclusions from the Customer-Facing Report

- Report Sections summary table
- JRXML paths
- debug metadata
- internal resolver metadata
- placeholder fallback content
- irrelevant ERP or manufacturing workflow content

## Visual Requirements

The output should be professionally equivalent to the approved HRBW reference certificate, not pixel-perfect.

Required visual expectations:

- centered professional title with branded header treatment
- clean footer with page numbering and disclaimer
- readable typography with clear hierarchy
- professional tables with consistent spacing and thin borders
- visible QR verification presentation
- visible signatory block
- visible accreditation block
- readable A4 print layout
- stable spacing that supports a dense three-page logical certificate

## Reuse Strategy

Feature 006 must reuse and extend the approved work from:

- Feature 001 - certificate domain foundation
- Feature 002 - UI and navigation patterns
- Feature 003 - professional report engine and V2 layout baseline
- Feature 004 - administration and master data management
- Feature 005 - report-content governance, section composition, and renderer architecture

Preferred reuse areas:

- existing Spring Boot security and audit behavior
- existing certificate workflow and archival behavior
- existing master data for organization, branding, certificate type, standards, and signatory
- existing report-content governance and renderer architecture
- existing V2 JasperReports baseline

## Dependencies

Feature 006 depends on the approved output and constraints from:

- Feature 001
- Feature 002
- Feature 003
- Feature 004
- Feature 005
- D001 documentation governance
- Product Vision
- Engineering Roadmap
- Business Capability Roadmap
- HRBW Gap Analysis

## Constraints

- Do not redesign the architecture.
- Do not replace the renderer registry.
- Do not replace report-content governance.
- Do not introduce duplicate entities for concepts already owned by completed features.
- Do not create ERP modules.
- Do not add bulk generation or Excel import to this feature.
- Do not introduce arbitrary HTML, JavaScript, or user-authored JRXML.
- Do not change archived PDFs after generation.
- Do not weaken the existing security, audit, or verification model.

## Assumptions

- The approved planning documents are the source of truth for the feature boundaries.
- The existing certificate domain model remains the source of truth for certificate-specific values.
- Governed content will supply reusable scientific wording where appropriate.
- Organization and signatory information will continue to come from existing master data.
- Branding, QR, archive, and audit reuse are available through the completed features.
- The HRBW reference is a professional equivalence target rather than a pixel-perfect clone.
- Feature 006 is focused on manual certificate creation and faithful HRBW reproduction.

## Risks

- Content growth may make page breaks and spacing harder to manage.
- Unsafe content rendering could create security or formatting defects if the approved rich-content subset is not enforced.
- HRBW-specific terminology could drift toward incompatible Vickers or HV terminology if the domain is not kept consistent.
- Missing governed content could delay preview or generation unless clear validation is defined.
- Overlapping responsibilities between governance content and manual form values could create ambiguity if ownership is not explicit.

## Out of Scope

- Excel import
- Bulk generation
- ZIP download
- Manufacturing workflow
- Inventory
- Orders
- Customer portal
- ERP functionality
- Scientific calculation engine
- Automatic uncertainty calculation
- Digital PDF signatures
- Multilingual translation workflow
- Redesign of Features 001-005

## Final Acceptance Review Checklist

| Review Item | Expected Result |
| --- | --- |
| Three-page logical structure | Pass |
| Section order | Pass |
| Typography hierarchy | Pass |
| Professional layout | Pass |
| Dynamic tables | Pass |
| QR rendering | Pass |
| Signatory block | Pass |
| Footer | Pass |
| HRBW terminology | Pass |
| No placeholder text | Pass |
| Print quality | Pass |
| Existing audit preserved | Pass |
| Existing archive preserved | Pass |

## Success Criteria

- **SC-001**: A user can manually create a certificate through the guided workflow.
- **SC-002**: The generated PDF follows the approved three-page logical HRBW structure.
- **SC-003**: Required sections and approved tables are rendered correctly.
- **SC-004**: Governed wording and existing master data are reused where applicable.
- **SC-005**: Existing QR, archive, audit, and signatory behaviors continue to work.
- **SC-006**: No placeholder text or transitional summary table remains in the customer-facing report.
- **SC-007**: The feature remains modular, auditable, and backward compatible.
- **SC-008**: The feature remains compatible with Java 21 and Spring Boot 3.
- **SC-009**: Previously archived PDFs remain unchanged after later content updates.


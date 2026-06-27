# Implementation Plan: Enterprise Professional Laboratory Certificate Engine

**Branch**: `003-professional-laboratory-certificate-engine` | **Date**: June 28, 2026 | **Spec**: ./spec.md

**Input**: Feature specification from `specs/003-professional-laboratory-certificate-engine/spec.md`

## Summary

Transform the current certificate PDF pipeline into an enterprise professional laboratory certificate engine using JasperReports, while keeping the existing CRUD, verification, audit, and security architecture intact. The work focuses on report design, master data, template architecture, branding, QR verification, standards presentation, measurement shaping, and archival compatibility.

## Technical Context

**Language/Version**: Java 21  
**Primary Dependencies**: Spring Boot 3, Spring MVC, Thymeleaf, Spring Security, Spring Data JPA, JasperReports, existing certificate service layer, existing audit workflow, existing verification workflow  
**Storage**: Existing MySQL and H2 persistence; PDF archival continues through the current certificate file workflow  
**Testing**: Existing service and controller tests plus focused report rendering, template selection, archival, and regression coverage  
**Target Platform**: Server-rendered Java web application for laboratory operators and certificate issuance workflows  
**Project Type**: Single-module Spring Boot application with server-side reporting and UI  
**Performance Goals**: Standard certificate PDF generation should remain practical for operator use and preserve archival consistency  
**Constraints**: No CRUD redesign, no duplicate entities for the same certificate record, no new business workflows, and no change to security or verification entry points  
**Scale/Scope**: Medium reporting-engine enhancement with future-proof template architecture

## Constitution Check

No active repository constitution gate is defined. This plan stays within the completed backend boundary and focuses on report generation architecture only.

## Project Structure

### Documentation

```text
specs/003-professional-laboratory-certificate-engine/
├── spec.md
├── research.md
├── data-model.md
├── contracts/
│   └── report-contract.md
├── plan.md
└── tasks.md
```

### Source Areas

```text
src/main/java/com/crm/certificate/
├── controller/
├── dto/
├── entity/
├── repository/
├── service/
└── report/

src/main/resources/
├── reports/
├── templates/
└── static/
```

**Structure Decision**: Reuse the current certificate backend and strengthen the reporting layer through JasperReports templates, report context objects, and template metadata. Keep the reporting engine modular so certificate type-specific layouts, branding, and verification features can be added without changing CRUD workflows.

**Architecture Decision**: The report pipeline will be modeled as separate stages for context building, branding resolution, template resolution, section building, measurement shaping, JRXML rendering, PDF generation, archival, and verification so each stage remains independently testable.

## Delivery Strategy

1. Establish the master data foundation for organization, branding, certificate types, measurement units, standards, signatories, and accreditation.
2. Define the report contract and professional certificate information model.
3. Build the base JasperReports layout for branded A4 output and repeatability tables.
4. Add QR verification, signatory rendering, and archival-friendly PDF handling.
5. Introduce configurable certificate sections and certificate-type specialization.
6. Add measurement grouping and technical specification modeling.
7. Add standards metadata support, template versioning readiness, and branding governance hooks.
8. Cover the engine with report-focused tests and regression checks.

## Complexity Tracking

The feature introduces report-architecture complexity but avoids duplicating the domain model. The primary risk is template sprawl, which is controlled by version-aware templates, shared sections, and reusable report parameters.

## Design Principles

- Single Responsibility Principle: each report stage should have one clear responsibility.
- Separation of Concerns: persistence, service logic, report context building, and JRXML rendering should remain distinct.
- Report Context Pattern: JasperReports should consume a purpose-built report context instead of JPA entities.
- Configuration over Hardcoding: section visibility, branding, and template selection should favor metadata or configuration.
- Reuse Existing Business Logic: certificate data, audit behavior, verification, and archival workflows should be reused.
- Open/Closed Principle: new certificate types and layout variants should be added with minimal changes to existing code.
- Modular Report Architecture: report generation should be composed of small, replaceable modules.
- Future Extensibility: the design should leave room for publishing, approval, multilingual, and signature capabilities.
- Minimal Impact on Existing CRUD: the certificate CRUD workflow should remain unchanged.
- Enterprise Maintainability: the reporting engine should stay easy to test, reason about, and evolve.

## Reporting Architecture

The report generation flow should follow a modular pipeline:

Certificate

↓

CertificateService

↓

CertificateReportContextBuilder

↓

MasterDataResolver

↓

BrandingResolver

↓

TemplateResolver

↓

SectionBuilder

↓

MeasurementBuilder

↓

JRXML Renderer

↓

PDF Generator

↓

ArchiveService

↓

Archive

Each stage has a single responsibility:

- CertificateService loads the source certificate and orchestrates report generation.
- CertificateReportContextBuilder assembles the report-ready data model.
- MasterDataResolver provides organization, accreditation, standards, signatory, and type metadata.
- BrandingResolver resolves logos, signatures, and watermark assets.
- TemplateResolver selects the correct report template and version.
- SectionBuilder enables, disables, and orders report sections.
- MeasurementBuilder prepares measurement groups, repeatability rows, and technical tables.
- JRXML Renderer transforms the report context into the final JasperReports output.
- PDF Generator produces the PDF stream.
- ArchiveService stores the generated PDF and version metadata.
- Archive retains the generated file for later retrieval.

## Module Responsibilities

Each module should remain focused on one responsibility:

- CertificateService: coordinate certificate retrieval and report generation requests.
- CertificateReportContextBuilder: assemble report-specific data without exposing JPA entities to JasperReports.
- MasterDataResolver: resolve reusable master data from configuration, existing entities, or application properties.
- BrandingResolver: resolve organization branding, logos, signatures, and watermark assets.
- TemplateResolver: choose the appropriate template by certificate type, version, status, and branding.
- SectionBuilder: determine which sections render and in what order.
- MeasurementBuilder: shape measurement groups, repeatability rows, and technical specifications.
- ReportRenderer: render the report context into JasperReports output.
- ArchiveService: persist generated PDF output and track version history.

## Report Context Model

The reporting engine should construct a dedicated `CertificateReportContext` before invoking JasperReports.

Suggested structure:

- Header
- Organization
- Branding
- Accreditation
- Certificate Summary
- Technical Specifications
- Measurement Groups
- Repeatability Measurements
- Standards
- Verification
- Signatory
- Footer

JasperReports should consume this report model instead of direct JPA entities so report templates stay independent from persistence details.

## Suggested Package Structure

The reporting package should remain modular and may evolve into the following structure over time:

`report/`

- `context/`
- `builder/`
- `branding/`
- `template/`
- `renderer/`
- `section/`
- `measurement/`
- `qr/`
- `watermark/`
- `archive/`
- `util/`

This structure is a recommendation only and should not force immediate package creation.

## Components Remaining Unchanged

Feature 003 must not redesign:

- CRUD
- Repository Layer
- Search
- Security
- Authentication
- Authorization
- Audit Logging
- Verification Workflow
- Dashboard
- Existing REST APIs

The reporting engine should extend the current implementation instead of replacing it.

## Risks and Mitigation

Potential implementation risks:

- Large JRXML files
- Template duplication
- Tight coupling between entities and reports
- Report performance
- Certificate-type maintenance

Mitigation strategies:

- Shared subreports
- Report Context Pattern
- Template caching
- Modular builders
- Configuration-driven sections

## Success Metrics

The implementation should be successful when the following are true:

- Professional laboratory certificate output is produced.
- PDF output is A4 print-ready.
- Multi-page support works correctly.
- Generation completes within 5 seconds for standard certificates.
- At least 10 certificate types are supported.
- CRUD regression is zero.
- Security regression is zero.
- Verification regression is zero.
- Report builders are reusable.
- Report templates are reusable across certificate types.

## Recommended Implementation Order

1. Report Context
2. Base JRXML
3. Branding
4. Signatory
5. QR
6. Measurement Tables
7. Technical Specification Tables
8. Dynamic Sections
9. Certificate Type Layouts
10. Template Resolution
11. Performance Optimization
12. Testing

This order minimizes rework by establishing the data contract and reusable layout foundation before adding specialized sections, certificate-type variants, and performance tuning.

## Effort Estimate

| Phase | Estimated Duration |
| --- | --- |
| Report Context | 2 Days |
| Base JRXML | 5 Days |
| Branding & QR | 2 Days |
| Technical Tables | 4 Days |
| Dynamic Sections | 3 Days |
| Certificate Type Layouts | 3 Days |
| Template Architecture | 3 Days |
| Testing | 3 Days |

Total estimated effort: 25 days

This estimate assumes reuse of the existing backend and current certificate workflow.

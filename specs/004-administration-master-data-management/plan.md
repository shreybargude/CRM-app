# Implementation Plan: Administration & Master Data Management

**Branch**: `004-administration-master-data-management` | **Date**: June 30, 2026 | **Spec**: ./spec.md

**Input**: Feature specification from `specs/004-administration-master-data-management/spec.md`

## Summary

Add an administration and master-data management capability for the Professional Laboratory Certificate Engine while preserving the completed certificate issuance, UI, reporting, verification, audit, and archival workflows from Features 001-003. The feature will focus on configuration and governance screens for organization profile, branding assets, certificate types, templates, standards, signatories, accreditation, section configuration, watermark management, and an administrator dashboard.

## Technical Context

**Language/Version**: Java 21  
**Primary Dependencies**: Spring Boot 3, Spring MVC, Thymeleaf, Spring Security, Spring Data JPA, existing audit workflow, existing certificate/report engine, existing verification workflow, existing storage/file handling, Bootstrap 5  
**Storage**: Existing MySQL and H2 persistence with reuse of current entity and file storage patterns wherever possible; no new persistence tables unless later design work proves absolutely necessary  
**Testing**: Existing unit, integration, and MockMvc tests extended with administration-focused controller, service, security, validation, and rendering coverage  
**Target Platform**: Server-rendered Java web application for laboratory administrators and operators  
**Project Type**: Single-module Spring Boot application with server-side UI and administrative workflows  
**Performance Goals**: Administration dashboard and list views should remain responsive under normal local development conditions; asset previews and uploads should be processed only when explicitly requested  
**Constraints**: Do not modify completed Features 001-003, do not redesign certificate issuance or report rendering, do not introduce duplicate business workflows, do not break existing security or audit behavior, and preserve backward compatibility  
**Scale/Scope**: Medium administrative extension with reusable master-data management and governance screens

## Constitution Check

No active repository constitution gate is defined. This plan stays within the completed application boundary and extends the existing Spring Boot architecture without changing the baseline certificate engine.

## Project Structure

### Documentation

```text
specs/004-administration-master-data-management/
├── spec.md
├── plan.md
```

### Source Areas

```text
src/main/java/com/crm/certificate/
├── controller/
├── dto/
├── entity/
├── repository/
├── service/
├── admin/
├── report/
├── config/
└── exception/

src/main/resources/
├── templates/
├── static/
└── reports/
```

**Structure Decision**: Reuse the current package structure and introduce administration-oriented code only where it cleanly extends existing patterns. Prefer keeping administration controllers, services, and DTOs alongside existing application layers so the certificate engine remains the source of truth.

**Architecture Decision**: Treat administration as a governance layer over the existing domain. Master data should be modeled as reusable configuration and metadata first, with any necessary persistence extensions added only where the current model cannot represent the requirement. Report generation must remain independent from administration screens and continue to consume its own report context pipeline.

## Delivery Strategy

1. Establish the administration dashboard and navigation surfaces for governance tasks.
2. Implement organization profile management and the shared validation/audit pattern for admin forms.
3. Add branding asset management, certificate type management, and signatory management using reusable upload and activation flows.
4. Introduce template management, including upload, activation/deactivation, preview, and version history.
5. Add standards library management, accreditation management, report section configuration, and watermark management.
6. Extend audit coverage and security checks for all administration actions.
7. Add controller, service, validation, and security tests for master-data administration and regression protection for Features 001-003.
8. Confirm that existing certificate issuance, reporting, verification, archival, and UI flows remain unchanged.

## Complexity Tracking

The feature introduces several master-data domains, but the main risk is not algorithmic complexity. The primary risk is accidental coupling between administration workflows and the completed certificate/report pipeline. That risk is controlled by keeping the administration layer modular, reusing existing patterns, and ensuring report rendering continues to depend on configuration and metadata rather than direct admin UI state.

## Design Principles

- Reuse Existing Capabilities: leverage completed certificate, report, audit, verification, and UI functionality wherever possible.
- Separation of Concerns: keep master-data administration distinct from certificate issuance and report rendering.
- Configuration First: prefer metadata and reusable configuration over new persistence concepts when possible.
- Backward Compatibility: preserve all existing endpoints, workflows, and behavior from Features 001-003.
- Modular Administration: design admin domains as focused, testable modules rather than one monolithic management screen.
- Least Privilege: ensure administration access is restricted by role and action.
- Auditability: every master-data change should remain traceable through the existing audit mechanism.
- Extensibility: make it straightforward to add future governance screens without redesigning the certificate engine.
- Validation by Design: enforce file, form, and activation constraints before master-data changes are accepted.
- UI Consistency: keep the administration experience aligned with the existing Thymeleaf and Bootstrap-based application style.

## Administration Architecture

The administration workflow should follow a modular pipeline:

Administrator

↓

Admin Dashboard

↓

Master Data Screen

↓

Validation

↓

Save / Upload / Activate / Deactivate

↓

Audit Recording

↓

Downstream Availability to Reporting and UI

Each stage should have a single responsibility:

- Admin Dashboard: summarize master-data status and recent activity.
- Master Data Screen: present a focused view for a single administrative domain.
- Validation: enforce input correctness, upload constraints, and activation rules.
- Save / Upload / Activate / Deactivate: persist or publish a configuration change.
- Audit Recording: capture traceability for administrative actions.
- Downstream Availability: make the data usable by certificates, reports, and UI consumers.

## Module Responsibilities

Each module should remain focused on one responsibility:

- Administration Dashboard: surface status, completeness, and recent activity across master-data domains.
- Organization Profile Management: maintain laboratory identity, address, contact, and accreditation summary details.
- Branding Management: manage logos, headers, footers, signatures, and watermark assets.
- Certificate Type Management: define and govern certificate type metadata used by the engine.
- Template Management: manage JRXML resources, activation state, preview access, and version history.
- Standards Library Management: manage ISO, ASTM, BIS, and internal standards references.
- Signatory Management: maintain signatory identity, qualifications, approval status, and signature assets.
- Accreditation Management: manage accreditation body, number, scope, and status details.
- Section Configuration Management: control enablement, visibility, and ordering for report sections.
- Watermark Management: control watermark states and presentation metadata.
- Audit Integration: record master-data changes using the existing audit framework.
- Security Enforcement: ensure only authorized users can administer configuration data.

## Suggested Package Structure

The administration package should remain modular and may evolve into the following structure over time:

`admin/`

- `controller/`
- `dto/`
- `service/`
- `validator/`
- `mapper/`
- `model/`
- `preview/`
- `upload/`
- `dashboard/`

This structure is a recommendation only and should not force immediate package creation. The implementation should reuse existing application packages where that is simpler and more consistent.

## Project Boundaries

Feature 004 must not redesign:

- Certificate CRUD
- Search
- Verification workflow
- PDF generation
- PDF archival/versioning
- Existing audit behavior
- Existing authentication and authorization patterns
- Existing Thymeleaf certificate screens
- Existing report context architecture

The administration layer should extend the current implementation instead of replacing it.

## Delivery Risks and Mitigation

Potential implementation risks:

- Coupling admin screens too tightly to certificate issuance logic
- Introducing duplicated persistence for concepts already modeled by existing entities
- Overcomplicating template history or preview support
- Allowing file uploads to bypass validation
- Breaking established security or audit behavior
- Creating inconsistent state between admin metadata and report consumers

Mitigation strategies:

- Reuse existing services, repositories, and DTO conventions
- Keep admin features separated by domain
- Validate uploads and state transitions before persistence
- Record all sensitive changes through the audit layer
- Preserve completed certificate/report workflows and add regression coverage
- Keep template preview and version history read-only unless explicitly modified

## Success Metrics

The implementation should be successful when the following are true:

- Administrators can manage all required master-data domains from dedicated screens.
- Organization profile, branding, templates, standards, signatories, accreditation, sections, and watermarks are configurable.
- Template preview and version history work without disrupting existing workflows.
- Role-based access control protects administrative functions.
- Administrative changes are auditable.
- Existing certificate issuance, reporting, verification, archival, and UI behavior remain unchanged.
- No new persistence duplication is introduced for concepts already present in the system.
- The administration UI is responsive, maintainable, and consistent with the existing application.

## Recommended Implementation Order

1. Administrator dashboard and navigation.
2. Organization profile management.
3. Branding asset management.
4. Certificate type management.
5. Template management with version history and preview.
6. Standards library management.
7. Signatory management.
8. Accreditation management.
9. Report section configuration.
10. Watermark management.
11. Audit and security hardening.
12. Regression tests and final validation.


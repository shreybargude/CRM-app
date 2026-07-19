# Implementation Plan: Professional Report Content Management & Dynamic Section Rendering

**Branch**: `005-professional-report-content-management` | **Date**: July 19, 2026 | **Spec**: ./spec.md

## Summary

Feature 005 introduces governed, certificate-type-specific report content and dynamic section rendering for the V2 certificate layout. The plan preserves the completed Spring Boot 3 application, the existing report engine, the archival flow, and the security and audit baseline from Features 001-004.

## Technical Context

**Language/Version**: Java 21  
**Primary Dependencies**: Spring Boot 3, Spring MVC, Thymeleaf, Spring Security, Spring Data JPA, JasperReports, existing audit workflow, existing report workflow, existing administration workflow  
**Storage**: Existing MySQL and H2 persistence where already in use, with additive tables only if needed for content governance  
**Testing**: Existing controller, service, repository, security, smoke, and regression test styles  
**Target Platform**: Server-rendered Java web application for laboratory certificate governance  
**Constraints**: No redesign of completed features, no arbitrary JRXML authoring, no new authentication model, no change to report archival behavior  
**Scale/Scope**: Single-module Spring Boot feature slice with report-content governance and runtime rendering integration

## Architecture Principles

- Reuse the existing backend implementation wherever possible.
- Keep JasperReports focused on presentation, not business logic.
- Separate content governance from runtime rendering.
- Keep report content versioned and metadata-driven.
- Resolve renderers through a registry rather than conditional JRXML logic.
- Do not duplicate existing certificate, template, or section entities unnecessarily.
- Preserve the existing security, audit, report, and navigation conventions.
- Treat the V2 report as the customer-facing baseline and replace the visible sections summary table with composed content.

## Project Structure

### Documentation

```text
specs/005-professional-report-content-management/
├── spec.md
├── research.md
├── data-model.md
├── contracts/
│   └── report-content-contract.md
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
├── report/
└── service/

src/main/resources/
├── reports/
└── templates/
```

**Structure Decision**: Reuse the existing certificate backend and add a content-governance slice that resolves content before JasperReports rendering. Keep the feature modular so content definitions, section composition, and renderer selection can evolve without changing certificate CRUD or archival flows.

**Architecture Decision**: The report pipeline will be modeled as separate stages for context building, content resolution, section composition, renderer selection, renderer registry lookup, JRXML rendering, PDF generation, archival, and audit so each stage remains independently testable.

## Delivery Strategy

1. Define the content governance model and contract for report sections and content versions.
2. Build the administration UI for list, search, filter, view, preview, version history, activation, and deactivation.
3. Implement the content resolver and section composition pipeline.
4. Implement renderer selection and registry-based rendering for approved content types.
5. Integrate the composed content into the V2 certificate layout.
6. Remove the customer-visible Report Sections summary table from the final report output.
7. Preserve the technical specification, repeatability, verification, signatory, watermark, and footer blocks.
8. Add rendering, security, audit, architecture, and regression tests.

## Complexity Tracking

The feature adds content-governance complexity but avoids duplicating the existing certificate domain. The primary risk is keeping runtime section composition deterministic while preserving archival immutability and backward compatibility.

## Risks

- Content ordering bugs could change customer-facing output unexpectedly.
- Unsafe formatting rules could allow malformed content into the report.
- Version resolution bugs could cause the wrong content to render for new certificates.
- The replacement of the visible Report Sections summary table must not disturb the required technical and verification blocks.

## Assumptions

- Feature 005 builds on the completed baseline without modifying completed features.
- Approved content types and section render types are governed by the administration module.
- Existing report endpoints remain the same unless documentation explicitly adds admin content routes.
- Historical PDFs remain immutable after archival.

## Phased Delivery

### Phase 1 - Foundation

- Define package structure, routes, and shared UI entry points for report-content governance.
- Confirm dashboard and sidebar integration for the new administration module.

### Phase 2 - Content Governance Model

- Define the content definition, version, render-type, and composed-section data model.
- Reuse existing master-data entities for certificate type and report section references.

### Phase 3 - Administration UI

- Implement list, create, edit, view, preview, activate, deactivate, and version history screens.
- Add filtering by certificate type, report section, version, and status.

### Phase 4 - Runtime Composition

- Resolve the active content version for a certificate type and report section.
- Compose the final section order and select the correct renderer for each block.
- Integrate the composed output into the V2 JasperReports layout.

### Phase 5 - Reporting Baseline Preservation

- Remove the visible Report Sections summary table from customer output.
- Preserve the technical specifications, repeatability, verification, signatory, watermark, and footer blocks.
- Keep the archival PDF immutable after generation.

### Phase 6 - Testing

- Add controller, service, composition, rendering, security, audit, and regression tests.
- Verify that Features 001-004 continue to function without changes.

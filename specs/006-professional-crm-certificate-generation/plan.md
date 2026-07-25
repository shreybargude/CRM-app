# Implementation Plan: Professional CRM Certificate Generation

**Branch**: `006-professional-crm-certificate-generation` | **Date**: July 25, 2026 | **Spec**: ./spec.md

## Summary

Feature 006 delivers a manual professional CRM certificate generation flow that reuses the completed Spring Boot application, the existing V2 JasperReports baseline, the report-content governance pipeline, and the established security, audit, archive, and master-data foundations from Features 001-005.

The implementation strategy is to extend the current architecture rather than replace it. The plan prioritizes the professional report template first, then the guided certificate flow, then the report-context pipeline, then preview and PDF generation, and finally visual refinement and test hardening.

## Technical Context

**Language/Version**: Java 21  
**Primary Dependencies**: Spring Boot 3, Spring MVC, Thymeleaf, Spring Security, Spring Data JPA, JasperReports, existing audit workflow, existing archive workflow, existing report-content governance, existing renderer registry, existing organization and signatory master data  
**Storage**: Existing MySQL and H2 persistence where already in use, with additive changes only if needed for manual certificate drafts or rendering support  
**Testing**: Existing controller, service, repository, security, rendering, smoke, and regression test styles  
**Target Platform**: Server-rendered Java web application for manual professional certificate generation  
**Constraints**: No redesign of completed features, no arbitrary JRXML authoring, no new authentication model, no replacement of report-content governance, no replacement of the renderer registry, no change to archive immutability  
**Scale/Scope**: Single-feature implementation slice focused on manual certificate generation and HRBW-style report output

## Architecture Principles

- Reuse the existing backend implementation wherever possible.
- Keep JasperReports focused on presentation, not business logic.
- Resolve report content in the service layer before PDF generation.
- Select renderers through a registry so new render types do not require JRXML conditionals.
- Treat the V2 report as the customer-facing baseline.
- Reuse governed content for reusable wording and manual form input for certificate-specific values.
- Preserve the existing security, audit, verification, archive, and navigation conventions.
- Prefer extension over replacement for all reusable components.
- Keep the implementation modular so future certificate types can be added without redesign.

## Project Structure

### Documentation

```text
specs/006-professional-crm-certificate-generation/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── contracts/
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

### Structure Decision

Feature 006 should reuse the existing certificate application structure and add a manual-generation slice that orchestrates certificate data entry, report context assembly, governed content resolution, report rendering, preview, PDF generation, archival handoff, and audit recording.

## Implementation Strategy

Feature 006 should be delivered in five build phases and one testing phase:

1. Build the professional HRBW report template and supporting layout assets.
2. Build the guided certificate flow and draft-capable manual entry experience.
3. Build the report context pipeline and governed content assembly.
4. Build preview and PDF generation using the existing report engine and archive flow.
5. Refine the report visually against the approved HRBW reference.
6. Validate the implementation with unit, integration, rendering, visual, PDF, and regression testing.

This order keeps the highest-risk work visible early:

- report layout fidelity
- deterministic section rendering
- HRBW terminology consistency
- repeatable table rendering
- archive immutability
- regression safety for Features 001-005

## Delivery Phases

### Phase 1 - Professional Report Template

Deliver:

- new HRBW Jasper template
- page layout
- typography
- header
- footer
- section layout

#### Work Package 1.1 - Template baseline and layout scaffold

- Purpose: establish the professional report baseline that will receive guided content.
- Dependencies: approved V2 template baseline, approved Feature 006 spec, existing JasperReports support.
- Expected Output: a new template structure that preserves required report blocks while supporting the HRBW logical page order.
- Risk: layout drift from the approved reference certificate.
- Verification: template compiles and renders the expected sections in a local preview or test harness.

#### Work Package 1.2 - Typography and header/footer treatment

- Purpose: define reusable styles and consistent page chrome for the certificate.
- Dependencies: Work Package 1.1.
- Expected Output: professional title hierarchy, footer treatment, page numbering, QR/signatory placement support, and stable margins.
- Risk: spacing issues or page-break instability.
- Verification: rendered PDF shows the expected typography hierarchy and footer behavior.

#### Work Package 1.3 - Section layout preservation

- Purpose: preserve the approved three-page logical structure while removing transitional presentation artifacts.
- Dependencies: Work Package 1.1 and 1.2.
- Expected Output: template sections are arranged to support page 1, page 2, and page 3 content without reintroducing the visible Report Sections summary table.
- Risk: section collision with existing technical or verification blocks.
- Verification: comparison against the approved HRBW gap analysis and a template render check.

### Phase 2 - Manual Certificate Workspace

Deliver:

- guided wizard
- validation
- draft support
- repeatable tables

Recommendation:

Implement the wizard as a single-page stepper or accordion rather than multiple pages.

#### Work Package 2.1 - Guided certificate flow

- Purpose: guide the user through certificate entry in the approved logical sequence.
- Dependencies: Phase 1 template baseline, existing certificate UI and security conventions.
- Expected Output: a guided manual workflow that captures identity, material, content, technical information, and review data.
- Risk: an over-complicated form flow could reduce usability.
- Verification: controller and UI tests confirm the user can navigate the guided flow from start to review.

#### Work Package 2.2 - Validation and draft handling

- Purpose: protect data quality while allowing incomplete work to be saved.
- Dependencies: Work Package 2.1.
- Expected Output: inline validation, preserved field values on error, and draft-capable save behavior.
- Risk: draft behavior could be confused with approval or publishing logic.
- Verification: validation tests confirm missing and invalid values are handled without data loss.

#### Work Package 2.3 - Repeatable table entry support

- Purpose: collect the structured rows required by the report tables.
- Dependencies: Work Package 2.1 and 2.2.
- Expected Output: repeatable inputs for physical-specification rows, testing-cycle rows, and repeatability rows.
- Risk: row ordering or row count bugs could affect rendered table order.
- Verification: form tests confirm row add/remove behavior and correct persisted ordering.

### Phase 3 - Report Context

Deliver:

- Report Context Builder
- governed content resolution
- master data reuse
- renderer integration

#### Work Package 3.1 - Certificate DTO and context assembly

- Purpose: assemble the data needed for rendering from the manual form and existing repository data.
- Dependencies: Phase 2 guided flow and validation.
- Expected Output: a certificate DTO and report context that combine certificate-specific data, governed content, and master data.
- Risk: field mapping errors could cause missing or duplicated content at render time.
- Verification: service tests confirm the report context contains the expected values for each report section.

#### Work Package 3.2 - Governed content and master data resolution

- Purpose: resolve the approved wording and reused data required by the certificate.
- Dependencies: Work Package 3.1, Feature 005 content governance, existing master-data modules.
- Expected Output: resolved wording for purpose, applications, measurement method, traceability, storage, instructions, and other governed sections.
- Risk: ambiguous ownership between governed wording and certificate-specific fields.
- Verification: resolver tests confirm governed content and master data are selected consistently.

#### Work Package 3.3 - Renderer selection integration

- Purpose: connect section content to the existing renderer architecture.
- Dependencies: Work Package 3.1 and 3.2, Feature 005 renderer registry and section composition.
- Expected Output: renderer selection routes content to the approved renderer types without JRXML conditional logic.
- Risk: new section types may not map cleanly to the renderer registry.
- Verification: renderer selection tests confirm the correct renderer is chosen for each supported block type.

### Phase 4 - Preview & Generation

Deliver:

- preview
- PDF generation
- archive reuse
- audit reuse
- QR reuse

#### Work Package 4.1 - Preview pipeline

- Purpose: render a read-only preview that matches the final output.
- Dependencies: Phase 3 context assembly and renderer integration.
- Expected Output: preview endpoint or action that shows the same composed content that will be generated to PDF.
- Risk: preview and PDF output could diverge if they use different pipelines.
- Verification: preview tests compare the preview render path with the generation render path.

#### Work Package 4.2 - PDF generation and archival handoff

- Purpose: generate the final PDF and hand it off to the existing archive flow.
- Dependencies: Work Package 4.1.
- Expected Output: generated PDF stored through the existing archive process and associated with the certificate record.
- Risk: archive immutability or file metadata could be disrupted if generation is not isolated from persistence concerns.
- Verification: integration tests confirm PDF generation succeeds and archived output remains unchanged after later updates.

#### Work Package 4.3 - QR, signatory, and audit preservation

- Purpose: keep the existing verification and traceability behavior intact.
- Dependencies: Work Package 4.2 and existing Feature 001-005 baseline flows.
- Expected Output: existing QR verification, signatory presentation, and audit capture remain functional.
- Risk: template changes could accidentally suppress required verification or signatory blocks.
- Verification: regression tests confirm QR, signatory, and audit behaviors remain available.

### Phase 5 - Professional Refinement

Deliver:

- spacing improvements
- typography tuning
- page-break tuning
- visual comparison against HRBW reference
- acceptance review

#### Work Package 5.1 - Spacing and typography tuning

- Purpose: refine visual hierarchy and readability against the approved HRBW reference.
- Dependencies: Phase 1 through Phase 4.
- Expected Output: updated layout and style refinements that preserve the approved content order.
- Risk: small style adjustments can still trigger unexpected pagination effects.
- Verification: visual review confirms the certificate remains readable, professional, and stable across the approved three-page structure.

#### Work Package 5.2 - Page-break and table overflow tuning

- Purpose: stabilize rendering for long tables and dense sections.
- Dependencies: Work Package 5.1.
- Expected Output: improved page-break handling for repeatability and technical tables.
- Risk: table overflow could push content into incorrect sections or pages.
- Verification: rendering tests confirm stable page flow with long and short datasets.

#### Work Package 5.3 - Acceptance review and stabilization

- Purpose: validate the final output against the professional equivalence criteria.
- Dependencies: Work Package 5.1 and 5.2.
- Expected Output: a reviewed implementation ready for release approval.
- Risk: unresolved visual differences or terminology mismatches could remain.
- Verification: acceptance review checklist and manual UAT against the HRBW baseline.

### Phase 6 - Testing

Deliver:

- unit testing
- integration testing
- rendering testing
- visual regression testing
- PDF comparison
- manual UAT
- regression testing

#### Work Package 6.1 - Unit and integration tests

- Purpose: validate service logic, validation behavior, and repository interactions.
- Dependencies: Phases 1 through 4.
- Expected Output: focused tests for context assembly, validation, renderer selection, and archive handoff.
- Risk: tests may miss render-only defects if they focus only on services.
- Verification: test suite exercises the major services and controller paths.

#### Work Package 6.2 - Rendering and visual regression tests

- Purpose: verify that the output remains visually correct and stable.
- Dependencies: Phase 1 template and Phase 4 generation pipeline.
- Expected Output: rendering tests, image comparisons, or PDF content comparisons for the professional certificate layout.
- Risk: visual tests can be brittle if they are too sensitive to harmless spacing differences.
- Verification: compare rendered output against the approved HRBW expectations.

#### Work Package 6.3 - Manual UAT and regression tests

- Purpose: ensure the feature is acceptable to business users and does not break earlier features.
- Dependencies: Phases 1 through 5.
- Expected Output: UAT evidence and regression confirmation for Features 001-005.
- Risk: late-stage issues may require small layout or validation changes.
- Verification: manual walkthrough plus regression suite confirmation.

## Architecture Impact

### Reused Components

- Spring Boot application structure
- Spring Security
- audit workflow
- archive workflow
- report-content governance
- renderer registry
- existing JasperReports pipeline
- organization master data
- signatory management
- certificate type and standards data
- V2 Jasper baseline layout

### Extended Components

- report context assembly
- governed content resolution
- section composition
- renderer selection
- certificate generation flow
- manual certificate entry flow
- preview orchestration
- professional template styling

### New Services Required

- manual certificate workflow orchestration
- certificate DTO assembly
- report context builder or extension
- preview orchestration for the certificate flow
- professional template support utilities if needed

Prefer extension over replacement.

## Report Pipeline

The implementation flow is:

Manual Form -> Certificate DTO -> Report Context Builder -> Governed Content Resolution -> Section Composition -> Renderer Registry -> Jasper Template -> Preview -> PDF -> Archive -> Audit

### Stage Responsibilities

- Manual Form: capture user input and draft data.
- Certificate DTO: transport approved values through the pipeline.
- Report Context Builder: combine certificate-specific data, governed content, and master data.
- Governed Content Resolution: resolve approved wording and section content.
- Section Composition: order and suppress sections according to the approved rules.
- Renderer Registry: select the correct renderer for each section.
- Jasper Template: define presentation only.
- Preview: show the user the composed output before generation.
- PDF: create the final customer-facing file.
- Archive: store the generated PDF through the existing archive process.
- Audit: record the relevant actions using the existing audit mechanism.

## UI Strategy

Recommended implementation approach:

- single-page guided wizard
- stepper navigation
- previous and next controls
- inline validation
- section completion indicators
- draft support
- responsive desktop-first layout

This is an implementation recommendation only and does not change Feature 006 scope.

## Draft Strategy

Recommend autosave as an implementation optimization.

Example flow:

User edits -> Changes detected -> Autosave Draft -> Resume later

Draft persistence should allow incomplete work to be resumed later without introducing approval workflow or persistence redesign.

## Testing Strategy

Define the following test layers:

- Unit Testing
- Integration Testing
- Rendering Testing
- Visual Regression Testing
- PDF Comparison
- Manual UAT
- Regression Testing

Each test layer should verify one or more of:

- manual flow behavior
- guided wizard validation
- context assembly
- renderer selection
- table rendering
- PDF output stability
- archive immutability
- audit preservation
- security preservation
- backward compatibility with Features 001-005

## Risks

- page breaks may shift when the content grows
- dynamic tables may overflow or paginate poorly
- long narrative sections may cause layout regressions
- missing governed wording may block preview or generation
- Jasper pagination may differ from the approved HRBW reference
- large repeatability tables may need careful spacing and overflow handling
- visual tweaks may unintentionally alter the customer-facing presentation

## Implementation Order

Prioritize work in this order:

1. Professional Jasper report
2. Manual form
3. Report Context Builder
4. Preview
5. PDF generation
6. Visual refinement

## Success Checkpoints

### Phase 1 Complete

- Professional template renders.

### Phase 2 Complete

- Manual certificate flow works.

### Phase 3 Complete

- Report context composes correctly.

### Phase 4 Complete

- Preview and PDF match.

### Phase 5 Complete

- Report visually satisfies professional equivalence.

### Phase 6 Complete

- Tests pass and regression risk is acceptable.

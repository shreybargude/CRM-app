# Tasks: Professional CRM Certificate Generation

## Task Summary

This task set breaks Feature 006 into implementation-ready work packages that preserve the approved MVP scope, reuse the completed platform, and keep the feature aligned with the frozen specification, plan, research, data model, and contracts.

The tasks are organized so the professional report baseline is established first, the guided certificate flow follows, report context and composition are added next, preview and generation are integrated after that, refinement is completed last, and verification closes the loop.

## Phase Summary

### Phase 1 - Professional Report Baseline

Establish the HRBW reference dataset, Jasper template scaffold, shared styles, page structure, and the customer-facing baseline that replaces transitional report content.

### Phase 2 - Manual Certificate Flow

Build the guided certificate entry flow, draft handling, validation, repeatable row handling, and security/navigation integration.

### Phase 3 - Report Context and Composition

Assemble certificate-specific data, governed content, and master data into a transient report context and compose deterministic dynamic sections and tables.

### Phase 4 - Preview and Final Generation

Implement a shared preview and generation pipeline, PDF creation, archive handoff, audit reuse, QR reuse, signatory reuse, and retrieval behavior.

### Phase 5 - Professional Refinement

Refine typography, spacing, pagination, overflow handling, and visual fidelity against the approved HRBW reference certificate.

### Phase 6 - Verification and Regression

Add unit, integration, rendering, visual, PDF, security, audit, archive, UAT, and regression coverage, then complete final task traceability review.

## Dependency Graph

```text
Professional report baseline
        ↓
Manual certificate flow
        ↓
Report Context and Composition
        ↓
Preview and Final Generation
        ↓
Professional Refinement
        ↓
Verification and Regression
```

Parallelizable work:

- T001 and T002 can begin together.
- T007 and T008 can begin together after the baseline is ready.
- T011 and T012 can proceed in parallel after the manual flow is stable.
- T016 and T017 can proceed in parallel once preview and generation exist.

## Traceability Matrix

| Task | Specification Requirement | Contract | Deliverable | Verification |
| --- | --- | --- | --- | --- |
| T001 | FR-006, FR-010, FR-011 | report-template-contract.md | Canonical HRBW fixture and template scaffold | Template render check |
| T002 | FR-006, FR-011, FR-014 | report-template-contract.md, renderer-contract.md | Shared styles and page chrome baseline | Layout review |
| T003 | FR-006, FR-007, FR-008, FR-009 | report-template-contract.md, report-rendering-contract.md | Page 1 narrative sections and identity layout | Rendered page comparison |
| T004 | FR-006, FR-011, FR-012, FR-013, FR-014 | report-template-contract.md, renderer-contract.md, validation-contract.md | Page 2 technical sections and table scaffolding | Table render check |
| T005 | FR-006, FR-009, FR-010, FR-011, FR-012, FR-013 | report-template-contract.md, renderer-contract.md | Page 3 summary/closing sections, QR, signatory, footer, disclaimer | PDF comparison and customer-view check |
| T006 | FR-006, FR-010, FR-014, FR-021 | report-template-contract.md, validation-contract.md | HRBW terminology and standards consistency baseline | Reference review |
| T007 | FR-001, FR-002, FR-029 | manual-form-contract.md, certificate-api-contract.md | Guided wizard shell and request model | Flow review |
| T008 | FR-003, FR-004, FR-019, FR-020 | manual-form-contract.md, validation-contract.md | Identity, material, content, and technical information steps | Validation tests |
| T009 | FR-005, FR-014, FR-019 | manual-form-contract.md, validation-contract.md | Technical tables step, review step, draft support, autosave recommendation, row ordering | Form and row tests |
| T010 | FR-029, FR-030 | manual-form-contract.md, certificate-api-contract.md | Security and navigation integration for manual flow | Access-control tests |
| T011 | FR-022, FR-023, FR-024, FR-025 | report-context-contract.md | Certificate DTO and Report Context Builder | Context assembly tests |
| T012 | FR-021, FR-022, FR-023, FR-024, FR-025, FR-026 | report-context-contract.md, validation-contract.md | Governed content, master data reuse, and resolver mapping | Resolver and reuse tests |
| T013 | FR-011, FR-012, FR-013, FR-014, FR-021 | report-rendering-contract.md, renderer-contract.md, validation-contract.md | Dynamic section and table composition with renderer integration | Ordering and renderer tests |
| T014 | FR-015, FR-016 | preview-contract.md, report-context-contract.md, report-rendering-contract.md | Shared preview pipeline and read-only preview | Preview consistency tests |
| T015 | FR-017, FR-018, FR-026, FR-027, FR-028, FR-029 | certificate-api-contract.md, report-rendering-contract.md, preview-contract.md | Final PDF generation, archive handoff, QR/signatory reuse, download/retrieval, preview-PDF equivalence | Generation and archive tests |
| T016 | NFR-003, NFR-004, NFR-005, NFR-010 | report-template-contract.md, renderer-contract.md | Typography, spacing, border, alignment, page-break, overflow, and placeholder refinement | Visual review |
| T017 | FR-006, FR-007, FR-008, FR-009, FR-010 | report-template-contract.md | Three-page logical flow validation and reference comparison | Professional-equivalence review |
| T018 | FR-001 through FR-030 as applicable, NFR-001 through NFR-011 | certificate-api-contract.md, preview-contract.md, report-context-contract.md, report-rendering-contract.md, renderer-contract.md, validation-contract.md, manual-form-contract.md, report-template-contract.md | Unit, integration, rendering, visual regression, PDF, security, audit, archive, and controller tests | Automated test suite |
| T019 | FR-001 through FR-030 as applicable, NFR-001 through NFR-011 | All Feature 006 contracts | Regression suite, manual UAT checklist, and final traceability review | Regression and UAT evidence |

## Deliverable Matrix

| Task | Deliverable | Source Area | Phase |
| --- | --- | --- | --- |
| T001 | Canonical HRBW reference dataset and template scaffold | src/main/resources/reports/ | Phase 1 |
| T002 | Shared report styles and page chrome baseline | src/main/resources/reports/ | Phase 1 |
| T003 | Header, identity, and page 1 narrative layout | src/main/resources/reports/ | Phase 1 |
| T004 | Page 2 technical section and table scaffolding | src/main/resources/reports/ | Phase 1 |
| T005 | Page 3 summary/closing layout with QR, signatory, footer, and disclaimer | src/main/resources/reports/ | Phase 1 |
| T006 | Baseline terminology and standards consistency evidence | docs/product/HRBW_CERTIFICATE_GAP_ANALYSIS.md | Phase 1 |
| T007 | Manual certificate request model and guided wizard shell | src/main/java/com/crm/certificate/ | Phase 2 |
| T008 | Guided certificate step handling and validation | src/main/java/com/crm/certificate/ | Phase 2 |
| T009 | Repeatable row entry and draft handling | src/main/java/com/crm/certificate/ | Phase 2 |
| T010 | Security and navigation integration | src/main/java/com/crm/certificate/ | Phase 2 |
| T011 | Certificate DTO and Report Context Builder | src/main/java/com/crm/certificate/report/ | Phase 3 |
| T012 | Governed content and master data resolution support | src/main/java/com/crm/certificate/report/ | Phase 3 |
| T013 | Section and table composition with renderer registry integration | src/main/java/com/crm/certificate/report/ | Phase 3 |
| T014 | Shared preview pipeline | src/main/java/com/crm/certificate/report/ | Phase 4 |
| T015 | PDF generation and archive handoff | src/main/java/com/crm/certificate/report/, src/main/java/com/crm/certificate/service/ | Phase 4 |
| T016 | Layout refinement changes | src/main/resources/reports/ | Phase 5 |
| T017 | Professional-equivalence validation evidence | docs/product/HRBW_CERTIFICATE_GAP_ANALYSIS.md | Phase 5 |
| T018 | Automated test suite | src/test/java/com/crm/certificate/ | Phase 6 |
| T019 | Regression and UAT evidence | docs/ and src/test/java/com/crm/certificate/ | Phase 6 |

## Review Cadence

Documentation readiness review
↓
Phase 1 implementation
↓
Phase 1 report-baseline review
↓
Phases 2-3 implementation
↓
Mid-implementation review
↓
Phase 4 implementation
↓
Runtime pipeline review
↓
Phase 5 implementation
↓
Professional-equivalence review
↓
Phase 6 verification
↓
Final task traceability
↓
Definition of Done
↓
Regression review
↓
GO / NO-GO

## Scope Guardrails

- Excel import is out of scope.
- Bulk generation is out of scope.
- ZIP download is out of scope.
- Customer portal is out of scope.
- Inventory is out of scope.
- Orders are out of scope.
- Manufacturing workflow is out of scope.
- Automatic scientific uncertainty engine is out of scope.
- Approval workflow is out of scope.
- User-authored JRXML is out of scope.
- Replacement of the renderer registry is out of scope.
- Replacement of report-content governance is out of scope.
- Redesign of Features 001-005 is out of scope.

## Tasks

### T001 - Canonical HRBW Reference Dataset and Template Scaffold

- **Task ID**: T001
- **Title**: Canonical HRBW Reference Dataset and Template Scaffold
- **Phase**: Phase 1 - Professional Report Baseline
- **Purpose**: Establish a fixture-driven professional baseline for the HRBW-style certificate.
- **Scope**: Create the canonical report fixture, reference dataset, and template scaffold that supports the approved page order and content layout.
- **Inputs**: Approved spec, plan, research, data model, report-template contract, HRBW gap analysis.
- **Dependencies**: None.
- **Files or source areas likely involved**: `src/main/resources/reports/`, `docs/product/HRBW_CERTIFICATE_GAP_ANALYSIS.md`.
- **Related functional requirements**: FR-006, FR-007, FR-008, FR-009, FR-010.
- **Related non-functional requirements**: NFR-003, NFR-004, NFR-010.
- **Related contract(s)**: `report-template-contract.md`, `report-rendering-contract.md`.
- **Deliverables**: canonical fixture data, baseline report scaffold, reference render inputs.
- **Acceptance Criteria**: the fixture supports the approved three-page logical structure and the report scaffold compiles and renders.
- **Verification Method**: template compilation and reference render check.
- **Review Evidence**: fixture output and template render comparison.
- **Priority**: Highest.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: baseline fixture and scaffold are available for later phases.
- **Explicitly Not Included**: manual form workflow, context building, preview, PDF archive logic.

### T002 - Shared Report Styles and Page Chrome Baseline

- **Task ID**: T002
- **Title**: Shared Report Styles and Page Chrome Baseline
- **Phase**: Phase 1 - Professional Report Baseline
- **Purpose**: Establish shared styles, typography hierarchy, and page chrome for the report.
- **Scope**: Define reusable styles for header, footer, titles, labels, and table treatment.
- **Inputs**: T001 scaffold, approved spec, HRBW gap analysis.
- **Dependencies**: T001.
- **Files or source areas likely involved**: `src/main/resources/reports/`.
- **Related functional requirements**: FR-006, FR-014.
- **Related non-functional requirements**: NFR-004, NFR-005, NFR-010.
- **Related contract(s)**: `report-template-contract.md`, `renderer-contract.md`.
- **Deliverables**: shared report styles, typography hierarchy, footer/page-numbering baseline.
- **Acceptance Criteria**: styles are reusable, readable, and align with the approved HRBW visual baseline.
- **Verification Method**: layout review and rendered output comparison.
- **Review Evidence**: rendered page screenshots or PDF comparison notes.
- **Priority**: High.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: shared style foundation is ready for section layout work.
- **Explicitly Not Included**: business logic, form workflow, runtime context assembly.

### T003 - Header, Identity, and Page 1 Narrative Layout

- **Task ID**: T003
- **Title**: Header, Identity, and Page 1 Narrative Layout
- **Phase**: Phase 1 - Professional Report Baseline
- **Purpose**: Build the first page structure for title, identity, purpose, applications, measurement method, characterization, and uncertainty equation.
- **Scope**: Lay out page 1 content blocks and ensure the identity and narrative sections align with the HRBW logical structure.
- **Inputs**: T001, T002, approved spec, HRBW gap analysis.
- **Dependencies**: T001, T002.
- **Files or source areas likely involved**: `src/main/resources/reports/`, `src/main/java/com/crm/certificate/report/` if fixture helpers are needed.
- **Related functional requirements**: FR-006, FR-007.
- **Related non-functional requirements**: NFR-003, NFR-004, NFR-010.
- **Related contract(s)**: `report-template-contract.md`, `report-rendering-contract.md`.
- **Deliverables**: header, certificate identity area, page 1 narrative sections.
- **Acceptance Criteria**: page 1 renders with correct ordering and no transitional summary table.
- **Verification Method**: page-1 render comparison against the approved reference.
- **Review Evidence**: render comparison notes and fixture output.
- **Priority**: High.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: page 1 is visually and logically aligned.
- **Explicitly Not Included**: form workflow, context builder, preview.

### T004 - Page 2 Technical Sections and Table Scaffolding

- **Task ID**: T004
- **Title**: Page 2 Technical Sections and Table Scaffolding
- **Phase**: Phase 1 - Professional Report Baseline
- **Purpose**: Build page 2 technical content and table scaffolding.
- **Scope**: Lay out metrological traceability, manufacturing, physical-specification, testing-cycle, and repeatability sections.
- **Inputs**: T001, T002, T003, approved spec and data model.
- **Dependencies**: T001, T002, T003.
- **Files or source areas likely involved**: `src/main/resources/reports/`, `src/main/java/com/crm/certificate/report/`.
- **Related functional requirements**: FR-008, FR-011, FR-012, FR-013, FR-014.
- **Related non-functional requirements**: NFR-003, NFR-004, NFR-010.
- **Related contract(s)**: `report-template-contract.md`, `renderer-contract.md`, `validation-contract.md`.
- **Deliverables**: page 2 technical sections and table scaffolding.
- **Acceptance Criteria**: page 2 supports the approved table structures and remains deterministic.
- **Verification Method**: table render check and page-flow comparison.
- **Review Evidence**: rendered table output and comparison notes.
- **Priority**: High.
- **Estimated Complexity**: High.
- **Exit Criteria**: page 2 can host the approved technical content and table models.
- **Explicitly Not Included**: manual form workflow, data mapping, runtime composition.

### T005 - Page 3 Summary and Closing Layout

- **Task ID**: T005
- **Title**: Page 3 Summary and Closing Layout
- **Phase**: Phase 1 - Professional Report Baseline
- **Purpose**: Build the summary and closing page including QR, signatory, footer, disclaimer, and summary-value layout.
- **Scope**: Lay out average, range or repeatability, uncertainty, assigned value, instructions, marking, storage, organization details, signatory, and disclaimer while removing the customer-visible summary table.
- **Inputs**: T001, T002, T003, T004, HRBW gap analysis.
- **Dependencies**: T001, T002, T003, T004.
- **Files or source areas likely involved**: `src/main/resources/reports/`, existing verification/signatory baseline assets.
- **Related functional requirements**: FR-009, FR-010, FR-011, FR-012, FR-013.
- **Related non-functional requirements**: NFR-004, NFR-010.
- **Related contract(s)**: `report-template-contract.md`, `renderer-contract.md`, `certificate-api-contract.md`.
- **Deliverables**: page 3 summary and closing layout, QR/signatory/footer/disclaimer treatment.
- **Acceptance Criteria**: page 3 renders with the correct closing content and no transitional summary table.
- **Verification Method**: page-3 render comparison and customer-view check.
- **Review Evidence**: rendered page comparison and fixture notes.
- **Priority**: High.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: page 3 is aligned to the approved closing structure.
- **Explicitly Not Included**: form workflow, context builder, preview.

### T006 - HRBW Terminology and Standards Consistency Baseline

- **Task ID**: T006
- **Title**: HRBW Terminology and Standards Consistency Baseline
- **Phase**: Phase 1 - Professional Report Baseline
- **Purpose**: Verify the baseline fixture and layout use HRBW-compatible terminology and approved standards references.
- **Scope**: Ensure the baseline does not reintroduce incompatible Vickers/HV terminology or unsupported standards language.
- **Inputs**: HRBW gap analysis, approved spec, approved data model.
- **Dependencies**: T001 through T005.
- **Files or source areas likely involved**: `docs/product/HRBW_CERTIFICATE_GAP_ANALYSIS.md`, `src/main/resources/reports/`.
- **Related functional requirements**: FR-021.
- **Related non-functional requirements**: NFR-003, NFR-004, NFR-011.
- **Related contract(s)**: `validation-contract.md`, `report-template-contract.md`.
- **Deliverables**: terminology checklist and standards-consistency evidence.
- **Acceptance Criteria**: the baseline uses HRBW-compatible terminology only and the approved standards references remain consistent.
- **Verification Method**: terminology review and reference comparison.
- **Review Evidence**: review checklist and comparison notes.
- **Priority**: High.
- **Estimated Complexity**: Low.
- **Exit Criteria**: the baseline is consistent enough to connect the manual workflow.
- **Explicitly Not Included**: content governance implementation, data schema changes.

### T007 - Manual Certificate Request Model and Guided Wizard Shell

- **Task ID**: T007
- **Title**: Manual Certificate Request Model and Guided Wizard Shell
- **Phase**: Phase 2 - Manual Certificate Flow
- **Purpose**: Introduce the request model and the guided wizard structure for manual certificate entry.
- **Scope**: Provide the conceptual step flow and request structure for certificate creation.
- **Inputs**: Approved spec, manual-form contract, certificate-api contract, report-template baseline.
- **Dependencies**: T001 through T006.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/`, `src/main/resources/templates/`.
- **Related functional requirements**: FR-001, FR-002, FR-029.
- **Related non-functional requirements**: NFR-001, NFR-011.
- **Related contract(s)**: `manual-form-contract.md`, `certificate-api-contract.md`.
- **Deliverables**: manual request model, guided wizard shell, step navigation baseline.
- **Acceptance Criteria**: the wizard shell supports the approved step sequence and can begin from certificate identity.
- **Verification Method**: controller and UI flow review.
- **Review Evidence**: flow navigation evidence and request model notes.
- **Priority**: Highest.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: a guided flow exists for manual certificate entry.
- **Explicitly Not Included**: approval workflow, content context assembly, PDF generation.

### T008 - Identity, Material, and Certificate Content Steps

- **Task ID**: T008
- **Title**: Identity, Material, and Certificate Content Steps
- **Phase**: Phase 2 - Manual Certificate Flow
- **Purpose**: Implement the core data-entry steps for identity, material information, and certificate content.
- **Scope**: Capture and validate certificate identity, material information, and governed/certificate-specific content.
- **Inputs**: T007 shell, approved spec, manual-form contract, validation contract.
- **Dependencies**: T007.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/`, `src/main/resources/templates/`.
- **Related functional requirements**: FR-003, FR-004, FR-019, FR-020.
- **Related non-functional requirements**: NFR-001, NFR-002, NFR-006.
- **Related contract(s)**: `manual-form-contract.md`, `validation-contract.md`.
- **Deliverables**: step-specific input handling and validation behavior.
- **Acceptance Criteria**: required values validate correctly and entered values are preserved on error.
- **Verification Method**: validation tests and UI step review.
- **Review Evidence**: validation traces and form-step screenshots or notes.
- **Priority**: High.
- **Estimated Complexity**: High.
- **Exit Criteria**: the identity, material, and certificate content steps are usable.
- **Explicitly Not Included**: report context assembly, render pipeline implementation.

### T009 - Technical Information, Technical Tables, Review, and Draft Handling

- **Task ID**: T009
- **Title**: Technical Information, Technical Tables, Review, and Draft Handling
- **Phase**: Phase 2 - Manual Certificate Flow
- **Purpose**: Add the remaining guided steps and manual row handling, including draft support and optional autosave behavior.
- **Scope**: Capture technical information, table rows, review state, repeatable row operations, draft save behavior, and autosave if supported without scope expansion.
- **Inputs**: T008, approved spec, manual-form contract, data model, validation contract.
- **Dependencies**: T008.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/`, `src/main/resources/templates/`.
- **Related functional requirements**: FR-005, FR-014, FR-019, FR-021.
- **Related non-functional requirements**: NFR-003, NFR-005, NFR-011.
- **Related contract(s)**: `manual-form-contract.md`, `validation-contract.md`, `report-context-contract.md`.
- **Deliverables**: technical information step, technical table step, review step, draft-capable save behavior, repeatable row operations.
- **Acceptance Criteria**: row add/remove/order behavior works and review summarizes completeness.
- **Verification Method**: form and row-order tests.
- **Review Evidence**: row interaction notes and draft handling evidence.
- **Priority**: High.
- **Estimated Complexity**: High.
- **Exit Criteria**: manual entry covers all required sections and draft support.
- **Explicitly Not Included**: approval workflow, report rendering, PDF generation.

### T010 - Security and Navigation Integration for Manual Flow

- **Task ID**: T010
- **Title**: Security and Navigation Integration for Manual Flow
- **Phase**: Phase 2 - Manual Certificate Flow
- **Purpose**: Integrate the guided flow with the existing security model and navigation conventions.
- **Scope**: Ensure certificate access respects authorization and the flow integrates cleanly with existing navigation.
- **Inputs**: T007 through T009, approved spec, certificate-api contract.
- **Dependencies**: T007, T008, T009.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/`, `src/main/resources/templates/`.
- **Related functional requirements**: FR-029, FR-030.
- **Related non-functional requirements**: NFR-011.
- **Related contract(s)**: `certificate-api-contract.md`, `manual-form-contract.md`.
- **Deliverables**: access-controlled manual flow, navigation integration evidence.
- **Acceptance Criteria**: unauthorized users cannot access the flow and authorized users can proceed through it.
- **Verification Method**: security tests and navigation review.
- **Review Evidence**: access-control test output and navigation evidence.
- **Priority**: High.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: manual flow is secured and reachable according to the approved model.
- **Explicitly Not Included**: new authentication model, approval workflow.

### T011 - Certificate DTO and Report Context Builder

- **Task ID**: T011
- **Title**: Certificate DTO and Report Context Builder
- **Phase**: Phase 3 - Report Context and Composition
- **Purpose**: Assemble the rendering-ready context from manual input and existing repository data.
- **Scope**: Build the Certificate DTO and the transient Report Context.
- **Inputs**: T008 through T010, approved spec, data model, research, report-context contract.
- **Dependencies**: T008, T009, T010.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/report/`, `src/main/java/com/crm/certificate/dto/`.
- **Related functional requirements**: FR-022, FR-023.
- **Related non-functional requirements**: NFR-003, NFR-005.
- **Related contract(s)**: `report-context-contract.md`.
- **Deliverables**: certificate DTO assembly and Report Context Builder behavior.
- **Acceptance Criteria**: the context combines certificate-specific data, governed content, and master data.
- **Verification Method**: context-assembly tests.
- **Review Evidence**: structured context output and service test notes.
- **Priority**: Highest.
- **Estimated Complexity**: High.
- **Exit Criteria**: report-ready context assembly exists.
- **Explicitly Not Included**: preview, PDF generation, template redesign.

### T012 - Governed Content, Master Data Reuse, and Resolver Mapping

- **Task ID**: T012
- **Title**: Governed Content, Master Data Reuse, and Resolver Mapping
- **Phase**: Phase 3 - Report Context and Composition
- **Purpose**: Reuse governed wording and existing master data in the certificate context.
- **Scope**: Resolve content and master data for organization, signatory, standards, and certificate type reuse.
- **Inputs**: T011, approved contracts, Feature 005 report-content governance baseline.
- **Dependencies**: T011.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/report/`, `src/main/java/com/crm/certificate/service/`.
- **Related functional requirements**: FR-021, FR-022, FR-023, FR-024, FR-025, FR-026.
- **Related non-functional requirements**: NFR-003, NFR-005, NFR-011.
- **Related contract(s)**: `report-context-contract.md`, `validation-contract.md`, `certificate-api-contract.md`.
- **Deliverables**: governed content reuse mapping, master-data resolution mapping.
- **Acceptance Criteria**: governed content and master data are selected consistently and remain separate from certificate-specific values.
- **Verification Method**: resolver and reuse tests.
- **Review Evidence**: resolved context output and reuse evidence.
- **Priority**: High.
- **Estimated Complexity**: High.
- **Exit Criteria**: governed content and master data are integrated into the report context.
- **Explicitly Not Included**: new governance model, duplicate persistence, approval workflow.

### T013 - Dynamic Section and Table Composition with Renderer Integration

- **Task ID**: T013
- **Title**: Dynamic Section and Table Composition with Renderer Integration
- **Phase**: Phase 3 - Report Context and Composition
- **Purpose**: Compose the final section order and connect it to the renderer registry.
- **Scope**: Implement deterministic section composition, dynamic table composition, required-section handling, and renderer registry integration.
- **Inputs**: T011, T012, approved contracts, renderer architecture.
- **Dependencies**: T011, T012.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/report/`, `src/main/java/com/crm/certificate/service/`.
- **Related functional requirements**: FR-011, FR-012, FR-013, FR-014, FR-021.
- **Related non-functional requirements**: NFR-003, NFR-005, NFR-011.
- **Related contract(s)**: `report-rendering-contract.md`, `renderer-contract.md`, `validation-contract.md`.
- **Deliverables**: section composition logic, table composition logic, renderer registry integration.
- **Acceptance Criteria**: sections render in deterministic order and required-section failures are explicit.
- **Verification Method**: ordering and renderer tests.
- **Review Evidence**: composed-section output and renderer selection evidence.
- **Priority**: Highest.
- **Estimated Complexity**: High.
- **Exit Criteria**: runtime composition is deterministic and renderer-backed.
- **Explicitly Not Included**: preview generation, final PDF output.

### T014 - Shared Preview Pipeline and Read-Only Preview

- **Task ID**: T014
- **Title**: Shared Preview Pipeline and Read-Only Preview
- **Phase**: Phase 4 - Preview and Final Generation
- **Purpose**: Provide a preview path that shares the same content pipeline as final PDF generation.
- **Scope**: Build read-only preview behavior with no state mutation.
- **Inputs**: T011 through T013, preview contract, report rendering contract.
- **Dependencies**: T011, T012, T013.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/report/`, `src/main/resources/templates/`.
- **Related functional requirements**: FR-015, FR-016.
- **Related non-functional requirements**: NFR-002, NFR-003, NFR-011.
- **Related contract(s)**: `preview-contract.md`, `report-context-contract.md`, `report-rendering-contract.md`.
- **Deliverables**: shared preview pipeline, read-only preview endpoint or action.
- **Acceptance Criteria**: preview matches the content that will be generated and does not mutate persistence.
- **Verification Method**: preview consistency tests.
- **Review Evidence**: preview vs generation comparison evidence.
- **Priority**: High.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: preview is read-only and aligned to the generation pipeline.
- **Explicitly Not Included**: PDF archive logic, security redesign.

### T015 - Final PDF Generation and Archive Handoff

- **Task ID**: T015
- **Title**: Final PDF Generation and Archive Handoff
- **Phase**: Phase 4 - Preview and Final Generation
- **Purpose**: Generate the final PDF and hand it off to the existing archive flow.
- **Scope**: Include archive immutability, audit reuse, QR reuse, signatory reuse, download/retrieval behavior, and preview-versus-PDF equivalence checks.
- **Inputs**: T014, approved contracts, existing archive and audit behavior.
- **Dependencies**: T014.
- **Files or source areas likely involved**: `src/main/java/com/crm/certificate/service/`, `src/main/java/com/crm/certificate/report/`.
- **Related functional requirements**: FR-017, FR-018, FR-026, FR-027, FR-028, FR-029.
- **Related non-functional requirements**: NFR-007, NFR-011.
- **Related contract(s)**: `certificate-api-contract.md`, `preview-contract.md`, `report-rendering-contract.md`.
- **Deliverables**: PDF generation flow, archive handoff, download/retrieval behavior, reuse of QR/signatory/audit behaviors.
- **Acceptance Criteria**: generated PDF is archived immutably and preview content matches the PDF output.
- **Verification Method**: PDF content tests and archive immutability tests.
- **Review Evidence**: generated PDF evidence and archive metadata notes.
- **Priority**: Highest.
- **Estimated Complexity**: High.
- **Exit Criteria**: final generation is working and archive behavior is preserved.
- **Explicitly Not Included**: layout redesign, new file storage model.

### T016 - Typography, Spacing, Border, Alignment, and Overflow Refinement

- **Task ID**: T016
- **Title**: Typography, Spacing, Border, Alignment, and Overflow Refinement
- **Phase**: Phase 5 - Professional Refinement
- **Purpose**: Refine the certificate to satisfy professional equivalence requirements.
- **Scope**: Tune typography, spacing, table borders, alignment, page-break behavior, long narrative handling, and table overflow handling.
- **Inputs**: T001 through T015, HRBW reference analysis.
- **Dependencies**: T015.
- **Files or source areas likely involved**: `src/main/resources/reports/`, `docs/product/HRBW_CERTIFICATE_GAP_ANALYSIS.md`.
- **Related functional requirements**: FR-006, FR-007, FR-008, FR-009, FR-010, FR-014.
- **Related non-functional requirements**: NFR-004, NFR-005, NFR-010.
- **Related contract(s)**: `report-template-contract.md`, `report-rendering-contract.md`.
- **Deliverables**: refined layout tuning and overflow handling.
- **Acceptance Criteria**: the report remains readable and stable across the three-page logical structure.
- **Verification Method**: visual review and page-break analysis.
- **Review Evidence**: comparison notes against the approved HRBW reference.
- **Priority**: High.
- **Estimated Complexity**: High.
- **Exit Criteria**: layout refinement is visually acceptable.
- **Explicitly Not Included**: changing business requirements or scope.

### T017 - Three-Page Logical Flow and Professional-Equivalence Validation

- **Task ID**: T017
- **Title**: Three-Page Logical Flow and Professional-Equivalence Validation
- **Phase**: Phase 5 - Professional Refinement
- **Purpose**: Confirm the report meets the approved professional equivalence standard.
- **Scope**: Validate page flow, content ordering, terminology, and reference alignment against the HRBW baseline.
- **Inputs**: T016, HRBW gap analysis, approved spec and research.
- **Dependencies**: T016.
- **Files or source areas likely involved**: `docs/product/HRBW_CERTIFICATE_GAP_ANALYSIS.md`, `src/main/resources/reports/`.
- **Related functional requirements**: FR-006, FR-007, FR-008, FR-009, FR-010, FR-021.
- **Related non-functional requirements**: NFR-003, NFR-004, NFR-010.
- **Related contract(s)**: `report-template-contract.md`, `validation-contract.md`.
- **Deliverables**: professional-equivalence review evidence and three-page flow validation evidence.
- **Acceptance Criteria**: the certificate satisfies the objective professional equivalence definition.
- **Verification Method**: manual professional-equivalence review.
- **Review Evidence**: review checklist and comparison notes.
- **Priority**: High.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: professional equivalence is confirmed.
- **Explicitly Not Included**: new feature scope, approval workflow, redesign.

### T018 - Automated Verification Suite

- **Task ID**: T018
- **Title**: Automated Verification Suite
- **Phase**: Phase 6 - Verification and Regression
- **Purpose**: Build the automated tests required to verify Feature 006.
- **Scope**: Add unit, integration, rendering, visual regression, PDF, security, audit, archive, and controller coverage.
- **Inputs**: T001 through T017, all Feature 006 contracts.
- **Dependencies**: T001 through T017.
- **Files or source areas likely involved**: `src/test/java/com/crm/certificate/`.
- **Related functional requirements**: FR-001 through FR-030 as applicable.
- **Related non-functional requirements**: NFR-001 through NFR-011.
- **Related contract(s)**: all Feature 006 contracts.
- **Deliverables**: automated verification suite and test evidence.
- **Acceptance Criteria**: test coverage validates the key feature paths without introducing scope changes.
- **Verification Method**: automated test execution.
- **Review Evidence**: test results and coverage notes.
- **Priority**: Highest.
- **Estimated Complexity**: High.
- **Exit Criteria**: automated verification covers the approved scope.
- **Explicitly Not Included**: manual UAT, business requirement changes.

### T019 - Regression, UAT, and Final Traceability Review

- **Task ID**: T019
- **Title**: Regression, UAT, and Final Traceability Review
- **Phase**: Phase 6 - Verification and Regression
- **Purpose**: Confirm Feature 006 remains backward compatible and traceable end to end.
- **Scope**: Validate Features 001-005 regression, manual UAT, traceability, and final readiness evidence.
- **Inputs**: T018, approved specification, all contracts, regression criteria.
- **Dependencies**: T018.
- **Files or source areas likely involved**: `docs/`, `src/test/java/com/crm/certificate/`.
- **Related functional requirements**: FR-029, FR-030 and all Feature 006 FRs through traceability.
- **Related non-functional requirements**: NFR-001 through NFR-011.
- **Related contract(s)**: all Feature 006 contracts.
- **Deliverables**: regression evidence, UAT checklist, final traceability review.
- **Acceptance Criteria**: no regression is introduced and every FR remains traceable.
- **Verification Method**: regression review and manual UAT checklist.
- **Review Evidence**: regression notes, UAT evidence, traceability matrix.
- **Priority**: Highest.
- **Estimated Complexity**: Medium.
- **Exit Criteria**: Feature 006 is ready for final approval review.
- **Explicitly Not Included**: new implementation work, scope changes.

## Review Cadence

Documentation readiness review
        ↓
Phase 1 implementation
        ↓
Phase 1 report-baseline review
        ↓
Phases 2-3 implementation
        ↓
Mid-implementation review
        ↓
Phase 4 implementation
        ↓
Runtime pipeline review
        ↓
Phase 5 implementation
        ↓
Professional-equivalence review
        ↓
Phase 6 verification
        ↓
Final task traceability
        ↓
Definition of Done
        ↓
Regression review
        ↓
GO / NO-GO

## Scope Guardrails

- Excel import is out of scope.
- Bulk generation is out of scope.
- ZIP download is out of scope.
- Customer portal is out of scope.
- Inventory is out of scope.
- Orders is out of scope.
- Manufacturing workflow is out of scope.
- Automatic scientific uncertainty engine is out of scope.
- Approval workflow is out of scope.
- User-authored JRXML is out of scope.
- Replacement of the renderer registry is out of scope.
- Replacement of report-content governance is out of scope.
- Redesign of Features 001-005 is out of scope.

## Definition of Done

Feature 006 is complete only when:

- a user can manually create and save a certificate;
- required HRBW certificate data can be captured;
- governed wording and master data are reused;
- the PDF follows the approved three-page logical structure;
- target tables render correctly;
- HRBW terminology remains domain-consistent;
- preview and final PDF use the same content pipeline;
- no transitional summary or placeholder text remains;
- archive, audit, QR, signatory, and security behavior remain intact;
- professional-equivalence review passes;
- full regression verification passes.

## Traceability Notes

This task set traces each FR and NFR to at least one task through the matrices above. The baseline, wizard, context, rendering, refinement, and verification phases together cover the complete approved Feature 006 scope without introducing new business requirements.


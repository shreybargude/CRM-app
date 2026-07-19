# Tasks: Professional Report Content Management & Dynamic Section Rendering

## Phase 1 - Foundation

- [ ] T001 Add the feature package structure, report content dashboard route, and shared navigation entry points
  - Dependencies: None
  - Implementation Notes: Reuse the existing Spring Boot application, security configuration, and Thymeleaf layout conventions. Keep the feature entry point separate from completed certificate and administration workflows.

- [ ] T002 Create the shared feature layout fragments for header, sidebar, footer, and common action areas
  - Dependencies: T001
  - Implementation Notes: Reuse existing Bootstrap 5 styling and fragment patterns. Keep layout reusable across all report-content screens and avoid duplicating UI chrome in individual pages.

- [ ] T003 Implement role-based access control for report content screens and actions
  - Dependencies: T001
  - Implementation Notes: Extend the existing security model rather than introducing a separate authentication flow. Restrict mutating report-content actions to authorized roles while preserving current report workflows.

- [ ] T004 Implement the report content dashboard model, summary cards, and recent activity feed
  - Dependencies: T001, T003
  - Implementation Notes: Reuse the existing audit mechanism for recent activity. Keep dashboard queries lightweight and metadata-driven.

## Phase 2 - Content Governance Model

- [ ] T005 Implement report content definition and version persistence using existing data patterns where possible
  - Dependencies: T001, T003
  - Implementation Notes: Prefer extending existing entities or configuration sources before adding new persistence. Keep certificate type and section references reusable by the report engine.

- [ ] T006 Implement ReportContentResolutionService for deterministic version lookup and fallback
  - Dependencies: T005
  - Implementation Notes: Resolve active content by certificate type, report section, version, effective dates, and global fallback. Keep JasperReports free of business rules.

- [ ] T007 Implement SectionCompositionService for ordered section composition and suppression rules
  - Dependencies: T005, T006
  - Implementation Notes: Compose resolved content into ordered report sections, enforce required-content validation, suppress optional empties, and keep duplicate sections out of the runtime list.

- [ ] T008 Implement the Renderer Registry and default renderers
  - Dependencies: T005, T006, T007
  - Implementation Notes: Register renderers by render type, use renderer lookup instead of conditional rendering logic, and provide default renderers for approved runtime types.

- [ ] T009 Implement RendererSelectionService for renderer lookup and delegation
  - Dependencies: T005, T006, T007, T008
  - Implementation Notes: Accept a ReportRenderType, use RendererRegistry to resolve the correct renderer, verify renderer support, fail clearly when no renderer exists, delegate rendering without embedding renderer-specific business logic, and remain independently testable.

- [ ] T010 Implement safe rich content, lifecycle metadata, and governance validation
  - Dependencies: T005, T006, T007, T008, T009
  - Implementation Notes: Support approved formatting only, preserve entered values on validation failure, and keep the model additive and backward compatible.

## Phase 3 - Administration Screens

- [ ] T011 Implement report content list, search, and filter screens
  - Dependencies: T004, T005
  - Implementation Notes: Support filters by certificate type, report section, status, version, and scope. Keep the UI table-based and clear.

- [ ] T012 Implement report content create, edit, view, and preview screens
  - Dependencies: T005, T006, T007, T008, T009, T010
  - Implementation Notes: Use Thymeleaf forms with Bootstrap 5 sections and preserve entered values on validation failure. Preview must remain read-only and never mutate production state.

- [ ] T013 Implement activate, deactivate, version history, and ordering controls
  - Dependencies: T005, T010, T011, T012
  - Implementation Notes: Keep current and historical versions visible. Preserve prior versions for auditability and archival integrity.

## Phase 4 - V2 Report Integration

- [ ] T014 Integrate the report content resolver, section composition service, renderer selection service, and renderer registry with the V2 report generation pipeline
  - Dependencies: T006, T007, T008, T009, T010
  - Implementation Notes: Resolve content before JasperReports rendering. Keep the report runtime presentation-only and independent from business rules.

- [ ] T015 Replace the customer-visible Report Sections summary table with composed content sections
  - Dependencies: T011, T012, T014
  - Implementation Notes: Preserve the V2 certificate layout while rendering actual customer-facing content. Do not redesign completed report blocks.

- [ ] T016 Preserve the baseline report fragments and required customer-facing blocks
  - Dependencies: T014, T015
  - Implementation Notes: Keep the technical specifications fragment, repeatability fragment, verification block, signatory block, watermark layer, and footer behavior unchanged.

## Phase 5 - Testing

- [ ] T017 Add controller and service tests for report content dashboard and governance workflows
  - Dependencies: T004, T005, T011, T012, T013
  - Implementation Notes: Cover success, validation failure, security cases, and audit events. Keep tests independent and focused.

- [ ] T018 Add renderer tests for ParagraphRenderer, BulletRenderer, NumberedListRenderer, NoteRenderer, TechnicalSpecificationRenderer, RepeatabilityRenderer, VerificationRenderer, SignatoryRenderer, FooterRenderer, and ImageRenderer
  - Dependencies: T008, T014, T016
  - Implementation Notes: Verify each renderer produces presentation output only and is selected through the Renderer Registry. Include NoteRenderer where supported by the approved contract.

- [ ] T019 Add resolution and preview tests for version resolution, effective dates, global fallback, preview behavior, and overlapping active versions
  - Dependencies: T006, T010, T012
  - Implementation Notes: Verify active-only production behavior, preview of draft/review/approved/active/superseded/historical versions, failure on ambiguous active overlaps, and immutable archived PDFs.

- [ ] T020 Add runtime pipeline and UI reachability tests
  - Dependencies: T014, T015, T016
  - Implementation Notes: Verify the full flow from Certificate through Report Service, Context Builder, Content Resolver, Section Composition, Renderer Selection Service, Renderer Registry, Specific Renderer, JRXML, Archive, and Audit. Verify Dashboard, List, View, Edit, Preview, History, Activate, and Deactivate routes with no orphan routes.
  - Implementation Notes: Verify supported render types resolve through RendererSelectionService and RendererRegistry, unsupported render types fail clearly, RendererSelectionService delegates through RendererRegistry, and no large switch or conditional rendering logic is introduced.

- [ ] T021 Add contract verification tests against report-content-contract.md
  - Dependencies: T006, T007, T008, T014
  - Implementation Notes: Verify endpoint coverage, service contract coverage, renderer registry behavior, lifecycle transitions, runtime guarantees, and report-content-contract.md compliance against the approved contract.

- [ ] T022 Add regression tests to confirm Features 001-004 continue to function without changes
  - Dependencies: T017, T018, T019, T020, T021
  - Implementation Notes: Verify that certificate CRUD, report generation, verification, archival, security, administration, and existing UI workflows remain stable.

- [ ] T023 Add architecture, security, audit, and archival verification tests
  - Dependencies: T006, T010, T014, T016
  - Implementation Notes: Confirm that report-content actions remain protected, the contracts remain metadata-driven, archived PDFs remain immutable, and runtime services own business logic.
  - Implementation Notes: Confirm that supported render types resolve correctly, unsupported render types fail clearly, RendererSelectionService delegates through RendererRegistry, and no large switch or conditional rendering logic is introduced.

## Dependencies

- T001-T004 establish the report-content foundation.
- T005-T010 cover the content governance model, versioning, composition, renderer selection, renderer registry, and validation.
- T011-T013 cover the administration screens and user interaction flows.
- T014-T016 integrate the runtime content pipeline with the V2 certificate layout and preserve the baseline report blocks.
- T017-T023 provide functional, regression, security, archival, contract, and architecture verification.

## Traceability

| Spec Area | Tasks | Independent Test Criteria | Definition of Done |
| --- | --- | --- | --- |
| Governance and versioning | T005-T010, T013 | Report Content Governance | Content versions are validated, versioned, audited, and access controlled |
| UI and navigation | T001-T004, T011-T013, T020 | Report Content Governance, UI Reachability | Administrators can manage report content and no orphan routes remain |
| Runtime rendering | T006-T009, T014-T016, T018-T020 | Dynamic Rendering, V2 Integration | The V2 certificate renders actual customer-facing content in deterministic order |
| Contract and safety | T006-T010, T021, T023 | V2 Integration | JasperReports remains presentation-only and archived PDFs remain immutable |
| Regression protection | T017-T023 | Regression | Features 001-004 continue to function without regression |

## Notes

- This task set is intentionally focused on governed report content and dynamic section rendering.
- Features 001-004 remain the source of truth for certificate issuance, reporting, verification, administration, and navigation.
- New persistence should be introduced only where the report-content domain cannot be represented by existing entities, configuration, or reusable metadata.
- The feature should remain modular, auditable, and backward compatible.

## Milestones

### Milestone 1 - Foundation

Complete:

- T001-T004

Deliverable:

- Report content dashboard
- Shared feature layout
- Security integration

### Milestone 2 - Content Governance Model

Complete:

- T005-T010

Deliverable:

- Deterministic content resolution
- Section composition
- Renderer registry
- Safe content validation

### Milestone 3 - Administration Screens

Complete:

- T011-T013

Deliverable:

- Content list, search, filter
- Create, edit, view, preview
- Activation controls

### Milestone 4 - V2 Report Integration

Complete:

- T014-T016

Deliverable:

- Dynamic section rendering
- Report Sections summary replacement
- Baseline report blocks preserved

### Milestone 5 - Testing

Complete:

- T017-T023

Deliverable:

- Controller and service tests
- Renderer tests
- Resolution and preview tests
- Runtime pipeline and UI reachability tests
- Contract, regression, security, audit, and archival verification

## Definition of Done

Feature 005 is complete when:

- Administrators can manage report content by certificate type and report section.
- The V2 certificate renders actual customer-facing content instead of the Report Sections summary table.
- Enabled content renders in deterministic order and disabled or empty optional sections are suppressed.
- RendererSelectionService resolves supported render types through RendererRegistry and fails clearly for unsupported types.
- Content versions are validated, versioned, audited, and access controlled.
- Historical PDFs remain immutable after archival.
- Existing Features 001-004 continue to function without regression.
- The implementation remains metadata-driven and backward compatible.

## Independent Test Criteria

### Report Content Governance

- Administrator can create, edit, view, activate, deactivate, and preview report content.
- Validation errors are displayed correctly.
- Audit events are recorded.

### Dynamic Rendering

- Content is resolved by certificate type, report section, status, version, and effective date.
- Sections render in configured order.
- Disabled or empty optional sections are omitted.
- Safe formatting renders correctly.
- Supported render types resolve through RendererSelectionService and RendererRegistry.
- Unsupported render types fail clearly.
- RendererSelectionService delegates through RendererRegistry without introducing large switch or conditional rendering logic.

### V2 Integration

- The Report Sections summary table is replaced by actual rendered content.
- Technical specifications, repeatability, verification, signatory, watermark, and footer behavior remain intact.
- Archived PDFs remain unchanged after later content updates.

### Regression

- Features 001, 002, 003, and 004 continue to function without regression.
- Certificate CRUD, report generation, verification, archival, security, and UI workflows remain unaffected.

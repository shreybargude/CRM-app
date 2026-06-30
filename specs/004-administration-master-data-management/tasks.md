# Tasks: Administration & Master Data Management

## Phase 1 - Administration Foundation

- [ ] T001 Add the administration package structure, admin dashboard route, and shared navigation entry points
  - Dependencies: None
  - Implementation Notes: Reuse the existing Spring Boot application, security configuration, and Thymeleaf layout conventions from Features 001-003. Keep the administration entry point separate from certificate issuance screens.

- [ ] T002 Create the shared administration layout fragments for header, sidebar, footer, and common action areas
  - Dependencies: T001
  - Implementation Notes: Reuse existing Bootstrap 5 styling and fragment patterns. Keep layout reusable across all admin screens and avoid duplicating UI chrome in individual pages.

- [ ] T003 Implement role-based access control for administration screens and actions
  - Dependencies: T001
  - Implementation Notes: Extend the existing security model rather than introducing a separate authentication flow. Restrict mutating admin actions to authorized roles while preserving current certificate workflows.

- [ ] T004 Implement the administration dashboard model, summary cards, and recent activity feed
  - Dependencies: T001, T003
  - Implementation Notes: Reuse the existing audit mechanism for recent activity. Keep dashboard queries lightweight and metadata-driven.

## Phase 2 - Organization Management

- [ ] T005 Implement organization profile persistence and service support using existing data patterns where possible
  - Dependencies: T001, T003
  - Implementation Notes: Prefer extending existing entities or configuration sources before adding new persistence. Keep laboratory identity and accreditation summary reusable by the reporting engine.

- [ ] T006 Implement organization profile CRUD screens and form binding
  - Dependencies: T005
  - Implementation Notes: Use Thymeleaf forms with Bootstrap 5 sections and preserve entered values on validation failure.

- [ ] T007 Add organization profile validation rules and inline error display
  - Dependencies: T006
  - Implementation Notes: Validate required identity, address, and contact fields. Keep validation messages next to fields and in summary alerts where appropriate.

- [ ] T008 Add audit logging for organization profile create, update, deactivate, and view actions
  - Dependencies: T005, T006, T007
  - Implementation Notes: Reuse the existing audit framework and ensure traceability without changing established audit behavior.

## Phase 3 - Branding Management

- [ ] T009 Implement branding asset model support for logos, headers, footers, signatures, and watermarks
  - Dependencies: T001, T003
  - Implementation Notes: Prefer reusable file-asset concepts and metadata-driven asset selection. Keep assets independent from certificate CRUD.

- [ ] T010 Implement branding asset upload, list, activate, and deactivate screens
  - Dependencies: T009
  - Implementation Notes: Reuse the current storage/file handling patterns. Keep upload flows explicit and distinguish active versus inactive assets.

- [ ] T011 Add branding asset validation for file type, file size, and required metadata
  - Dependencies: T010
  - Implementation Notes: Validate uploads before activation or persistence. Preserve user input on failure and display inline messages.

- [ ] T012 Add audit logging for branding asset upload, activation, deactivation, and view actions
  - Dependencies: T009, T010, T011
  - Implementation Notes: Record who changed which asset and when using the existing audit mechanism.

## Phase 4 - Certificate Type Management

- [ ] T013 Implement certificate type model support for existing and future certificate types
  - Dependencies: T001, T003
  - Implementation Notes: Reuse existing certificate-type concepts where possible and keep type metadata available to the reporting engine.

- [ ] T014 Implement certificate type CRUD screens, ordering, and activation controls
  - Dependencies: T013
  - Implementation Notes: Keep the workflow simple and metadata-driven. Preserve backward compatibility with the current certificate type selector behavior.

- [ ] T015 Add validation and audit logging for certificate type create, update, reorder, activate, and deactivate actions
  - Dependencies: T014
  - Implementation Notes: Prevent duplicate type codes and record administrative changes through the existing audit path.

## Phase 5 - Template Management

- [ ] T016 Implement template governance support for template metadata and version history
  - Dependencies: T001, T003
  - Implementation Notes: Extend the existing template concept rather than redesigning the report engine. Keep versioning explicit and metadata-driven.

- [ ] T017 Implement JRXML upload and template save/update workflows
  - Dependencies: T016, T010
  - Implementation Notes: Reuse existing file handling patterns where practical. Validate JRXML content before allowing activation.

- [ ] T018 Implement template version listing, activation, deactivation, and history screens
  - Dependencies: T016, T017
  - Implementation Notes: Preserve prior versions for history and keep the active version clearly identifiable.

- [ ] T019 Implement template preview support without changing production activation state
  - Dependencies: T016, T017, T018
  - Implementation Notes: Keep preview read-oriented and auditable. Do not couple preview to certificate CRUD or runtime issuance flows.

- [ ] T020 Add validation and audit logging for template create, update, upload, preview, activate, and deactivate actions
  - Dependencies: T016, T017, T018, T019
  - Implementation Notes: Reuse the existing audit framework and keep errors clear for administrators. Ensure invalid JRXML cannot become active.

## Phase 6 - Standards Library

- [ ] T021 Implement standards reference model and governance support
  - Dependencies: T001, T003
  - Implementation Notes: Keep standards metadata configurable and reusable by the reporting engine. Avoid duplicating reference data in certificate workflows.

- [ ] T022 Implement standards library CRUD screens and ordering support
  - Dependencies: T021
  - Implementation Notes: Support ISO, ASTM, BIS, and internal standards. Use a clean table-based UI with Bootstrap 5.

- [ ] T023 Add validation and audit logging for standards create, update, deactivate, and view actions
  - Dependencies: T021, T022
  - Implementation Notes: Prevent duplicate standards definitions and reuse the existing audit mechanism.

## Phase 7 - Signatory Management

- [ ] T024 Implement signatory profile model support for multiple signatories and signature assets
  - Dependencies: T001, T003, T009
  - Implementation Notes: Reuse existing signature asset handling where possible and keep signatory data reusable by the reporting engine.

- [ ] T025 Implement signatory CRUD screens, activation controls, and signature upload support
  - Dependencies: T024, T010
  - Implementation Notes: Keep approval status visible and support multiple signatories without redesigning certificate issuance.

- [ ] T026 Add validation and audit logging for signatory create, update, upload, activate, deactivate, and view actions
  - Dependencies: T024, T025
  - Implementation Notes: Validate signature assets and approval status before activation. Record changes through the existing audit path.

## Phase 8 - Accreditation Management

- [ ] T027 Implement accreditation profile model support and service integration
  - Dependencies: T001, T003
  - Implementation Notes: Reuse existing certificate/report concepts where practical and keep accreditation data available to downstream consumers.

- [ ] T028 Implement accreditation management screens and validation
  - Dependencies: T027
  - Implementation Notes: Support body, number, scope, and status fields with inline validation and Bootstrap 5 form presentation.

- [ ] T029 Add audit logging for accreditation create, update, deactivate, and view actions
  - Dependencies: T027, T028
  - Implementation Notes: Use the existing audit mechanism and keep traceability consistent with other admin domains.

## Phase 9 - Report Section Management

- [ ] T030 Implement report section configuration model support for enablement, visibility, and ordering
  - Dependencies: T001, T003
  - Implementation Notes: Keep section metadata aligned with the report engine and preserve metadata-driven behavior.

- [ ] T031 Implement report section configuration screens and ordering controls
  - Dependencies: T030
  - Implementation Notes: Make it easy to enable, disable, reorder, and review sections without affecting completed Features 001-003.

- [ ] T032 Add validation and audit logging for report section update, reorder, enable, disable, and view actions
  - Dependencies: T030, T031
  - Implementation Notes: Ensure display order and visibility settings remain consistent and traceable.

## Phase 10 - Dashboard Integration

- [ ] T033 Integrate administration dashboard summaries with organization, branding, templates, standards, signatories, accreditation, sections, and watermarks
  - Dependencies: T004, T005, T009, T013, T016, T021, T024, T027, T030
  - Implementation Notes: Keep the dashboard lightweight and read-only. Reuse existing audit records and configuration status indicators.

- [ ] T034 Add navigation and status indicators that surface admin domain completeness across screens
  - Dependencies: T002, T004, T033
  - Implementation Notes: Keep the navigation consistent across the admin area and preserve the completed certificate UI.

## Phase 11 - Testing

- [ ] T035 Add controller and service tests for administration dashboard and organization profile workflows
  - Dependencies: T004, T005, T006, T007, T008
  - Implementation Notes: Cover success, validation failure, and security cases. Keep tests independent and focused.

- [ ] T036 Add tests for branding, certificate type, standards, signatory, accreditation, section, and template administration flows
  - Dependencies: T010, T011, T012, T014, T015, T017, T018, T019, T020, T022, T023, T025, T026, T028, T029, T031, T032
  - Implementation Notes: Verify upload handling, activation/deactivation, ordering, preview, and audit behavior with lightweight assertions.

- [ ] T037 Add regression tests to confirm Features 001-003 continue to function without changes
  - Dependencies: T035, T036
  - Implementation Notes: Verify that certificate issuance, reporting, verification, archival, and existing UI flows remain stable.

- [ ] T038 Add architecture and security verification tests for administration contracts and role-based access control
  - Dependencies: T003, T020, T023, T026, T029, T032
  - Implementation Notes: Confirm that admin actions remain protected and that the contracts remain metadata-driven and backward compatible.

## Dependencies

- T001-T004 establish the administration foundation and should complete before domain-specific management screens.
- T005-T008 cover organization profile management.
- T009-T012 cover branding asset management.
- T013-T015 cover certificate type management.
- T016-T020 cover template management and preview.
- T021-T023 cover standards library management.
- T024-T026 cover signatory management.
- T027-T029 cover accreditation management.
- T030-T032 cover report section management.
- T033-T034 integrate dashboard status across the admin experience.
- T035-T038 provide functional, regression, security, and architecture verification.

## Notes

- This task set is administration-focused and intentionally does not redesign certificate issuance, reporting, verification, or archival behavior.
- Features 001-003 remain the source of truth for operational certificate workflows.
- New persistence should be introduced only where the administration domain cannot be represented by existing entities, configuration, or reusable metadata.
- Administration workflows should remain metadata-driven and auditable.
- Where practical, prefer extending existing services, repositories, and DTO patterns over creating new workflow families.

## Milestones

### Milestone 1 - Administration Foundation

Complete:

- T001-T004

Deliverable:

- Admin dashboard
- Shared admin layout
- Security integration

### Milestone 2 - Organization Management

Complete:

- T005-T008

Deliverable:

- Organization profile CRUD
- Validation
- Audit traceability

### Milestone 3 - Branding Management

Complete:

- T009-T012

Deliverable:

- Branding asset management
- Upload support
- Asset governance

### Milestone 4 - Certificate Type Management

Complete:

- T013-T015

Deliverable:

- Certificate type CRUD
- Ordering
- Activation controls

### Milestone 5 - Template Management

Complete:

- T016-T020

Deliverable:

- JRXML upload
- Template version history
- Preview
- Activation controls

### Milestone 6 - Standards Library

Complete:

- T021-T023

Deliverable:

- Standards library CRUD
- Validation
- Audit traceability

### Milestone 7 - Signatory Management

Complete:

- T024-T026

Deliverable:

- Signatory CRUD
- Signature upload
- Approval controls

### Milestone 8 - Accreditation Management

Complete:

- T027-T029

Deliverable:

- Accreditation CRUD
- Validation
- Audit traceability

### Milestone 9 - Report Section Management

Complete:

- T030-T032

Deliverable:

- Section enablement
- Visibility control
- Ordering support

### Milestone 10 - Dashboard Integration

Complete:

- T033-T034

Deliverable:

- Unified admin status dashboard
- Navigation and completeness indicators

### Milestone 11 - Testing

Complete:

- T035-T038

Deliverable:

- Controller tests
- Service tests
- Regression tests
- Security and architecture verification

## Definition of Done

Feature 004 is complete when:

- Administrators can manage organization profile, branding, certificate types, templates, standards, signatories, accreditation, report sections, and watermarks.
- The administration dashboard summarizes configuration status and recent activity.
- Template preview, versioning, upload, activation, and deactivation work as specified.
- Administrative changes are validated and audited.
- Role-based access control protects administration screens and actions.
- Existing Features 001-003 continue to function without regression.
- Administration remains metadata-driven and backward compatible.

## Independent Test Criteria

### Administration Foundation

- Administrator can access the dashboard after authentication.
- Unauthorized users cannot access administration pages.
- Shared administration layout renders correctly.

### Organization Management

- Administrator can create, edit, view, and deactivate organization profiles.
- Validation errors are displayed correctly.
- Audit events are recorded.

### Branding Management

- Branding assets (logo, header, footer, watermark, signature) can be uploaded, activated, deactivated, and previewed.
- File validation works correctly.
- Audit events are recorded.

### Certificate Type Management

- Certificate types can be created, updated, activated, deactivated, reordered, and validated.
- Duplicate type codes are prevented.
- Audit events are recorded.

### Template Management

- JRXML templates can be uploaded, previewed, versioned, activated, and deactivated.
- Invalid templates cannot be activated.
- Version history is preserved.
- Audit events are recorded.

### Standards Library

- Standards can be created, updated, ordered, deactivated, and validated.
- Duplicate standards are prevented.
- Audit events are recorded.

### Signatory Management

- Signatory profiles can be created, updated, activated, deactivated, and linked to signature assets.
- Signature uploads are validated.
- Audit events are recorded.

### Accreditation Management

- Accreditation profiles can be created, updated, viewed, and deactivated.
- Validation and audit logging work correctly.

### Report Section Management

- Report sections can be enabled, disabled, reordered, and configured.
- Configuration changes are reflected in the report engine.
- Audit events are recorded.

### Dashboard Integration

- Dashboard accurately reflects configuration status across all administration modules.
- Recent administrative activity is displayed correctly.

### Regression

- Features 001, 002, and 003 continue to function without regression.
- Certificate CRUD, report generation, verification, archival, security, and UI workflows remain unaffected.

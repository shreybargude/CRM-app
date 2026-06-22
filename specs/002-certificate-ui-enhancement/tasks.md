# Tasks: Certificate UI Enhancement

## Phase 1 - Shared UI Foundation

- [ ] T001 Create shared Thymeleaf fragment structure for `header.html`, `sidebar.html`, `footer.html`, `layout.html`, `pagination.html`, and `validation-fragments.html` under `src/main/resources/templates/fragments/` and `src/main/resources/templates/layout/`
- [ ] T002 Add Bootstrap 5 and lightweight custom CSS/JS assets under `src/main/resources/static/css/` and `src/main/resources/static/js/` for consistent styling, spacing, and responsive behavior
- [ ] T003 Update the global certificate layout to include application branding, logged-in user display, logout action, and consistent sidebar navigation

## Phase 2 - Dashboard

- [ ] T004 Add a dashboard view and minimal read-only model wiring that reuses existing certificate counts and recent audit activity data without introducing new persistence tables
- [ ] T004A Create DashboardController and dashboard DTO/view model using existing services
- [ ] T005 Build dashboard cards for Total Certificates, Draft Certificates, Approved Certificates, PDF Generated Certificates, and Archived Certificates
- [ ] T006 Add a recent activity panel and quick-action tiles for Create Certificate, Search Certificates, and Generate Reports

## Phase 3 - Certificate List Page

- [ ] T007 Refactor the certificate list page into a professional responsive workspace with clear filter controls for certificate number, serial number, issue date, status, assigned value, and authorized signatory
- [ ] T008 Improve list rendering with status badges, responsive row actions, empty-state handling, and preserved search parameters across pagination and sorting
- [ ] T009 Add visually prominent actions for View, Edit, Generate PDF, Download PDF, Print PDF, and Verify Certificate without changing backend behavior

## Phase 4 - Create and Edit Screens

- [ ] T010 Rework the certificate create screen into sectioned panels for certificate information, measurement information, repeatability measurements, and signatory information
- [ ] T011 Add dynamic add/remove row behavior for repeatability measurements using client-side JavaScript only, while preserving existing server-side validation
- [ ] T012 Rework the certificate edit screen to reuse the create layout, preload existing values, and preserve entered data on validation failures
- [ ] T013 Add reusable field-level validation styling and inline error fragments so validation messages appear next to the correct inputs

## Phase 5 - Certificate View Screen

- [ ] T014 Refactor the certificate view page into a read-only summary experience with clear certificate summary cards, measurement panels, repeatability table, signatory section, and audit information
- [ ] T015 Add a fixed action area for Generate PDF, Download PDF, Print PDF, and Edit Certificate on the detail page

## Phase 6 - Polish and Accessibility

- [ ] T016 Apply responsive table behavior, badge colors, spacing improvements, and accessible form labels across all certificate-related pages
- [ ] T017 Add loading, empty-state, and no-results messaging that matches the new visual language
- [ ] T018 Verify header, sidebar, footer, and layout fragments render consistently on dashboard, list, create, edit, and view pages

## Phase 7 - Tests

- [ ] T019 Add or update MockMvc and view-rendering tests to confirm the new dashboard, fragments, and certificate pages render correctly
- [ ] T020 Add regression tests for preserved validation behavior, pagination link rendering, and dynamic create/edit form state handling
- [ ] T021 Verify all pages render using common layout fragments (header, sidebar, footer)

## Dependencies

- T001-T003 should land before the page refresh work.
- T004-T006 depend on the shared layout foundation and existing read-only certificate/audit data.
- T007-T015 can proceed after the foundation is in place.
- T019-T020 should run after the UI templates are updated.

## Notes

- This task set is intentionally UI-only.
- No new entities, repositories, tables, or business workflows should be added unless a minimal read-only hook is required for the dashboard activity feed.
- Existing backend behavior must remain unchanged.

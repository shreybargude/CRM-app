# Tasks: CRM Certificate Management System

## Phase 1 — Setup

- [ ] T001 [P] Create database migration for certificates, repeatability measurements, certificate_templates, certificate_files, and audit_events in src/main/resources/db/migration/V1__create_certificate_tables.sql
- [ ] T002 Add Maven dependencies to `pom.xml`: JasperReports, mysql-connector-java, spring-boot-starter-data-jpa, spring-boot-starter-thymeleaf (file: pom.xml)
- [ ] T003 [P] Add package scaffolding under `src/main/java/com/example/demo/certificate` (controller, dto, entity, repository, service, report, mapper, exception)
- [ ] T004 Create Thymeleaf templates directory `src/main/resources/templates/certificates` and reports directory `src/main/resources/reports` (file: create directories)

## Phase 2 — Foundational (blocking prerequisites)

- [ ] T005 Implement `Certificate` entity in `src/main/java/com/example/demo/certificate/entity/Certificate.java`
- [ ] T005A Implement `CertificateTemplate` entity in `src/main/java/com/example/demo/certificate/entity/CertificateTemplate.java`
- [ ] T005B Implement `CertificateFile entity` in `src/main/java/com/example/demo/certificate/entity/CertificateFile.java`
- [ ] T005C Implement `CertificateStatus` enum in `src/main/java/com/example/demo/certificate/entity/CertificateStatus.java`
- [ ] T006 Implement `RepeatabilityMeasurement` entity in `src/main/java/com/example/demo/certificate/entity/RepeatabilityMeasurement.java`
- [ ] T007 Implement `AuditEvent` entity in `src/main/java/com/example/demo/certificate/entity/AuditEvent.java`
- [ ] T008 Implement JPA repositories in `src/main/java/com/example/demo/certificate/repository/CertificateRepository.java` and `CertificateTemplateRepository.java` and `CertificateFileRepository.java` and `RepeatabilityMeasurementRepository.java` and `AuditEventRepository.java`
- [ ] T009 [P] Implement data mappers/DTOs for certificate create/edit responses in `src/main/java/com/example/demo/certificate/dto/` (files: create DTO classes)
- [ ] T010 Add basic service interfaces `CertificateService` and `ReportService` in `src/main/java/com/example/demo/certificate/service/` with method signatures for create, update, find, search, generatePdf, and downloadPdf
- [ ] T011 [P] Add validation annotations and exception handling classes under `src/main/java/com/example/demo/certificate/exception/` and update global error handling (file: exception classes)

## Phase 3 — User Story Phases

### US1 — Manage certificates (Priority: P1)

- [ ] T012 [US1] Implement `CertificateServiceImpl` in `src/main/java/com/example/demo/certificate/service/CertificateServiceImpl.java`
- [ ] T013 [US1] Implement controller endpoints for create, edit, view, list in `src/main/java/com/example/demo/certificate/controller/CertificateController.java`
- [ ] T014 [US1] Implement Thymeleaf views: `list.html`, `create.html`, `edit.html`, `view.html` in `src/main/resources/templates/certificates/` with forms and validation messages
- [ ] T015 [US1] Implement form-binding DTOs and server-side validation for required fields (file: DTOs and validation annotations)
- [ ] T016 [US1] Add unit tests for service and controller behaviors in `test/java/com/example/demo/certificate/` (JUnit 5)

### US2 — Search certificates (Priority: P2)

- [ ] T017 [US2] Implement search endpoint `GET /certificates/search` in `CertificateController` (file: controller)
- [ ] T018 [US2] Implement search repository methods (e.g., JPA `@Query` or Specification`) in `CertificateRepository.java` (file: repository)
- [ ] T019 [US2] Add search UI components and results rendering in `src/main/resources/templates/certificates/list.html` (file: list.html)
- [ ] T020 [US2] Add integration tests validating search scenarios in `test/java/com/example/demo/certificate/` (file: tests)

### US3 — PDF generation, download, print (Priority: P3)

- [ ] T021 [US3] Create JasperReports template `src/main/resources/reports/certificate-template.jrxml` following A4 layout (file: jrxml)
- [ ] T022 [US3] Implement `ReportService` to fill Jasper template and produce PDF stream in `src/main/java/com/example/demo/certificate/report/ReportServiceImpl.java`
- [ ] T023 [US3] Implement endpoints `GET /certificates/{id}/pdf`, `/pdf/download`, `/pdf/print` in `CertificateController` (file: controller)
- [ ] T024 [US3] Persist generated PDF files to `certificate_files` and implement download-by-id in `certificate_files` repository (file: repository & entity)
- [ ] T024A [US3] Store PDF version history in certificate_files table
- [ ] T025 [US3] Add end-to-end tests to validate PDF generation, download, and print flow with sample certificate data (file: tests)

## Final Phase — Polish & Cross-cutting concerns

- [X] T026 Implement audit logging: record create, update, generate/download/print PDF actions in `AuditEvent` (file: service and repository)
- [X] T027 [P] Add UI and API input validation tests and performance check for PDF generation under 5s (file: tests/perf)
- [X] T028 Add documentation and quickstart notes in `specs/001-crm-certificate-management/quickstart.md` and update README (file: docs)
- [X] T029 [P] Add migration to populate initial certificate templates (file: migration)
- [X] T030 Create sample data and demo script `specs/001-crm-certificate-management/quickstart.md` (file: quickstart)
- [X] T031 Implement certificate verification endpoint `GET /verify/{certificateNumber}`

## Dependencies

- US1 -> Foundational (Phase 2 tasks must complete before US1 feature-complete)
- US2 -> Foundational
- US3 -> Foundational & US1 (PDF generation uses certificate persistence)

## Parallel Execution Examples

- T001, T002, T003, T004 can be done in parallel by different engineers.
- T005-T011 (entities, repositories, DTOs) are parallelizable across entities (use [P] marker where safe).
- Frontend Thymeleaf views (T014) and Report template (T021) can be worked on concurrently once entity shapes are agreed.

## Independent Test Criteria (per story)

- US1: Create -> Edit -> View cycle completes without errors; validated using service + controller integration tests.
- US2: Search returns correct results for certificateNumber and serialNumber; validated with integration tests seeded with sample data.
- US3: Generated PDF opens in a PDF viewer, prints to A4 layout, and downloads; generation time < 5s for a standard certificate.

## Implementation Strategy

- MVP: Deliver US1 (create/edit/view) with persistence and basic validation first. Then add US2 (search) and finally US3 (PDF generation).
- Iterative delivery: merge small changes behind feature flags if needed; include integration tests for each phase.

## Task Counts & Notes

- Total tasks: 31
- Tasks per story: US1=5 (T012-T016), US2=4 (T017-T020), US3=5 (T021-T025)

---

Generated by `/speckit.tasks` from `specs/001-crm-certificate-management/spec.md` and `plan.md`.


## Post Implementation Audit

Date: 2026-06-22

Status: Implementation Complete

Audit Findings:
- Critical: Security layer missing
- Critical: Java version mismatch (17 vs 21)
- High: Search pagination done in memory
- High: Missing VIEW/SEARCH/VERIFY audit events

Action Items:
- Create follow-up enhancement tasks


## Post-Implementation Enhancements

- [ ] T032 Add Spring Security and role-based authorization
- [ ] T033 Add VIEW/SEARCH/VERIFY audit logging
- [ ] T034 Move search pagination/filtering to database layer
- [ ] T035 Add assignedValue and signatory search filters
- [ ] T036 Add /certificates/create endpoint alias
- [ ] T037 Review Java 17 vs Java 21 compatibility
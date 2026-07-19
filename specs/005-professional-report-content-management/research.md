# Research Notes: Professional Report Content Management & Dynamic Section Rendering

## Objective

Capture the design decisions required to replace the visible Report Sections summary table with governed content rendering while preserving the completed V2 report baseline.

## Questions To Resolve

1. Which content blocks should be exposed as reusable snippets across certificate types?
2. Which default/global content records should be seeded for the first implementation slice?
3. Which empty-state labels should be used for optional content that is intentionally omitted?

## Reuse Analysis

- **Spring Boot baseline**: Reuse the current application, security configuration, and MVC structure.
- **Persistence**: Prefer additive content tables or existing governance tables only when necessary.
- **UI**: Reuse the current Bootstrap 5 + Thymeleaf layout system.
- **Audit**: Reuse the existing audit event model and audit service.
- **Security**: Reuse the existing role-based access control model.
- **Reporting**: Reuse the V2 JRXML layout, technical specifications fragment, repeatability fragment, and verification/signatory/footer baseline.

## Decision Log

| Decision | Status | Notes |
| --- | --- | --- |
| Feature domain | Approved | Professional report content management and dynamic section rendering |
| Visual baseline | Approved | Use certificate-template-v2.jrxml as the customer-facing baseline |
| Report content governance | Approved | Content is governed by the administration module |
| Dynamic rendering pipeline | Approved | Resolve content before JasperReports rendering |
| Rich content model | Approved | Support a safe subset of text and list formatting |
| Section requirement classification | Approved | REQUIRED sections fail generation when missing; OPTIONAL sections are skipped; SYSTEM sections are rendered by dedicated engine renderers |
| Preview behavior | Approved | Production uses only active and effective content; preview may render draft, active, superseded, or historical versions without mutating state |
| Version resolution | Approved | Resolve by certificate type, report section, active status, effective date, and highest valid version; fail on ambiguous overlapping actives |
| Fallback strategy | Approved | Prefer certificate-type-specific content, then global/default content, then required/optional missing-content behavior |
| Content reuse scope | Approved | Support GLOBAL and CERTIFICATE_TYPE scopes without duplicating identical content unnecessarily |
| Safe rich content | Approved | Allow only paragraphs, line breaks, bold, italic, bullet lists, and numbered lists |
| Audit coverage | Approved | Record REPORT_CONTENT_CREATE, REPORT_CONTENT_UPDATE, REPORT_CONTENT_VIEW, REPORT_CONTENT_PREVIEW, REPORT_CONTENT_VERSION_CREATE, REPORT_CONTENT_ACTIVATE, REPORT_CONTENT_DEACTIVATE, REPORT_CONTENT_SUPERSEDE, and REPORT_CONTENT_HISTORY_VIEW events |
| Historical immutability | Approved | Archived PDFs must remain unchanged and future content changes must not alter archived certificates |
| Visible section summary table | Approved to remove | Replace with actual content rendering |
| Renderer selection strategy | Approved | Renderers are resolved through a registry rather than conditional logic so new render types can be added without modifying the composition pipeline. |

## Reuse Boundaries

- Reuse `Certificate`, `CertificateTemplate`, `CertificateFile`, `AuditEvent`, `OrganizationProfile`, `BrandingAsset`, `CertificateTypeDefinition`, `ReportSectionDefinition`, `SignatoryProfile`, and `WatermarkProfile` concepts where appropriate.
- Do not duplicate certificate issuance, archival, or verification workflows.
- Do not introduce arbitrary report-authoring or page-designer behavior.

## Open Questions

- Which content blocks should be exposed as reusable snippets across certificate types?
- Which default/global content records should be seeded for the first implementation slice?
- Which empty-state labels should be used for optional content that is intentionally omitted?

## Rendering Pipeline

Certificate  
↓  
Certificate Service  
↓  
Report Context Builder  
↓  
Report Content Resolver  
↓  
Section Composition Service  
↓  
Renderer Selection Service  
↓  
Renderer Registry  
↓  
Specific Renderer  
↓  
V2 Jasper Report  
↓  
PDF  
↓  
Archive  
↓  
Audit

JasperReports remains presentation-only and contains no business logic.

### Composition Algorithm

The report composition process follows these steps:

1. Load enabled report sections.
2. Resolve the applicable content version.
3. Apply certificate-type-specific overrides.
4. Fall back to global content where configured.
5. Apply required/optional rules.
6. Sort by display order.
7. Select the renderer for each section through the registry.
8. Render the composed report into the V2 certificate layout.
9. Generate and archive the PDF.
10. Record audit events.

## Historical Integrity

- Archived PDFs are immutable.
- Content changes affect only future report generation.
- Previously archived certificates must never be regenerated automatically because of later content changes.

## Research Outcome

Feature 005 is finalized around a versioned report-content model that is resolved by certificate type and report section, composed into the V2 report layout, and rendered through a controlled set of approved content types selected by the renderer registry. Production generation uses active and effective content only, preview can inspect draft and historical versions without mutating state, and archived PDFs remain immutable. The documentation now reflects the approved architecture and is ready for implementation.

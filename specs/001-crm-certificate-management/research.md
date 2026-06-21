# Research: CRM Certificate Management System

## Decision

Use the specified stack: Java 21, Spring Boot 3, MySQL, Thymeleaf, and JasperReports for PDF generation.

## Rationale

- JasperReports is the required PDF toolchain and is well suited for A4-ready, audit-friendly certificate output.
- Spring Boot 3 with Thymeleaf fits the current CRM application structure and keeps the feature aligned with the existing server-side rendered UI.
- MySQL is the chosen storage backend, providing reliable relational persistence for certificate data and audit logs.

## Alternatives Considered

- HTML-to-PDF rendering engines such as wkhtmltopdf or Chromium-based converters.
  - Rejected because the stack specifically calls out JasperReports and because report templates more easily guarantee a stable A4 print layout.
- Low-level PDF libraries such as iText or PDFBox.
  - Rejected because they require custom PDF assembly and reduce maintainability compared to JasperReports templates.
- Separate certificate microservice.
  - Rejected because the feature is a direct extension of the existing CRM app and should remain within the same application boundary for consistency and lower operational overhead.

## Implementation Approach

- Use Spring Data JPA for certificate persistence with strong uniqueness constraints on certificate number and serial number.
- Persist repeatability measurements in a child entity to support multiple measurement rows per certificate.
- Record audit events for create/edit/PDF actions so the feature is audit-friendly and traceable.
- Render UI pages with Thymeleaf and generate PDF output through JasperReports templates stored in `src/main/resources/reports/`.

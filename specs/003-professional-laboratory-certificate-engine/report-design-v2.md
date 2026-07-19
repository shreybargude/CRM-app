# Purpose

`certificate-template-v2.jrxml` is the current customer-facing laboratory certificate layout for Feature 003. It replaces the original system-oriented template with a cleaner, more professional presentation while preserving the existing report engine and runtime contract.

# Design Goals

- Professional accredited-laboratory appearance
- Clean A4 multi-page layout
- Customer-facing information only
- Removal of internal implementation metadata
- Reusable styling
- Dynamic branding
- Dynamic certificate identity
- Technical and repeatability tables
- QR verification
- Signatory and footer
- Backward compatibility

# Architecture Principles

- Presentation remains separate from business logic.
- V2 preserves the existing report runtime contract.
- JasperReports consumes parameters, data sources, and compiled subreports supplied by the service layer.
- Reusable fragments and shared styles are preferred over duplicated layout definitions.
- Customer-facing output must not expose internal paths or resolver metadata.
- Administration governs metadata; report rendering remains independent.
- Future certificate types should reuse the same report pipeline with type-specific metadata and content.

# Files and Responsibilities

- `certificate-template-v2.jrxml`: Main report layout, page structure, parameter wiring, background watermark, header, identity panel, narrative sections, technical content blocks, verification block, signatory block, and footer.
- `styles.jrtx`: Shared style template for headings, body text, table cells, metadata labels, metadata values, captions, and footer text.
- `technical-specifications-fragment.jrxml`: Technical specifications table fragment rendered from the technical specification data source.
- `repeatability-table-fragment.jrxml`: Repeatability measurements and statistical summary fragment rendered from the repeatability data source.
- `sections-fragment.jrxml`: Configured report-section summary fragment rendered from the sections data source.

# Current Layout

- Header with dynamic branding images and certificate title
- Certificate information panel with identity fields
- Purpose section
- Application section
- Measurement method section
- Certified value summary area
- Technical specifications section
- Report sections summary table, which is still visible and transitional
- Repeatability measurements section
- Verification block with QR code and verification URL
- Authorized signatory block
- Footer with organization information and page numbering
- Watermark rendered in the page background

# Preserved Runtime Contract

V2 preserves the existing runtime contract used by the report service:

- Existing report parameters
- Existing data sources
- Existing subreports
- Existing report endpoints
- Archival flow
- Verification flow
- Audit behavior
- Security behavior

# Customer-Facing Exclusions

The final customer certificate must not expose:

- JRXML paths
- Branding asset paths
- Template implementation metadata
- Debug report-section tables
- Internal resolver metadata

In the current V2 implementation, template and branding path metadata are passed through the report engine but are not rendered as visible customer text.

# Known Limitations

## Content

- Narrative paragraphs are not yet editable through administration.
- Rich text formatting is not yet supported.
- Bullet lists are not yet supported.
- Certificate-type-specific narrative content is not yet supported.

## Rendering

- Configured report sections are currently rendered as a summary rather than as fully composed report content.
- Coverage factor and confidence level require runtime data support.
- Certificate title is not yet fully metadata-driven.

## Presentation

- Final spacing, typography, and pagination require validation using production-sized datasets.
- Footer organization details are not yet completely metadata-driven.
- The customer-visible Report Sections summary table remains a transitional implementation and will be replaced by actual section content rendering in Feature 005.

# Feature 005 Handoff

Feature 005 will take over the presentation and content-model evolution for the certificate layout. It is expected to implement:

- Editable report content
- Certificate-type-specific narrative sections
- Rich text and bullet lists
- Dynamic section rendering
- Section render types
- Removal of the customer-visible Report Sections summary table
- Integration with the V2 certificate layout

## Feature 005 Constraints

Feature 005 must preserve:

- certificate-template-v2.jrxml as the presentation baseline
- existing report parameters
- existing ReportContext contract
- existing report endpoints
- report archival behavior
- verification workflow
- audit behavior
- security model
- existing technical specification renderer
- existing repeatability renderer

# Non-Goals

This document does not introduce new implementation work and does not redesign Features 001-004. It is a baseline description of the current repository state for the V2 report design.

# Future Vision

The long-term objective is to evolve the reporting engine into a metadata-driven certificate composition framework.

Future certificate types such as:

- HRBW
- HRC
- HV
- Brinell
- Tensile
- Impact

should reuse the same reporting engine while supplying different layouts, section configurations, branding, and narrative content.

The reporting engine should ultimately compose customer certificates dynamically from configurable report sections rather than relying on hardcoded layout content.

# Data Model: Professional CRM Certificate Generation

## Core Model

Feature 006 is a conceptual information model for manual professional certificate generation. It defines the data required to compose a customer-facing HRBW-style certificate without introducing new runtime entities, persistence schema, or API contracts.

The model separates three source domains:

- Certificate-specific data
- Governed reusable content
- Master data

The report is composed from these sources through the Report Context Builder before JasperReports rendering begins.

## Core Conceptual Entities

### Certificate

**Purpose**

Represents the certificate being created, previewed, and generated.

**Responsibilities**

- Holds the certificate identity and business data for one generated certificate.
- Owns the draft-to-preview-to-generated journey conceptually.
- Serves as the top-level aggregate for report generation.

**Attributes**

- certificate number
- serial number
- issue date
- certificate type
- scale
- status
- draft state
- version reference

**Relationships**

- owns one Certificate Identity
- owns one Certificate Material
- owns one Certificate Technical Data
- owns one or more Physical Specification rows
- owns one or more Testing Cycle rows
- owns one or more Repeatability Measurement rows
- owns one Certified Value summary
- references one Certificate Organization
- references one Certificate Signatory
- references one Certificate QR
- produces one Certificate Preview
- produces one Certificate Output
- contributes to one Report Context

**Lifecycle**

- Draft
- Preview
- Generated

**Consumers**

- Report Context Builder
- Preview renderer
- PDF generation pipeline
- Archive flow

**Dependencies**

- Organization master data
- Signatory master data
- Certificate type master data
- Standards master data
- Governed content

**Validation Considerations**

- certificate identity must be complete before generation
- issue date must be valid
- certificate number must be unique in the business context
- draft state must not mutate archived output

### Certificate Identity

**Purpose**

Represents the identity fields that make the certificate uniquely identifiable.

**Responsibilities**

- Captures header-level certificate identity data.
- Supports preview and final generation.

**Attributes**

- certificate number
- serial number
- issue date
- certificate type
- scale
- validity

**Relationships**

- belongs to one Certificate
- depends on Certificate Type master data

**Lifecycle**

- Drafted
- Reviewed
- Published in report

**Consumers**

- Report Context Builder
- Preview
- PDF generation

**Dependencies**

- manual form input
- certificate type master data

**Validation Considerations**

- certificate number required
- serial number required
- issue date required and valid
- certificate type must exist
- validity must be supported for the selected certificate context

### Certificate Material

**Purpose**

Represents the material-specific context of the certificate.

**Responsibilities**

- Captures the material description and physical form of the certified block or specimen.

**Attributes**

- material description
- manufacture date
- block dimensions
- RMP or manufacturer details

**Relationships**

- belongs to one Certificate
- may reference organization or manufacturer master data where available

**Lifecycle**

- Drafted
- Reviewed
- Published in report

**Consumers**

- Report Context Builder
- Rendered page 2 content

**Dependencies**

- manual form input
- optional master-data references

**Validation Considerations**

- material description required
- manufacture date must be valid when provided
- block dimensions required
- manufacturer details must be consistent with the selected certificate context

### Certificate Technical Data

**Purpose**

Represents governed technical narrative and metadata used in the certificate body.

**Responsibilities**

- Holds narrative and technical context that may be reused across certificates.
- Bridges manual data entry and governed wording.

**Attributes**

- purpose wording
- applications wording
- measurement method wording
- characterization wording
- traceability wording
- manufacturing wording
- instructions wording
- storage wording
- uncertainty wording
- uncertainty equation text

**Relationships**

- belongs to one Certificate
- references governed content where wording is reused

**Lifecycle**

- Drafted
- Reviewed
- Published in report

**Consumers**

- Report Context Builder
- Section Composition
- Renderers for narrative sections

**Dependencies**

- governed content
- certificate-specific values

**Validation Considerations**

- required governed text must be present for mandatory sections
- manual text must not override governed content ownership
- wording must remain HRBW-compatible

### Physical Specification

**Purpose**

Represents the repeated physical-specification rows rendered in the certificate table.

**Responsibilities**

- Stores the technical comparison rows required by the HRBW-style output.

**Attributes**

- parameter
- ASTM requirement
- ISO/IS requirement
- actual observed value
- sequence

**Relationships**

- belongs to one Certificate
- belongs to one Dynamic Table

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Report Context Builder
- Dynamic Table renderer

**Dependencies**

- manual certificate input
- governed standards references

**Validation Considerations**

- every row must contain all approved columns
- sequence must be deterministic
- values must be consistent with HRBW terminology

### Testing Cycle

**Purpose**

Represents the testing-cycle rows rendered in the certificate.

**Responsibilities**

- Captures test-cycle labels and tolerances used in the technical output.

**Attributes**

- test cycle
- tolerance
- sequence

**Relationships**

- belongs to one Certificate
- belongs to one Dynamic Table

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Report Context Builder
- Dynamic Table renderer

**Dependencies**

- manual certificate input

**Validation Considerations**

- test cycle required when table is present
- tolerance required when table is present
- sequence must be deterministic

### Repeatability Measurement

**Purpose**

Represents the repeatability rows required by the report.

**Responsibilities**

- Stores the location and Rockwell HRBW reading values used in the repeatability table.

**Attributes**

- location
- Rockwell HRBW reading
- sequence

**Relationships**

- belongs to one Certificate
- belongs to one Dynamic Table

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Report Context Builder
- Repeatability renderer

**Dependencies**

- manual measurement input

**Validation Considerations**

- location required
- Rockwell HRBW reading required
- sequence must be deterministic

### Certified Value

**Purpose**

Represents the summary values shown in the certificate closing section.

**Responsibilities**

- Holds the measured and displayed certificate outputs.

**Attributes**

- assigned value
- average
- range or repeatability
- uncertainty
- uncertainty display text

**Relationships**

- belongs to one Certificate
- derived from repeatability measurements and manual values

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Report Context Builder
- Certified value renderer

**Dependencies**

- repeatability measurement rows
- manual values

**Validation Considerations**

- numeric values must be valid
- derived values must remain consistent with source rows

### Certificate Instruction

**Purpose**

Represents instructions for use.

**Responsibilities**

- Stores governed or reusable instruction wording.

**Attributes**

- instruction wording

**Relationships**

- belongs to one Certificate
- references governed content where applicable

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Report Context Builder
- Narrative renderer

**Dependencies**

- governed reusable content

**Validation Considerations**

- required instruction wording must be present when the section is required

### Certificate Storage

**Purpose**

Represents storage guidance for the certificate.

**Responsibilities**

- Stores governed storage wording.

**Attributes**

- storage wording

**Relationships**

- belongs to one Certificate
- references governed content where applicable

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Report Context Builder
- Narrative renderer

**Dependencies**

- governed reusable content

**Validation Considerations**

- required storage wording must be present when the section is required

### Certificate Organization

**Purpose**

Represents the organization identity that appears in the report.

**Responsibilities**

- Reuses organization master data without duplicating it.

**Attributes**

- organization name
- address
- website
- email
- contacts
- accreditation body
- accreditation number

**Relationships**

- belongs to one Certificate
- references Organization master data

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Report Context Builder
- Footer renderer
- Organization block renderer

**Dependencies**

- organization master data

**Validation Considerations**

- organization profile must exist
- contact details must be consistent with master data

### Certificate Signatory

**Purpose**

Represents the signatory block shown in the certificate.

**Responsibilities**

- Reuses signatory master data for name, title, qualification, and signature presentation.

**Attributes**

- signatory name
- signatory title
- qualification
- approval status
- signature asset reference

**Relationships**

- belongs to one Certificate
- references Signatory master data

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Report Context Builder
- Signatory renderer

**Dependencies**

- signatory master data

**Validation Considerations**

- active or approved signatory data must be available
- signature asset may be optional if placeholder behavior is approved

### Certificate QR

**Purpose**

Represents the verification marker embedded in the report.

**Responsibilities**

- Links the generated certificate to the existing verification workflow.

**Attributes**

- verification URL
- rendered QR payload

**Relationships**

- belongs to one Certificate
- references existing verification workflow

**Lifecycle**

- Drafted
- Generated
- Archived with the PDF

**Consumers**

- QR renderer
- verification workflow

**Dependencies**

- existing verification endpoint or workflow

**Validation Considerations**

- QR payload must match the existing verification workflow
- QR must remain deterministic for the generated certificate

### Certificate Preview

**Purpose**

Represents the read-only preview view.

**Responsibilities**

- Lets the user inspect composed content before PDF generation.

**Attributes**

- preview timestamp
- preview state
- rendered preview content

**Relationships**

- derived from one Certificate
- consumes Report Context

**Lifecycle**

- Generated on demand
- Discarded after use

**Consumers**

- UI preview page
- UAT

**Dependencies**

- Report Context
- rendering pipeline

**Validation Considerations**

- preview must not mutate persisted content
- preview must match the final PDF content path

### Certificate Output

**Purpose**

Represents the final generated PDF artifact.

**Responsibilities**

- Stores the generated report output for delivery and archive.

**Attributes**

- file name
- file path
- generated at
- file version
- checksum or equivalent integrity indicator

**Relationships**

- belongs to one Certificate
- created from Report Context
- stored in archive

**Lifecycle**

- Generated
- Archived
- Immutable

**Consumers**

- Archive flow
- retrieval workflow

**Dependencies**

- preview or final render output
- archive workflow

**Validation Considerations**

- output must be immutable after archival
- stored file metadata must remain stable

### Report Context

**Purpose**

Represents the transient rendering context built immediately before JasperReports rendering.

**Responsibilities**

- Combines certificate-specific data, governed reusable content, and master data.
- Supplies presentation-ready data to the renderer pipeline.

**Attributes**

- certificate DTO reference
- resolved content
- resolved sections
- resolved tables
- resolved signatory data
- resolved organization data
- render hints

**Relationships**

- derived from one Certificate
- feeds Section Composition
- feeds Renderer Registry

**Lifecycle**

- Built
- Used for rendering
- Discarded after rendering

**Consumers**

- Section Composition
- Renderer Registry
- Jasper Template

**Dependencies**

- certificate-specific data
- governed reusable content
- master data references

**Validation Considerations**

- must be complete enough for the approved three-page report
- must not mutate persistence
- must remain deterministic for a given approved input set

### Governed Content

**Purpose**

Represents reusable approved wording managed through the report-content governance domain.

**Responsibilities**

- Provides controlled narrative text for repeatable sections.

**Attributes**

- content code
- content name
- content scope
- section requirement
- render type
- content version
- status
- effective dates

**Relationships**

- referenced by Report Context
- associated with certificate type and report section governance

**Lifecycle**

- Draft
- Review
- Approved
- Active
- Superseded
- Archived

**Consumers**

- Report Context Builder
- governed content resolution
- section composition

**Dependencies**

- report-content governance

**Validation Considerations**

- content must be approved before it can become active
- active content must remain immutable
- overlapping active validity must be rejected

### Master Data Reference

**Purpose**

Represents a pointer to authoritative master data used by the report.

**Responsibilities**

- References organization, branding, signatory, certificate type, and standards data.

**Attributes**

- reference type
- reference identifier
- active status
- display order where relevant

**Relationships**

- consumed by Report Context
- sourced from existing master data domains

**Lifecycle**

- Stable
- may evolve in source systems

**Consumers**

- Report Context Builder
- renderers

**Dependencies**

- existing master data domains

**Validation Considerations**

- referenced master data must exist and be active when required

### Dynamic Section

**Purpose**

Represents a logical section of the final report that can be rendered, suppressed, or reordered according to approved rules.

**Responsibilities**

- Organizes content into page sections.

**Attributes**

- section code
- section name
- optional flag
- requirement classification
- render type
- display order

**Relationships**

- belongs to Report Composition
- contains one or more Dynamic Tables or narrative blocks

**Lifecycle**

- Configured
- Resolved
- Rendered

**Consumers**

- Section Composition
- Renderer Registry

**Dependencies**

- report section governance
- governed content

**Validation Considerations**

- required sections must not be omitted when missing content is invalid
- optional sections may be suppressed
- system sections must use dedicated renderers

### Dynamic Table

**Purpose**

Represents a structured table rendered in the report.

**Responsibilities**

- Holds ordered rows and render-specific metadata.

**Attributes**

- table code
- table name
- row count
- display order
- render type

**Relationships**

- contains Physical Specification rows, Testing Cycle rows, Repeatability Measurement rows, or Certified Value data
- belongs to one Dynamic Section

**Lifecycle**

- Drafted
- Reviewed
- Rendered

**Consumers**

- Section Composition
- Table renderers

**Dependencies**

- manual input rows
- governed content where labels are shared

**Validation Considerations**

- row completeness
- deterministic ordering
- table-specific required columns

### Report Composition

**Purpose**

Represents the ordered combination of resolved sections that will become the final certificate.

**Responsibilities**

- Applies content selection rules and ordering.

**Attributes**

- resolved section list
- resolved renderer list
- ordering result
- missing section handling result

**Relationships**

- consumes Report Context
- produces Section Composition

**Lifecycle**

- Built
- Rendered
- Discarded

**Consumers**

- Renderer Registry
- Jasper Template

**Dependencies**

- Report Context
- governed content resolution
- dynamic section data

**Validation Considerations**

- deterministic ordering required
- required sections must be satisfied
- optional sections may be omitted

### Section Composition

**Purpose**

Represents the runtime process and result of arranging sections for rendering.

**Responsibilities**

- Resolves the final section order and renderer assignments.

**Attributes**

- section order
- renderer assignment
- resolved content blocks
- suppression outcome

**Relationships**

- consumes Report Composition
- feeds Renderer Registry

**Lifecycle**

- Built
- Rendered
- Discarded

**Consumers**

- Renderer Registry
- Jasper Template

**Dependencies**

- governed content resolution
- dynamic sections
- renderer registry

**Validation Considerations**

- no duplicate sections in the final output
- deterministic ordering
- required section failures must be explicit

## Relationships

### Cardinalities

- Certificate 1 -> 1 Certificate Identity
- Certificate 1 -> 1 Certificate Material
- Certificate 1 -> 1 Certificate Technical Data
- Certificate 1 -> many Physical Specification rows
- Certificate 1 -> many Testing Cycle rows
- Certificate 1 -> many Repeatability Measurement rows
- Certificate 1 -> 1 Certified Value
- Certificate 1 -> 1 Certificate Instruction
- Certificate 1 -> 1 Certificate Storage
- Certificate 1 -> 1 Certificate Organization
- Certificate 1 -> 1 Certificate Signatory
- Certificate 1 -> 1 Certificate QR
- Certificate 1 -> 1 Certificate Preview
- Certificate 1 -> 1 Certificate Output
- Certificate 1 -> 1 Report Context
- Report Context 1 -> many Dynamic Sections
- Dynamic Section 1 -> many Dynamic Tables
- Report Composition 1 -> many Dynamic Sections
- Section Composition 1 -> many Dynamic Sections
- Governed Content 1 -> many Dynamic Sections
- Master Data Reference 1 -> many Dynamic Sections or table references

### Ownership Boundaries

- Certificate owns the report request and all certificate-specific values.
- Report Context is transient and exists only for rendering.
- Governed Content is owned by the report-content governance domain.
- Master Data Reference is owned by the existing administration and master-data domains.
- Dynamic Section and Dynamic Table are composition concepts, not persisted business entities.
- Certificate Output is the immutable generated artifact.

## Report Context

The Report Context is the most important model in Feature 006.

It is composed from:

Certificate-specific data
+ 
Governed reusable content
+ 
Master data

-> Report Context

-> Renderer Registry

-> Jasper Template

### Responsibilities

- combine certificate-specific values, governed content, and master data
- prepare presentation-ready data for rendering
- avoid direct dependence on persistence entities
- preserve deterministic output for preview and PDF generation

### Stability Classification

- Report Context -> Transient
- Certificate -> Stable
- Governed Content -> Stable
- Draft State -> Evolving
- Preview -> Generated
- Certificate Output -> Generated

## Content Ownership Model

### Certificate-Specific Data

Owned by the manual certificate flow.

Examples:

- certificate number
- serial number
- issue date
- assigned value
- measurements
- repeatability values
- uncertainty value
- material description
- manufacture date
- block dimensions

### Governed Reusable Content

Owned by the report-content governance domain.

Examples:

- purpose
- applications
- measurement method
- traceability
- storage
- instructions
- other approved scientific wording

### Master Data

Owned by the completed administration and master-data domains.

Examples:

- organization
- branding
- signatory
- accreditation
- standards
- certificate type

### Why the Ownership Boundary Matters

- Certificate-specific data changes from certificate to certificate and must be entered manually.
- Governed reusable content should be authored once and reused to avoid wording drift.
- Master data must remain authoritative and reusable across certificates.
- Keeping ownership boundaries explicit supports future certificate types and prevents duplication.

## Dynamic Table Model

### Physical Specification

**Purpose**

Render technical comparison rows for the certificate body.

**Row Model**

- parameter
- ASTM requirement
- ISO/IS requirement
- actual observed value
- sequence

**Parent Relationship**

- belongs to one Certificate
- belongs to one Dynamic Table

**Ordering**

- sequence determines display order

**Rendering Considerations**

- rows should be stable and compact
- row data must fit the approved page flow

**Validation Rules**

- all approved columns are required
- sequence must be deterministic
- values must use HRBW-compatible terminology

**Future Extensibility**

- future certificate types can add new reference-driven comparison rows without redesigning the model

### Testing Cycle

**Purpose**

Render cycle-by-cycle technical tolerance rows.

**Row Model**

- test cycle
- tolerance
- sequence

**Parent Relationship**

- belongs to one Certificate
- belongs to one Dynamic Table

**Ordering**

- sequence determines display order

**Rendering Considerations**

- table must remain readable for multi-row input
- table should not break the approved page sequence

**Validation Rules**

- both columns are required when the table is used
- sequence must be deterministic

**Future Extensibility**

- additional cycle metadata can be added later through governed content or renderer extension

### Repeatability Measurement

**Purpose**

Render the repeatability measurement rows used by the certificate.

**Row Model**

- location
- Rockwell HRBW reading
- sequence

**Parent Relationship**

- belongs to one Certificate
- belongs to one Dynamic Table

**Ordering**

- sequence determines display order

**Rendering Considerations**

- values should remain compact and stable across multiple rows
- the renderer must preserve the approved terminology

**Validation Rules**

- location is required
- Rockwell HRBW reading is required
- sequence must be deterministic

**Future Extensibility**

- future report types can reuse the same row ordering pattern

### Certified Values

**Purpose**

Render the summary values shown in the closing section.

**Row Model**

- assigned value
- average
- range or repeatability
- uncertainty
- uncertainty display text

**Parent Relationship**

- belongs to one Certificate
- may derive values from repeatability rows

**Ordering**

- fixed summary ordering

**Rendering Considerations**

- values should be easy to scan
- summary rows should align with the approved page 3 structure

**Validation Rules**

- numeric values must be valid
- derived values must match the source rows when calculated

**Future Extensibility**

- future certificate types can add more closing metrics without changing the core aggregate

## Dynamic Section Model

The following sections are modeled conceptually for Feature 006:

| Section | Purpose | Content Source | Optional | Ordering | Dependencies |
| --- | --- | --- | --- | --- | --- |
| Identity | Identify the certificate | Certificate-specific data | No | First page | Certificate, master data |
| Purpose | Explain the purpose | Governed reusable content | No | First page | Governed content |
| Applications | Describe use cases | Governed reusable content | No | First page | Governed content |
| Measurement Method | Explain methodology | Governed reusable content | No | First page | Governed content |
| Characterization | Describe characterization | Governed reusable content or manual input | No | First page | Governed content, certificate data |
| Traceability | Show metrological chain | Governed reusable content | No | Second page | Standards, governed content |
| Manufacturing | Show manufacturing context | Certificate-specific data | No | Second page | Certificate material data |
| Technical Tables | Render structured tables | Certificate-specific rows | No | Second page and third page | Table rows, renderer registry |
| Instructions | Provide use instructions | Governed reusable content | No | Third page | Governed content |
| Storage | Provide storage guidance | Governed reusable content | No | Third page | Governed content |
| Organization | Show organization details | Master data | No | Third page | Organization profile |
| Signatory | Show signatory details | Master data | No | Third page | Signatory profile |
| Footer | Show disclaimer and page details | Master data and template content | No | Third page | Template, organization data |

## Aggregate Boundaries

### Certificate Aggregate

The Certificate is the conceptual aggregate root.

It owns:

- Certificate Identity
- Certificate Material
- Certificate Technical Data
- Physical Specification rows
- Testing Cycle rows
- Repeatability Measurement rows
- Certified Value
- Certificate Instruction
- Certificate Storage
- Certificate Organization
- Certificate Signatory
- Certificate QR
- Certificate Preview
- Certificate Output

### Report Composition Aggregate

The composition model is a transient aggregate built during rendering.

It owns:

- Report Context
- Report Composition
- Section Composition
- Dynamic Section
- Dynamic Table

### Boundary Rule

The report composition aggregate must not mutate persistence. It may read from the certificate aggregate and master data, but it must not become a second source of truth.

## Relationship Diagrams

### Certificate to Rendered Output

```text
Certificate
  -> Certificate Data
  -> Report Context
  -> Renderer Registry
  -> Jasper Template
  -> PDF
```

### Certificate to Dynamic Output

```text
Certificate
  -> Dynamic Sections
  -> Dynamic Tables
  -> Professional Report
```

### Information Flow

```text
Manual Form
  -> Certificate DTO
  -> Report Context
  -> Content Resolution
  -> Section Composition
  -> Rendering
  -> Preview
  -> PDF
  -> Archive
  -> Audit
```

## Validation Model

Conceptual validation rules include:

- required fields must be present
- table rows must be complete
- repeatability rows must be internally consistent
- certificate identity must be unique in the business context
- governed wording must be mandatory where a section is required
- organization profile must exist and be reusable
- signatory data must be available where required
- HRBW terminology must not be mixed with incompatible units or standards unless the governed source explicitly requires it
- the generated report must preserve deterministic ordering

These are conceptual validation concerns only. They do not define implementation rules.

## Extension Points

Feature 006 is designed so later features can extend the model without redesign.

### Excel Import

- Can populate Certificate-specific data and table rows
- Can reuse the same Report Context and rendering pipeline

### Bulk Generation

- Can reuse Certificate, Report Context, and archive behavior
- Can add batching without changing the conceptual model

### Lifecycle

- Can expand Draft and Generated state handling later
- Can add additional publication states if approved

### Workflow

- Can add review or approval states later without changing ownership boundaries

### Additional Certificate Types

- Can reuse the same master data and governed content model
- Can add new report content mappings and renderer selections

## Conceptual Metadata

| Concept | Owner | Purpose | Dependencies | Consumers | Lifecycle | Source of Truth |
| --- | --- | --- | --- | --- | --- | --- |
| Certificate | Manual certificate flow | Top-level certificate model | User input, master data, governed content | Report Context, preview, PDF | Draft -> Preview -> Generated | Manual workflow |
| Report Context | Rendering pipeline | Prepare render-ready data | Certificate-specific data, governed content, master data | Renderer Registry, Jasper Template | Transient | Built at runtime |
| Governed Content | Report-content governance | Provide reusable wording | Governance and versioning | Report Context, sections | Draft -> Review -> Approved -> Active -> Superseded -> Archived | Governance domain |
| Master Data Reference | Administration domains | Reuse authoritative data | Existing master data records | Report Context, renderers | Stable/Evolving | Administration domains |
| Dynamic Section | Composition pipeline | Control report layout | Governed content, certificate data | Section Composition, renderer selection | Configured -> Resolved -> Rendered | Composition pipeline |
| Dynamic Table | Composition pipeline | Render structured rows | Manual rows, content mapping | Table renderers | Drafted -> Reviewed -> Rendered | Certificate data |
| Certificate Output | Archive flow | Store generated PDF | Report Context, rendering | Archive, retrieval | Generated -> Archived | Archive flow |

## Design Constraints

- Do not redesign the renderer registry.
- Do not redesign the report engine.
- Do not redesign audit, archive, or security.
- Do not create duplicate master data for organization, signatory, branding, standards, or certificate type.
- Do not define SQL tables, JPA annotations, classes, DTOs, or API contracts.
- Prefer extension over replacement.
- Keep the model conceptual and implementation-independent.

## Confirmation

- No runtime entities are introduced.
- No persistence schema is defined.
- No implementation classes are defined.
- No API contracts are defined.
- The model remains conceptual and implementation-independent.


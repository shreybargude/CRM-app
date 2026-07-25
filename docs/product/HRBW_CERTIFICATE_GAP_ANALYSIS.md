# HRBW Certificate Gap Analysis

## 1. Executive Summary

This analysis compares the current V2 certificate baseline with the target HRBW reference certificate to define the minimum work needed for a manual-entry first release.

The target HRBW certificate is denser, more structured, and more content-rich than the current V2 baseline. It uses a multi-page professional layout, explicit scientific sections, repeatability and traceability content, and a stronger certificate-specific presentation. The current V2 baseline is already professional, but it still contains transitional elements such as the Report Sections summary table and does not yet reproduce the HRBW certificate page structure closely enough.

The minimum viable report objective is not ERP scope. It is to let a user manually enter the data required by the HRBW reference certificate and generate a professional PDF that closely matches the target. Manual form entry is sufficient for the first release because the first goal is faithful certificate reproduction, not high-volume automation.

Excel import, bulk generation, manufacturing workflow, inventory, and order management are deferred.

> Source evidence note: both supplied certificate PDFs were reviewed for this correction pass. The analysis treats the current generated certificate and the target HRBW certificate as three-page logical documents for comparison, with the page structure below reflecting the visible content sequence rather than pagination artifacts.

## 2. Source Certificate Summary

### Current Generated Certificate Baseline

The current generated certificate baseline is the approved V2 report design and template.

- Page count: 3
- Visual style: professional A4 laboratory certificate with branding, identity panel, narrative sections, technical sections, verification, signatory, watermark, and footer
- Report sections: certificate information, purpose, application, measurement method, certified value summary, technical specifications, report sections summary, repeatability, verification, signatory, footer
- Dynamic content: certificate identity, branding, accreditation, signatory, technical specifications, repeatability data, QR verification
- Tables: technical specifications table, repeatability table, report sections summary table
- Verification: QR block and verification URL are present
- Signatory: authorized signatory block is present
- Footer: organization information and page numbering are present
- Visible limitations: the Report Sections summary table is still transitional; narrative content is not yet fully editable; some footer metadata is not fully driven by business content

Primary evidence:

- `specs/003-professional-laboratory-certificate-engine/report-design-v2.md`
- `src/main/resources/reports/certificate-template-v2.jrxml`

### HRBW Reference Certificate

The target HRBW certificate is a three-page A4 document for the purposes of this analysis.

- Page count: 3
- Visual style: professional, dense, customer-facing laboratory certificate with stronger scientific structure and tighter content packing
- Section ordering: title and identity on page 1, repeatability and verification blocks in the middle, detailed summary and signatory/footer material on later pages
- Typography: bold title hierarchy, section lettering, compact body text, table-oriented technical content
- Tables: physical specification table, testing-cycle table, repeatability measurement table, certified-value summary, marking table
- Equations: uncertainty explanation and uncertainty equation are present as visible content
- Technical content: traceability, manufacturing information, environmental conditions, technical characteristics, measurement results, instructions for use, storage, packaging, general comments, standards, references
- Signatory and footer: authorized signatory block and footer details are present
- Visual density: higher than the current V2 baseline, with more content per page and less transitional framing
- Formatting conventions: heavy use of section labels, compact tables, and certificate-specific wording

Primary evidence:

- `sample-certificate-reference.pdf`

## 3. Target Certificate Page Breakdown

### Page 1

| Order | Section | Content Type | Layout Type | Data Source | Editable | Repeatable | Calculation Required |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | CERTIFICATE_TITLE | STATIC_TEXT | Header block | Program branding / template content | No | Yes | No |
| 2 | CERTIFICATE_IDENTITY | CERTIFICATE_FIELD | Identity panel | Manual certificate data | Yes | Yes | No |
| 3 | PURPOSE | EDITABLE_TEXT | Section block | Manual wording / reusable wording | Yes | Yes | No |
| 4 | APPLICATION | EDITABLE_TEXT | Section block | Manual wording / reusable wording | Yes | Yes | No |
| 5 | MEASUREMENT_METHOD | EDITABLE_TEXT | Section block | Manual wording / reusable wording | Yes | Yes | No |
| 6 | CHARACTERIZATION | EDITABLE_TEXT | Section block | Manual wording / reusable wording | Yes | Yes | No |
| 7 | UNCERTAINTY_MODEL | EQUATION | Equation block | Manual uncertainty inputs | Yes | Yes | Yes |

### Page 2

| Order | Section | Content Type | Layout Type | Data Source | Editable | Repeatable | Calculation Required |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | METROLOGICAL_TRACEABILITY | EDITABLE_TEXT | Narrative block | Manual wording / standards data | Yes | Yes | No |
| 2 | MANUFACTURING | EDITABLE_TEXT | Narrative block | Manual certificate data | Yes | Yes | No |
| 3 | PHYSICAL_SPECIFICATIONS | TABLE | Technical table | Manual dimensions / certificate data | Yes | Yes | Sometimes |
| 4 | TESTING_CYCLE | TABLE | Technical table | Manual test-cycle data | Yes | Yes | Sometimes |
| 5 | REPEATABILITY | TABLE | Measurement table | Manual repeatability rows | Yes | Yes | Yes |

### Page 3

| Order | Section | Content Type | Layout Type | Data Source | Editable | Repeatable | Calculation Required |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | AVERAGE_RANGE_UNCERTAINTY_ASSIGNED_VALUE | TABLE | Summary block | Manual summary data | Yes | Yes | Yes |
| 2 | INSTRUCTIONS_FOR_USE | EDITABLE_TEXT | Narrative block | Manual wording / reusable wording | Yes | Yes | No |
| 3 | MARKING | TABLE | Compliance table | Manual marking data | Yes | Yes | No |
| 4 | STORAGE | EDITABLE_TEXT | Narrative block | Manual wording / reusable wording | Yes | Yes | No |
| 5 | ORGANIZATION_DETAILS | STATIC_TEXT / CERTIFICATE_FIELD | Footer-style block | Organization master data | Partly | Yes | No |
| 6 | AUTHORIZED_SIGNATORY | SIGNATORY | Signature block | Signatory master data | Partly | Yes | No |
| 7 | DISCLAIMER | FOOTER | Footer block | Organization / template wording | Partly | Yes | No |

## 4. Visual Design Reverse Engineering

| Element | Target Appearance | Current Appearance | Required Change |
| --- | --- | --- | --- |
| Page size | A4 portrait, 595 x 842 | Current V2 baseline is A4-oriented and the target HRBW certificate is treated as a three-page logical document | Keep A4 portrait and align pagination to the reference layout |
| Margins | Moderate margins with dense usable area | V2 is professional but still transitional in spacing and section treatment | Tighten spacing without sacrificing readability |
| Header | Centered professional title with branding references | V2 already uses branding and a centered title | Keep the brand header but align title hierarchy to the HRBW reference |
| Title | Strong, customer-facing certificate title | V2 title is professional but less certificate-specific | Strengthen title wording and hierarchy to match HRBW |
| Font hierarchy | Bold headings, compact body text, clear section labels | V2 uses reusable styles but not all sections are as dense as HRBW | Refine typography for denser scientific content |
| Paragraph density | High information density with controlled spacing | V2 leaves more room for summary-style framing | Increase density and reduce transitional framing |
| Headings | Bold section labels with clear sectioning | V2 has professional headings | Preserve headings and align them to the target section order |
| Table borders | Thin, structured technical tables | V2 tables are present but simpler | Expand tables and refine grid behavior |
| Equation placement | Visible uncertainty explanation / equation area | V2 has limited equation-like presentation | Add visible equation presentation in the target sequence |
| Footer | Clean footer with organization and disclaimer content | V2 footer is present but still transitional | Make footer content fully customer-facing |
| Page numbering | Page numbering visible and aligned to footer | V2 has page numbering | Keep page numbering but match target placement more closely |
| Signature block | Positioned near the end of the certificate | V2 has a signatory block | Keep signatory position and expand supporting context |
| Organization block | Visible organization and accreditation details | V2 shows organization and branding content | Refine the organization block for target fidelity |

Close visual match means the rendered PDF should preserve the HRBW page order, information density, section hierarchy, and footer/signatory placement while allowing small spacing adjustments for maintainability and readability.

## 5. Section Inventory

| Section Code | Target Present | Current Present | Current Quality | Required Action |
| --- | --- | --- | --- | --- |
| CERTIFICATE_TITLE | Yes | Yes | Good | KEEP |
| CERTIFICATE_IDENTITY | Yes | Yes | Good | REUSE |
| PURPOSE | Yes | Yes | Good | REUSE |
| APPLICATION | Yes | Yes | Good | REUSE |
| MEASUREMENT_METHOD | Yes | Yes | Good | REUSE |
| CHARACTERIZATION | Yes | Partial | Fair | IMPROVE |
| UNCERTAINTY_MODEL | Yes | Partial | Fair | IMPROVE |
| METROLOGICAL_TRACEABILITY | Yes | Partial | Fair | IMPROVE |
| MANUFACTURING | Yes | No | Missing | ADD |
| PHYSICAL_SPECIFICATIONS | Yes | Partial | Fair | IMPROVE |
| TESTING_CYCLE | Yes | No | Missing | ADD |
| REPEATABILITY | Yes | Yes | Good | IMPROVE |
| CERTIFIED_VALUE_SUMMARY | Yes | Yes | Good | IMPROVE |
| INSTRUCTIONS_FOR_USE | Yes | No | Missing | ADD |
| MARKING | Yes | No | Missing | ADD |
| STORAGE | Yes | No | Missing | ADD |
| GENERAL_COMMENTS | Yes | Partial | Fair | IMPROVE |
| ORGANIZATION_DETAILS | Yes | Yes | Good | REUSE |
| AUTHORIZED_SIGNATORY | Yes | Yes | Good | REUSE |
| DISCLAIMER | Yes | Partial | Fair | IMPROVE |
| FOOTER | Yes | Yes | Good | IMPROVE |

## 6. Data Classification

| Data Item | Classification | Required in Manual Form | Existing Source | New Field Needed | Calculation |
| --- | --- | --- | --- | --- | --- |
| certificate number | Certificate-specific data | Yes | Certificate record | No | No |
| serial number | Certificate-specific data | Yes | Certificate record | No | No |
| issue date | Certificate-specific data | Yes | Certificate record | No | No |
| scale | Certificate-specific data | Yes | Certificate / CRM program | Yes if not present | No |
| assigned value | Certificate-specific data | Yes | Certificate record | No | Sometimes |
| uncertainty | Certificate-specific data | Yes | Certificate record | No | Sometimes |
| measurement rows | Certificate-specific data | Yes | Manual measurement input | Yes | Yes |
| dimensions | Certificate-specific data | Yes | Manual measurement input | Yes | Sometimes |
| testing-cycle values | Certificate-specific data | Yes | Manual test-cycle input | Yes | Sometimes |
| validity | Certificate-specific data | Yes | Certificate record | Yes if not present | No |
| signatory | Certificate-specific data | Yes | Signatory master data | No | No |
| HRBW title | Program-specific reusable data | Yes | Template / report wording | No | No |
| applicable standards | Program-specific reusable data | Yes | Standards master data | No | No |
| purpose wording | Program-specific reusable data | Yes | Content governance | No | No |
| measurement method wording | Program-specific reusable data | Yes | Content governance | No | No |
| traceability wording | Program-specific reusable data | Yes | Content governance | No | No |
| instruction wording | Program-specific reusable data | Yes | Content governance | No | No |
| organization name | Organization-wide data | Yes | Organization profile | No | No |
| address | Organization-wide data | Yes | Organization profile | No | No |
| contact details | Organization-wide data | Yes | Organization profile | No | No |
| accreditation details | Organization-wide data | Yes | Administration / organization | No | No |
| logo | Organization-wide data | Yes | Branding assets | No | No |
| disclaimer | Organization-wide data | Yes | Template / organization | Possibly | No |
| average | Derived data | Yes | Repeatability rows | No | Yes |
| range / repeatability | Derived data | Yes | Repeatability rows | No | Yes |
| formatted assigned value | Derived data | Yes | Manual entry + formatting | No | Yes |
| equation display | Derived data | Yes | Uncertainty inputs | No | Yes |
| page numbering | Derived data | No | Jasper page variables | No | No |

### Content Ownership

- Reusable scientific wording comes from governed program content.
- Certificate-specific values come from the manual form.
- Organization and signatory data reuse existing master data.

## 7. Manual Form Blueprint

### 1. Certificate Identity

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Certificate Number | TEXT | Yes | Manual entry | Yes | Must not be blank |
| Serial Number | TEXT | Yes | Manual entry | Yes | Must not be blank |
| Issue Date | DATE | Yes | Manual entry | Yes | Must be a valid date |
| Certificate Type | SELECT | Yes | Certificate type master data | Yes | Must exist |
| Scale | TEXT | Yes | Manual entry / CRM program data | Yes | Must be valid for the program |

### 2. CRM Program and Standards

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Program Title | TEXT | Yes | HRBW program data | Yes | Required |
| Applicable Standards | SELECT | Yes | Standards master data | Yes | At least one selection |
| Accreditation Reference | TEXT | Yes | Organization master data | Yes | Required |

### 3. Purpose and Application

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Purpose Wording | TEXTAREA | Yes | Content governance | Yes | Required |
| Application Wording | TEXTAREA | Yes | Content governance | Yes | Required |

### 4. Measurement Method

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Measurement Method Wording | TEXTAREA | Yes | Content governance | Yes | Required |
| Measurement Notes | TEXTAREA | No | Manual entry | Yes | Optional |

### 5. Characterization and Uncertainty

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Characterization Wording | TEXTAREA | Yes | Content governance | Yes | Required |
| Uncertainty Value | DECIMAL | Yes | Manual entry | Yes | Must be numeric |
| Uncertainty Explanation | TEXTAREA | Yes | Manual entry / content governance | Yes | Required |
| Uncertainty Equation Text | TEXT | Yes | Manual entry | Yes | Required |

### 6. Metrological Traceability

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Traceability Wording | TEXTAREA | Yes | Content governance | Yes | Required |

### 7. Manufacturing and Dimensions

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Material Description | TEXTAREA | Yes | Manual entry | Yes | Required |
| Manufacture Date | DATE | Yes | Manual entry | Yes | Must be a valid date |
| Validity | TEXT | Yes | Manual entry / certificate data | Yes | Required |
| Block Dimensions | TEXTAREA | Yes | Manual entry | Yes | Required |
| Physical Specification Rows | REPEATABLE_ROW | Yes | Manual entry | Yes | Row values required |
| RMP / Manufacturer Details | TEXTAREA | Yes | Manual entry / master data | Yes | Required |
| Manufacturing Description | TEXTAREA | No | Manual entry | Yes | Optional supporting text |
| Diameter | DECIMAL | Yes | Manual entry | Yes | Must be numeric |
| Thickness | DECIMAL | Yes | Manual entry | Yes | Must be numeric |

### 8. Testing Cycle

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Test Cycle Rows | REPEATABLE_ROW | Yes | Manual entry | Yes | Row values required |

### 9. Repeatability Measurements

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Repeatability Rows | REPEATABLE_ROW | Yes | Manual measurement entry | Yes | At least one row required |

### 10. Certified Value Summary

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Assigned Value | DECIMAL | Yes | Manual entry | Yes | Numeric |
| Average | DECIMAL | Yes | Derived or manual | Yes | Numeric |
| Range / Repeatability | DECIMAL | Yes | Derived or manual | Yes | Numeric |

### 11. Instructions and Storage

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Instructions for Use | TEXTAREA | Yes | Content governance | Yes | Required |
| Storage Instructions | TEXTAREA | Yes | Content governance | Yes | Required |
| General Comments | TEXTAREA | No | Manual entry | Yes | Optional |

### 12. Marking

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Marking Table Rows | REPEATABLE_ROW | Yes | Manual entry | Yes | Row values required |

### 13. Organization and Signatory

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Organization Name | TEXT | Yes | Organization master data | No | Must exist |
| Organization Address | TEXTAREA | Yes | Organization master data | No | Must exist |
| Organization Website | TEXT | No | Organization master data | No | Optional |
| Organization Email | TEXT | No | Organization master data | No | Optional |
| Organization Contacts | TEXTAREA | No | Organization master data | No | Optional |
| Accreditation Body | TEXT | No | Organization master data | No | Optional |
| Accreditation Number | TEXT | No | Organization master data | No | Optional |
| Signatory Name | TEXT | Yes | Signatory master data | No | Must exist |
| Signatory Title | TEXT | Yes | Signatory master data | No | Required |
| Signatory Qualification | TEXT | No | Signatory master data | No | Optional |

### 14. Preview and Generate

| Field | Type | Required | Default Source | Editable | Validation |
| --- | --- | --- | --- | --- | --- |
| Preview Action | BUTTON | Yes | N/A | N/A | Must render without errors |
| Generate Action | BUTTON | Yes | N/A | N/A | Must produce PDF |

## 8. Table Requirements

| Table | Columns | Fixed or Dynamic Rows | Source | Calculation | Required Renderer |
| --- | --- | --- | --- | --- | --- |
| Physical specification table | Parameter, ASTM requirement, ISO/IS requirement, actual observed value | Mostly fixed | Manual certificate data / standards master data | No or minimal | Table renderer |
| Testing-cycle table | Test cycle, tolerance | Dynamic | Manual certificate data | Sometimes | Table renderer |
| Repeatability measurement table | Location, Rockwell HRBW reading | Dynamic | Manual measurement rows | Yes | Repeatability renderer |
| Certified-value summary | Assigned value, average, range, uncertainty | Fixed summary block | Manual form and derived values | Yes | Summary renderer |
| Marking table | Marking item, requirement, value | Dynamic or semi-fixed | Manual certificate data | No | Table renderer |

The existing renderer architecture can support these tables, but Feature 006 should prefer renderer extension over embedding table logic directly in JRXML.

## 9. Calculation Requirements

| Calculation | Inputs | Formula | Output | MVP Handling |
| --- | --- | --- | --- | --- |
| Average | Repeatability readings | Sum of readings divided by count | Average value | AUTOMATIC or MANUAL_ENTRY |
| Range / Repeatability | Repeatability readings | Max minus min or equivalent repeatability measure | Range / repeatability output | AUTOMATIC or MANUAL_ENTRY |
| Assigned value display | Manual assigned value | Formatting only | Formatted assigned value | DISPLAY_ONLY |
| Uncertainty display | Manual uncertainty input | Formatting only | Uncertainty text | MANUAL_ENTRY |
| Combined uncertainty equation | Manual inputs or governed values | Presentation only if required for MVP | Equation display | DISPLAY_ONLY |

For the first release, manual entry is acceptable when automatic scientific calculation is not required to reproduce the target certificate accurately.

## 10. Current-to-Target Gap Matrix

| Area | Current Implementation | Target Requirement | Gap | Priority | Recommended Action |
| --- | --- | --- | --- | --- | --- |
| Certificate title | Professional V2 title exists, but not yet fully aligned to HRBW structure | HRBW-style title and certificate identity | Title hierarchy and exact wording differ | HIGH | Refine title and identity layout |
| Page layout | Professional V2 baseline with transitional summary content | 3-page HRBW-style logical structure with denser content | Page structure and pagination differ | HIGH | Reflow certificate pages |
| Typography | Good professional style, but simpler than target | Dense scientific certificate typography | Typography needs refinement | MEDIUM | Adjust hierarchy and spacing |
| Section lettering | Present in V2 summary sections | Target uses clearer section ordering and labels | Section labels need alignment | MEDIUM | Standardize headings |
| Scientific wording | Partially present | More explicit HRBW wording | Missing target phrasing | HIGH | Replace wording with governed content |
| Physical-specification table | Basic technical specs table | Expanded physical-specification table | Missing columns and structure | HIGH | Expand table content |
| Testing-cycle table | Not fully represented | Explicit testing-cycle table | Missing | HIGH | Add manual-entry table support |
| Repeatability table | Present in V2 | More structured target repeatability table | Layout and content differ | HIGH | Reshape repeatability renderer |
| Uncertainty equation | Limited presentation | Visible uncertainty explanation/equation | Missing or incomplete | HIGH | Add presentation support |
| Traceability | Present but simpler | Stronger traceability section | Needs target wording and placement | HIGH | Improve traceability content |
| Manufacturing | Not a dedicated target-style content block | Manufacturing information section | Missing section | MEDIUM | Add manual-entry content block |
| Marking | Not present as target table | Marking table | Missing | MEDIUM | Add marking table support |
| Storage | Minimal generic footer-style text | Explicit storage guidance | Missing target section | MEDIUM | Add storage wording block |
| Signatory | Present | Present with target formatting | Formatting differs | MEDIUM | Refine signatory block |
| Footer | Present | Cleaner target footer and disclaimer | Footer content and spacing differ | MEDIUM | Refine footer and disclaimer |
| Page count | Current V2 baseline and HRBW reference are both treated as three-page logical documents | HRBW reference follows a three-page logical structure for content comparison | Page structure and pagination must be normalized to the same logical count | HIGH | Validate pagination against target |
| Unwanted sections | Transitional report sections summary remains in V2 | No visible transitional summary table | Transitional content persists | HIGH | Remove the transitional summary from the customer view |
| Duplicated content | Summary table repeats section content | Target uses direct section presentation | Redundant presentation remains | HIGH | Remove duplicated summary presentation |
| Placeholder/default text | V2 fallback wording still visible in some areas | No generic fallback business content | Business-facing text needs cleanup | HIGH | Replace fallback wording with governed content |
| Report-content fallback behavior | Governed but transitional | Direct target rendering from manual form entry | Not yet aligned to manual-entry target | MEDIUM | Rework content source mapping |
| Measurement-domain consistency | HRBW scope is currently blended with non-HRBW measurement terminology in the reverse-engineered analysis | HRBW-compatible units, standards, fields, and terminology only | HRBW must not be combined with Vickers diagonal fields, HV units, ISO 6507, or ASTM E384 unless explicitly appropriate | BLOCKER | Reconcile Feature 006 content model to HRBW-only terminology |

## 11. Content Quality Findings

Objective issues visible in the current V2 baseline include:

- the customer-visible Report Sections summary table is still transitional;
- some content is still generic or fallback-like rather than target-specific;
- the current baseline does not yet reproduce the HRBW page structure closely enough;
- the target certificate contains explicit manufacturing, marking, storage, and equation content that is not yet fully represented in the current baseline;
- the target reference uses denser page composition than the current baseline.

## 11A. Blockers

| Blocker | Impact | Feature 006 Requirement |
| --- | --- | --- |
| Measurement-domain inconsistency | HRBW content must not be mixed with Vickers diagonal fields, HV units, ISO 6507, or ASTM E384 unless that combination is explicitly appropriate for the governed HRBW source content. | Feature 006 must use HRBW-compatible units, standards, fields, and terminology. |

## 12. MVP Scope for Feature 006

Feature 006 should include:

- manual certificate form;
- all data required by the target HRBW certificate;
- editable reusable wording;
- HRBW-style professional Jasper template;
- target section order;
- required dynamic tables;
- preview;
- PDF generation;
- existing archive, audit, QR, and signatory reuse where applicable.

Feature 006 should not include:

- Excel import;
- bulk generation;
- ZIP download;
- manufacturing workflow;
- inventory;
- orders;
- customer portal;
- automatic scientific uncertainty engine;
- complex approval workflow unless already supported.

## 13. Reuse Analysis

| Existing Component | Reuse | Extension Needed | Replacement Needed |
| --- | --- | --- | --- |
| Certificate entity and workflow | Yes | Yes | No |
| Organization profile | Yes | Yes | No |
| Certificate type | Yes | Yes | No |
| Standards | Yes | Yes | No |
| Report section definitions | Yes | Yes | No |
| Report-content governance | Yes | Yes | No |
| Content resolution | Yes | Yes | No |
| Section composition | Yes | Yes | No |
| Renderer registry | Yes | Yes | No |
| Renderer selection | Yes | Yes | No |
| Jasper V2 baseline | Yes | Yes | No |
| QR verification | Yes | Minimal | No |
| Signatory | Yes | Minimal | No |
| Archive | Yes | No | No |
| Audit | Yes | No | No |

Prefer extension over replacement for every reusable component.

## 14. Proposed Feature 006 Boundaries

Feature 006 owns:

- the professional HRBW report model;
- the required manual form fields;
- the target-specific tables;
- report layout evolution for the HRBW certificate;
- binding target data to the V2 report pipeline.

Feature 006 does not own:

- bulk import;
- batch generation;
- ERP modules;
- laboratory workflow automation;
- inventory;
- sales.

## 15. Acceptance Baseline

### Measurable criteria

- Generated PDF uses the same three-page logical structure as the target where content volume permits.
- All target sections are represented.
- Section order matches the target.
- All target tables are rendered.
- No placeholder text remains.
- No irrelevant sections remain.
- Report content is readable and professionally aligned.
- A user can create the certificate using manual form entry.
- Wording can be maintained through existing content governance where applicable.
- Preview and downloaded PDF show the same content.
- Existing archive, verification, and audit behavior remain functional.

### Visual acceptance checklist

- [ ] Title matches HRBW-style hierarchy
- [ ] Identity and accreditation references are visible and correctly placed
- [ ] Purpose, application, and measurement method sections are present
- [ ] Physical specifications and testing-cycle tables render cleanly
- [ ] Repeatability table renders cleanly
- [ ] Uncertainty explanation/equation is visible
- [ ] Signatory block is present and correctly positioned
- [ ] Footer/disclaimer is clean and professional
- [ ] No transitional report-section summary table is visible

## 16. Deferred Roadmap

### Feature 007

- Excel import;
- bulk generation;
- batch validation;
- ZIP download.

### Later features

- lifecycle;
- approvals;
- manufacturing;
- characterization;
- stability;
- homogeneity;
- inventory;
- orders.

## 17. Final Recommendation

READY FOR FEATURE 006 SPECIFICATION

Reason: the current generated certificate and target HRBW certificate are both captured as three-page logical documents in this analysis, the target page structure and target-supported form fields are now corrected, and the remaining work stays within the approved Feature 006 boundaries.

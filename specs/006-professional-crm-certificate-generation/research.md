# Research: Professional CRM Certificate Generation

## Objective

Capture the technical reasoning behind Feature 006 so the implementation can extend the approved platform without redesigning completed features or expanding the MVP scope.

This document is a research record, not a specification, plan, or task list.

## Research Scope

Feature 006 is constrained by:

- `specs/006-professional-crm-certificate-generation/spec.md`
- `specs/006-professional-crm-certificate-generation/plan.md`
- `docs/product/PRODUCT_VISION.md`
- `docs/product/ENGINEERING_ROADMAP.md`
- `docs/product/BUSINESS_CAPABILITY_ROADMAP.md`
- `docs/product/HRBW_CERTIFICATE_GAP_ANALYSIS.md`

Completed Features 001-005 and D001 remain implementation constraints.

## Questions To Resolve

1. How should Feature 006 reuse the existing architecture instead of replacing it?
2. Why is a dedicated Report Context Builder the right abstraction between manual entry and JasperReports?
3. Should the HRBW report replace, fork, or extend the V2 Jasper template?
4. What guided entry model best supports manual certificate creation?
5. How should dynamic tables be rendered without hardcoding layout logic into JRXML?
6. How should governed wording, certificate-specific data, and master data be separated?
7. What preview strategy best guarantees preview and PDF consistency?
8. What draft strategy best supports incomplete work without introducing approval workflow?
9. What does professional equivalence mean for this feature?
10. How does Feature 006 support future features without redesign?

## Architecture Reuse Strategy

Feature 006 should extend the completed platform rather than replace it. The existing stack already provides the required application shell, security, audit, archive, master data, and reporting foundation. Reuse reduces risk, preserves compatibility, and keeps the MVP focused on professional output rather than infrastructure changes.

| Component | Current Capability | Alternative | Decision | Rationale | Trade-offs | Future Impact |
| --- | --- | --- | --- | --- | --- | --- |
| Spring Boot baseline | Existing server-rendered Java application | Replace with a new app or service | Reuse | The current application already hosts the certificate domain, UI, and security model. | Less freedom to redesign the stack. | Future features inherit a stable baseline. |
| Security | Existing role-based security model | New authentication or authorization model | Reuse | Feature 006 must respect the approved access model and preserve existing login flows. | Security rules must stay aligned with prior features. | Later features can reuse the same control model. |
| Audit | Existing audit workflow | Feature-specific audit system | Reuse | Certificate preview, generation, and content use should remain traceable through the same audit path. | Audit events must be carefully scoped. | Future certificate features can share the same traceability model. |
| Archive | Existing PDF archival flow | New archive subsystem | Reuse | Archived PDFs must remain immutable and aligned with the current certificate file workflow. | Archive integration must be preserved carefully. | Later versions can extend versioning without changing the base flow. |
| Report-content governance | Feature 005 content model and renderer pipeline | Hardcode content in JRXML | Reuse | Governed wording must remain separated from report presentation. | More orchestration layers to manage. | Future certificate types can reuse the content governance model. |
| Renderer registry | Feature 005 renderer selection model | Conditional JRXML rendering | Reuse | Renderer lookup through a registry keeps the pipeline extensible and testable. | Additional registry mapping maintenance. | New render types can be added without breaking the pipeline. |
| Jasper V2 baseline | Approved professional V2 template | Replace with a new report engine | Reuse and extend | V2 is already the customer-facing visual baseline and must remain the starting point. | Template tuning may be incremental rather than wholesale. | Future layout work builds on the same certificate baseline. |
| Organization master data | Existing organization profile | Duplicate organization data in the form | Reuse | Organization identity, contacts, and accreditation details should come from master data. | Form design must reference existing values. | New features can continue to reuse the same profile. |
| Signatory master data | Existing signatory profile | Duplicate signatory records | Reuse | Signatory data should remain authoritative in master data. | Preview and generation must resolve reusable data cleanly. | Future certificates can use the same signatory records. |

### Reuse Boundary

- Reuse certificate issuance, archival, verification, and audit behavior.
- Reuse organization, branding, certificate type, standards, and signatory master data.
- Reuse report-content governance and the renderer registry.
- Do not duplicate existing certificate, archive, or administration workflows.
- Do not introduce a separate reporting subsystem.

## Report Context Builder

The Report Context Builder is the cleanest separation between persistence and rendering.

### Alternatives Considered

- Manual Form -> Jasper
  - Rejected because it couples the UI and persistence model directly to JasperReports.
- Manual Form -> Service -> Jasper
  - Better than direct binding, but still mixes transformation and presentation concerns.
- Manual Form -> DTO -> Report Context -> Jasper
  - Selected because it adds a dedicated translation layer and keeps JasperReports presentation-only.

### Decision

Use:

Manual Form -> Certificate DTO -> Report Context Builder -> Report Content Resolution -> Section Composition -> Renderer Selection -> Renderer Registry -> Jasper Template -> Preview -> PDF -> Archive -> Audit

### Rationale

- The Certificate DTO isolates form submission from persistence details.
- The Report Context Builder combines certificate-specific data, governed reusable content, and master data before rendering begins.
- JasperReports should consume presentation-ready context, not JPA entities.
- The builder keeps rendering deterministic and independently testable.

### Trade-offs

- Adds an additional service layer.
- Requires careful mapping of form fields to report-ready context objects.
- Improves testability, separation of concerns, and future extensibility.

### Future Impact

- Future certificate types can reuse the same context assembly pattern.
- New render types can be added without changing the form-persistence boundary.
- Future preview and comparison tooling can operate on the same report context.

## JasperReports Strategy

The HRBW report should extend the existing V2 template rather than replace it.

### Alternatives Considered

- Replace
  - Rejected because it would discard the approved V2 baseline and increase regression risk.
- Fork
  - Viable but higher maintenance because it can drift from the original baseline quickly.
- Extend
  - Selected because it preserves the approved baseline and limits disruption.

### Decision

Extend the V2 Jasper template and preserve the approved customer-facing baseline.

### Rationale

- V2 already provides the established report engine and customer-facing styling baseline.
- Extending V2 minimizes regression risk for Features 001-005.
- The approved HRBW gap analysis indicates targeted layout evolution, not a report-engine replacement.

### Trade-offs

- Some transitional content must be carefully removed or replaced.
- Template tuning may require more incremental work.
- The payoff is lower risk and better backward compatibility.

### Future Impact

- Future layouts can evolve by extending the same baseline.
- Feature 007 and later work can preserve the same report engine and archive flow.

## Guided Manual Entry

The guided workflow should be implemented as a wizard-style flow rather than a single oversized form or a tab-only interface.

### Alternatives Considered

- Wizard
  - Selected.
- Single large form
  - Rejected because it increases cognitive load and makes validation harder to manage.
- Tabbed interface
  - Rejected because it can obscure required sequencing and completion state.

### Decision

Use a guided multi-step flow with explicit section progression.

### Rationale

- The approved specification groups fields into logical steps.
- A wizard supports validation at the point of entry.
- It helps users understand progress through identity, content, technical, review, preview, and generate stages.

### Trade-offs

- Requires state management across steps.
- Adds orchestration logic for validation and draft handling.
- Improves usability and data completeness for complex certificates.

### Future Impact

- Additional certificate types can reuse the guided flow pattern.
- Future features can add or reorder steps without changing the underlying architecture.

## Dynamic Tables

The physical-specification, testing-cycle, repeatability, and certified-value tables should be rendered through composition and renderer selection rather than hardcoded JRXML tables.

### Alternatives Considered

- Hardcoded JRXML tables
  - Rejected because they are harder to extend and duplicate layout logic.
- Renderer-based composition
  - Selected because it fits the approved renderer registry architecture.
- Dynamic section rendering
  - Complementary to renderer-based composition and required for the content pipeline.

### Decision

Use renderer-based composition driven by approved report content and render types.

### Rationale

- Tables must remain deterministic but flexible enough for future certificate types.
- Renderer-based composition keeps table logic out of the JRXML layout.
- The report-content and renderer architecture already supports this pattern.

### Trade-offs

- More abstraction than simple JRXML tables.
- Requires reliable mapping between content blocks and renderer types.
- Better long-term maintainability and future extensibility.

### Future Impact

- Future table types can be added through renderer extension.
- More certificate types can reuse the same composition model.

## Governed Content

Feature 006 should clearly separate three content sources:

- Certificate-specific data
- Governed reusable content
- Master data

### Why This Separation Matters

- Certificate-specific data changes per issue and belongs in the manual form.
- Governed reusable wording should not be retyped or rewritten for every certificate.
- Master data such as organization, branding, signatory, standards, and certificate type should remain authoritative in their existing domain.

### Decision

Compose the final report from all three sources, with the Report Context Builder merging them before rendering.

### Trade-offs

- Requires disciplined ownership boundaries.
- Reduces duplication and content drift.
- Supports future certificate types and future content governance work.

### Future Impact

- Later features can introduce new governed content without changing certificate entry flows.
- Manual users are protected from unnecessary repetition and content drift.

## Preview Strategy

Use a shared rendering pipeline for preview and PDF generation.

### Alternatives Considered

- Generate PDF only
  - Rejected because users need a controlled review step.
- HTML preview + PDF
  - Rejected because it risks divergence between preview and final output.
- Shared rendering pipeline
  - Selected because it keeps preview and PDF consistent.

### Decision

Preview should use the same composed content and rendering decisions as the final PDF.

### Rationale

- Consistency between preview and PDF is essential for approval confidence.
- A shared pipeline reduces the chance of preview-only bugs.
- Preview remains read-only and does not mutate production state.

### Trade-offs

- Slightly more complex orchestration.
- Stronger consistency and lower mismatch risk.

### Future Impact

- Future visual comparison tooling can reuse the same preview path.
- PDF output remains aligned with what the user reviewed.

## Draft Strategy

Draft support should be available as an implementation capability, not a business workflow expansion.

### Alternatives Considered

- No draft support
  - Rejected because users may not complete certificates in a single session.
- Manual save draft
  - Viable.
- Autosave draft
  - Selected as the preferred implementation optimization.

### Decision

Support draft-capable saves, with autosave as an implementation recommendation.

### Rationale

- Draft support protects user effort during long manual entry sessions.
- It fits the guided workflow and does not require approval workflow changes.
- Autosave reduces data loss risk and improves usability.

### Trade-offs

- Requires clear state handling.
- Must not be mistaken for approval or publication logic.
- Improves user experience and reduces incomplete work loss.

### Future Impact

- Later features can reuse draft handling for longer workflows.
- The MVP remains focused on manual creation, not lifecycle management.

## Professional Equivalence

Professional equivalence is defined objectively by:

- logical section ordering
- equivalent information architecture
- equivalent table structures
- equivalent typography hierarchy
- equivalent page flow
- equivalent scientific wording
- equivalent signatory placement
- equivalent footer concept

Pixel-perfect cloning is not the objective because the approved baseline is a professional equivalence target, not a visual replica. The implementation should match the structure and professionalism of the HRBW reference while allowing maintainable spacing and layout adjustments.

### Decision

Use professional equivalence as the acceptance standard.

### Trade-offs

- Allows maintainable implementation choices.
- Avoids unnecessary pixel-level rigidity.
- Still requires careful visual validation.

### Future Impact

- Future certificates can be judged against the same objective standard.
- Layout changes remain governed by business equivalence rather than exact pixel matching.

## Future Compatibility

Feature 006 should establish a certificate-generation architecture that future features can extend without redesign.

### Feature 007

- Excel import
- Bulk generation
- Batch validation
- ZIP download

### Feature 008

- Lifecycle enhancements
- Additional review or approval steps if later approved

### Feature 009

- Workflow expansion
- Manufacturing or related operational workflows if later introduced

### How the Architecture Supports This

- manual form inputs are separated from report rendering
- report content is governed and versioned
- renderer selection is registry-based
- master data is reused rather than duplicated
- archive and audit remain stable
- the V2 baseline remains the customer-facing foundation

## Render Pipeline

The conceptual runtime pipeline is:

Manual Form -> Certificate DTO -> Report Context Builder -> Governed Content Resolution -> Section Composition -> Renderer Registry -> Jasper Template -> Preview -> PDF -> Archive -> Audit

### Stage Responsibilities

- Manual Form: collect the certificate inputs.
- Certificate DTO: carry form data in a structured object.
- Report Context Builder: assemble certificate-specific data, governed content, and master data.
- Governed Content Resolution: resolve approved wording and reusable content.
- Section Composition: order and suppress sections deterministically.
- Renderer Registry: select the correct renderer for each content block.
- Jasper Template: render presentation only.
- Preview: show the composed output before PDF generation.
- PDF: generate the final document.
- Archive: store the immutable output.
- Audit: record the relevant actions.

## Decision Matrix

| Decision | Alternatives | Selected | Reason | Trade-offs |
| --- | --- | --- | --- | --- |
| Architecture reuse | Replace, fork, extend | Extend | Lowest regression risk and best compatibility with completed features | More incremental work |
| Report Context Builder | Direct mapping, service-only, DTO plus context | DTO plus context | Best separation of concerns and testability | Adds an abstraction layer |
| JasperReports strategy | Replace, fork, extend | Extend | Preserves the approved V2 baseline | Requires careful incremental layout changes |
| Guided entry model | Wizard, large form, tabs | Wizard | Best for usability and validation across complex certificate data | Requires step state handling |
| Dynamic tables | Hardcoded JRXML, renderer composition, dynamic sections | Renderer composition | Fits the approved renderer registry architecture | Requires careful renderer mapping |
| Governed content ownership | Manual rewrite, mixed ownership, separated ownership | Separated ownership | Prevents duplication and content drift | Requires strict boundary definitions |
| Preview strategy | PDF only, HTML preview, shared pipeline | Shared pipeline | Keeps preview and PDF consistent | Slightly more orchestration |
| Draft support | None, manual save, autosave | Autosave-capable draft support | Protects user work without changing business scope | Needs clear state semantics |
| Professional equivalence | Pixel-perfect, loose approximation, objective equivalence | Objective equivalence | Clear acceptance standard without unnecessary rigidity | Requires disciplined visual review |

## Risks

- Large Jasper templates may become difficult to maintain.
- Dynamic pagination may create page-break regressions.
- Renderer complexity may increase as more content types are added.
- Governed wording ownership could become ambiguous if boundaries are not enforced.
- Preview consistency may drift if preview and PDF paths diverge.
- Report evolution could accidentally reintroduce transitional sections.
- Large repeatability datasets may stretch page flow and table layout.

## Open Questions

Only genuine implementation questions remain:

1. What is the most maintainable internal stepper or accordion arrangement for the guided workflow in the existing UI stack?
2. What is the best draft persistence mechanism if the current certificate flow does not already support incomplete saves?
3. Which shared helper utilities are needed for consistent table rendering across supported report block types?
4. What visual comparison method should be used during acceptance review to compare the rendered output with the HRBW reference?

These questions do not change the approved scope or architecture.

## Final Decisions

- Feature 006 will reuse the completed Spring Boot, security, audit, archive, and report-content baseline.
- The V2 Jasper template will be extended rather than replaced.
- The guided certificate flow will be wizard-like, but the exact UI implementation remains flexible.
- The Report Context Builder will combine certificate-specific data, governed reusable content, and master data before rendering begins.
- Preview and PDF generation will share the same composed content path.
- Draft support is allowed as an implementation capability and not a new business workflow.
- Professional equivalence is the acceptance standard and does not require pixel-perfect reproduction.
- Dynamic tables will be rendered through composition and registry-based renderer selection.
- Existing QR, signatory, archive, audit, and security behavior must remain intact.

## Research Outcome

Feature 006 is architecturally sound when treated as a manual professional certificate generation capability layered onto the existing platform. The strongest design choice is to separate manual entry, report context assembly, governed content resolution, and Jasper presentation into distinct stages. This preserves testability, keeps report logic modular, and allows future features to extend the same certificate platform without redesigning completed features.

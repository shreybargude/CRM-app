package com.crm.certificate.manual.service;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.dto.PhysicalSpecificationRowForm;
import com.crm.certificate.manual.dto.RepeatabilityRowForm;
import com.crm.certificate.manual.dto.TestingCycleRowForm;
import com.crm.certificate.manual.model.ManualCertificateReviewModel;
import com.crm.certificate.manual.model.ManualCertificateReviewResult;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.context.ReportFooter;
import com.crm.certificate.report.context.ReportHeader;
import com.crm.certificate.report.context.ReportMeasurement;
import com.crm.certificate.report.context.ReportMeasurementGroup;
import com.crm.certificate.report.context.ReportSummary;
import com.crm.certificate.report.context.ReportTechnicalSpecification;
import com.crm.certificate.report.context.ReportWatermarkInformation;
import com.crm.certificate.report.context.SignatoryInformation;
import com.crm.certificate.report.context.VerificationInformation;
import com.crm.certificate.report.metadata.AccreditationProfile;
import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.metadata.StandardsReference;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentBlockView;
import com.crm.certificate.reportcontent.model.ReportContentView;
import com.crm.certificate.reportcontent.service.RendererSelectionService;
import com.crm.certificate.reportcontent.service.ReportContentResolutionService;
import com.crm.certificate.reportcontent.service.SectionCompositionService;
import com.crm.certificate.report.resolver.MasterDataResolver;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ManualCertificateReviewServiceImpl implements ManualCertificateReviewService {

    private final ManualCertificateValidationService validationService;
    private final MasterDataResolver masterDataResolver;
    private final ReportContentResolutionService reportContentResolutionService;
    private final SectionCompositionService sectionCompositionService;
    private final RendererSelectionService rendererSelectionService;

    public ManualCertificateReviewServiceImpl(
        ManualCertificateValidationService validationService,
        MasterDataResolver masterDataResolver,
        ReportContentResolutionService reportContentResolutionService,
        SectionCompositionService sectionCompositionService,
        RendererSelectionService rendererSelectionService
    ) {
        this.validationService = validationService;
        this.masterDataResolver = masterDataResolver;
        this.reportContentResolutionService = reportContentResolutionService;
        this.sectionCompositionService = sectionCompositionService;
        this.rendererSelectionService = rendererSelectionService;
    }

    @Override
    public ManualCertificateForm createDefaultForm() {
        ReportMasterDataSnapshot snapshot = masterDataResolver.resolve();
        String certificateTypeCode = snapshot.certificateTypes().stream()
            .map(type -> type == null ? null : type.typeCode())
            .filter(code -> StringUtils.hasText(code) && code.toUpperCase(Locale.ROOT).contains("HRBW"))
            .findFirst()
            .orElse("HRBW");

        return ManualCertificateForm.builder()
            .certificateNumber("CRM-HRBW-001")
            .serialNumber("HRBW-001")
            .issueDate(LocalDate.now())
            .certificateTypeCode(certificateTypeCode)
            .scale("Rockwell HRBW")
            .validity("12 months")
            .materialDescription("Certified reference hardness block")
            .manufactureDate(LocalDate.now().minusMonths(6))
            .blockDimensions("Approx. 64 mm x 64 mm x 14.5 mm")
            .manufacturerDetails("Reference program manufacturer / RMP")
            .purposeText("To provide a stable laboratory reference for Rockwell HRBW verification and calibration.")
            .applicationsText("Incoming inspection; laboratory verification; internal quality assurance.")
            .measurementMethodText("Rockwell indentation measurement recorded under controlled laboratory conditions.")
            .characterizationText("Characterization confirms the block remains within the governed HRBW acceptance window.")
            .uncertaintyValue(new BigDecimal("0.50"))
            .uncertaintyExplanation("Expanded uncertainty reflects the governed measurement repeatability and reference traceability.")
            .uncertaintyEquationText("U = k x uc")
            .traceabilityText("Traceable to the approved HRBW reference program and governed standards.")
            .manufacturingText("Manufactured under controlled laboratory reference conditions.")
            .instructionsText("Use only with approved HRBW-compatible procedures and equipment.")
            .markingText("Mark with certificate number, scale, and traceability identifier.")
            .storageText("Store in a clean, dry, controlled laboratory cabinet.")
            .generalCommentsText("Sample baseline data is intended for HRBW workspace review.")
            .organizationName(snapshot.organizationProfile().organizationName())
            .organizationAddress(snapshot.organizationProfile().organizationAddress())
            .organizationWebsite(snapshot.organizationProfile().organizationWebsite())
            .organizationEmail(snapshot.organizationProfile().organizationEmail())
            .organizationContacts("Metrology desk; +91-0000-000-000")
            .accreditationBody(snapshot.accreditationProfile().accreditationBody())
            .accreditationNumber(snapshot.accreditationProfile().accreditationNumber())
            .signatoryName(snapshot.signatoryProfile().name())
            .signatoryTitle(snapshot.signatoryProfile().title())
            .signatoryQualification(snapshot.signatoryProfile().qualification())
            .assignedValue(new BigDecimal("90.0"))
            .averageValue(new BigDecimal("90.0"))
            .rangeOrRepeatability("Range 0.2 HRBW")
            .uncertaintyDisplayText("Expanded uncertainty +/-0.5 HRBW at k=2")
            .physicalSpecifications(defaultPhysicalSpecifications())
            .testingCycles(defaultTestingCycles())
            .repeatabilityRows(defaultRepeatabilityRows())
            .build();
    }

    @Override
    public ManualCertificateReviewModel review(ManualCertificateForm form, String actor) {
        ManualCertificateForm safeForm = form == null ? createDefaultForm() : form.copy();
        ManualCertificateReviewResult validationResult = validationService.validateForReview(safeForm);
        ReportMasterDataSnapshot snapshot = masterDataResolver.resolve();
        CertificateReportContext reportContext = buildContext(safeForm, snapshot);
        List<ReportContentView> resolvedContentViews = buildResolvedContentViews(safeForm, snapshot);
        List<ComposedReportSection> composedSections = resolvedContentViews.isEmpty()
            ? List.of()
            : sectionCompositionService.composeSections(resolvedContentViews);
        List<ComposedReportSection> renderableSections = composedSections.isEmpty()
            ? List.of()
            : sectionCompositionService.suppressEmptyOptionalSections(composedSections);
        List<RenderedReportSection> renderedSections = renderableSections.stream()
            .map(section -> rendererSelectionService.render(section.renderType(), section))
            .toList();

        return new ManualCertificateReviewModel(
            safeForm,
            validationResult,
            reportContext,
            composedSections,
            renderedSections
        );
    }

    private CertificateReportContext buildContext(ManualCertificateForm form, ReportMasterDataSnapshot snapshot) {
        ReportTemplateVersion templateVersion = snapshot.templateVersion();
        String certificateTypeCode = resolveText(form.getCertificateTypeCode(), templateVersion.templateCode());
        DimensionPair dimensionPair = parseDimensions(form.getBlockDimensions());
        OrganizationProfile organizationProfile = new OrganizationProfile(
            resolveText(form.getOrganizationName(), snapshot.organizationProfile().organizationName()),
            resolveText(form.getOrganizationAddress(), snapshot.organizationProfile().organizationAddress()),
            resolveText(form.getOrganizationWebsite(), snapshot.organizationProfile().organizationWebsite()),
            resolveText(form.getOrganizationEmail(), snapshot.organizationProfile().organizationEmail())
        );
        BrandingAsset brandingAsset = snapshot.brandingAsset();
        AccreditationProfile accreditationProfile = new AccreditationProfile(
            resolveText(form.getAccreditationBody(), snapshot.accreditationProfile().accreditationBody()),
            resolveText(form.getAccreditationNumber(), snapshot.accreditationProfile().accreditationNumber()),
            snapshot.accreditationProfile().accreditationScope()
        );
        ReportHeader header = new ReportHeader(
            organizationProfile.organizationName(),
            resolveText(form.getCertificateNumber(), ""),
            resolveText(form.getSerialNumber(), ""),
            form.getIssueDate(),
            certificateTypeCode,
            "DRAFT",
            LocalDateTime.now()
        );
        ReportSummary summary = new ReportSummary(
            resolveText(form.getCertificateNumber(), ""),
            resolveText(form.getSerialNumber(), ""),
            form.getIssueDate(),
            form.getAssignedValue(),
            form.getUncertaintyValue(),
            dimensionPair.diameter(),
            dimensionPair.thickness(),
            "DRAFT",
            certificateTypeCode
        );
        List<ReportTechnicalSpecification> technicalSpecifications = buildTechnicalSpecifications(form);
        List<ReportMeasurementGroup> measurementGroups = buildMeasurementGroups(form);
        List<StandardsReference> standardsReferences = snapshot.standardsReferences();
        VerificationInformation verificationInformation = buildVerificationInformation(form, certificateTypeCode);
        SignatoryInformation signatoryInformation = new SignatoryInformation(
            resolveText(form.getSignatoryName(), snapshot.signatoryProfile().name()),
            resolveText(form.getSignatoryTitle(), snapshot.signatoryProfile().title()),
            resolveText(form.getSignatoryQualification(), snapshot.signatoryProfile().qualification()),
            snapshot.signatoryProfile().signatureImagePath(),
            snapshot.signatoryProfile().approvalStatus()
        );
        ReportWatermarkInformation watermarkInformation = new ReportWatermarkInformation(
            snapshot.watermarkProfile().stateCode(),
            snapshot.watermarkProfile().displayText(),
            snapshot.watermarkProfile().assetPath()
        );
        ReportFooter footer = new ReportFooter(LocalDateTime.now(), snapshot.watermarkProfile().displayText(), "Page 1");
        return new CertificateReportContext(
            header,
            summary,
            organizationProfile,
            brandingAsset,
            accreditationProfile,
            templateVersion,
            snapshot.watermarkProfile(),
            watermarkInformation,
            technicalSpecifications,
            measurementGroups,
            standardsReferences,
            verificationInformation,
            signatoryInformation,
            footer,
            snapshot.sections()
        );
    }

    private DimensionPair parseDimensions(String blockDimensions) {
        if (!StringUtils.hasText(blockDimensions)) {
            return new DimensionPair(null, null);
        }

        Matcher matcher = Pattern.compile("([0-9]+(?:\\.[0-9]+)?)").matcher(blockDimensions);
        List<BigDecimal> values = new ArrayList<>();
        while (matcher.find()) {
            try {
                values.add(new BigDecimal(matcher.group(1)));
            } catch (NumberFormatException ignored) {
                // Ignore malformed numbers and continue scanning.
            }
        }

        if (values.isEmpty()) {
            return new DimensionPair(null, null);
        }

        BigDecimal diameter = values.getFirst();
        BigDecimal thickness = values.getLast();
        return new DimensionPair(diameter, thickness);
    }

    private List<ReportTechnicalSpecification> buildTechnicalSpecifications(ManualCertificateForm form) {
        List<ReportTechnicalSpecification> specifications = new ArrayList<>();
        if (form.getAssignedValue() != null) {
            specifications.add(new ReportTechnicalSpecification("Assigned Value", formatNumber(form.getAssignedValue()), "HRBW", 1, true));
        }
        if (form.getAverageValue() != null) {
            specifications.add(new ReportTechnicalSpecification("Average", formatNumber(form.getAverageValue()), "HRBW", 2, true));
        }
        if (StringUtils.hasText(form.getRangeOrRepeatability())) {
            specifications.add(new ReportTechnicalSpecification("Range / Repeatability", form.getRangeOrRepeatability(), "", 3, true));
        }
        if (form.getUncertaintyValue() != null) {
            specifications.add(new ReportTechnicalSpecification("Uncertainty", formatNumber(form.getUncertaintyValue()), "HRBW", 4, true));
        }

        int sequence = specifications.size() + 1;
        for (PhysicalSpecificationRowForm row : form.getPhysicalSpecifications()) {
            if (row == null || !Boolean.TRUE.equals(row.getVisible())) {
                continue;
            }
            String rowValue = Stream.of(
                    row.getAstmRequirement(),
                    row.getIsoIsRequirement(),
                    row.getActualObservedValue()
                )
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" | "));
            specifications.add(new ReportTechnicalSpecification(
                resolveText(row.getParameter(), "Physical specification"),
                rowValue,
                "",
                sequence++,
                true
            ));
        }

        return List.copyOf(specifications);
    }

    private List<ReportMeasurementGroup> buildMeasurementGroups(ManualCertificateForm form) {
        List<ReportMeasurement> measurements = form.getRepeatabilityRows().stream()
            .filter(Objects::nonNull)
            .filter(row -> Boolean.TRUE.equals(row.getVisible()))
            .sorted(Comparator.comparing(RepeatabilityRowForm::getSequence, Comparator.nullsLast(Integer::compareTo)))
            .map(row -> new ReportMeasurement(
                resolveText(row.getLocation(), ""),
                null,
                parseDecimal(row.getReading())
            ))
            .toList();

        if (measurements.isEmpty()) {
            return List.of(new ReportMeasurementGroup("Repeatability Measurements", 1, List.of()));
        }

        return List.of(new ReportMeasurementGroup("Repeatability Measurements", 1, measurements));
    }

    private VerificationInformation buildVerificationInformation(ManualCertificateForm form, String certificateTypeCode) {
        String certificateNumber = resolveText(form.getCertificateNumber(), "CRM-HRBW-001");
        String qrPayload = certificateNumber + "|" + certificateTypeCode + "|HRBW";
        return new VerificationInformation("/verify/" + certificateNumber, qrPayload, certificateNumber, certificateTypeCode);
    }

    private List<ReportContentView> buildResolvedContentViews(ManualCertificateForm form, ReportMasterDataSnapshot snapshot) {
        String certificateTypeCode = resolveText(form.getCertificateTypeCode(), snapshot.templateVersion().templateCode());
        LocalDate generationDate = Optional.ofNullable(form.getIssueDate()).orElse(LocalDate.now());
        List<SectionBlueprint> blueprints = sectionBlueprints();
        List<ReportContentView> resolvedViews = new ArrayList<>();
        for (SectionBlueprint blueprint : blueprints) {
            List<ReportContentView> resolved = resolveGovernedContent(certificateTypeCode, blueprint.sectionCode(), generationDate);
            if (!resolved.isEmpty()) {
                resolvedViews.addAll(resolved);
                continue;
            }

            List<String> lines = blueprint.linesSupplier().apply(form, snapshot);
            if (lines.isEmpty()) {
                continue;
            }
            resolvedViews.add(buildSyntheticView(certificateTypeCode, blueprint, lines));
        }
        return List.copyOf(resolvedViews);
    }

    private List<ReportContentView> resolveGovernedContent(String certificateTypeCode, String sectionCode, LocalDate generationDate) {
        if (!StringUtils.hasText(certificateTypeCode)) {
            return List.of();
        }
        try {
            return reportContentResolutionService.resolveContent(certificateTypeCode, sectionCode, generationDate).stream()
                .map(version -> ReportContentView.from(version))
                .toList();
        } catch (RuntimeException ex) {
            return List.of();
        }
    }

    private ReportContentView buildSyntheticView(String certificateTypeCode, SectionBlueprint blueprint, List<String> lines) {
        List<ReportContentBlockView> blocks = new ArrayList<>();
        int sequence = 1;
        for (String line : lines) {
            if (!StringUtils.hasText(line)) {
                continue;
            }
            blocks.add(new ReportContentBlockView(
                null,
                ReportContentBlockType.PARAGRAPH,
                sequence++,
                line,
                null,
                true,
                null,
                "text/plain",
                null
            ));
        }
        return new ReportContentView(
            null,
            blueprint.sectionCode(),
            blueprint.sectionTitle(),
            ReportContentScope.GLOBAL,
            null,
            certificateTypeCode,
            certificateTypeCode,
            null,
            blueprint.sectionCode(),
            blueprint.sectionTitle(),
            blueprint.sectionRequirement(),
            blueprint.renderType(),
            blueprint.displayOrder(),
            true,
            true,
            1,
            ReportContentStatus.ACTIVE,
            ReportContentFormat.PLAIN_TEXT,
            blueprint.sectionTitle(),
            String.join("\n", lines),
            String.join("\n", lines),
            LocalDate.now(),
            null,
            "manual",
            "manual",
            blocks
        );
    }

    private List<SectionBlueprint> sectionBlueprints() {
        return List.of(
            new SectionBlueprint("CERTIFICATE_IDENTITY", "Certificate Identity", 1, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> identityLines(form, snapshot)),
            new SectionBlueprint("PURPOSE", "Purpose", 2, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> linesOf(form.getPurposeText())),
            new SectionBlueprint("APPLICATIONS", "Applications", 3, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> linesOf(form.getApplicationsText())),
            new SectionBlueprint("MEASUREMENT_METHOD", "Measurement Method", 4, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> linesOf(form.getMeasurementMethodText())),
            new SectionBlueprint("CHARACTERIZATION", "Characterization", 5, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> linesOf(form.getCharacterizationText())),
            new SectionBlueprint("UNCERTAINTY", "Uncertainty Explanation and Equation", 6, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> linesOf(form.getUncertaintyExplanation(), form.getUncertaintyEquationText())),
            new SectionBlueprint("METROLOGICAL_TRACEABILITY", "Metrological Traceability", 7, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> linesOf(form.getTraceabilityText())),
            new SectionBlueprint("MANUFACTURING", "Manufacturing", 8, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> linesOf(form.getManufacturingText(), form.getManufacturerDetails())),
            new SectionBlueprint("PHYSICAL_SPECIFICATIONS", "Physical Specifications", 9, ReportRenderType.TECHNICAL_SPECIFICATIONS, SectionRequirement.REQUIRED,
                (form, snapshot) -> specificationLines(form.getPhysicalSpecifications())),
            new SectionBlueprint("TESTING_CYCLE", "Testing Cycle", 10, ReportRenderType.TECHNICAL_SPECIFICATIONS, SectionRequirement.REQUIRED,
                (form, snapshot) -> testingCycleLines(form.getTestingCycles())),
            new SectionBlueprint("REPEATABILITY_MEASUREMENTS", "Repeatability Measurements", 11, ReportRenderType.REPEATABILITY_TABLE, SectionRequirement.REQUIRED,
                (form, snapshot) -> repeatabilityLines(form.getRepeatabilityRows())),
            new SectionBlueprint("AVERAGE", "Average", 12, ReportRenderType.PARAGRAPH, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf(textOrNumber(form.getAverageValue()))),
            new SectionBlueprint("RANGE_REPEATABILITY", "Range / Repeatability", 13, ReportRenderType.PARAGRAPH, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf(form.getRangeOrRepeatability())),
            new SectionBlueprint("UNCERTAINTY_SUMMARY", "Uncertainty", 14, ReportRenderType.PARAGRAPH, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf(textOrNumber(form.getUncertaintyValue()), form.getUncertaintyDisplayText())),
            new SectionBlueprint("ASSIGNED_VALUE", "Assigned Value", 15, ReportRenderType.PARAGRAPH, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf(textOrNumber(form.getAssignedValue()))),
            new SectionBlueprint("INSTRUCTIONS_FOR_USE", "Instructions for Use", 16, ReportRenderType.PARAGRAPH, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf(form.getInstructionsText())),
            new SectionBlueprint("MARKING", "Marking", 17, ReportRenderType.PARAGRAPH, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf(form.getMarkingText())),
            new SectionBlueprint("STORAGE", "Storage", 18, ReportRenderType.PARAGRAPH, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf(form.getStorageText())),
            new SectionBlueprint("GENERAL_COMMENTS", "General Comments", 19, ReportRenderType.NOTE, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf(form.getGeneralCommentsText())),
            new SectionBlueprint("ORGANIZATION_DETAILS", "Organization Details", 20, ReportRenderType.PARAGRAPH, SectionRequirement.REQUIRED,
                (form, snapshot) -> organizationLines(form, snapshot)),
            new SectionBlueprint("VERIFICATION_INFORMATION", "Certificate Verification", 21, ReportRenderType.VERIFICATION, SectionRequirement.SYSTEM,
                (form, snapshot) -> verificationLines(form, snapshot)),
            new SectionBlueprint("AUTHORIZED_SIGNATORY", "Authorized Signatory", 22, ReportRenderType.SIGNATORY, SectionRequirement.SYSTEM,
                (form, snapshot) -> signatoryLines(form, snapshot)),
            new SectionBlueprint("DISCLAIMER", "Disclaimer", 23, ReportRenderType.FOOTER, SectionRequirement.OPTIONAL,
                (form, snapshot) -> linesOf("This certificate shall not be reproduced except in full without written approval of the issuing laboratory.")),
            new SectionBlueprint("FOOTER", "Footer", 24, ReportRenderType.FOOTER, SectionRequirement.SYSTEM,
                (form, snapshot) -> footerLines(form, snapshot))
        );
    }

    private List<String> identityLines(ManualCertificateForm form, ReportMasterDataSnapshot snapshot) {
        return Stream.of(
                "Certificate Number: " + resolveText(form.getCertificateNumber(), ""),
                "Serial Number: " + resolveText(form.getSerialNumber(), ""),
                "Issue Date: " + Optional.ofNullable(form.getIssueDate()).map(LocalDate::toString).orElse(""),
                "Certificate Type: " + resolveText(form.getCertificateTypeCode(), snapshot.templateVersion().templateCode()),
                "Scale: " + resolveText(form.getScale(), "Rockwell HRBW"),
                "Validity: " + resolveText(form.getValidity(), ""),
                "Material Description: " + resolveText(form.getMaterialDescription(), ""),
                "Manufacture Date: " + Optional.ofNullable(form.getManufactureDate()).map(LocalDate::toString).orElse(""),
                "Block Dimensions: " + resolveText(form.getBlockDimensions(), ""),
                "RMP / Manufacturer: " + resolveText(form.getManufacturerDetails(), "")
            )
            .filter(item -> StringUtils.hasText(item) && !item.endsWith(": "))
            .toList();
    }

    private List<String> organizationLines(ManualCertificateForm form, ReportMasterDataSnapshot snapshot) {
        return Stream.of(
                resolveText(form.getOrganizationName(), snapshot.organizationProfile().organizationName()),
                resolveText(form.getOrganizationAddress(), snapshot.organizationProfile().organizationAddress()),
                resolveText(form.getOrganizationWebsite(), snapshot.organizationProfile().organizationWebsite()),
                resolveText(form.getOrganizationEmail(), snapshot.organizationProfile().organizationEmail()),
                resolveText(form.getOrganizationContacts(), "No contacts supplied"),
                resolveText(form.getAccreditationBody(), snapshot.accreditationProfile().accreditationBody()),
                resolveText(form.getAccreditationNumber(), snapshot.accreditationProfile().accreditationNumber())
            )
            .filter(StringUtils::hasText)
            .toList();
    }

    private List<String> verificationLines(ManualCertificateForm form, ReportMasterDataSnapshot snapshot) {
        String certificateNumber = resolveText(form.getCertificateNumber(), "CRM-HRBW-001");
        return List.of(
            "Certificate Number: " + certificateNumber,
            "Verification URL: /verify/" + certificateNumber,
            "Revision: " + resolveText(snapshot.templateVersion().version(), "1"),
            "Issue Date: " + Optional.ofNullable(form.getIssueDate()).map(LocalDate::toString).orElse("")
        );
    }

    private List<String> signatoryLines(ManualCertificateForm form, ReportMasterDataSnapshot snapshot) {
        return Stream.of(
                "Name: " + resolveText(form.getSignatoryName(), snapshot.signatoryProfile().name()),
                "Designation: " + resolveText(form.getSignatoryTitle(), snapshot.signatoryProfile().title()),
                "Qualification: " + resolveText(form.getSignatoryQualification(), snapshot.signatoryProfile().qualification()),
                "Approval Status: " + snapshot.signatoryProfile().approvalStatus()
            )
            .filter(StringUtils::hasText)
            .toList();
    }

    private List<String> footerLines(ManualCertificateForm form, ReportMasterDataSnapshot snapshot) {
        return Stream.of(
                resolveText(form.getOrganizationName(), snapshot.organizationProfile().organizationName()),
                resolveText(form.getOrganizationAddress(), snapshot.organizationProfile().organizationAddress()),
                resolveText(form.getOrganizationWebsite(), snapshot.organizationProfile().organizationWebsite()),
                resolveText(form.getOrganizationEmail(), snapshot.organizationProfile().organizationEmail()),
                "Page X of Y",
                "This certificate shall not be reproduced except in full without written approval of the issuing laboratory."
            )
            .filter(StringUtils::hasText)
            .toList();
    }

    private List<String> specificationLines(List<PhysicalSpecificationRowForm> rows) {
        return rows.stream()
            .filter(Objects::nonNull)
            .filter(row -> Boolean.TRUE.equals(row.getVisible()))
            .sorted(Comparator.comparing(PhysicalSpecificationRowForm::getSequence, Comparator.nullsLast(Integer::compareTo)))
            .map(row -> String.join(" | ",
                "Parameter: " + resolveText(row.getParameter(), ""),
                "ASTM requirement: " + resolveText(row.getAstmRequirement(), ""),
                "ISO/IS requirement: " + resolveText(row.getIsoIsRequirement(), ""),
                "Actual observed value: " + resolveText(row.getActualObservedValue(), "")
            ))
            .toList();
    }

    private List<String> testingCycleLines(List<TestingCycleRowForm> rows) {
        return rows.stream()
            .filter(Objects::nonNull)
            .filter(row -> Boolean.TRUE.equals(row.getVisible()))
            .sorted(Comparator.comparing(TestingCycleRowForm::getSequence, Comparator.nullsLast(Integer::compareTo)))
            .map(row -> String.join(" | ",
                "Test cycle: " + resolveText(row.getTestCycle(), ""),
                "Tolerance: " + resolveText(row.getTolerance(), "")
            ))
            .toList();
    }

    private List<String> repeatabilityLines(List<RepeatabilityRowForm> rows) {
        return rows.stream()
            .filter(Objects::nonNull)
            .filter(row -> Boolean.TRUE.equals(row.getVisible()))
            .sorted(Comparator.comparing(RepeatabilityRowForm::getSequence, Comparator.nullsLast(Integer::compareTo)))
            .map(row -> String.join(" | ",
                "Location: " + resolveText(row.getLocation(), ""),
                "Rockwell HRBW reading: " + resolveText(row.getReading(), "")
            ))
            .toList();
    }

    private List<String> linesOf(String... values) {
        return Stream.of(values)
            .filter(StringUtils::hasText)
            .map(String::trim)
            .toList();
    }

    private String textOrNumber(BigDecimal value) {
        return value == null ? "" : formatNumber(value);
    }

    private String formatNumber(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private BigDecimal parseDecimal(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String normalized = value.trim().replaceAll("[^0-9+\\-\\.]", "");
        if (!StringUtils.hasText(normalized)) {
            return null;
        }
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String resolveText(String preferred, String fallback) {
        return StringUtils.hasText(preferred) ? preferred.trim() : fallback;
    }

    private List<PhysicalSpecificationRowForm> defaultPhysicalSpecifications() {
        return List.of(
            PhysicalSpecificationRowForm.builder()
                .parameter("Diameter")
                .astmRequirement("64.0 mm")
                .isoIsRequirement("64.0 mm")
                .actualObservedValue("64.0 mm")
                .sequence(1)
                .visible(true)
                .build(),
            PhysicalSpecificationRowForm.builder()
                .parameter("Thickness")
                .astmRequirement("14.5 mm")
                .isoIsRequirement("14.5 mm")
                .actualObservedValue("14.5 mm")
                .sequence(2)
                .visible(true)
                .build(),
            PhysicalSpecificationRowForm.builder()
                .parameter("Material")
                .astmRequirement("Hardened steel")
                .isoIsRequirement("Hardened steel")
                .actualObservedValue("Hardened steel")
                .sequence(3)
                .visible(true)
                .build()
        );
    }

    private List<TestingCycleRowForm> defaultTestingCycles() {
        return List.of(
            TestingCycleRowForm.builder()
                .testCycle("Cycle 1")
                .tolerance("+/-0.5 HRBW")
                .sequence(1)
                .visible(true)
                .build(),
            TestingCycleRowForm.builder()
                .testCycle("Cycle 2")
                .tolerance("+/-0.5 HRBW")
                .sequence(2)
                .visible(true)
                .build()
        );
    }

    private List<RepeatabilityRowForm> defaultRepeatabilityRows() {
        return List.of(
            RepeatabilityRowForm.builder()
                .location("Top Left")
                .reading("90.2")
                .sequence(1)
                .visible(true)
                .build(),
            RepeatabilityRowForm.builder()
                .location("Top Right")
                .reading("90.1")
                .sequence(2)
                .visible(true)
                .build(),
            RepeatabilityRowForm.builder()
                .location("Centre")
                .reading("90.3")
                .sequence(3)
                .visible(true)
                .build()
        );
    }

    private record SectionBlueprint(
        String sectionCode,
        String sectionTitle,
        int displayOrder,
        ReportRenderType renderType,
        SectionRequirement sectionRequirement,
        SectionLinesSupplier linesSupplier
    ) {
    }

    private record DimensionPair(BigDecimal diameter, BigDecimal thickness) {
    }

    @FunctionalInterface
    private interface SectionLinesSupplier {
        List<String> apply(ManualCertificateForm form, ReportMasterDataSnapshot snapshot);
    }
}

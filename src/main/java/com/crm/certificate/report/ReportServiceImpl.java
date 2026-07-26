package com.crm.certificate.report;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.dto.CertificateFileResponse;
import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateFile;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.exception.CertificateNotFoundException;
import com.crm.certificate.exception.PdfGenerationException;
import com.crm.certificate.exception.StorageException;
import com.crm.certificate.report.builder.CertificateReportContextBuilder;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.context.ReportMeasurement;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentBlockView;
import com.crm.certificate.reportcontent.model.ReportContentView;
import com.crm.certificate.reportcontent.model.RenderedReportBlock;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.reportcontent.service.RendererSelectionService;
import com.crm.certificate.reportcontent.service.ReportContentResolutionService;
import com.crm.certificate.reportcontent.service.SectionCompositionService;
import com.crm.certificate.report.resolver.BrandingResolver;
import com.crm.certificate.repository.CertificateFileRepository;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.service.ReportService;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.data.domain.Sort;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class ReportServiceImpl implements ReportService {

    private static final String PDF_CONTENT_TYPE = "application/pdf";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CertificateRepository certificateRepository;
    private final CertificateFileRepository certificateFileRepository;
    private final AuditService auditService;
    private final CertificateReportContextBuilder reportContextBuilder;
    private final BrandingResolver brandingResolver;
    private final CertificateTypeRepository certificateTypeRepository;
    private final ReportSectionDefinitionRepository reportSectionDefinitionRepository;
    private final ReportContentDefinitionRepository reportContentDefinitionRepository;
    private final ReportContentResolutionService reportContentResolutionService;
    private final SectionCompositionService sectionCompositionService;
    private final RendererSelectionService rendererSelectionService;

    private volatile JasperReport cachedReport;
    private volatile JasperReport cachedTechnicalSpecificationsReport;
    private volatile JasperReport cachedTestingCycleReport;
    private volatile JasperReport cachedRepeatabilityReport;
    private volatile JasperReport cachedSectionsReport;

    public ReportServiceImpl(
        CertificateRepository certificateRepository,
        CertificateFileRepository certificateFileRepository,
        AuditService auditService,
        CertificateReportContextBuilder reportContextBuilder,
        BrandingResolver brandingResolver,
        CertificateTypeRepository certificateTypeRepository,
        ReportSectionDefinitionRepository reportSectionDefinitionRepository,
        ReportContentDefinitionRepository reportContentDefinitionRepository,
        ReportContentResolutionService reportContentResolutionService,
        SectionCompositionService sectionCompositionService,
        RendererSelectionService rendererSelectionService
    ) {
        this.certificateRepository = certificateRepository;
        this.certificateFileRepository = certificateFileRepository;
        this.auditService = auditService;
        this.reportContextBuilder = reportContextBuilder;
        this.brandingResolver = brandingResolver;
        this.certificateTypeRepository = certificateTypeRepository;
        this.reportSectionDefinitionRepository = reportSectionDefinitionRepository;
        this.reportContentDefinitionRepository = reportContentDefinitionRepository;
        this.reportContentResolutionService = reportContentResolutionService;
        this.sectionCompositionService = sectionCompositionService;
        this.rendererSelectionService = rendererSelectionService;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateCertificatePdf(Certificate certificate) {
        if (!isReadyForPdfGeneration(certificate)) {
            throw new PdfGenerationException(certificate == null ? null : certificate.getId(),
                "Certificate data is incomplete for PDF generation");
        }

        try {
            CertificateReportContext context = reportContextBuilder.build(certificate);
            JasperPrint print = JasperFillManager.fillReport(
                getCompiledReport(),
                buildParameters(context, certificate.getId()),
                new JREmptyDataSource(3)
            );
            return JasperExportManager.exportReportToPdf(print);
        } catch (JRException ex) {
            throw new PdfGenerationException(buildFailureMessage(certificate), ex);
        }
    }

    @Override
    public void generateCertificatePdfToStream(Certificate certificate, ByteArrayOutputStream outputStream) throws Exception {
        outputStream.write(generateCertificatePdf(certificate));
    }

    @Override
    public CertificateFileResponse generateAndSavePdf(Long certificateId) {
        return generateAndSavePdf(certificateId, AuditActions.SYSTEM_ACTOR);
    }

    @Override
    public CertificateFileResponse generateAndSavePdf(Long certificateId, String actor) {
        Certificate certificate = certificateRepository.findById(certificateId)
            .orElseThrow(() -> new CertificateNotFoundException(certificateId));

        byte[] pdfBytes = generateCertificatePdf(certificate);
        int nextVersion = certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(certificateId)
            .map(existing -> existing.getFileVersion() + 1)
            .orElse(1);

        String fileName = buildFileName(certificate, nextVersion);
        CertificateFile certificateFile = CertificateFile.builder()
            .certificate(certificate)
            .fileName(fileName)
            .contentType(PDF_CONTENT_TYPE)
            .fileSize((long) pdfBytes.length)
            .filePath(getStoragePath(certificateId, nextVersion))
            .fileVersion(nextVersion)
            .fileBlob(pdfBytes)
            .createdBy("system")
            .build();

        CertificateFile saved = certificateFileRepository.save(certificateFile);
        auditService.logAuditEvent(
            certificateId,
            AuditActions.GENERATE_PDF,
            resolveActor(actor),
            "Generated PDF version " + nextVersion + " for certificate " + certificate.getCertificateNumber()
        );
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<byte[]> getPdfFile(Long certificateId, Integer version) {
        Optional<CertificateFile> file = version == null
            ? certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(certificateId)
            : certificateFileRepository.findByCertificateIdAndVersion(certificateId, version);

        return file.map(CertificateFile::getFileBlob);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CertificateFileResponse> getLatestPdfFile(Long certificateId) {
        return certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(certificateId)
            .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateFileResponse> getPdfVersionHistory(Long certificateId) {
        return certificateFileRepository.findByCertificateIdOrderByVersionDesc(certificateId).stream()
            .map(this::toResponse)
            .collect(Collectors.toList());
    }

    @Override
    public void deletePdfVersion(Long certificateId, Integer version) {
        CertificateFile file = certificateFileRepository.findByCertificateIdAndVersion(certificateId, version)
            .orElseThrow(() -> new StorageException("PDF version not found: certificate=" + certificateId + ", version=" + version));
        certificateFileRepository.delete(file);
    }

    @Override
    public void cleanupOldVersions(Long certificateId, int keepVersions) {
        int safeKeepVersions = Math.max(keepVersions, 0);
        List<CertificateFile> files = certificateFileRepository.findByCertificateIdOrderByVersionDesc(certificateId);
        files.stream()
            .skip(safeKeepVersions)
            .forEach(certificateFileRepository::delete);
    }

    @Override
    @Transactional(readOnly = true)
    public long calculateTotalStorageUsed() {
        return certificateFileRepository.calculateTotalStorageUsed();
    }

    @Override
    public String getDownloadUrl(Long certificateId, Integer version) {
        return "/certificates/" + certificateId + "/files/" + version + "/download";
    }

    @Override
    public String getPreviewUrl(Long certificateId, Integer version) {
        return "/certificates/" + certificateId + "/files/" + version + "/preview";
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isReadyForPdfGeneration(Certificate certificate) {
        return certificate != null
            && StringUtils.hasText(certificate.getCertificateNumber())
            && StringUtils.hasText(certificate.getSerialNumber())
            && certificate.getIssueDate() != null
            && certificate.getAssignedValue() != null
            && certificate.getUncertainty() != null
            && certificate.getDiameter() != null
            && certificate.getThickness() != null
            && StringUtils.hasText(certificate.getAuthorizedSignatoryName())
            && certificate.getCertificateTemplate() != null
            && certificate.getStatus() != null
            && certificate.getStatus() != CertificateStatus.ARCHIVED;
    }

    @Override
    public String getStoragePath(Long certificateId, Integer version) {
        return "certificates/" + certificateId + "/v" + version + ".pdf";
    }

    @Override
    public int regenerateModifiedPdfs(int maxCertificates) {
        int safeLimit = Math.max(maxCertificates, 0);
        int regenerated = 0;
        for (Certificate certificate : certificateRepository.findCertificatesNeedingPdfRegeneration()) {
            if (regenerated >= safeLimit) {
                break;
            }
            generateAndSavePdf(certificate.getId());
            regenerated++;
        }
        return regenerated;
    }

    private JasperReport getCompiledReport() {
        JasperReport report = cachedReport;
        if (report != null) {
            return report;
        }

        synchronized (this) {
            if (cachedReport == null) {
                cachedReport = compileReport();
            }
            return cachedReport;
        }
    }

    private JasperReport getCompiledTechnicalSpecificationsReport() {
        JasperReport report = cachedTechnicalSpecificationsReport;
        if (report != null) {
            return report;
        }

        synchronized (this) {
            if (cachedTechnicalSpecificationsReport == null) {
                cachedTechnicalSpecificationsReport = compileFragment("reports/fragments/technical-specifications-fragment.jrxml");
            }
            return cachedTechnicalSpecificationsReport;
        }
    }

    private JasperReport getCompiledTestingCycleReport() {
        JasperReport report = cachedTestingCycleReport;
        if (report != null) {
            return report;
        }

        synchronized (this) {
            if (cachedTestingCycleReport == null) {
                cachedTestingCycleReport = compileFragment("reports/fragments/testing-cycle-fragment.jrxml");
            }
            return cachedTestingCycleReport;
        }
    }

    private JasperReport getCompiledRepeatabilityReport() {
        JasperReport report = cachedRepeatabilityReport;
        if (report != null) {
            return report;
        }

        synchronized (this) {
            if (cachedRepeatabilityReport == null) {
                cachedRepeatabilityReport = compileFragment("reports/fragments/repeatability-table-fragment.jrxml");
            }
            return cachedRepeatabilityReport;
        }
    }

    private JasperReport getCompiledSectionsReport() {
        JasperReport report = cachedSectionsReport;
        if (report != null) {
            return report;
        }

        synchronized (this) {
            if (cachedSectionsReport == null) {
                cachedSectionsReport = compileFragment("reports/fragments/sections-fragment.jrxml");
            }
            return cachedSectionsReport;
        }
    }

    private JasperReport compileReport() {
        ClassPathResource resource = new ClassPathResource("reports/certificate-template-v2.jrxml");
        try (InputStream inputStream = resource.getInputStream()) {
            return JasperCompileManager.compileReport(inputStream);
        } catch (IOException | JRException ex) {
            throw new PdfGenerationException("Unable to load certificate report template", ex);
        }
    }

    private JasperReport compileFragment(String path) {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream inputStream = resource.getInputStream()) {
            return JasperCompileManager.compileReport(inputStream);
        } catch (IOException | JRException ex) {
            throw new PdfGenerationException("Unable to load certificate report fragment: " + path, ex);
        }
    }

    private Map<String, Object> buildParameters(CertificateReportContext context, Long certificateId) {
        Map<String, Object> parameters = new HashMap<>();
        List<CertificateFile> revisionHistory = certificateId == null
            ? List.of()
            : certificateFileRepository.findByCertificateIdOrderByVersionDesc(certificateId);
        int nextVersion = revisionHistory.isEmpty() ? 1 : revisionHistory.get(0).getFileVersion() + 1;
        parameters.put("certificateNumber", context.summary().certificateNumber());
        parameters.put("serialNumber", context.summary().serialNumber());
        parameters.put("issueDate", context.summary().issueDate() == null ? "" : context.summary().issueDate().toString());
        parameters.put("assignedValue", formatNumber(context.summary().assignedValue()));
        parameters.put("uncertainty", formatNumber(context.summary().uncertainty()));
        parameters.put("diameter", formatNumber(context.summary().diameter()));
        parameters.put("thickness", formatNumber(context.summary().thickness()));
        parameters.put("status", context.summary().status());
        parameters.put("templateCode", context.summary().templateCode());
        parameters.put("certificateTypeLayoutLabel", resolveCertificateTypeLayoutLabel(context.summary().templateCode()));
        parameters.put("signatoryName", context.signatoryInformation().name());
        parameters.put("signatoryTitle", context.signatoryInformation().title());
        parameters.put("signatoryQualification", context.signatoryInformation().qualification());
        parameters.put("signatoryApprovalStatus", context.signatoryInformation().approvalStatus());
        parameters.put("signaturePath", context.signatoryInformation().signaturePath());
        parameters.put("signatureDisplayText", buildSignatureDisplayText(context.signatoryInformation().signaturePath()));
        parameters.put("certificateType", context.templateVersion().templateCode());
        parameters.put("organizationBrandingText", buildOrganizationBrandingText(context));
        parameters.put("accreditationText", buildAccreditationText(context));
        parameters.put("standardsText", buildStandardsText(context));
        parameters.put("measurementsText", buildMeasurementsText(context));
        parameters.put("page1PurposeText", buildPurposeText(context));
        parameters.put("page1ApplicationsText", buildApplicationsText(context));
        parameters.put("page1MeasurementMethodText", buildMeasurementMethodText(context));
        parameters.put("page1CharacterizationText", buildCharacterizationText(context));
        parameters.put("page1UncertaintyEquationText", buildUncertaintyEquationText(context));
        parameters.put("page2TraceabilityText", buildTraceabilityText(context));
        parameters.put("page2ManufacturingText", buildManufacturingText(context));
        parameters.put("page3AverageText", buildAverageText(context));
        parameters.put("page3RangeText", buildRangeText(context));
        parameters.put("page3UncertaintyText", formatNumber(context.summary().uncertainty()));
        parameters.put("page3AssignedValueText", formatNumber(context.summary().assignedValue()));
        parameters.put("page3InstructionsText", buildInstructionsText(context));
        parameters.put("page3MarkingText", buildMarkingText(context));
        parameters.put("page3StorageText", buildStorageText(context));
        parameters.put("page3GeneralCommentsText", buildGeneralCommentsText(context));
        parameters.put("page3OrganizationDetailsText", buildOrganizationDetailsText(context));
        parameters.put("page3DisclaimerText", buildDisclaimerText(context));
        String generatedDate = DATE_TIME_FORMATTER.format(java.time.LocalDateTime.now());
        parameters.put("generatedAt", generatedDate);
        parameters.put("generatedDate", generatedDate);
        parameters.put("organizationName", context.organizationProfile().organizationName());
        parameters.put("organizationAddress", context.organizationProfile().organizationAddress());
        parameters.put("organizationWebsite", context.organizationProfile().organizationWebsite());
        parameters.put("organizationEmail", context.organizationProfile().organizationEmail());
        parameters.put("accreditationBody", context.accreditationProfile().accreditationBody());
        parameters.put("accreditationNumber", context.accreditationProfile().accreditationNumber());
        parameters.put("accreditationScope", context.accreditationProfile().accreditationScope());
        var brandingAssets = brandingResolver.resolveAssets();
        parameters.put("logoPath", brandingAssets.getOrDefault(com.crm.certificate.admin.entity.BrandingAssetType.LOGO,
            new com.crm.certificate.admin.service.BrandingAssetResolver.ResolvedBrandingAsset(null, null, context.brandingAsset().logoPath())).source());
        parameters.put("headerImagePath", brandingAssets.getOrDefault(com.crm.certificate.admin.entity.BrandingAssetType.HEADER_IMAGE,
            new com.crm.certificate.admin.service.BrandingAssetResolver.ResolvedBrandingAsset(null, null, context.brandingAsset().headerImagePath())).source());
        parameters.put("footerImagePath", brandingAssets.getOrDefault(com.crm.certificate.admin.entity.BrandingAssetType.FOOTER_IMAGE,
            new com.crm.certificate.admin.service.BrandingAssetResolver.ResolvedBrandingAsset(null, null, context.brandingAsset().footerImagePath())).source());
        parameters.put("watermarkPath", brandingAssets.getOrDefault(com.crm.certificate.admin.entity.BrandingAssetType.WATERMARK,
            new com.crm.certificate.admin.service.BrandingAssetResolver.ResolvedBrandingAsset(null, null, context.brandingAsset().watermarkPath())).source());
        parameters.put("templateVersion", context.templateVersion().version());
        parameters.put("templateLanguage", context.templateVersion().language());
        parameters.put("templateOrientation", context.templateVersion().orientation());
        parameters.put("templatePaperSize", context.templateVersion().paperSize());
        parameters.put("templateStatus", context.templateVersion().status());
        parameters.put("templateApprovalStatus", context.templateVersion().approvalStatus());
        parameters.put("templateJrxmlPath", context.templateVersion().jrxmlPath());
        parameters.put("qrPayload", context.verificationInformation().qrPayload());
        parameters.put("verificationUrl", context.verificationInformation().verificationUrl());
        parameters.put("qrCodeImage", buildQrCodeImage(context.verificationInformation().qrPayload()));
        parameters.put("watermarkText", resolveWatermarkText(context.summary().status(), context));
        parameters.put("revisionSummary", buildRevisionSummary(revisionHistory, nextVersion));
        parameters.put("revisionHistorySummary", buildRevisionHistorySummary(revisionHistory));
        parameters.put("technicalSpecificationsDataSource", new JRMapCollectionDataSource(toTechnicalSpecificationMaps(context)));
        parameters.put("physicalSpecificationsDataSource", new JRMapCollectionDataSource(toPhysicalSpecificationMaps(context)));
        parameters.put("testingCycleDataSource", new JRMapCollectionDataSource(toTestingCycleMaps(context)));
        parameters.put("repeatabilityDataSource", new JRMapCollectionDataSource(toMeasurementMaps(context)));
        parameters.put("sectionsDataSource", new JRMapCollectionDataSource(toSectionMaps(context)));
        parameters.put("technicalSpecificationsSubreport", getCompiledTechnicalSpecificationsReport());
        parameters.put("physicalSpecificationsSubreport", getCompiledTechnicalSpecificationsReport());
        parameters.put("testingCycleSubreport", getCompiledTestingCycleReport());
        parameters.put("repeatabilitySubreport", getCompiledRepeatabilityReport());
        parameters.put("sectionsSubreport", getCompiledSectionsReport());
        return parameters;
    }

    private String buildRevisionSummary(List<CertificateFile> revisionHistory, int nextVersion) {
        if (revisionHistory.isEmpty()) {
            return "Revision: Initial issue";
        }
        CertificateFile previousRevision = revisionHistory.get(0);
        return "Revision: v" + nextVersion + " replaces v" + previousRevision.getFileVersion();
    }

    private String buildRevisionHistorySummary(List<CertificateFile> revisionHistory) {
        if (revisionHistory.isEmpty()) {
            return "Revision history: No superseded revisions on record";
        }
        CertificateFile previousRevision = revisionHistory.get(0);
        String generatedAt = previousRevision.getGeneratedAt() == null
            ? "unknown date"
            : DATE_TIME_FORMATTER.format(previousRevision.getGeneratedAt());
        return "Revision history: " + revisionHistory.size()
            + " prior revision(s); latest superseded version v"
            + previousRevision.getFileVersion()
            + " generated "
            + generatedAt;
    }

    private String buildMeasurementsText(CertificateReportContext context) {
        boolean hasMeasurements = context.measurementGroups().stream()
            .anyMatch(group -> group.measurements() != null && !group.measurements().isEmpty());

        if (!hasMeasurements) {
            return "No repeatability measurements recorded.";
        }

        return context.measurementGroups().stream()
            .flatMap(group -> group.measurements().stream())
            .map(this::formatMeasurement)
            .collect(Collectors.joining("\n"));
    }

    private String buildPurposeText(CertificateReportContext context) {
        return "CERTIFIED REFERENCE MATERIAL. This certificate documents the approved HRBW reference block and its customer-facing hardness result.";
    }

    private String buildApplicationsText(CertificateReportContext context) {
        return "Applicable to laboratory reporting, customer delivery, verification, and accreditation review for Rockwell HRBW blocks.";
    }

    private String buildMeasurementMethodText(CertificateReportContext context) {
        return "Rockwell HRBW measurement was performed using controlled laboratory procedures and the approved reference layout.";
    }

    private String buildCharacterizationText(CertificateReportContext context) {
        return "The certificate characterizes the HRBW reference block through physical specifications, testing-cycle control, and repeatability review.";
    }

    private String buildUncertaintyEquationText(CertificateReportContext context) {
        return "Uncertainty is expressed as U = k x u_c, using the approved laboratory reporting convention.";
    }

    private String buildTraceabilityText(CertificateReportContext context) {
        return "Metrological traceability is maintained through the governed HRBW standards set and the existing accreditation chain.";
    }

    private String buildManufacturingText(CertificateReportContext context) {
        return "Manufacturing and block condition information are captured in the canonical HRBW baseline fixture for professional report rendering.";
    }

    private String buildAverageText(CertificateReportContext context) {
        List<ReportMeasurement> measurements = flattenMeasurements(context);
        List<BigDecimal> values = measurements.stream()
            .map(ReportMeasurement::hardnessValue)
            .filter(java.util.Objects::nonNull)
            .toList();
        if (values.isEmpty()) {
            return "";
        }
        BigDecimal total = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = total.divide(BigDecimal.valueOf(values.size()), 6, java.math.RoundingMode.HALF_UP);
        return formatNumber(average);
    }

    private String buildRangeText(CertificateReportContext context) {
        List<ReportMeasurement> measurements = flattenMeasurements(context);
        List<BigDecimal> values = measurements.stream()
            .map(ReportMeasurement::hardnessValue)
            .filter(java.util.Objects::nonNull)
            .toList();
        if (values.isEmpty()) {
            return "";
        }
        BigDecimal min = values.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal max = values.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        return formatNumber(max.subtract(min));
    }

    private String buildInstructionsText(CertificateReportContext context) {
        return "Use the certificate with the approved HRBW reference block instructions and maintain the certificate with the governed laboratory records.";
    }

    private String buildMarkingText(CertificateReportContext context) {
        return "Marking follows the approved laboratory identity, certificate number, and HRBW reference designation.";
    }

    private String buildStorageText(CertificateReportContext context) {
        return "Store the certificate and associated records in a controlled archive away from moisture, heat, and contamination.";
    }

    private String buildGeneralCommentsText(CertificateReportContext context) {
        return "General comments remain governed by the approved HRBW program content and are omitted when not supplied.";
    }

    private String buildOrganizationDetailsText(CertificateReportContext context) {
        return context.organizationProfile().organizationName()
            + " | "
            + context.organizationProfile().organizationAddress()
            + " | "
            + context.organizationProfile().organizationWebsite()
            + " | "
            + context.organizationProfile().organizationEmail()
            + " | "
            + context.accreditationProfile().accreditationBody()
            + " "
            + context.accreditationProfile().accreditationNumber();
    }

    private String buildDisclaimerText(CertificateReportContext context) {
        return "This certificate shall not be reproduced except in full without written approval of the issuing laboratory.";
    }

    private List<ReportMeasurement> flattenMeasurements(CertificateReportContext context) {
        return context.measurementGroups().stream()
            .flatMap(group -> group.measurements() == null
                ? java.util.stream.Stream.<ReportMeasurement>empty()
                : group.measurements().stream())
            .toList();
    }

    private String buildOrganizationBrandingText(CertificateReportContext context) {
        return context.organizationProfile().organizationName() + " | " + context.organizationProfile().organizationWebsite();
    }

    private String buildAccreditationText(CertificateReportContext context) {
        return context.accreditationProfile().accreditationBody()
            + " "
            + context.accreditationProfile().accreditationNumber()
            + " | "
            + context.accreditationProfile().accreditationScope();
    }

    private String buildStandardsText(CertificateReportContext context) {
        if (context.standardsReferences().isEmpty()) {
            return "Standards references not configured.";
        }

        return context.standardsReferences().stream()
            .map(reference -> reference.standardCode() + " - " + reference.description())
            .collect(Collectors.joining(" | "));
    }

    private String buildSignatureDisplayText(String signaturePath) {
        return StringUtils.hasText(signaturePath) ? "Signature on file" : "Signature pending";
    }

    private String resolveCertificateTypeLayoutLabel(String templateCode) {
        if (!StringUtils.hasText(templateCode)) {
            return "General Laboratory Layout";
        }

        return switch (templateCode.trim().toUpperCase()) {
            case "HV1", "HV5", "HV10", "HV30" -> "Microhardness Layout";
            case "HRA", "HRB", "HRC" -> "Rockwell Layout";
            case "HRBW" -> "Rockwell HRBW Layout";
            case "HBW", "BRINELL" -> "Brinell Layout";
            case "VICKERS" -> "Vickers Layout";
            case "KNOOP" -> "Knoop Layout";
            default -> "General Laboratory Layout";
        };
    }

    private BufferedImage buildQrCodeImage(String payload) {
        String effectivePayload = StringUtils.hasText(payload) ? payload : "CERT:UNKNOWN";
        try {
            return MatrixToImageWriter.toBufferedImage(
                new QRCodeWriter().encode(effectivePayload, BarcodeFormat.QR_CODE, 120, 120)
            );
        } catch (WriterException ex) {
            throw new PdfGenerationException("Unable to generate QR code image", ex);
        }
    }

    private String resolveWatermarkText(String status, CertificateReportContext context) {
        if (!StringUtils.hasText(status)) {
            return context.watermarkInformation().displayText();
        }

        return switch (status) {
            case "DRAFT" -> "DRAFT";
            case "APPROVED" -> "APPROVED";
            case "PDF_GENERATED" -> "APPROVED";
            case "ARCHIVED" -> "ARCHIVED";
            default -> context.watermarkInformation().displayText();
        };
    }

    private List<Map<String, ?>> toTechnicalSpecificationMaps(CertificateReportContext context) {
        return context.technicalSpecifications().stream()
            .map(spec -> {
                Map<String, Object> row = new HashMap<>();
                row.put("name", spec.name());
                row.put("value", spec.value());
                row.put("unit", spec.unit());
                row.put("displayOrder", spec.displayOrder());
                row.put("visible", spec.visible());
                return row;
            })
            .collect(Collectors.toList());
    }

    private List<Map<String, ?>> toPhysicalSpecificationMaps(CertificateReportContext context) {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(buildPhysicalSpecificationRow("Material description", "Controlled reference block", "HRBW reference block", "Rockwell HRBW reference block", 1));
        rows.add(buildPhysicalSpecificationRow("Block diameter", "10.0 mm", "10.0 mm", formatNumber(context.summary().diameter()) + " mm", 2));
        rows.add(buildPhysicalSpecificationRow("Block thickness", "2.0 mm", "2.0 mm", formatNumber(context.summary().thickness()) + " mm", 3));
        return rows.stream().map(row -> (Map<String, ?>) row).collect(Collectors.toList());
    }

    private Map<String, Object> buildPhysicalSpecificationRow(
        String parameter,
        String astmRequirement,
        String isoRequirement,
        String actualObservedValue,
        int displayOrder
    ) {
        Map<String, Object> row = new HashMap<>();
        row.put("parameter", parameter);
        row.put("astmRequirement", astmRequirement);
        row.put("isoRequirement", isoRequirement);
        row.put("actualObservedValue", actualObservedValue);
        row.put("displayOrder", displayOrder);
        return row;
    }

    private List<Map<String, ?>> toTestingCycleMaps(CertificateReportContext context) {
        List<ReportMeasurement> measurements = flattenMeasurements(context);
        List<Map<String, Object>> rows = new ArrayList<>();
        if (measurements.isEmpty()) {
            rows.add(buildTestingCycleRow("Cycle 1", "+/-0.5 HRBW", 1));
        } else {
            int index = 1;
            for (@SuppressWarnings("unused") ReportMeasurement ignored : measurements) {
                rows.add(buildTestingCycleRow("Cycle " + index, "+/-0.5 HRBW", index));
                index++;
            }
        }
        return rows.stream().map(row -> (Map<String, ?>) row).collect(Collectors.toList());
    }

    private Map<String, Object> buildTestingCycleRow(String testCycle, String tolerance, int displayOrder) {
        Map<String, Object> row = new HashMap<>();
        row.put("testCycle", testCycle);
        row.put("tolerance", tolerance);
        row.put("displayOrder", displayOrder);
        return row;
    }

    private List<Map<String, ?>> toMeasurementMaps(CertificateReportContext context) {
        return context.measurementGroups().stream()
            .flatMap(group -> (group.measurements() == null ? java.util.stream.Stream.<ReportMeasurement>empty() : group.measurements().stream())
                .sorted(Comparator.comparing(measurement -> safeText(measurement.location()), String.CASE_INSENSITIVE_ORDER))
                .map(measurement -> {
                Map<String, Object> row = new HashMap<>();
                row.put("groupName", group.name());
                row.put("location", measurement.location());
                row.put("diagonalReading", measurement.diagonalReading());
                row.put("hardnessValue", measurement.hardnessValue());
                row.put("reading", formatNumber(measurement.hardnessValue()));
                return row;
            }))
            .collect(Collectors.toList());
    }

    private List<Map<String, ?>> toSectionMaps(CertificateReportContext context) {
        List<ReportSectionDefinitionEntity> configuredSections = reportSectionDefinitionRepository.findAll(
            Sort.by(Sort.Order.asc("displayOrder"), Sort.Order.asc("sectionCode"))
        );
        if (configuredSections.isEmpty()) {
            return buildLegacySectionMaps(context);
        }

        String certificateTypeCode = context.summary().templateCode();
        Optional<CertificateTypeEntity> certificateType = certificateTypeRepository.findByTypeCodeIgnoreCase(certificateTypeCode);

        List<Map<String, ?>> rows = new ArrayList<>();
        for (ReportSectionDefinitionEntity section : configuredSections) {
            buildSectionMap(context, certificateTypeCode, certificateType.orElse(null), section)
                .ifPresent(rows::add);
        }
        return rows;
    }

    private List<Map<String, ?>> buildLegacySectionMaps(CertificateReportContext context) {
        return buildRequiredSectionOrder().stream()
            .map(sectionDescriptor -> {
                Map<String, Object> row = new HashMap<>();
                row.put("sectionCode", sectionDescriptor.sectionCode());
                row.put("sectionName", sectionDescriptor.sectionName());
                row.put("sectionContent", buildSectionContent(sectionDescriptor.sectionCode(), context, true));
                row.put("enabled", true);
                row.put("displayOrder", sectionDescriptor.displayOrder());
                row.put("visibility", "VISIBLE");
                return row;
            })
            .collect(Collectors.toList());
    }

    private List<SectionDescriptor> buildRequiredSectionOrder() {
        return List.of(
            new SectionDescriptor("CERTIFICATE_HEADER", "Certificate Header", 1),
            new SectionDescriptor("CERTIFICATE_IDENTITY", "Certificate Identity", 2),
            new SectionDescriptor("CERTIFICATE_SUMMARY", "Certificate Summary", 3),
            new SectionDescriptor("PRODUCT_INFORMATION", "Product Information", 4),
            new SectionDescriptor("PURPOSE", "Purpose", 5),
            new SectionDescriptor("APPLICATION", "Application", 6),
            new SectionDescriptor("SCOPE", "Scope", 7),
            new SectionDescriptor("TRACEABILITY", "Traceability", 8),
            new SectionDescriptor("MANUFACTURING_INFORMATION", "Manufacturing Information", 9),
            new SectionDescriptor("ENVIRONMENTAL_CONDITIONS", "Environmental Conditions", 10),
            new SectionDescriptor("TECHNICAL_CHARACTERISTICS", "Technical Characteristics", 11),
            new SectionDescriptor("TECHNICAL_SPECIFICATIONS", "Technical Specifications", 12),
            new SectionDescriptor("MEASUREMENT_RESULTS", "Measurement Results", 13),
            new SectionDescriptor("REPEATABILITY_MEASUREMENTS", "Repeatability Measurements", 14),
            new SectionDescriptor("STATISTICAL_SUMMARY", "Statistical Summary", 15),
            new SectionDescriptor("INSTRUCTIONS_FOR_USE", "Instructions For Use", 16),
            new SectionDescriptor("STORAGE_INFORMATION", "Storage Information", 17),
            new SectionDescriptor("MARKING", "Marking", 18),
            new SectionDescriptor("PACKAGING", "Packaging", 19),
            new SectionDescriptor("GENERAL_COMMENTS", "General Comments", 20),
            new SectionDescriptor("STANDARDS", "Standards", 21),
            new SectionDescriptor("REFERENCES", "References", 22),
            new SectionDescriptor("VERIFICATION_INFORMATION", "Verification Information", 23),
            new SectionDescriptor("REVISION_INFORMATION", "Revision Information", 24),
            new SectionDescriptor("AUTHORIZED_SIGNATORY", "Authorized Signatory", 25),
            new SectionDescriptor("FOOTER", "Footer", 26)
        );
    }

    private Optional<Map<String, ?>> buildSectionMap(
        CertificateReportContext context,
        String certificateTypeCode,
        CertificateTypeEntity certificateType,
        ReportSectionDefinitionEntity section
    ) {
        String sectionCode = normalizeSectionCode(section.getSectionCode());
        boolean enabled = Boolean.TRUE.equals(section.getEnabled());
        if (!enabled) {
            if (Boolean.TRUE.equals(section.getRequiredFlag())) {
                throw new PdfGenerationException("Required report section " + sectionCode + " is disabled.");
            }
            return Optional.empty();
        }

        List<ReportContentDefinitionEntity> specificDefinitions = certificateType == null
            ? List.of()
            : reportContentDefinitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
                ReportContentScope.CERTIFICATE_TYPE,
                certificateType.getId(),
                section.getId()
            );
        List<ReportContentDefinitionEntity> globalDefinitions = reportContentDefinitionRepository.findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.GLOBAL,
            section.getId()
        );
        if (specificDefinitions.isEmpty() && globalDefinitions.isEmpty()) {
            return Optional.of(buildSectionRow(sectionCode, section.getSectionName(), true, section.getDisplayOrder(), section.getVisible(), buildSectionContent(sectionCode, context, true)));
        }

        List<ReportContentVersionEntity> resolvedVersions = reportContentResolutionService.resolveActiveContent(certificateTypeCode, sectionCode);
        if (resolvedVersions.isEmpty()) {
            boolean required = Stream.concat(specificDefinitions.stream(), globalDefinitions.stream())
                .anyMatch(definition -> definition.getSectionRequirement() == SectionRequirement.REQUIRED);
            if (required) {
                throw new PdfGenerationException("Required report content is missing for section " + sectionCode + " and certificate type " + certificateTypeCode + ".");
            }
            return Optional.empty();
        }

        List<ReportContentView> resolvedViews = resolvedVersions.stream()
            .map(ReportContentView::from)
            .toList();
        List<ComposedReportSection> composedSections = sectionCompositionService.composeSections(resolvedViews);
        List<ComposedReportSection> renderableSections = sectionCompositionService.suppressEmptyOptionalSections(composedSections);
        if (renderableSections.isEmpty()) {
            boolean required = Stream.concat(specificDefinitions.stream(), globalDefinitions.stream())
                .anyMatch(definition -> definition.getSectionRequirement() == SectionRequirement.REQUIRED);
            if (required) {
                throw new PdfGenerationException("Required report content is missing for section " + sectionCode + " and certificate type " + certificateTypeCode + ".");
            }
            return Optional.empty();
        }

        List<String> renderedBodies = renderableSections.stream()
            .map(sectionComposition -> {
                RenderedReportSection renderedSection = rendererSelectionService.render(sectionComposition.getRenderType(), sectionComposition);
                return renderSectionBody(sectionComposition, renderedSection);
            })
            .filter(StringUtils::hasText)
            .toList();
        if (renderedBodies.isEmpty()) {
            boolean required = Stream.concat(specificDefinitions.stream(), globalDefinitions.stream())
                .anyMatch(definition -> definition.getSectionRequirement() == SectionRequirement.REQUIRED);
            if (required) {
                throw new PdfGenerationException("Required report content is missing for section " + sectionCode + " and certificate type " + certificateTypeCode + ".");
            }
            return Optional.empty();
        }

        String sectionContent = String.join("\n\n", renderedBodies);
        return Optional.of(buildSectionRow(sectionCode, section.getSectionName(), true, section.getDisplayOrder(), section.getVisible(), sectionContent));
    }

    private Map<String, Object> buildSectionRow(
        String sectionCode,
        String sectionName,
        boolean enabled,
        Integer displayOrder,
        Boolean visible,
        String sectionContent
    ) {
        Map<String, Object> row = new HashMap<>();
        row.put("sectionCode", sectionCode);
        row.put("sectionName", sectionName);
        row.put("sectionContent", sectionContent);
        row.put("enabled", enabled);
        row.put("displayOrder", displayOrder);
        row.put("visibility", Boolean.TRUE.equals(visible) ? "VISIBLE" : "HIDDEN");
        return row;
    }

    private String renderSectionBody(ComposedReportSection composedSection, RenderedReportSection renderedSection) {
        String renderedBody = renderedSection.blocks().stream()
            .filter(block -> Boolean.TRUE.equals(block.getVisible()))
            .map(this::renderBlockText)
            .filter(StringUtils::hasText)
            .collect(Collectors.joining("\n"));
        if (StringUtils.hasText(renderedBody)) {
            return renderedBody;
        }

        return composedSection.contentViews().stream()
            .map(ReportContentView::richTextContent)
            .filter(StringUtils::hasText)
            .collect(Collectors.joining("\n"));
    }

    private String renderBlockText(RenderedReportBlock block) {
        if (block == null) {
            return "";
        }
        return switch (block.getBlockType()) {
            case PARAGRAPH, NOTE -> safeText(block.getTextContent());
            case BULLET_LIST -> "• " + safeText(block.getTextContent());
            case NUMBERED_LIST -> {
                Integer sequence = block.getSequence();
                yield (sequence == null ? "1" : sequence) + ". " + safeText(block.getTextContent());
            }
            case IMAGE -> StringUtils.hasText(block.getAltText()) ? block.getAltText() : "Image";
        };
    }

    private String buildSectionContent(String sectionCode, CertificateReportContext context, boolean enabled) {
        if (!enabled) {
            return "This section is disabled by configuration.";
        }

        return switch (normalizeSectionCode(sectionCode)) {
            case "CERTIFICATE_HEADER" -> context.organizationProfile().organizationName()
                + " | " + context.accreditationProfile().accreditationBody()
                + " | " + context.templateVersion().templateCode();
            case "CERTIFICATE_IDENTITY" -> "Certificate No. " + safeText(context.summary().certificateNumber())
                + " | Serial No. " + safeText(context.summary().serialNumber());
            case "CERTIFICATE_SUMMARY" -> "Issue Date: " + (context.summary().issueDate() == null ? "" : context.summary().issueDate())
                + " | Status: " + safeText(context.summary().status());
            case "PRODUCT_INFORMATION" -> "Product and specimen details are sourced from the existing certificate record.";
            case "PURPOSE" -> "Issued to document the measured hardness result for laboratory review and accreditation use.";
            case "APPLICATION" -> "Applicable to quality assurance, incoming inspection, and certificate verification workflows.";
            case "SCOPE" -> safeText(context.accreditationProfile().accreditationScope());
            case "TRACEABILITY" -> "Traceable to the configured standards references and certificate template metadata.";
            case "MANUFACTURING_INFORMATION" -> "Manufacturing information is not captured in the current certificate record.";
            case "ENVIRONMENTAL_CONDITIONS" -> "Environmental conditions are not configured for this certificate.";
            case "TECHNICAL_CHARACTERISTICS" -> resolveCertificateTypeLayoutLabel(context.summary().templateCode()) + " | " + safeText(context.summary().templateCode());
            case "TECHNICAL_SPECIFICATIONS" -> context.technicalSpecifications().isEmpty()
                ? "No technical specification rows are available."
                : context.technicalSpecifications().stream()
                    .map(spec -> spec.name() + "=" + safeText(spec.value()) + (StringUtils.hasText(spec.unit()) ? " " + spec.unit() : ""))
                    .collect(Collectors.joining(" | "));
            case "MEASUREMENT_RESULTS" -> buildMeasurementsText(context);
            case "REPEATABILITY_MEASUREMENTS" -> buildMeasurementsText(context);
            case "STATISTICAL_SUMMARY" -> buildStatisticalSummary(context);
            case "INSTRUCTIONS_FOR_USE" -> "No special instructions have been configured.";
            case "STORAGE_INFORMATION" -> "Store the printed certificate in a controlled records archive.";
            case "MARKING" -> "Marking requirements are not configured in the current data set.";
            case "PACKAGING" -> "Packaging information is not configured in the current data set.";
            case "GENERAL_COMMENTS" -> "No general comments supplied.";
            case "STANDARDS" -> buildStandardsText(context);
            case "REFERENCES" -> buildStandardsText(context);
            case "VERIFICATION_INFORMATION" -> context.verificationInformation().verificationUrl()
                + " | " + context.verificationInformation().qrPayload();
            case "REVISION_INFORMATION" -> buildRevisionInformationText(context);
            case "AUTHORIZED_SIGNATORY" -> context.signatoryInformation().name()
                + " | " + context.signatoryInformation().title()
                + " | " + context.signatoryInformation().approvalStatus();
            case "FOOTER" -> context.footer().generatedAt() == null
                ? "Generated certificate footer"
                : "Generated " + DATE_TIME_FORMATTER.format(context.footer().generatedAt());
            default -> "No data available.";
        };
    }

    private String buildStatisticalSummary(CertificateReportContext context) {
        long measurementCount = context.measurementGroups().stream()
            .mapToLong(group -> group.measurements() == null ? 0 : group.measurements().size())
            .sum();

        if (measurementCount == 0) {
            return "No statistical summary available.";
        }

        return "Measurement rows: " + measurementCount + " | Repeatability table available";
    }

    private String buildRevisionInformationText(CertificateReportContext context) {
        StringBuilder builder = new StringBuilder();
        if (context.footer().generatedAt() != null) {
            builder.append("Generated ").append(DATE_TIME_FORMATTER.format(context.footer().generatedAt()));
        } else {
            builder.append("Generated certificate footer");
        }
        if (StringUtils.hasText(context.footer().pageLabel())) {
            builder.append(" | ").append(context.footer().pageLabel());
        }
        if (StringUtils.hasText(context.footer().watermarkText())) {
            builder.append(" | ").append(context.footer().watermarkText());
        }
        return builder.toString();
    }

    private String normalizeSectionCode(String sectionCode) {
        return sectionCode == null ? "" : sectionCode.trim().toUpperCase();
    }

    private String formatMeasurement(ReportMeasurement measurement) {
        return MessageFormat.format(
            "Location: {0} | Rockwell HRBW reading: {1}",
            safeText(measurement.location()),
            formatNumber(measurement.hardnessValue())
        );
    }

    private String formatNumber(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }

    private CertificateFileResponse toResponse(CertificateFile file) {
        return CertificateFileResponse.builder()
            .id(file.getId())
            .fileName(file.getFileName())
            .contentType(file.getContentType())
            .fileSize(file.getFileSize())
            .filePath(file.getFilePath())
            .fileVersion(file.getFileVersion())
            .generatedAt(file.getGeneratedAt())
            .downloadUrl(getDownloadUrl(file.getCertificate().getId(), file.getFileVersion()))
            .previewUrl(getPreviewUrl(file.getCertificate().getId(), file.getFileVersion()))
            .printUrl("/certificates/" + file.getCertificate().getId() + "/files/" + file.getFileVersion() + "/print")
            .certificateId(file.getCertificate().getId())
            .certificateNumber(file.getCertificate().getCertificateNumber())
            .createdAt(file.getCreatedAt())
            .createdBy(file.getCreatedBy())
            .build();
    }

    private String buildFileName(Certificate certificate, int version) {
        String certificateNumber = certificate.getCertificateNumber() == null ? "certificate" : certificate.getCertificateNumber();
        String safeCertificateNumber = certificateNumber.replaceAll("[^A-Za-z0-9._-]", "_");
        return safeCertificateNumber + "-v" + version + ".pdf";
    }

    private String buildFailureMessage(Certificate certificate) {
        return "Unable to generate PDF for certificate "
            + (certificate == null ? "unknown" : certificate.getId());
    }

    private String resolveActor(String actor) {
        return (actor == null || actor.isBlank()) ? AuditActions.SYSTEM_ACTOR : actor;
    }

    private record SectionDescriptor(String sectionCode, String sectionName, int displayOrder) {
    }
}

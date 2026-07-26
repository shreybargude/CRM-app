package com.crm.certificate.manual.service;

import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateFile;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.exception.InvalidCertificateException;
import com.crm.certificate.exception.PdfGenerationException;
import com.crm.certificate.exception.StorageException;
import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificatePdfArtifact;
import com.crm.certificate.manual.model.ManualCertificateReviewModel;
import com.crm.certificate.manual.model.ManualValidationMessage;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.admin.service.SignatoryProfileService;
import com.crm.certificate.report.ReportServiceImpl;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.repository.CertificateFileRepository;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ManualCertificatePdfServiceImpl implements ManualCertificatePdfService {

    private static final String PDF_CONTENT_TYPE = "application/pdf";

    private final ManualCertificateReviewService reviewService;
    private final CertificateRepository certificateRepository;
    private final CertificateFileRepository certificateFileRepository;
    private final CertificateTemplateRepository certificateTemplateRepository;
    private final OrganizationProfileService organizationProfileService;
    private final SignatoryProfileService signatoryProfileService;
    private final ReportServiceImpl reportService;
    private final AuditService auditService;

    public ManualCertificatePdfServiceImpl(
        ManualCertificateReviewService reviewService,
        CertificateRepository certificateRepository,
        CertificateFileRepository certificateFileRepository,
        CertificateTemplateRepository certificateTemplateRepository,
        OrganizationProfileService organizationProfileService,
        SignatoryProfileService signatoryProfileService,
        ReportServiceImpl reportService,
        AuditService auditService
    ) {
        this.reviewService = reviewService;
        this.certificateRepository = certificateRepository;
        this.certificateFileRepository = certificateFileRepository;
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.organizationProfileService = organizationProfileService;
        this.signatoryProfileService = signatoryProfileService;
        this.reportService = reportService;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public ManualCertificatePdfArtifact preview(ManualCertificateForm form, String actor) {
        ManualCertificateReviewModel reviewModel = reviewAndValidate(form, actor);
        Long certificateId = findCertificateId(reviewModel.form().getCertificateNumber()).orElse(null);
        JasperPrint print = renderPrint(adjustContextForPdf(reviewModel.reportContext()), certificateId);
        byte[] pdfBytes = export(print);
        int fileVersion = resolveNextVersion(certificateId);
        String fileName = buildFileName(reviewModel.form().getCertificateNumber(), fileVersion);
        return new ManualCertificatePdfArtifact(pdfBytes, fileName, PDF_CONTENT_TYPE, certificateId, fileVersion);
    }

    @Override
    @Transactional
    public ManualCertificatePdfArtifact generate(ManualCertificateForm form, String actor) {
        ManualCertificateReviewModel reviewModel = reviewAndValidate(form, actor);
        String resolvedActor = resolveActor(actor);
        Certificate certificate = findOrCreateCertificate(reviewModel, resolvedActor);
        Long certificateId = certificate.getId();
        int nextVersion = resolveNextVersion(certificateId);

        JasperPrint print = renderPrint(adjustContextForPdf(reviewModel.reportContext()), certificateId);
        byte[] pdfBytes = export(print);

        CertificateFile certificateFile = CertificateFile.builder()
            .certificate(certificate)
            .fileName(buildFileName(certificate.getCertificateNumber(), nextVersion))
            .contentType(PDF_CONTENT_TYPE)
            .fileSize((long) pdfBytes.length)
            .filePath(reportService.getStoragePath(certificateId, nextVersion))
            .fileVersion(nextVersion)
            .fileBlob(pdfBytes)
            .createdBy(resolvedActor)
            .build();

        try {
            certificateFileRepository.save(certificateFile);
        } catch (RuntimeException ex) {
            throw new StorageException("Unable to archive the generated manual PDF.", ex);
        }

        auditService.logAuditEvent(
            certificateId,
            AuditActions.GENERATE_PDF,
            resolvedActor,
            "Generated manual HRBW PDF version " + nextVersion + " for certificate " + certificate.getCertificateNumber()
        );

        return new ManualCertificatePdfArtifact(
            pdfBytes,
            certificateFile.getFileName(),
            PDF_CONTENT_TYPE,
            certificateId,
            nextVersion
        );
    }

    private ManualCertificateReviewModel reviewAndValidate(ManualCertificateForm form, String actor) {
        ManualCertificateForm effectiveForm = normalizeDemoDates(form);
        ManualCertificateReviewModel reviewModel = reviewService.review(effectiveForm, resolveActor(actor));
        if (reviewModel.reviewResult() == null || !reviewModel.reviewResult().complete()) {
            throw new InvalidCertificateException("Manual draft is incomplete.", toViolations(reviewModel));
        }
        if (!isReadyForPdf(reviewModel)) {
            throw new InvalidCertificateException(
                "Manual draft is missing report content required for PDF generation.",
                List.of(
                    "certificateNumber: Certificate number is required",
                    "serialNumber: Serial number is required",
                    "issueDate: Issue date is required",
                    "assignedValue: Assigned value is required",
                    "uncertainty: Uncertainty is required",
                    "diameter: Diameter is required",
                    "thickness: Thickness is required",
                    "authorizedSignatoryName: Authorized signatory is required",
                    "certificateTemplate: Certificate template is required",
                    "status: Certificate status is required"
                )
            );
        }
        validateGovernedMasterData(reviewModel);
        return reviewModel;
    }

    private ManualCertificateForm normalizeDemoDates(ManualCertificateForm form) {
        ManualCertificateForm effectiveForm = form == null ? reviewService.createDefaultForm() : form.copy();
        boolean missingIssueDate = effectiveForm.getIssueDate() == null;
        boolean missingManufactureDate = effectiveForm.getManufactureDate() == null;
        if (missingIssueDate || missingManufactureDate) {
            ManualCertificateForm defaults = reviewService.createDefaultForm();
            if (missingIssueDate) {
                effectiveForm.setIssueDate(defaults.getIssueDate());
            }
            if (missingManufactureDate) {
                effectiveForm.setManufactureDate(defaults.getManufactureDate());
            }
        }
        return effectiveForm;
    }

    private boolean isReadyForPdf(ManualCertificateReviewModel reviewModel) {
        if (reviewModel == null || reviewModel.reportContext() == null || reviewModel.reportContext().summary() == null) {
            return false;
        }
        var summary = reviewModel.reportContext().summary();
        return StringUtils.hasText(summary.certificateNumber())
            && StringUtils.hasText(summary.serialNumber())
            && summary.issueDate() != null
            && summary.assignedValue() != null
            && summary.uncertainty() != null
            && summary.diameter() != null
            && summary.thickness() != null
            && reviewModel.reportContext().signatoryInformation() != null
            && StringUtils.hasText(reviewModel.reportContext().signatoryInformation().name())
            && reviewModel.reportContext().templateVersion() != null
            && StringUtils.hasText(reviewModel.reportContext().templateVersion().templateCode());
    }

    private void validateGovernedMasterData(ManualCertificateReviewModel reviewModel) {
        List<String> violations = new ArrayList<>();
        if (organizationProfileService.getActiveProfileView().isEmpty()) {
            violations.add("organizationProfile: Active organization configuration is required");
        }
        String signatoryName = reviewModel.reportContext().signatoryInformation() == null
            ? null
            : reviewModel.reportContext().signatoryInformation().name();
        if (!StringUtils.hasText(signatoryName) || signatoryProfileService.getActiveProfileView(signatoryName).isEmpty()) {
            violations.add("signatory: Active authorized signatory is required");
        }
        if (!violations.isEmpty()) {
            throw new InvalidCertificateException(
                "Manual draft cannot be rendered because governed master data is inactive or missing.",
                violations
            );
        }
    }

    private List<String> toViolations(ManualCertificateReviewModel reviewModel) {
        List<String> violations = new ArrayList<>();
        if (reviewModel.reviewResult() != null) {
            reviewModel.reviewResult().missingSections().forEach(section -> violations.add("missingSections: " + section));
            reviewModel.reviewResult().messages().forEach(message -> violations.add(formatViolation(message)));
        }
        if (violations.isEmpty()) {
            violations.add("manualCertificateForm: Manual draft is incomplete");
        }
        return violations;
    }

    private String formatViolation(ManualValidationMessage message) {
        String field = StringUtils.hasText(message.field()) ? message.field() : message.step();
        return field + ": " + message.message();
    }

    private Optional<Long> findCertificateId(String certificateNumber) {
        if (!StringUtils.hasText(certificateNumber)) {
            return Optional.empty();
        }
        return certificateRepository.findByCertificateNumber(certificateNumber.trim()).map(Certificate::getId);
    }

    private Certificate findOrCreateCertificate(ManualCertificateReviewModel reviewModel, String actor) {
        ManualCertificateForm form = reviewModel.form();
        CertificateTemplate template = resolveTemplate(form.getCertificateTypeCode(), reviewModel.reportContext().templateVersion().templateCode());
        Certificate certificate = certificateRepository.findByCertificateNumber(form.getCertificateNumber().trim())
            .orElseGet(() -> Certificate.builder().build());

        certificate.setCertificateNumber(resolveRequiredText(form.getCertificateNumber(), "CRM-HRBW-001"));
        certificate.setSerialNumber(resolveRequiredText(form.getSerialNumber(), "HRBW-001"));
        certificate.setIssueDate(form.getIssueDate() == null ? LocalDate.now() : form.getIssueDate());
        certificate.setAssignedValue(reviewModel.reportContext().summary().assignedValue() == null ? form.getAssignedValue() : reviewModel.reportContext().summary().assignedValue());
        certificate.setUncertainty(reviewModel.reportContext().summary().uncertainty() == null ? form.getUncertaintyValue() : reviewModel.reportContext().summary().uncertainty());
        certificate.setDiameter(reviewModel.reportContext().summary().diameter());
        certificate.setThickness(reviewModel.reportContext().summary().thickness());
        certificate.setAuthorizedSignatoryName(resolveRequiredText(reviewModel.reportContext().signatoryInformation().name(), "Unknown signatory"));
        certificate.setAuthorizedSignatoryTitle(reviewModel.reportContext().signatoryInformation().title());
        certificate.setAuthorizedSignatorySignaturePath(reviewModel.reportContext().signatoryInformation().signaturePath());
        certificate.setCertificateTemplate(template);
        certificate.setStatus(CertificateStatus.PDF_GENERATED);
        certificate.setIsActive(Boolean.TRUE);

        return certificateRepository.save(certificate);
    }

    private CertificateTemplate resolveTemplate(String preferredTemplateCode, String fallbackTemplateCode) {
        String candidateCode = StringUtils.hasText(preferredTemplateCode) ? preferredTemplateCode.trim() : fallbackTemplateCode;
        return certificateTemplateRepository.findByTemplateCode(candidateCode)
            .or(() -> certificateTemplateRepository.findByTemplateCode(fallbackTemplateCode))
            .orElseThrow(() -> new PdfGenerationException("Unable to resolve certificate template for manual HRBW generation."));
    }

    private JasperPrint renderPrint(CertificateReportContext context, Long certificateId) {
        try {
            JasperReport compiledReport = getCompiledReport();
            JasperPrint print = JasperFillManager.fillReport(
                compiledReport,
                buildParameters(context, certificateId),
                new JREmptyDataSource(3)
            );
            if (print == null) {
                throw new PdfGenerationException("Jasper rendering returned no output.");
            }
            return print;
        } catch (JRException ex) {
            throw new PdfGenerationException("Unable to render manual HRBW PDF.", ex);
        }
    }

    private CertificateReportContext adjustContextForPdf(CertificateReportContext context) {
        if (context == null) {
            throw new PdfGenerationException("Manual certificate report context is missing.");
        }
        return new CertificateReportContext(
            new com.crm.certificate.report.context.ReportHeader(
                context.header().organizationName(),
                context.header().certificateNumber(),
                context.header().serialNumber(),
                context.header().issueDate(),
                context.header().templateCode(),
                "APPROVED",
                context.header().generatedAt()
            ),
            new com.crm.certificate.report.context.ReportSummary(
                context.summary().certificateNumber(),
                context.summary().serialNumber(),
                context.summary().issueDate(),
                context.summary().assignedValue(),
                context.summary().uncertainty(),
                context.summary().diameter(),
                context.summary().thickness(),
                "APPROVED",
                context.summary().templateCode()
            ),
            context.organizationProfile(),
            context.brandingAsset(),
            context.accreditationProfile(),
            context.templateVersion(),
            context.watermarkProfile(),
            context.watermarkInformation(),
            context.technicalSpecifications(),
            context.measurementGroups(),
            context.standardsReferences(),
            context.verificationInformation(),
            context.signatoryInformation(),
            context.footer(),
            context.sections()
        );
    }

    private Map<String, Object> buildParameters(CertificateReportContext context, Long certificateId) {
        try {
            Method method = ReportServiceImpl.class.getDeclaredMethod("buildParameters", CertificateReportContext.class, Long.class);
            method.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> parameters = (Map<String, Object>) method.invoke(reportService, context, certificateId);
            return parameters;
        } catch (NoSuchMethodException | IllegalAccessException ex) {
            throw new PdfGenerationException("Unable to access the shared PDF rendering pipeline.", ex);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof PdfGenerationException pdfGenerationException) {
                throw pdfGenerationException;
            }
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new PdfGenerationException("Unable to build manual HRBW PDF parameters.", cause == null ? ex : cause);
        }
    }

    private JasperReport getCompiledReport() {
        try {
            Method method = ReportServiceImpl.class.getDeclaredMethod("getCompiledReport");
            method.setAccessible(true);
            return (JasperReport) method.invoke(reportService);
        } catch (NoSuchMethodException | IllegalAccessException ex) {
            throw new PdfGenerationException("Unable to access the shared PDF template.", ex);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof PdfGenerationException pdfGenerationException) {
                throw pdfGenerationException;
            }
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new PdfGenerationException("Unable to compile the shared PDF template.", cause == null ? ex : cause);
        }
    }

    private byte[] export(JasperPrint print) {
        try {
            return JasperExportManager.exportReportToPdf(print);
        } catch (JRException ex) {
            throw new PdfGenerationException("Unable to export the rendered manual HRBW PDF.", ex);
        }
    }

    private String buildFileName(String certificateNumber, int version) {
        String safeCertificateNumber = StringUtils.hasText(certificateNumber)
            ? certificateNumber.trim().replaceAll("[^A-Za-z0-9._-]", "_")
            : "manual-certificate";
        return safeCertificateNumber + "-v" + version + ".pdf";
    }

    private int resolveNextVersion(Long certificateId) {
        if (certificateId == null) {
            return 1;
        }
        return certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(certificateId)
            .map(file -> file.getFileVersion() + 1)
            .orElse(1);
    }

    private String resolveRequiredText(String preferred, String fallback) {
        return StringUtils.hasText(preferred) ? preferred.trim() : fallback;
    }

    private String resolveActor(String actor) {
        return StringUtils.hasText(actor) ? actor : AuditActions.SYSTEM_ACTOR;
    }
}

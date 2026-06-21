package com.example.demo.certificate.report;

import com.example.demo.certificate.dto.CertificateFileResponse;
import com.example.demo.certificate.entity.Certificate;
import com.example.demo.certificate.entity.CertificateFile;
import com.example.demo.certificate.entity.CertificateStatus;
import com.example.demo.certificate.entity.RepeatabilityMeasurement;
import com.example.demo.certificate.exception.CertificateNotFoundException;
import com.example.demo.certificate.exception.PdfGenerationException;
import com.example.demo.certificate.exception.StorageException;
import com.example.demo.certificate.repository.CertificateFileRepository;
import com.example.demo.certificate.repository.CertificateRepository;
import com.example.demo.certificate.service.AuditActions;
import com.example.demo.certificate.service.AuditService;
import com.example.demo.certificate.service.ReportService;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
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

    private volatile JasperReport cachedReport;

    public ReportServiceImpl(
        CertificateRepository certificateRepository,
        CertificateFileRepository certificateFileRepository,
        AuditService auditService
    ) {
        this.certificateRepository = certificateRepository;
        this.certificateFileRepository = certificateFileRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateCertificatePdf(Certificate certificate) {
        if (!isReadyForPdfGeneration(certificate)) {
            throw new PdfGenerationException(certificate == null ? null : certificate.getId(),
                "Certificate data is incomplete for PDF generation");
        }

        try {
            JasperPrint print = JasperFillManager.fillReport(
                getCompiledReport(),
                buildParameters(certificate),
                new JREmptyDataSource(1)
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
            AuditActions.PDF_GENERATED,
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

    private JasperReport compileReport() {
        ClassPathResource resource = new ClassPathResource("reports/certificate-template.jrxml");
        try (InputStream inputStream = resource.getInputStream()) {
            return JasperCompileManager.compileReport(inputStream);
        } catch (IOException | JRException ex) {
            throw new PdfGenerationException("Unable to load certificate report template", ex);
        }
    }

    private Map<String, Object> buildParameters(Certificate certificate) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("certificateNumber", safeText(certificate.getCertificateNumber()));
        parameters.put("serialNumber", safeText(certificate.getSerialNumber()));
        parameters.put("issueDate", certificate.getIssueDate() == null ? "" : certificate.getIssueDate().toString());
        parameters.put("assignedValue", formatNumber(certificate.getAssignedValue()));
        parameters.put("uncertainty", formatNumber(certificate.getUncertainty()));
        parameters.put("diameter", formatNumber(certificate.getDiameter()));
        parameters.put("thickness", formatNumber(certificate.getThickness()));
        parameters.put("status", certificate.getStatus() == null ? "" : certificate.getStatus().name());
        parameters.put("templateCode", certificate.getCertificateTemplate() == null ? "" : safeText(certificate.getCertificateTemplate().getTemplateCode()));
        parameters.put("signatoryName", safeText(certificate.getAuthorizedSignatoryName()));
        parameters.put("signatoryTitle", safeText(certificate.getAuthorizedSignatoryTitle()));
        parameters.put("signaturePath", safeText(certificate.getAuthorizedSignatorySignaturePath()));
        parameters.put("measurementsText", buildMeasurementsText(certificate));
        parameters.put("generatedAt", DATE_TIME_FORMATTER.format(java.time.LocalDateTime.now()));
        return parameters;
    }

    private String buildMeasurementsText(Certificate certificate) {
        if (certificate.getRepeatabilityMeasurements() == null || certificate.getRepeatabilityMeasurements().isEmpty()) {
            return "No repeatability measurements recorded.";
        }

        return certificate.getRepeatabilityMeasurements().stream()
            .map(this::formatMeasurement)
            .collect(Collectors.joining("\n"));
    }

    private String formatMeasurement(RepeatabilityMeasurement measurement) {
        return MessageFormat.format(
            "Location: {0} | Diagonal: {1} | Hardness: {2}",
            safeText(measurement.getLocation()),
            formatNumber(measurement.getDiagonalReading()),
            formatNumber(measurement.getHardnessValue())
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
}

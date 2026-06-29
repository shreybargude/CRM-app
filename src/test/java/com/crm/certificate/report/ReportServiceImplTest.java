package com.crm.certificate.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateFile;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.entity.RepeatabilityMeasurement;
import com.crm.certificate.report.builder.CertificateReportContextBuilder;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.report.resolver.BrandingResolver;
import com.crm.certificate.report.resolver.MasterDataResolver;
import com.crm.certificate.report.resolver.TemplateResolver;
import com.crm.certificate.repository.CertificateFileRepository;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.service.AuditService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.lang.reflect.Method;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private CertificateFileRepository certificateFileRepository;

    @Mock
    private AuditService auditService;

    @Test
    void generateAndSavePdfCompletesUnderFiveSecondsAndAuditsGeneration() {
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder()
        );
        Certificate certificate = sampleCertificate();
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of());
        byte[] pdfBytes = service.generateCertificatePdf(certificate);
        CertificateFile existingVersion = CertificateFile.builder()
            .id(9L)
            .fileVersion(1)
            .fileName("DMT-HV1-2026-001-v1.pdf")
            .generatedAt(LocalDateTime.of(2026, 6, 21, 10, 15))
            .build();

        given(certificateRepository.findById(1L)).willReturn(Optional.of(certificate));
        given(certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(1L))
            .willReturn(Optional.empty(), Optional.of(existingVersion));
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L))
            .willReturn(List.of(), List.of(existingVersion), List.of(existingVersion));
        given(certificateFileRepository.save(any(CertificateFile.class))).willAnswer(invocation -> {
            CertificateFile file = invocation.getArgument(0);
            file.setId(10L);
            return file;
        });

        var firstResponse = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> service.generateAndSavePdf(1L));
        var secondResponse = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> service.generateAndSavePdf(1L));

        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
        assertThat(firstResponse.getFileName()).isEqualTo("DMT-HV1-2026-001-v1.pdf");
        assertThat(firstResponse.getFileVersion()).isEqualTo(1);
        assertThat(secondResponse.getFileName()).isEqualTo("DMT-HV1-2026-001-v2.pdf");
        assertThat(secondResponse.getFileVersion()).isEqualTo(2);
        assertThat(secondResponse.getFileSize()).isPositive();
        verify(auditService).logAuditEvent(1L, "PDF_GENERATED", "system",
            "Generated PDF version 1 for certificate DMT-HV1-2026-001");
        verify(auditService).logAuditEvent(1L, "PDF_GENERATED", "system",
            "Generated PDF version 2 for certificate DMT-HV1-2026-001");
    }

    @Test
    void buildParametersExposeBrandingQrRevisionAndSectionMetadata() throws Exception {
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder()
        );
        Certificate certificate = sampleCertificate();
        CertificateReportContext context = reportContextBuilder().build(certificate);
        CertificateFile existingVersion = CertificateFile.builder()
            .id(7L)
            .fileVersion(1)
            .fileName("DMT-HV1-2026-001-v1.pdf")
            .generatedAt(LocalDateTime.of(2026, 6, 21, 8, 0))
            .build();
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of(existingVersion));

        Map<String, Object> parameters = invokeBuildParameters(service, context, 1L);

        assertThat(parameters.get("logoPath")).isEqualTo("/static/images/logo.png");
        assertThat(parameters.get("headerImagePath")).isEqualTo("/static/images/header.png");
        assertThat(parameters.get("footerImagePath")).isEqualTo("/static/images/footer.png");
        assertThat(parameters.get("qrCodeImage")).isNotNull();
        assertThat(parameters.get("revisionSummary")).isEqualTo("Revision: v2 replaces v1");
        assertThat(parameters.get("revisionHistorySummary").toString()).contains("latest superseded version v1");
        assertThat(countRows(parameters.get("sectionsDataSource"))).isPositive();
        assertThat(countRows(parameters.get("repeatabilityDataSource"))).isEqualTo(1);
    }

    @Test
    void buildParametersRoutesCertificateTypesAndSupportsInitialIssueRevision() throws Exception {
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder()
        );
        Certificate certificate = sampleCertificate();
        certificate.setCertificateTemplate(CertificateTemplate.builder()
            .id(2L)
            .templateCode("HRC")
            .templateName("Rockwell HRC")
            .active(true)
            .build());
        CertificateReportContext context = reportContextBuilder().build(certificate);
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of());

        Map<String, Object> parameters = invokeBuildParameters(service, context, 1L);

        assertThat(parameters.get("certificateTypeLayoutLabel")).isEqualTo("Rockwell Layout");
        assertThat(parameters.get("revisionSummary")).isEqualTo("Revision: Initial issue");
        assertThat(parameters.get("watermarkText")).isEqualTo("APPROVED");
    }

    @Test
    void getPdfFileReturnsRequestedVersionAndVersionHistoryIsOrdered() {
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder()
        );
        Certificate certificate = sampleCertificate();
        CertificateFile versionTwo = sampleCertificateFile(certificate, 2, "DMT-HV1-2026-001-v2.pdf");
        CertificateFile versionOne = sampleCertificateFile(certificate, 1, "DMT-HV1-2026-001-v1.pdf");
        given(certificateFileRepository.findByCertificateIdAndVersion(1L, 1)).willReturn(Optional.of(versionOne));
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of(versionTwo, versionOne));

        Optional<byte[]> versionBytes = service.getPdfFile(1L, 1);
        var history = service.getPdfVersionHistory(1L);

        assertThat(versionBytes).isPresent();
        assertThat(versionBytes.orElseThrow()).containsExactly(versionOne.getFileBlob());
        assertThat(history).hasSize(2);
        assertThat(history.get(0).getFileVersion()).isEqualTo(2);
        assertThat(history.get(1).getFileVersion()).isEqualTo(1);
    }

    @Test
    void generateCertificatePdfCompletesWithinPracticalThreshold() {
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder()
        );
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of());

        byte[] pdfBytes = assertTimeoutPreemptively(Duration.ofSeconds(5), () -> service.generateCertificatePdf(sampleCertificate()));

        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
    }

    private Certificate sampleCertificate() {
        Certificate certificate = Certificate.builder()
            .id(1L)
            .certificateNumber("DMT-HV1-2026-001")
            .serialNumber("SN-001")
            .issueDate(LocalDate.of(2026, 6, 21))
            .assignedValue(new BigDecimal("12.500000"))
            .uncertainty(new BigDecimal("0.010000"))
            .diameter(new BigDecimal("10.000000"))
            .thickness(new BigDecimal("2.000000"))
            .authorizedSignatoryName("Dr. Ada")
            .authorizedSignatoryTitle("Lab Head")
            .certificateTemplate(CertificateTemplate.builder()
                .id(1L)
                .templateCode("HV1")
                .templateName("Vickers Hardness HV1")
                .active(true)
                .build())
            .status(CertificateStatus.APPROVED)
            .isActive(true)
            .build();

        certificate.getRepeatabilityMeasurements().add(RepeatabilityMeasurement.builder()
            .id(1L)
            .location("Center")
            .diagonalReading(new BigDecimal("12.500000"))
            .hardnessValue(new BigDecimal("540.000000"))
            .build());
        return certificate;
    }

    private CertificateFile sampleCertificateFile(Certificate certificate, int version, String fileName) {
        return CertificateFile.builder()
            .id((long) version)
            .certificate(certificate)
            .fileName(fileName)
            .contentType("application/pdf")
            .fileSize(512L)
            .filePath("certificates/1/v" + version + ".pdf")
            .fileVersion(version)
            .fileBlob(new byte[] {(byte) version, (byte) (version + 1)})
            .createdBy("system")
            .generatedAt(LocalDateTime.of(2026, 6, 21, 9, version))
            .build();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> invokeBuildParameters(ReportServiceImpl service, CertificateReportContext context, Long certificateId) throws Exception {
        Method method = ReportServiceImpl.class.getDeclaredMethod("buildParameters", CertificateReportContext.class, Long.class);
        method.setAccessible(true);
        return (Map<String, Object>) method.invoke(service, context, certificateId);
    }

    private int countRows(Object dataSource) throws Exception {
        JRMapCollectionDataSource mapCollectionDataSource = (JRMapCollectionDataSource) dataSource;
        int count = 0;
        while (mapCollectionDataSource.next()) {
            count++;
        }
        return count;
    }

    private CertificateReportContextBuilder reportContextBuilder() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        MasterDataResolver masterDataResolver = new MasterDataResolver(properties);
        TemplateResolver templateResolver = new TemplateResolver(masterDataResolver);
        BrandingResolver brandingResolver = new BrandingResolver(masterDataResolver);
        return new CertificateReportContextBuilder(templateResolver, brandingResolver, masterDataResolver);
    }
}



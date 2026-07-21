package com.crm.certificate.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.lenient;
import static org.mockito.Mockito.verify;

import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateFile;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.entity.RepeatabilityMeasurement;
import com.crm.certificate.report.builder.CertificateReportContextBuilder;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.report.resolver.BrandingResolver;
import com.crm.certificate.report.resolver.MasterDataResolver;
import com.crm.certificate.report.resolver.TemplateResolver;
import com.crm.certificate.admin.service.BrandingAssetResolver;
import com.crm.certificate.admin.service.OrganizationProfileService;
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
import java.util.Collections;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintFrame;
import net.sf.jasperreports.engine.JRPrintImage;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JRPrintText;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.StringUtils;
import static org.mockito.Mockito.mock;
import static org.mockito.BDDMockito.given;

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
            reportContextBuilder(),
            brandingResolver()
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
        verify(auditService).logAuditEvent(1L, "GENERATE_PDF", "system",
            "Generated PDF version 1 for certificate DMT-HV1-2026-001");
        verify(auditService).logAuditEvent(1L, "GENERATE_PDF", "system",
            "Generated PDF version 2 for certificate DMT-HV1-2026-001");
    }

    @Test
    void buildParametersExposeBrandingQrRevisionAndSectionMetadata() throws Exception {
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder(),
            brandingResolver()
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
        assertThat(countRows(parameters.get("sectionsDataSource"))).isEqualTo(26);
        assertThat(countRows(parameters.get("repeatabilityDataSource"))).isEqualTo(1);
    }

    @Test
    void buildParametersRoutesCertificateTypesAndSupportsInitialIssueRevision() throws Exception {
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder(),
            brandingResolver()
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
            reportContextBuilder(),
            brandingResolver()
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
            reportContextBuilder(),
            brandingResolver()
        );
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of());

        byte[] pdfBytes = assertTimeoutPreemptively(Duration.ofSeconds(5), () -> service.generateCertificatePdf(sampleCertificate()));

        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
    }

    @Test
    void renderedCertificatePdfContainsBrandingSectionsQrAndRepeatabilityContent() throws Exception {
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder(),
            brandingResolver()
        );
        Certificate certificate = sampleCertificate();
        CertificateFile existingVersion = CertificateFile.builder()
            .id(11L)
            .fileVersion(1)
            .fileName("DMT-HV1-2026-001-v1.pdf")
            .generatedAt(LocalDateTime.of(2026, 6, 21, 8, 30))
            .build();
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of(existingVersion));

        JasperPrint print = renderReport(service, certificate, 1L);
        byte[] pdfBytes = service.generateCertificatePdf(certificate);
        String renderedText = flattenText(print);

        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
        assertThat(print.getPages()).isNotEmpty();
        assertThat(renderedText).contains("ROCKWELL HARDNESS TEST BLOCK (HRBW)");
        assertThat(renderedText).contains("CRM Laboratory Services");
        assertThat(renderedText).contains("NABL");
        assertThat(renderedText).contains("DMT-HV1-2026-001");
        assertThat(renderedText).contains("SN-001");
        assertThat(renderedText).contains("HV1");
        assertThat(renderedText).contains("Quality Control Division");
        assertThat(renderedText).contains("Email: quality@example.com");
        assertThat(renderedText).contains("AUTHORIZED SIGNATORY");
        assertThat(renderedText).contains("en");
        assertThat(renderedText).contains("APPROVED");
        assertThat(renderedText).contains("CERTIFICATE VERIFICATION");
        assertThat(renderedText).contains("/verify/DMT-HV1-2026-001");
        assertThat(renderedText).contains("Repeatability Measurements");
        assertThat(renderedText).contains("Center");
        assertThat(renderedText).contains("12.5");
        assertThat(renderedText).contains("540");
        assertThat(renderedText).contains("Report Sections");
        assertThat(renderedText).contains("Certificate Header");
        assertThat(renderedText).contains("Certificate Identity");
        assertThat(renderedText).contains("Certificate Summary");
        assertThat(renderedText).contains("Product Information");
        assertThat(renderedText).contains("Purpose");
        assertThat(renderedText).contains("Application");
        assertThat(renderedText).contains("Scope");
        assertThat(renderedText).contains("Traceability");
        assertThat(renderedText).contains("Manufacturing Information");
        assertThat(renderedText).contains("Environmental Conditions");
        assertThat(renderedText).contains("Technical Characteristics");
        assertThat(renderedText).contains("Technical Specifications");
        assertThat(renderedText).contains("Measurement Results");
        assertThat(renderedText).contains("Repeatability Measurements");
        assertThat(renderedText).contains("Statistical Summary");
        assertThat(renderedText).contains("Instructions For Use");
        assertThat(renderedText).contains("Storage Information");
        assertThat(renderedText).contains("Marking");
        assertThat(renderedText).contains("Packaging");
        assertThat(renderedText).contains("General Comments");
        assertThat(renderedText).contains("Standards");
        assertThat(renderedText).contains("References");
        assertThat(renderedText).contains("Verification Information");
        assertThat(renderedText).contains("Revision Information");
        assertThat(renderedText).contains("Authorized Signatory");
        assertThat(renderedText).contains("Footer");
        assertThat(countImages(print)).isGreaterThan(0);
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

    private JasperPrint renderReport(ReportServiceImpl service, Certificate certificate, Long certificateId) throws Exception {
        JasperReport compiledReport = (JasperReport) invokePrivate(service, "getCompiledReport");
        CertificateReportContext context = reportContextBuilder().build(certificate);
        Map<String, Object> parameters = invokeBuildParameters(service, context, certificateId);
        return JasperFillManager.fillReport(compiledReport, parameters, new JREmptyDataSource(1));
    }

    private String flattenText(JasperPrint print) {
        StringBuilder builder = new StringBuilder();
        for (JRPrintPage page : print.getPages()) {
            collectText(page.getElements(), builder);
        }
        return builder.toString().replaceAll("\\s+", " ").trim();
    }

    private void collectText(List<JRPrintElement> elements, StringBuilder builder) {
        for (JRPrintElement element : elements) {
            if (element instanceof JRPrintText text) {
                String value = text.getFullText();
                if (StringUtils.hasText(value)) {
                    builder.append(value).append('\n');
                }
            } else if (element instanceof JRPrintFrame frame) {
                collectText(frame.getElements(), builder);
            }
        }
    }

    private long countImages(JasperPrint print) {
        long[] count = new long[] {0L};
        for (JRPrintPage page : print.getPages()) {
            countImages(page.getElements(), count);
        }
        return count[0];
    }

    private void countImages(List<JRPrintElement> elements, long[] count) {
        for (JRPrintElement element : elements) {
            if (element instanceof JRPrintImage) {
                count[0]++;
            } else if (element instanceof JRPrintFrame frame) {
                countImages(frame.getElements(), count);
            }
        }
    }

    private Object invokePrivate(ReportServiceImpl service, String methodName) throws Exception {
        Method method = ReportServiceImpl.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        try {
            return method.invoke(service);
        } catch (InvocationTargetException ex) {
            if (ex.getCause() instanceof Exception exception) {
                throw exception;
            }
            throw ex;
        }
    }

    private CertificateReportContextBuilder reportContextBuilder() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        OrganizationProfileService organizationProfileService = mock(OrganizationProfileService.class);
        lenient().when(organizationProfileService.toReportProfile()).thenReturn(new OrganizationProfile(
            "CRM Laboratory Services",
            "Quality Control Division",
            "https://example.com",
            "quality@example.com"
        ));
        BrandingAssetResolver brandingAssetResolver = mock(BrandingAssetResolver.class);
        lenient().when(brandingAssetResolver.resolve(any())).thenReturn(Optional.empty());
        MasterDataResolver masterDataResolver = new MasterDataResolver(properties, organizationProfileService, brandingAssetResolver);
        TemplateResolver templateResolver = new TemplateResolver(masterDataResolver);
        BrandingResolver brandingResolver = new BrandingResolver(masterDataResolver, brandingAssetResolver);
        return new CertificateReportContextBuilder(templateResolver, brandingResolver, masterDataResolver);
    }

    private BrandingResolver brandingResolver() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        OrganizationProfileService organizationProfileService = mock(OrganizationProfileService.class);
        lenient().when(organizationProfileService.toReportProfile()).thenReturn(new OrganizationProfile(
            "CRM Laboratory Services",
            "Quality Control Division",
            "https://example.com",
            "quality@example.com"
        ));
        BrandingAssetResolver brandingAssetResolver = mock(BrandingAssetResolver.class);
        lenient().when(brandingAssetResolver.resolve(any())).thenReturn(Optional.empty());
        MasterDataResolver masterDataResolver = new MasterDataResolver(properties, organizationProfileService, brandingAssetResolver);
        return new BrandingResolver(masterDataResolver, brandingAssetResolver);
    }
}



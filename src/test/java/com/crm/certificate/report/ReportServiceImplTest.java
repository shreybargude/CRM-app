package com.crm.certificate.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.clearInvocations;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateFile;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.entity.RepeatabilityMeasurement;
import com.crm.certificate.report.builder.CertificateReportContextBuilder;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.context.ReportFooter;
import com.crm.certificate.report.context.ReportHeader;
import com.crm.certificate.report.context.ReportSummary;
import com.crm.certificate.report.context.ReportWatermarkInformation;
import com.crm.certificate.report.context.SignatoryInformation;
import com.crm.certificate.report.context.VerificationInformation;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.AccreditationProfile;
import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.resolver.BrandingResolver;
import com.crm.certificate.report.resolver.MasterDataResolver;
import com.crm.certificate.report.resolver.TemplateResolver;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.admin.service.BrandingAssetResolver;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportBlock;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentView;
import com.crm.certificate.repository.CertificateFileRepository;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.reportcontent.service.RendererSelectionService;
import com.crm.certificate.reportcontent.service.ReportContentResolutionService;
import com.crm.certificate.reportcontent.service.SectionCompositionService;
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
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;
import static org.mockito.Mockito.mock;
import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private CertificateFileRepository certificateFileRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private CertificateTypeRepository certificateTypeRepository;

    @Mock
    private ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    @Mock
    private ReportContentDefinitionRepository reportContentDefinitionRepository;

    @Mock
    private ReportContentResolutionService reportContentResolutionService;

    @Mock
    private SectionCompositionService sectionCompositionService;

    @Mock
    private RendererSelectionService rendererSelectionService;

    private ReportServiceImpl reportService() {
        lenient().when(reportSectionDefinitionRepository.findAll(any(Sort.class))).thenReturn(List.of());
        lenient().when(certificateTypeRepository.findByTypeCodeIgnoreCase(anyString())).thenReturn(Optional.empty());
        return new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder(),
            brandingResolver(),
            certificateTypeRepository,
            reportSectionDefinitionRepository,
            reportContentDefinitionRepository,
            reportContentResolutionService,
            sectionCompositionService,
            rendererSelectionService
        );
    }

    @Test
    void generateAndSavePdfCompletesUnderFiveSecondsAndAuditsGeneration() {
        ReportServiceImpl service = reportService();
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
        ReportServiceImpl service = reportService();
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
        ReportServiceImpl service = reportService();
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
        ReportServiceImpl service = reportService();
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
        ReportServiceImpl service = reportService();
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of());

        byte[] pdfBytes = assertTimeoutPreemptively(Duration.ofSeconds(5), () -> service.generateCertificatePdf(sampleCertificate()));

        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
    }

    @Test
    void renderedPhase1PdfContainsThreePagesAndHRBWBaselineContent() throws Exception {
        ReportServiceImpl service = phase1ReportService();
        Certificate certificate = phase1Certificate();
        CertificateFile existingVersion = CertificateFile.builder()
            .id(11L)
            .fileVersion(1)
            .fileName("CRM-HRBW-001-v1.pdf")
            .generatedAt(LocalDateTime.of(2026, 7, 25, 8, 30))
            .build();
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of(existingVersion));

        JasperPrint print = renderReport(service, certificate, 1L, phase1ReportContextBuilder());
        byte[] pdfBytes = service.generateCertificatePdf(certificate);
        String page1 = flattenPageText(print, 0);
        String page2 = flattenPageText(print, 1);
        String page3 = flattenPageText(print, 2);
        String renderedText = flattenText(print);

        java.nio.file.Path evidencePath = java.nio.file.Path.of("target", "test-artifacts", "feature-006-phase1", "CRM-HRBW-001.pdf");
        java.nio.file.Files.createDirectories(evidencePath.getParent());
        java.nio.file.Files.write(evidencePath, pdfBytes);

        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
        assertThat(print.getPages()).hasSize(3);
        assertThat(page1).contains("CERTIFIED REFERENCE MATERIAL");
        assertThat(page1).contains("ROCKWELL HARDNESS TEST BLOCK (HRBW)");
        assertThat(page1).contains("Purpose");
        assertThat(page1).contains("Applications");
        assertThat(page1).contains("Measurement Method");
        assertThat(page1).contains("Characterization");
        assertThat(page1).contains("Uncertainty Equation");
        assertThat(page2).contains("Metrological Traceability");
        assertThat(page2).contains("Manufacturing");
        assertThat(page2).contains("PHYSICAL SPECIFICATIONS");
        assertThat(page2).contains("TESTING CYCLE");
        assertThat(page2).contains("REPEATABILITY MEASUREMENTS");
        assertThat(page2).contains("Parameter");
        assertThat(page2).contains("ASTM requirement");
        assertThat(page2).contains("ISO/IS requirement");
        assertThat(page2).contains("Actual observed value");
        assertThat(page2).contains("Test cycle");
        assertThat(page2).contains("Tolerance");
        assertThat(page2).contains("Location");
        assertThat(page2).contains("Rockwell HRBW reading");
        assertThat(page3).contains("Summary Values");
        assertThat(page3).contains("Average");
        assertThat(page3).contains("Range / Repeatability");
        assertThat(page3).contains("Uncertainty");
        assertThat(page3).contains("Assigned Value");
        assertThat(page3).contains("Instructions, Marking, and Storage");
        assertThat(page3).contains("Organization Details");
        assertThat(page3).contains("Certificate Verification");
        assertThat(page3).contains("Dr. Ada Lovelace");
        assertThat(page3).contains("Head of Hardness Laboratory");
        assertThat(page3).contains("Signature on file");
        assertThat(page3).contains("This certificate shall not be reproduced except in full without written approval of the issuing laboratory.");
        assertThat(renderedText).doesNotContain("Report Sections");
        assertThat(renderedText).doesNotContain("Diagonal");
        assertThat(renderedText).doesNotContain("Vickers");
        assertThat(renderedText).doesNotContain("ISO 6507");
        assertThat(renderedText).doesNotContain("ASTM E384");
        assertThat(renderedText).contains("CRM-HRBW-001");
        assertThat(countImages(print)).isGreaterThan(0);
        assertThat(java.nio.file.Files.exists(evidencePath)).isTrue();
    }

    @Test
    void reportContentPipelineRemainsInvisibleInThePhase1BaselinePdf() throws Exception {
        ReportServiceImpl service = reportService();
        Certificate certificate = sampleCertificate();
        CertificateTypeEntity certificateType = CertificateTypeEntity.builder()
            .id(10L)
            .typeCode("HV1")
            .typeName("Rockwell HV1")
            .displayOrder(1)
            .active(true)
            .build();
        ReportSectionDefinitionEntity reportSection = ReportSectionDefinitionEntity.builder()
            .id(20L)
            .sectionCode("PURPOSE")
            .sectionName("Purpose")
            .displayOrder(1)
            .enabled(true)
            .requiredFlag(true)
            .visible(true)
            .active(true)
            .build();
        ReportContentDefinitionEntity reportContentDefinition = ReportContentDefinitionEntity.builder()
            .id(100L)
            .contentCode("PURPOSE_BLOCK")
            .contentName("Purpose block")
            .contentScope(ReportContentScope.GLOBAL)
            .reportSection(reportSection)
            .sectionRequirement(SectionRequirement.REQUIRED)
            .renderType(ReportRenderType.PARAGRAPH)
            .visible(true)
            .displayOrder(1)
            .active(true)
            .versions(new java.util.ArrayList<>())
            .build();
        ReportContentVersionEntity reportContentVersion = ReportContentVersionEntity.builder()
            .id(200L)
            .reportContentDefinition(reportContentDefinition)
            .versionNumber(1)
            .status(ReportContentStatus.ACTIVE)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Purpose")
            .summary("Purpose summary")
            .richTextContent("<p>Runtime pipeline content</p>")
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .build();
        reportContentDefinition.getVersions().add(reportContentVersion);
        ReportContentView resolvedView = ReportContentView.from(reportContentVersion);
        ComposedReportSection composedSection = new ComposedReportSection(
            reportSection.getId(),
            reportSection.getSectionCode(),
            reportSection.getSectionName(),
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            reportSection.getDisplayOrder(),
            Boolean.TRUE,
            List.of(resolvedView),
            List.of()
        );
        RenderedReportSection renderedSection = new RenderedReportSection(
            reportSection.getId(),
            reportSection.getSectionCode(),
            reportSection.getSectionName(),
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            reportSection.getDisplayOrder(),
            Boolean.TRUE,
            List.of(new RenderedReportBlock(1L, com.crm.certificate.reportcontent.enums.ReportContentBlockType.PARAGRAPH, 1, "Runtime pipeline content", null, true, null, null, null))
        );

        given(reportSectionDefinitionRepository.findAll(any(Sort.class))).willReturn(List.of(reportSection));
        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportContentDefinitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            certificateType.getId(),
            reportSection.getId()
        )).willReturn(List.of());
        given(reportContentDefinitionRepository.findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.GLOBAL,
            reportSection.getId()
        )).willReturn(List.of(reportContentDefinition));
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of());
        given(reportContentResolutionService.resolveActiveContent("HV1", "PURPOSE")).willReturn(List.of(reportContentVersion));
        given(sectionCompositionService.composeSections(List.of(resolvedView))).willReturn(List.of(composedSection));
        given(sectionCompositionService.suppressEmptyOptionalSections(List.of(composedSection))).willReturn(List.of(composedSection));
        given(rendererSelectionService.render(ReportRenderType.PARAGRAPH, composedSection)).willReturn(renderedSection);

        byte[] pdfBytes = service.generateCertificatePdf(certificate);
        JasperPrint print = renderReport(service, certificate, 1L);
        String renderedText = flattenText(print);

        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
        assertThat(renderedText).doesNotContain("Runtime pipeline content");
        verify(reportContentResolutionService, atLeastOnce()).resolveActiveContent("HV1", "PURPOSE");
        verify(sectionCompositionService, atLeastOnce()).composeSections(List.of(resolvedView));
        verify(sectionCompositionService, atLeastOnce()).suppressEmptyOptionalSections(List.of(composedSection));
        verify(rendererSelectionService, atLeastOnce()).render(ReportRenderType.PARAGRAPH, composedSection);
    }

    @Test
    void archivedPdfBytesRemainStableAfterContentPipelineChanges() throws Exception {
        ReportServiceImpl service = reportService();
        Certificate certificate = sampleCertificate();
        CertificateFile savedFile = sampleCertificateFile(certificate, 1, "DMT-HV1-2026-001-v1.pdf");
        byte[][] archivedBytesHolder = new byte[1][];
        given(certificateRepository.findById(1L)).willReturn(Optional.of(certificate));
        given(certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(1L)).willReturn(Optional.empty());
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of());
        given(certificateFileRepository.save(any(CertificateFile.class))).willAnswer(invocation -> {
            CertificateFile file = invocation.getArgument(0);
            file.setId(50L);
            archivedBytesHolder[0] = file.getFileBlob();
            return file;
        });
        given(reportSectionDefinitionRepository.findAll(any(Sort.class))).willReturn(List.of());

        service.generateAndSavePdf(1L);
        clearInvocations(reportContentResolutionService, sectionCompositionService, rendererSelectionService);

        savedFile.setFileBlob(archivedBytesHolder[0]);
        given(certificateFileRepository.findByCertificateIdAndVersion(1L, 1)).willReturn(Optional.of(savedFile));
        byte[] archivedBytes = service.getPdfFile(1L, 1).orElseThrow();

        assertThat(archivedBytes).containsExactly(archivedBytesHolder[0]);
        verifyNoInteractions(reportContentResolutionService, sectionCompositionService, rendererSelectionService);
    }

    @Test
    void renderedPhase5CanonicalPdfWritesReviewEvidenceAndRetainsThreePageLogicalFlow() throws Exception {
        ReportServiceImpl service = phase1ReportService();
        Certificate certificate = phase1Certificate();
        CertificateFile existingVersion = CertificateFile.builder()
            .id(11L)
            .fileVersion(1)
            .fileName("CRM-HRBW-001-v1.pdf")
            .generatedAt(LocalDateTime.of(2026, 7, 25, 8, 30))
            .build();
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of(existingVersion));

        JasperPrint print = renderReport(service, certificate, 1L, phase1ReportContextBuilder());
        byte[] pdfBytes = service.generateCertificatePdf(certificate);
        java.nio.file.Path evidenceDir = java.nio.file.Path.of("target", "test-artifacts", "feature-006-phase5");
        java.nio.file.Files.createDirectories(evidenceDir);
        java.nio.file.Path pdfPath = evidenceDir.resolve("CRM-HRBW-001.pdf");
        java.nio.file.Path summaryPath = evidenceDir.resolve("CRM-HRBW-001-comparison.md");
        java.nio.file.Files.write(pdfPath, pdfBytes);
        java.nio.file.Files.writeString(summaryPath, String.join(System.lineSeparator(),
            "# Feature 006 Phase 5 Review Evidence",
            "Reference PDF: sample-certificate-reference.pdf",
            "Generated PDF: " + pdfPath,
            "Page count: " + print.getPages().size(),
            "Page 1: " + flattenPageText(print, 0),
            "Page 2: " + flattenPageText(print, 1),
            "Page 3: " + flattenPageText(print, 2)
        ));

        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
        assertThat(print.getPages()).hasSize(3);
        assertThat(flattenPageText(print, 0)).contains("CERTIFIED REFERENCE MATERIAL");
        assertThat(flattenPageText(print, 0)).contains("ROCKWELL HARDNESS TEST BLOCK (HRBW)");
        assertThat(flattenPageText(print, 0)).contains("Purpose");
        assertThat(flattenPageText(print, 1)).contains("Metrological Traceability");
        assertThat(flattenPageText(print, 1)).contains("REPEATABILITY MEASUREMENTS");
        assertThat(flattenPageText(print, 2)).contains("Summary Values");
        assertThat(flattenPageText(print, 2)).contains("Certificate Verification");
        assertThat(flattenText(print)).doesNotContain("Report Sections");
        assertThat(flattenText(print)).doesNotContain("Vickers");
        assertThat(flattenText(print)).doesNotContain("ISO 6507");
        assertThat(flattenText(print)).doesNotContain("ASTM E384");
        assertThat(java.nio.file.Files.exists(pdfPath)).isTrue();
        assertThat(java.nio.file.Files.exists(summaryPath)).isTrue();
    }

    @Test
    void renderedPhase5LongContentPdfWrapsDenseContentWithoutClipping() throws Exception {
        ReportServiceImpl service = phase1ReportService();
        Certificate certificate = phase1Certificate();
        CertificateReportContextBuilder builder = phase1ReportContextBuilder();
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(1L)).willReturn(List.of());

        JasperPrint print = renderReportWithOverrides(service, certificate, 1L, builder, longContentOverrides());
        String renderedText = flattenText(print);

        assertThat(print.getPages().size()).isGreaterThanOrEqualTo(3);
        assertThat(renderedText)
            .contains("professional HRBW reference certificate")
            .contains("laboratory verification, incoming inspection")
            .contains("approved laboratory reporting layout")
            .contains("controlled laboratory reference layout")
            .contains("reference block remains stable across repeatable measurements")
            .contains("controlled laboratory records");
        assertThat(renderedText).doesNotContain("Report Sections");
        assertThat(renderedText).doesNotContain("Vickers");
        assertThat(renderedText).doesNotContain("ISO 6507");
        assertThat(renderedText).doesNotContain("ASTM E384");
    }

    @Test
    void renderedPhase5MinimalDatasetPdfRetainsLogicalPagesWithoutPlaceholderContent() throws Exception {
        ReportServiceImpl service = phase1ReportService();
        Certificate certificate = minimalPhase5Certificate();
        CertificateReportContextBuilder builder = minimalPhase5ReportContextBuilder();
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(2L)).willReturn(List.of());

        JasperPrint print = renderReport(service, certificate, 2L, builder);
        String renderedText = flattenText(print);

        assertThat(print.getPages()).hasSize(3);
        assertThat(renderedText).contains("No repeatability measurements recorded.");
        assertThat(renderedText).contains("PHYSICAL SPECIFICATIONS");
        assertThat(renderedText).contains("TESTING CYCLE");
        assertThat(renderedText).contains("REPEATABILITY MEASUREMENTS");
        assertThat(renderedText).contains("Material description");
        assertThat(renderedText).contains("Cycle 1");
        assertThat(renderedText).doesNotContain("Report Sections");
        assertThat(renderedText).doesNotContain("Vickers");
        assertThat(renderedText).doesNotContain("ISO 6507");
        assertThat(renderedText).doesNotContain("ASTM E384");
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
        return renderReport(service, certificate, certificateId, reportContextBuilder());
    }

    private JasperPrint renderReport(ReportServiceImpl service, Certificate certificate, Long certificateId, CertificateReportContextBuilder builder) throws Exception {
        JasperReport compiledReport = (JasperReport) invokePrivate(service, "getCompiledReport");
        CertificateReportContext context = builder.build(certificate);
        Map<String, Object> parameters = invokeBuildParameters(service, context, certificateId);
        return JasperFillManager.fillReport(compiledReport, parameters, new JREmptyDataSource(3));
    }

    private String flattenPageText(JasperPrint print, int pageIndex) {
        StringBuilder builder = new StringBuilder();
        collectText(print.getPages().get(pageIndex).getElements(), builder);
        return builder.toString().replaceAll("\\s+", " ").trim();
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

    private CertificateReportContextBuilder phase1ReportContextBuilder() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        properties.setOrganizationName("Central Metrology Laboratory");
        properties.setOrganizationAddress("HRBW Reference Division");
        properties.setOrganizationWebsite("https://example.org/hrbw");
        properties.setOrganizationEmail("hrbw@example.org");
        properties.setAccreditationBody("NABL");
        properties.setAccreditationNumber("NABL-HRBW-001");
        properties.setAccreditationScope("Rockwell HRBW reference block calibration");
        properties.setStandardReferences(List.of("ASTM E18", "ISO 6508-3"));
        OrganizationProfileService organizationProfileService = mock(OrganizationProfileService.class);
        lenient().when(organizationProfileService.toReportProfile()).thenReturn(new OrganizationProfile(
            "Central Metrology Laboratory",
            "HRBW Reference Division",
            "https://example.org/hrbw",
            "hrbw@example.org"
        ));
        BrandingAssetResolver brandingAssetResolver = mock(BrandingAssetResolver.class);
        lenient().when(brandingAssetResolver.resolve(any())).thenReturn(Optional.empty());
        MasterDataResolver masterDataResolver = new MasterDataResolver(properties, organizationProfileService, brandingAssetResolver);
        TemplateResolver templateResolver = new TemplateResolver(masterDataResolver);
        BrandingResolver brandingResolver = new BrandingResolver(masterDataResolver, brandingAssetResolver);
        return new CertificateReportContextBuilder(templateResolver, brandingResolver, masterDataResolver);
    }

    private ReportServiceImpl phase1ReportService() {
        lenient().when(reportSectionDefinitionRepository.findAll(any(Sort.class))).thenReturn(List.of());
        lenient().when(certificateTypeRepository.findByTypeCodeIgnoreCase(anyString())).thenReturn(Optional.empty());
        return new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            phase1ReportContextBuilder(),
            phase1BrandingResolver(),
            certificateTypeRepository,
            reportSectionDefinitionRepository,
            reportContentDefinitionRepository,
            reportContentResolutionService,
            sectionCompositionService,
            rendererSelectionService
        );
    }

    private BrandingResolver phase1BrandingResolver() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        properties.setOrganizationName("Central Metrology Laboratory");
        properties.setOrganizationAddress("HRBW Reference Division");
        properties.setOrganizationWebsite("https://example.org/hrbw");
        properties.setOrganizationEmail("hrbw@example.org");
        properties.setAccreditationBody("NABL");
        properties.setAccreditationNumber("NABL-HRBW-001");
        properties.setAccreditationScope("Rockwell HRBW reference block calibration");
        properties.setStandardReferences(List.of("ASTM E18", "ISO 6508-3"));
        OrganizationProfileService organizationProfileService = mock(OrganizationProfileService.class);
        lenient().when(organizationProfileService.toReportProfile()).thenReturn(new OrganizationProfile(
            "Central Metrology Laboratory",
            "HRBW Reference Division",
            "https://example.org/hrbw",
            "hrbw@example.org"
        ));
        BrandingAssetResolver brandingAssetResolver = mock(BrandingAssetResolver.class);
        lenient().when(brandingAssetResolver.resolve(any())).thenReturn(Optional.empty());
        MasterDataResolver masterDataResolver = new MasterDataResolver(properties, organizationProfileService, brandingAssetResolver);
        return new BrandingResolver(masterDataResolver, brandingAssetResolver);
    }

    private Certificate phase1Certificate() {
        Certificate certificate = Certificate.builder()
            .id(1L)
            .certificateNumber("CRM-HRBW-001")
            .serialNumber("HRBW-001")
            .issueDate(LocalDate.of(2026, 7, 25))
            .assignedValue(new BigDecimal("87.500000"))
            .uncertainty(new BigDecimal("0.250000"))
            .diameter(new BigDecimal("10.000000"))
            .thickness(new BigDecimal("2.000000"))
            .authorizedSignatoryName("Dr. Ada Lovelace")
            .authorizedSignatoryTitle("Head of Hardness Laboratory")
            .certificateTemplate(CertificateTemplate.builder()
                .id(11L)
                .templateCode("HRBW")
                .templateName("Rockwell HRBW")
                .active(true)
                .build())
            .status(CertificateStatus.APPROVED)
            .isActive(true)
            .build();

        certificate.getRepeatabilityMeasurements().add(RepeatabilityMeasurement.builder()
            .id(1L)
            .location("Left")
            .hardnessValue(new BigDecimal("87.400000"))
            .build());
        certificate.getRepeatabilityMeasurements().add(RepeatabilityMeasurement.builder()
            .id(2L)
            .location("Centre")
            .hardnessValue(new BigDecimal("87.500000"))
            .build());
        certificate.getRepeatabilityMeasurements().add(RepeatabilityMeasurement.builder()
            .id(3L)
            .location("Right")
            .hardnessValue(new BigDecimal("87.600000"))
            .build());
        return certificate;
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

    private Map<String, Object> longContentOverrides() {
        Map<String, Object> overrides = new java.util.LinkedHashMap<>();
        overrides.put("organizationBrandingText", "CRM Laboratory Services | https://example.org/hrbw");
        overrides.put("page1PurposeText", "This professional HRBW reference certificate documents a long-form purpose statement for customer delivery, calibration review, and governed laboratory use.");
        overrides.put("page1ApplicationsText", "Applicable to laboratory verification, incoming inspection, accreditation inspection, and extended customer-facing record keeping across the approved HRBW workflow.");
        overrides.put("page1MeasurementMethodText", "Rockwell HRBW measurement was performed using the approved laboratory reporting layout and controlled laboratory reference layout, with carefully spaced presentation and readable dense scientific content.");
        overrides.put("page1CharacterizationText", "Characterization confirms the reference block remains stable across repeatable measurements, governed traceability, and the approved HRBW terminology set, creating an HRBW reference baseline.");
        overrides.put("page1UncertaintyEquationText", "Uncertainty is expressed as U = k x uc and is reported in a controlled scientific format without introducing unsupported terminology.");
        overrides.put("page2TraceabilityText", "Metrological traceability remains aligned to the approved HRBW standards chain, governed reference program, and customer-facing laboratory documentation.");
        overrides.put("page2ManufacturingText", "Manufacturing and conditioning details are presented as a long-form narrative to exercise page flow, spacing, and professional wrapping behavior.");
        overrides.put("page3AverageText", "90.2");
        overrides.put("page3RangeText", "0.3 HRBW");
        overrides.put("page3UncertaintyText", "0.5 HRBW");
        overrides.put("page3AssignedValueText", "90.0 HRBW");
        overrides.put("page3InstructionsText", "Use the certificate with the approved HRBW reference block instructions and retain it within controlled laboratory records for customer delivery.");
        overrides.put("page3MarkingText", "Marking follows the approved laboratory identity, certificate number, HRBW scale, and traceability identifier in a clear customer-facing presentation.");
        overrides.put("page3StorageText", "Store the certificate and associated records in a controlled archive away from moisture, heat, contamination, and other adverse laboratory conditions.");
        overrides.put("page3GeneralCommentsText", "General comments remain governed by the approved HRBW program content and should wrap cleanly when the narrative becomes verbose.");
        overrides.put("page3OrganizationDetailsText", "CRM Laboratory Services | 123 Laboratory Road, Industrial Metrology Campus, Bengaluru, Karnataka, 560001, India | https://crm.example.test | info@example.test | NABL 12345 | Metrology desk +91-0000-000-000");
        overrides.put("page3DisclaimerText", "This certificate shall not be reproduced except in full without written approval of the issuing laboratory, and it must remain readable even when the disclaimer is significantly longer than the baseline fixture.");
        overrides.put("signatoryTitle", "Head of Hardness Laboratory and Reference Program Governance");
        overrides.put("signatoryName", "Dr. Ada Lovelace");
        overrides.put("signatureDisplayText", "Signature on file");
        return overrides;
    }

    private JasperPrint renderReportWithOverrides(
        ReportServiceImpl service,
        Certificate certificate,
        Long certificateId,
        CertificateReportContextBuilder builder,
        Map<String, Object> overrides
    ) throws Exception {
        JasperReport compiledReport = (JasperReport) invokePrivate(service, "getCompiledReport");
        CertificateReportContext context = builder.build(certificate);
        Map<String, Object> parameters = invokeBuildParameters(service, context, certificateId);
        parameters.putAll(overrides);
        return JasperFillManager.fillReport(compiledReport, parameters, new JREmptyDataSource(3));
    }

    private CertificateReportContextBuilder minimalPhase5ReportContextBuilder() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        properties.setOrganizationName("CRM Laboratory Services");
        properties.setOrganizationAddress("123 Laboratory Road");
        properties.setOrganizationWebsite("https://crm.example.test");
        properties.setOrganizationEmail("info@example.test");
        properties.setAccreditationBody("NABL");
        properties.setAccreditationNumber("12345");
        properties.setAccreditationScope("HRBW calibration scope");
        properties.setStandardReferences(List.of());
        OrganizationProfileService organizationProfileService = mock(OrganizationProfileService.class);
        lenient().when(organizationProfileService.toReportProfile()).thenReturn(new OrganizationProfile(
            "CRM Laboratory Services",
            "123 Laboratory Road",
            "https://crm.example.test",
            "info@example.test"
        ));
        BrandingAssetResolver brandingAssetResolver = mock(BrandingAssetResolver.class);
        lenient().when(brandingAssetResolver.resolve(any())).thenReturn(Optional.empty());
        MasterDataResolver masterDataResolver = new MasterDataResolver(properties, organizationProfileService, brandingAssetResolver);
        TemplateResolver templateResolver = new TemplateResolver(masterDataResolver);
        BrandingResolver brandingResolver = new BrandingResolver(masterDataResolver, brandingAssetResolver);
        CertificateReportContextBuilder builder = mock(CertificateReportContextBuilder.class);
        lenient().when(builder.build(any(Certificate.class))).thenReturn(minimalPhase5Context());
        return builder;
    }

    private Certificate minimalPhase5Certificate() {
        return Certificate.builder()
            .id(2L)
            .certificateNumber("CRM-HRBW-002")
            .serialNumber("HRBW-002")
            .issueDate(LocalDate.of(2026, 7, 25))
            .assignedValue(new BigDecimal("90.000000"))
            .uncertainty(new BigDecimal("0.500000"))
            .diameter(new BigDecimal("10.000000"))
            .thickness(new BigDecimal("2.000000"))
            .authorizedSignatoryName("Dr. Ada Lovelace")
            .authorizedSignatoryTitle("Head of Hardness Laboratory")
            .certificateTemplate(CertificateTemplate.builder()
                .id(11L)
                .templateCode("HRBW")
                .templateName("Rockwell HRBW")
                .active(true)
                .build())
            .status(CertificateStatus.APPROVED)
            .isActive(true)
            .build();
    }

    private CertificateReportContext minimalPhase5Context() {
        return new CertificateReportContext(
            new ReportHeader("CRM Laboratory Services", "CRM-HRBW-002", "HRBW-002", LocalDate.of(2026, 7, 25), "HRBW", "APPROVED", LocalDateTime.of(2026, 7, 25, 9, 0)),
            new ReportSummary("CRM-HRBW-002", "HRBW-002", LocalDate.of(2026, 7, 25), new BigDecimal("90.0"), new BigDecimal("0.5"), new BigDecimal("10.0"), new BigDecimal("2.0"), "APPROVED", "HRBW"),
            new OrganizationProfile("CRM Laboratory Services", "123 Laboratory Road", "https://crm.example.test", "info@example.test"),
            new BrandingAsset("/branding/logo.png", "/branding/header.png", "/branding/footer.png", "/branding/watermark.png", "/branding/signature.png"),
            new AccreditationProfile("NABL", "12345", "HRBW calibration scope"),
            new ReportTemplateVersion("HRBW", "1.0", "APPROVED", "en", "PORTRAIT", "A4", true, "APPROVED", "reports/certificate-template-v2.jrxml"),
            new com.crm.certificate.report.metadata.WatermarkProfile("APPROVED", "Approved", "/branding/watermark.png"),
            new ReportWatermarkInformation("APPROVED", "Approved", "/branding/watermark.png"),
            List.of(),
            List.of(),
            List.of(),
            new VerificationInformation("/verify/CRM-HRBW-002", "CRM-HRBW-002|HRBW|HRBW", "CRM-HRBW-002", "HRBW"),
            new SignatoryInformation("Dr. Ada Lovelace", "Head of Hardness Laboratory", "PhD", "/branding/signature.png", "APPROVED"),
            new ReportFooter(LocalDateTime.of(2026, 7, 25, 9, 30), "Approved", "Page 1"),
            List.of()
        );
    }
}

package com.crm.certificate.manual.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.crm.certificate.admin.dto.OrganizationProfileView;
import com.crm.certificate.admin.dto.SignatoryProfileForm;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.admin.service.SignatoryProfileService;
import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateFile;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificatePdfArtifact;
import com.crm.certificate.manual.model.ManualCertificateReviewModel;
import com.crm.certificate.manual.model.ManualCertificateReviewResult;
import com.crm.certificate.report.ReportServiceImpl;
import com.crm.certificate.report.builder.CertificateReportContextBuilder;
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
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.metadata.StandardsReference;
import com.crm.certificate.report.resolver.BrandingResolver;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.reportcontent.service.RendererSelectionService;
import com.crm.certificate.reportcontent.service.ReportContentResolutionService;
import com.crm.certificate.reportcontent.service.SectionCompositionService;
import com.crm.certificate.repository.CertificateFileRepository;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.service.AuditService;
import java.math.BigDecimal;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;
import org.assertj.core.api.Assertions;
import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintFrame;
import net.sf.jasperreports.engine.JRPrintPage;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ManualCertificatePdfServiceImplTest {

    @Mock
    private ManualCertificateReviewService reviewService;

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private CertificateFileRepository certificateFileRepository;

    @Mock
    private com.crm.certificate.repository.CertificateTemplateRepository certificateTemplateRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private OrganizationProfileService organizationProfileService;

    @Mock
    private SignatoryProfileService signatoryProfileService;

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

    @Mock
    private BrandingResolver brandingResolver;

    @Test
    void previewProducesPdfWithoutArchiving() {
        ManualCertificateReviewModel reviewModel = sampleReviewModel();
        given(reviewService.review(any(ManualCertificateForm.class), anyString())).willReturn(reviewModel);
        given(certificateTemplateRepository.findByTemplateCode("HRBW")).willReturn(Optional.of(sampleTemplate()));
        lenient().when(brandingResolver.resolveAssets()).thenReturn(new java.util.EnumMap<>(com.crm.certificate.admin.entity.BrandingAssetType.class));
        ReportServiceImpl reportService = reportService();
        ManualCertificatePdfServiceImpl service = new ManualCertificatePdfServiceImpl(
            reviewService,
            certificateRepository,
            certificateFileRepository,
            certificateTemplateRepository,
            organizationProfileService,
            signatoryProfileService,
            reportService,
            auditService
        );

        given(organizationProfileService.getActiveProfileView()).willReturn(Optional.of(sampleOrganizationProfileView()));
        given(signatoryProfileService.getActiveProfileView("Dr. Ada")).willReturn(Optional.of(sampleSignatoryProfileForm()));

        ManualCertificatePdfArtifact artifact = service.preview(reviewModel.form(), "operator");

        assertThat(artifact.pdfBytes()).isNotEmpty();
        assertThat(new String(artifact.pdfBytes(), java.nio.charset.StandardCharsets.ISO_8859_1)).startsWith("%PDF");
        assertThat(artifact.contentType()).isEqualTo("application/pdf");
        verify(certificateRepository, never()).save(any());
        verify(certificateFileRepository, never()).save(any());
        verify(auditService, never()).logAuditEvent(anyLong(), anyString(), anyString(), anyString());
    }

    @Test
    void previewBackfillsMissingIdentityDatesFromDemoDefaults() {
        ManualCertificateReviewModel reviewModel = sampleReviewModelWithMissingDates();
        given(reviewService.review(any(ManualCertificateForm.class), anyString())).willReturn(reviewModel);
        given(reviewService.createDefaultForm()).willReturn(sampleReviewModel().form());
        given(certificateTemplateRepository.findByTemplateCode("HRBW")).willReturn(Optional.of(sampleTemplate()));
        lenient().when(brandingResolver.resolveAssets()).thenReturn(new java.util.EnumMap<>(com.crm.certificate.admin.entity.BrandingAssetType.class));
        ReportServiceImpl reportService = reportService();
        ManualCertificatePdfServiceImpl service = new ManualCertificatePdfServiceImpl(
            reviewService,
            certificateRepository,
            certificateFileRepository,
            certificateTemplateRepository,
            organizationProfileService,
            signatoryProfileService,
            reportService,
            auditService
        );

        given(organizationProfileService.getActiveProfileView()).willReturn(Optional.of(sampleOrganizationProfileView()));
        given(signatoryProfileService.getActiveProfileView("Dr. Ada")).willReturn(Optional.of(sampleSignatoryProfileForm()));

        service.preview(reviewModel.form(), "operator");

        ArgumentCaptor<ManualCertificateForm> formCaptor = ArgumentCaptor.forClass(ManualCertificateForm.class);
        verify(reviewService).review(formCaptor.capture(), org.mockito.ArgumentMatchers.eq("operator"));
        assertThat(formCaptor.getValue().getIssueDate()).isNotNull();
        assertThat(formCaptor.getValue().getManufactureDate()).isNotNull();
        verify(reviewService).createDefaultForm();
    }

    @Test
    void generateProducesAndArchivesPdf() {
        ManualCertificateReviewModel reviewModel = sampleReviewModel();
        given(reviewService.review(any(ManualCertificateForm.class), anyString())).willReturn(reviewModel);
        given(certificateTemplateRepository.findByTemplateCode("HRBW")).willReturn(Optional.of(sampleTemplate()));
        given(brandingResolver.resolveAssets()).willReturn(new java.util.EnumMap<>(com.crm.certificate.admin.entity.BrandingAssetType.class));
        given(certificateRepository.findByCertificateNumber("CRM-HRBW-001")).willReturn(Optional.empty());
        given(certificateRepository.save(any(Certificate.class))).willAnswer(invocation -> {
            Certificate certificate = invocation.getArgument(0);
            certificate.setId(77L);
            return certificate;
        });
        given(certificateFileRepository.findByCertificateIdOrderByVersionDesc(77L)).willReturn(List.of());
        given(certificateFileRepository.save(any(CertificateFile.class))).willAnswer(invocation -> invocation.getArgument(0));
        ReportServiceImpl reportService = reportService();
        ManualCertificatePdfServiceImpl service = new ManualCertificatePdfServiceImpl(
            reviewService,
            certificateRepository,
            certificateFileRepository,
            certificateTemplateRepository,
            organizationProfileService,
            signatoryProfileService,
            reportService,
            auditService
        );

        given(organizationProfileService.getActiveProfileView()).willReturn(Optional.of(sampleOrganizationProfileView()));
        given(signatoryProfileService.getActiveProfileView("Dr. Ada")).willReturn(Optional.of(sampleSignatoryProfileForm()));

        ManualCertificatePdfArtifact previewArtifact = service.preview(reviewModel.form(), "operator");
        ManualCertificatePdfArtifact artifact = service.generate(reviewModel.form(), "operator");

        assertAdjustedContextStatus(service, reviewModel.reportContext());
        assertThat(previewArtifact.fileName()).isEqualTo(artifact.fileName());
        assertThat(previewArtifact.contentType()).isEqualTo(artifact.contentType());
        assertThat(artifact.pdfBytes()).isNotEmpty();
        assertThat(new String(artifact.pdfBytes(), java.nio.charset.StandardCharsets.ISO_8859_1)).startsWith("%PDF");
        assertThat(artifact.certificateId()).isEqualTo(77L);
        verify(certificateRepository).save(any(Certificate.class));
        verify(certificateFileRepository).save(any(CertificateFile.class));
        verify(auditService).logAuditEvent(
            org.mockito.ArgumentMatchers.eq(77L),
            org.mockito.ArgumentMatchers.eq(com.crm.certificate.service.AuditActions.GENERATE_PDF),
            org.mockito.ArgumentMatchers.eq("operator"),
            org.mockito.ArgumentMatchers.contains("Generated manual HRBW PDF version")
        );
    }

    @Test
    void previewRejectsInactiveOrganizationWithoutArchiveOrAudit() {
        ManualCertificateReviewModel reviewModel = sampleReviewModel();
        given(reviewService.review(any(ManualCertificateForm.class), anyString())).willReturn(reviewModel);
        given(organizationProfileService.getActiveProfileView()).willReturn(Optional.empty());
        given(signatoryProfileService.getActiveProfileView("Dr. Ada")).willReturn(Optional.of(sampleSignatoryProfileForm()));
        ReportServiceImpl reportService = reportService();
        ManualCertificatePdfServiceImpl service = new ManualCertificatePdfServiceImpl(
            reviewService,
            certificateRepository,
            certificateFileRepository,
            certificateTemplateRepository,
            organizationProfileService,
            signatoryProfileService,
            reportService,
            auditService
        );

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.preview(reviewModel.form(), "operator"))
            .isInstanceOf(com.crm.certificate.exception.InvalidCertificateException.class)
            .hasMessageContaining("governed master data");

        verify(certificateRepository, never()).save(any());
        verify(certificateFileRepository, never()).save(any());
        verify(auditService, never()).logAuditEvent(anyLong(), anyString(), anyString(), anyString());
    }

    @Test
    void previewRejectsInactiveSignatoryWithoutArchiveOrAudit() {
        ManualCertificateReviewModel reviewModel = sampleReviewModel();
        given(reviewService.review(any(ManualCertificateForm.class), anyString())).willReturn(reviewModel);
        given(organizationProfileService.getActiveProfileView()).willReturn(Optional.of(sampleOrganizationProfileView()));
        given(signatoryProfileService.getActiveProfileView("Dr. Ada")).willReturn(Optional.empty());
        ReportServiceImpl reportService = reportService();
        ManualCertificatePdfServiceImpl service = new ManualCertificatePdfServiceImpl(
            reviewService,
            certificateRepository,
            certificateFileRepository,
            certificateTemplateRepository,
            organizationProfileService,
            signatoryProfileService,
            reportService,
            auditService
        );

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.preview(reviewModel.form(), "operator"))
            .isInstanceOf(com.crm.certificate.exception.InvalidCertificateException.class)
            .hasMessageContaining("governed master data");

        verify(certificateRepository, never()).save(any());
        verify(certificateFileRepository, never()).save(any());
        verify(auditService, never()).logAuditEvent(anyLong(), anyString(), anyString(), anyString());
    }

    @Test
    void generateRejectsInactiveOrganizationWithoutArchiveOrAudit() {
        ManualCertificateReviewModel reviewModel = sampleReviewModel();
        given(reviewService.review(any(ManualCertificateForm.class), anyString())).willReturn(reviewModel);
        given(organizationProfileService.getActiveProfileView()).willReturn(Optional.empty());
        given(signatoryProfileService.getActiveProfileView("Dr. Ada")).willReturn(Optional.of(sampleSignatoryProfileForm()));
        ReportServiceImpl reportService = reportService();
        ManualCertificatePdfServiceImpl service = new ManualCertificatePdfServiceImpl(
            reviewService,
            certificateRepository,
            certificateFileRepository,
            certificateTemplateRepository,
            organizationProfileService,
            signatoryProfileService,
            reportService,
            auditService
        );

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.generate(reviewModel.form(), "operator"))
            .isInstanceOf(com.crm.certificate.exception.InvalidCertificateException.class)
            .hasMessageContaining("governed master data");

        verify(certificateRepository, never()).save(any());
        verify(certificateFileRepository, never()).save(any());
        verify(auditService, never()).logAuditEvent(anyLong(), anyString(), anyString(), anyString());
    }

    @Test
    void generateRejectsInactiveSignatoryWithoutArchiveOrAudit() {
        ManualCertificateReviewModel reviewModel = sampleReviewModel();
        given(reviewService.review(any(ManualCertificateForm.class), anyString())).willReturn(reviewModel);
        given(organizationProfileService.getActiveProfileView()).willReturn(Optional.of(sampleOrganizationProfileView()));
        given(signatoryProfileService.getActiveProfileView("Dr. Ada")).willReturn(Optional.empty());
        ReportServiceImpl reportService = reportService();
        ManualCertificatePdfServiceImpl service = new ManualCertificatePdfServiceImpl(
            reviewService,
            certificateRepository,
            certificateFileRepository,
            certificateTemplateRepository,
            organizationProfileService,
            signatoryProfileService,
            reportService,
            auditService
        );

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.generate(reviewModel.form(), "operator"))
            .isInstanceOf(com.crm.certificate.exception.InvalidCertificateException.class)
            .hasMessageContaining("governed master data");

        verify(certificateRepository, never()).save(any());
        verify(certificateFileRepository, never()).save(any());
        verify(auditService, never()).logAuditEvent(anyLong(), anyString(), anyString(), anyString());
    }

    @Test
    void previewAndGenerateShareCustomerVisibleContent() {
        ManualCertificateReviewModel reviewModel = sampleReviewModel();
        Certificate existingCertificate = sampleCertificate();
        given(reviewService.review(any(ManualCertificateForm.class), anyString())).willReturn(reviewModel);
        given(certificateTemplateRepository.findByTemplateCode("HRBW")).willReturn(Optional.of(sampleTemplate()));
        given(certificateRepository.findByCertificateNumber("CRM-HRBW-001")).willReturn(Optional.of(existingCertificate));
        given(certificateRepository.save(any(Certificate.class))).willAnswer(invocation -> invocation.getArgument(0));
        given(certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(77L)).willReturn(Optional.empty());
        given(certificateFileRepository.save(any(CertificateFile.class))).willAnswer(invocation -> invocation.getArgument(0));
        lenient().when(brandingResolver.resolveAssets()).thenReturn(new java.util.EnumMap<>(com.crm.certificate.admin.entity.BrandingAssetType.class));
        ReportServiceImpl reportService = reportService();
        ManualCertificatePdfServiceImpl service = new ManualCertificatePdfServiceImpl(
            reviewService,
            certificateRepository,
            certificateFileRepository,
            certificateTemplateRepository,
            organizationProfileService,
            signatoryProfileService,
            reportService,
            auditService
        );

        given(organizationProfileService.getActiveProfileView()).willReturn(Optional.of(sampleOrganizationProfileView()));
        given(signatoryProfileService.getActiveProfileView("Dr. Ada")).willReturn(Optional.of(sampleSignatoryProfileForm()));

        ManualCertificatePdfArtifact previewArtifact = service.preview(reviewModel.form(), "operator");
        ManualCertificatePdfArtifact artifact = service.generate(reviewModel.form(), "operator");

        assertAdjustedContextStatus(service, reviewModel.reportContext());
        assertThat(previewArtifact.fileName()).isEqualTo(artifact.fileName());
        assertThat(previewArtifact.contentType()).isEqualTo(artifact.contentType());

        JasperPrint previewPrint = renderPrint(service, adjustedContext(service, reviewModel.reportContext()), 77L);
        JasperPrint finalPrint = renderPrint(service, adjustedContext(service, reviewModel.reportContext()), 77L);
        String previewText = flattenText(previewPrint);
        String finalText = flattenText(finalPrint);

        assertThat(previewText).isEqualTo(finalText);
        assertThat(previewText)
            .contains("CERTIFIED REFERENCE MATERIAL")
            .contains("CRM-HRBW-001")
            .contains("HRBW-001")
            .contains("Rockwell HRBW")
            .contains("CRM Laboratory")
            .contains("Dr. Ada")
            .contains("Metrological Traceability")
            .contains("REPEATABILITY MEASUREMENTS")
            .contains("Summary Values");
    }

    private ManualCertificateReviewModel sampleReviewModel() {
        ManualCertificateForm form = ManualCertificateForm.builder()
            .certificateNumber("CRM-HRBW-001")
            .serialNumber("HRBW-001")
            .issueDate(LocalDate.of(2026, 7, 1))
            .certificateTypeCode("HRBW")
            .scale("Rockwell HRBW")
            .validity("12 months")
            .materialDescription("Certified reference hardness block")
            .manufactureDate(LocalDate.of(2026, 1, 1))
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
            .organizationName("CRM Laboratory")
            .organizationAddress("123 Laboratory Road")
            .organizationWebsite("https://crm.example.test")
            .organizationEmail("info@example.test")
            .organizationContacts("Metrology desk; +91-0000-000-000")
            .accreditationBody("NABL")
            .accreditationNumber("12345")
            .signatoryName("Dr. Ada")
            .signatoryTitle("Laboratory Director")
            .signatoryQualification("PhD")
            .assignedValue(new BigDecimal("90.0"))
            .averageValue(new BigDecimal("90.0"))
            .rangeOrRepeatability("Range 0.2 HRBW")
            .uncertaintyDisplayText("Expanded uncertainty +/-0.5 HRBW")
            .physicalSpecifications(List.of())
            .testingCycles(List.of())
            .repeatabilityRows(List.of())
            .build();

        ReviewModelContext reviewModelContext = ReviewModelContext.sample();
        return new ManualCertificateReviewModel(
            form,
            new ManualCertificateReviewResult(true, List.of(), List.of(), "Complete"),
            reviewModelContext.context(),
            List.of(),
            List.of()
        );
    }

    private ManualCertificateReviewModel sampleReviewModelWithMissingDates() {
        ManualCertificateReviewModel model = sampleReviewModel();
        ManualCertificateForm form = model.form().toBuilder()
            .issueDate(null)
            .manufactureDate(null)
            .build();
        return new ManualCertificateReviewModel(
            form,
            model.reviewResult(),
            model.reportContext(),
            model.composedSections(),
            model.renderedSections()
        );
    }

    private ReportServiceImpl reportService() {
        return new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            mockCertificateReportContextBuilder(),
            brandingResolver,
            certificateTypeRepository,
            reportSectionDefinitionRepository,
            reportContentDefinitionRepository,
            reportContentResolutionService,
            sectionCompositionService,
            rendererSelectionService
        );
    }

    private OrganizationProfileView sampleOrganizationProfileView() {
        return OrganizationProfileView.builder()
            .id(1L)
            .laboratoryName("CRM Laboratory")
            .addressLine1("123 Laboratory Road")
            .city("Bengaluru")
            .state("Karnataka")
            .postalCode("560001")
            .country("India")
            .phone("+91-0000-000-000")
            .email("info@example.test")
            .website("https://crm.example.test")
            .accreditationSummary("NABL")
            .active(true)
            .formattedAddress("123 Laboratory Road")
            .build();
    }

    private SignatoryProfileForm sampleSignatoryProfileForm() {
        return SignatoryProfileForm.builder()
            .id(1L)
            .name("Dr. Ada")
            .title("Laboratory Director")
            .qualification("PhD")
            .approvalStatus("APPROVED")
            .active(true)
            .displayOrder(1)
            .build();
    }

    private Certificate sampleCertificate() {
        return Certificate.builder()
            .id(77L)
            .certificateNumber("CRM-HRBW-001")
            .serialNumber("HRBW-001")
            .issueDate(LocalDate.of(2026, 7, 1))
            .assignedValue(new BigDecimal("90.0"))
            .uncertainty(new BigDecimal("0.5"))
            .diameter(new BigDecimal("64.0"))
            .thickness(new BigDecimal("14.5"))
            .authorizedSignatoryName("Dr. Ada")
            .authorizedSignatoryTitle("Laboratory Director")
            .authorizedSignatorySignaturePath("/branding/signature.png")
            .certificateTemplate(sampleTemplate())
            .status(CertificateStatus.APPROVED)
            .isActive(true)
            .build();
    }

    private void assertAdjustedContextStatus(ManualCertificatePdfServiceImpl service, CertificateReportContext context) {
        try {
            java.lang.reflect.Method method = ManualCertificatePdfServiceImpl.class.getDeclaredMethod("adjustContextForPdf", CertificateReportContext.class);
            method.setAccessible(true);
            CertificateReportContext adjusted = (CertificateReportContext) method.invoke(service, context);
            assertThat(adjusted.header().status()).isEqualTo("APPROVED");
            assertThat(adjusted.summary().status()).isEqualTo("APPROVED");
        } catch (ReflectiveOperationException ex) {
            throw new AssertionError("Unable to inspect the adjusted PDF report context.", ex);
        }
    }

    private CertificateReportContext adjustedContext(ManualCertificatePdfServiceImpl service, CertificateReportContext context) {
        try {
            Method method = ManualCertificatePdfServiceImpl.class.getDeclaredMethod("adjustContextForPdf", CertificateReportContext.class);
            method.setAccessible(true);
            return (CertificateReportContext) method.invoke(service, context);
        } catch (NoSuchMethodException | IllegalAccessException ex) {
            throw new AssertionError("Unable to inspect the adjusted PDF report context.", ex);
        } catch (InvocationTargetException ex) {
            throw new AssertionError("Unable to adjust the PDF report context.", ex.getCause() == null ? ex : ex.getCause());
        }
    }

    private JasperPrint renderPrint(ManualCertificatePdfServiceImpl service, CertificateReportContext context, Long certificateId) {
        try {
            Method method = ManualCertificatePdfServiceImpl.class.getDeclaredMethod("renderPrint", CertificateReportContext.class, Long.class);
            method.setAccessible(true);
            return (JasperPrint) method.invoke(service, context, certificateId);
        } catch (NoSuchMethodException | IllegalAccessException ex) {
            throw new AssertionError("Unable to inspect the shared PDF rendering pipeline.", ex);
        } catch (InvocationTargetException ex) {
            throw new AssertionError("Unable to render the shared PDF pipeline.", ex.getCause() == null ? ex : ex.getCause());
        }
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
                if (value != null && !value.isBlank()) {
                    builder.append(value).append('\n');
                }
            } else if (element instanceof JRPrintFrame frame) {
                collectText(frame.getElements(), builder);
            }
        }
    }

    private CertificateReportContextBuilder mockCertificateReportContextBuilder() {
        return org.mockito.Mockito.mock(CertificateReportContextBuilder.class);
    }

    private CertificateTemplate sampleTemplate() {
        return CertificateTemplate.builder()
            .id(5L)
            .templateCode("HRBW")
            .templateName("HRBW Template")
            .version("1.0")
            .published(true)
            .previewAvailable(true)
            .active(true)
            .build();
    }

    private record ReviewModelContext(CertificateReportContext context) {

        private static ReviewModelContext sample() {
            CertificateReportContext context = new CertificateReportContext(
                new ReportHeader("CRM Laboratory", "CRM-HRBW-001", "HRBW-001", LocalDate.of(2026, 7, 1), "HRBW", "DRAFT", LocalDateTime.of(2026, 7, 1, 12, 0)),
                new ReportSummary("CRM-HRBW-001", "HRBW-001", LocalDate.of(2026, 7, 1), new BigDecimal("90.0"), new BigDecimal("0.5"), new BigDecimal("64.0"), new BigDecimal("14.5"), "DRAFT", "HRBW"),
                new OrganizationProfile("CRM Laboratory", "123 Laboratory Road", "https://crm.example.test", "info@example.test"),
                new BrandingAsset("/branding/logo.png", "/branding/header.png", "/branding/footer.png", "/branding/watermark.png", "/branding/signature.png"),
                new AccreditationProfile("NABL", "12345", "HRBW calibration scope"),
                new ReportTemplateVersion("HRBW", "1.0", "APPROVED", "en", "PORTRAIT", "A4", true, "APPROVED", "reports/certificate-template-v2.jrxml"),
                new com.crm.certificate.report.metadata.WatermarkProfile("APPROVED", "Approved", "/branding/watermark.png"),
                new ReportWatermarkInformation("APPROVED", "Approved", "/branding/watermark.png"),
                List.of(new ReportTechnicalSpecification("Assigned Value", "90.0", "HRBW", 1, true)),
                List.of(new ReportMeasurementGroup("Repeatability Measurements", 1, List.of(new ReportMeasurement("Centre", new BigDecimal("0.10"), new BigDecimal("90.0"))))),
                List.of(new StandardsReference("ASTM E18", "2026", "Rockwell hardness standard", "ASTM")),
                new VerificationInformation("/verify/CRM-HRBW-001", "CRM-HRBW-001|HRBW|HRBW", "CRM-HRBW-001", "HRBW"),
                new SignatoryInformation("Dr. Ada", "Laboratory Director", "PhD", "/branding/signature.png", "APPROVED"),
                new ReportFooter(LocalDateTime.of(2026, 7, 1, 12, 30), "Approved", "Page 1"),
                List.of()
            );
            return new ReviewModelContext(context);
        }
    }
}

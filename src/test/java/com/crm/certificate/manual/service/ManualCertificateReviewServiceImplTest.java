package com.crm.certificate.manual.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificateReviewModel;
import com.crm.certificate.manual.model.ManualCertificateReviewResult;
import com.crm.certificate.manual.model.ManualValidationMessage;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.context.ReportFooter;
import com.crm.certificate.report.context.ReportHeader;
import com.crm.certificate.report.context.ReportSummary;
import com.crm.certificate.report.context.ReportWatermarkInformation;
import com.crm.certificate.report.context.SignatoryInformation;
import com.crm.certificate.report.context.VerificationInformation;
import com.crm.certificate.report.metadata.AccreditationProfile;
import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.ReportSectionDefinition;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.metadata.SignatoryProfile;
import com.crm.certificate.report.metadata.StandardsReference;
import com.crm.certificate.report.metadata.WatermarkProfile;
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
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ManualCertificateReviewServiceImplTest {

    @Mock
    private ManualCertificateValidationService validationService;

    @Mock
    private MasterDataResolver masterDataResolver;

    @Mock
    private ReportContentResolutionService reportContentResolutionService;

    @Mock
    private SectionCompositionService sectionCompositionService;

    @Mock
    private RendererSelectionService rendererSelectionService;

    @Test
    void createDefaultFormUsesHrBwDefaults() {
        when(masterDataResolver.resolve()).thenReturn(sampleSnapshot());

        ManualCertificateReviewServiceImpl service = new ManualCertificateReviewServiceImpl(
            validationService,
            masterDataResolver,
            reportContentResolutionService,
            sectionCompositionService,
            rendererSelectionService
        );

        ManualCertificateForm form = service.createDefaultForm();

        assertThat(form.getCertificateNumber()).isEqualTo("CRM-HRBW-001");
        assertThat(form.getScale()).isEqualTo("Rockwell HRBW");
        assertThat(form.getPhysicalSpecifications()).isNotEmpty();
        assertThat(form.getRepeatabilityRows()).isNotEmpty();
    }

    @Test
    void reviewBuildsContextAndRendersSections() {
        ManualCertificateReviewServiceImpl service = new ManualCertificateReviewServiceImpl(
            validationService,
            masterDataResolver,
            reportContentResolutionService,
            sectionCompositionService,
            rendererSelectionService
        );
        when(masterDataResolver.resolve()).thenReturn(sampleSnapshot());
        when(validationService.validateForReview(any())).thenReturn(new ManualCertificateReviewResult(
            true,
            List.of(),
            List.of(new ManualValidationMessage("TEST", "field", "ok", "INFO")),
            "Complete"
        ));
        when(reportContentResolutionService.resolveContent(anyString(), anyString(), any()))
            .thenReturn(List.of());
        when(sectionCompositionService.composeSections(any())).thenAnswer(invocation -> List.of(
            new ComposedReportSection(
                1L,
                "PURPOSE",
                "Purpose",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                1,
                true,
                List.of(),
                List.of(new ReportContentBlockView(null, com.crm.certificate.reportcontent.enums.ReportContentBlockType.PARAGRAPH, 1, "Purpose text", null, true, null, "text/plain", null))
            )
        ));
        when(sectionCompositionService.suppressEmptyOptionalSections(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(rendererSelectionService.render(eq(ReportRenderType.PARAGRAPH), any())).thenAnswer(invocation -> new RenderedReportSection(
            1L,
            "PURPOSE",
            "Purpose",
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            1,
            true,
            List.of()
        ));

        ManualCertificateForm form = service.createDefaultForm();
        ManualCertificateReviewModel model = service.review(form, "operator");

        assertThat(model.reviewResult().complete()).isTrue();
        assertThat(model.reportContext().summary().certificateNumber()).isEqualTo("CRM-HRBW-001");
        assertThat(model.renderedSections()).isNotEmpty();

        ArgumentCaptor<List<ReportContentView>> captor = ArgumentCaptor.forClass(List.class);
        org.mockito.Mockito.verify(sectionCompositionService).composeSections(captor.capture());
        assertThat(captor.getValue())
            .extracting(ReportContentView::sectionCode)
            .contains("CERTIFICATE_IDENTITY", "PURPOSE", "PHYSICAL_SPECIFICATIONS", "REPEATABILITY_MEASUREMENTS");
    }

    private ReportMasterDataSnapshot sampleSnapshot() {
        return new ReportMasterDataSnapshot(
            new OrganizationProfile("CRM Laboratory", "123 Laboratory Road", "https://crm.example.test", "info@example.test"),
            new BrandingAsset("/branding/logo.png", "/branding/header.png", "/branding/footer.png", "/branding/watermark.png", "/branding/signature.png"),
            new AccreditationProfile("NABL", "12345", "HRBW calibration scope"),
            new ReportTemplateVersion("HRBW", "1.0", "APPROVED", "en", "PORTRAIT", "A4", true, "APPROVED", "reports/certificate-template-v2.jrxml"),
            new WatermarkProfile("APPROVED", "Approved", "/branding/watermark.png"),
            new SignatoryProfile("Dr. Ada", "Laboratory Director", "PhD", "/branding/signature.png", "APPROVED", true),
            List.of(),
            List.of(),
            List.of(new StandardsReference("ASTM E18", "2026", "Hardness reference", "ASTM")),
            List.of(new ReportSectionDefinition("PURPOSE", "Purpose", true, 1, "VISIBLE"))
        );
    }
}

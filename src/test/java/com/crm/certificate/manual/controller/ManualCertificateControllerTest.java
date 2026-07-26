package com.crm.certificate.manual.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.exception.InvalidCertificateException;
import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.dto.PhysicalSpecificationRowForm;
import com.crm.certificate.manual.dto.RepeatabilityRowForm;
import com.crm.certificate.manual.dto.TestingCycleRowForm;
import com.crm.certificate.manual.model.ManualCertificatePdfArtifact;
import com.crm.certificate.manual.model.ManualCertificateDraft;
import com.crm.certificate.manual.model.ManualCertificateReviewModel;
import com.crm.certificate.manual.model.ManualCertificateReviewResult;
import com.crm.certificate.manual.service.ManualCertificateDraftService;
import com.crm.certificate.manual.service.ManualCertificatePdfService;
import com.crm.certificate.manual.service.ManualCertificateReviewService;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.context.ReportFooter;
import com.crm.certificate.report.context.ReportSummary;
import com.crm.certificate.report.context.ReportWatermarkInformation;
import com.crm.certificate.report.context.SignatoryInformation;
import com.crm.certificate.report.context.VerificationInformation;
import com.crm.certificate.report.metadata.AccreditationProfile;
import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.metadata.SignatoryProfile;
import com.crm.certificate.report.metadata.WatermarkProfile;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ManualCertificateController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "operator", roles = {"OPERATOR"})
class ManualCertificateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ManualCertificateDraftService draftService;

    @MockBean
    private ManualCertificateReviewService reviewService;

    @MockBean
    private ManualCertificatePdfService pdfService;

    @Test
    void workspaceRendersManualView() throws Exception {
        given(reviewService.createDefaultForm()).willReturn(sampleForm());
        given(draftService.listDrafts()).willReturn(List.of(sampleDraft()));

        mockMvc.perform(get("/certificates/manual"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/manual"))
            .andExpect(model().attributeExists("manualCertificateForm", "drafts", "activeSection"));
    }

    @Test
    void saveDraftRedirectsToDraftWorkspace() throws Exception {
        given(draftService.saveDraft(any(ManualCertificateForm.class), eq("operator"))).willReturn(sampleDraft());
        given(reviewService.createDefaultForm()).willReturn(sampleForm());
        given(draftService.listDrafts()).willReturn(List.of(sampleDraft()));

        mockMvc.perform(post("/certificates/manual/drafts").with(csrf())
                .param("certificateNumber", "CRM-HRBW-001")
                .param("serialNumber", "HRBW-001")
                .param("scale", "Rockwell HRBW"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/certificates/manual/DRAFT-001"));
    }

    @Test
    void reviewRendersManualViewWithReviewModel() throws Exception {
        given(reviewService.review(any(ManualCertificateForm.class), eq("operator"))).willReturn(sampleReviewModel());
        given(reviewService.createDefaultForm()).willReturn(sampleForm());
        given(draftService.listDrafts()).willReturn(List.of(sampleDraft()));

        mockMvc.perform(post("/certificates/manual/review").with(csrf())
                .param("certificateNumber", "CRM-HRBW-001")
                .param("serialNumber", "HRBW-001")
                .param("scale", "Rockwell HRBW"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/manual"))
            .andExpect(model().attributeExists("reviewModel"));
    }

    @Test
    void previewPdfReturnsInlinePdfWithoutMutatingWorkspace() throws Exception {
        given(reviewService.createDefaultForm()).willReturn(sampleForm());
        given(draftService.listDrafts()).willReturn(List.of(sampleDraft()));
        given(pdfService.preview(any(ManualCertificateForm.class), eq("operator"))).willReturn(samplePdfArtifact("preview.pdf", 1));

        mockMvc.perform(post("/certificates/manual/preview").with(csrf())
                .param("certificateNumber", "CRM-HRBW-001")
                .param("serialNumber", "HRBW-001")
                .param("scale", "Rockwell HRBW"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "application/pdf"))
            .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("inline")))
            .andExpect(header().string("X-Manual-Pdf-Version", "1"));
    }

    @Test
    void generatePdfReturnsAttachmentPdf() throws Exception {
        given(reviewService.createDefaultForm()).willReturn(sampleForm());
        given(draftService.listDrafts()).willReturn(List.of(sampleDraft()));
        given(pdfService.generate(any(ManualCertificateForm.class), eq("operator"))).willReturn(samplePdfArtifact("generated.pdf", 2));

        mockMvc.perform(post("/certificates/manual/generate").with(csrf())
                .param("certificateNumber", "CRM-HRBW-001")
                .param("serialNumber", "HRBW-001")
                .param("scale", "Rockwell HRBW"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Type", "application/pdf"))
            .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("attachment")))
            .andExpect(header().string("X-Manual-Pdf-Version", "2"));
    }

    @Test
    void generateAndOpenRedirectsToGeneratedCertificate() throws Exception {
        given(reviewService.createDefaultForm()).willReturn(sampleForm());
        given(draftService.listDrafts()).willReturn(List.of(sampleDraft()));
        given(pdfService.generate(any(ManualCertificateForm.class), eq("operator")))
            .willReturn(samplePdfArtifact("generated.pdf", 2));

        mockMvc.perform(post("/certificates/manual/generate-and-open").with(csrf())
                .param("certificateNumber", "CRM-HRBW-001")
                .param("serialNumber", "HRBW-001")
                .param("scale", "Rockwell HRBW"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/certificates/42"));
    }

    @Test
    void invalidPreviewReturnsNavigableWorkspaceWithViolations() throws Exception {
        given(reviewService.createDefaultForm()).willReturn(sampleForm());
        given(draftService.listDrafts()).willReturn(List.of(sampleDraft()));
        given(pdfService.preview(any(ManualCertificateForm.class), eq("operator")))
            .willThrow(new InvalidCertificateException(
                "Manual draft cannot be rendered because governed master data is inactive or missing.",
                List.of("signatory: Active authorized signatory is required")
            ));

        mockMvc.perform(post("/certificates/manual/preview").with(csrf())
                .param("certificateNumber", "CRM-HRBW-001")
                .param("serialNumber", "HRBW-001")
                .param("scale", "Rockwell HRBW"))
            .andExpect(status().isBadRequest())
            .andExpect(view().name("certificates/manual"))
            .andExpect(model().attributeExists("manualCertificateForm", "validationViolations", "errorMessage"))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Active authorized signatory is required")))
            .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                .string(org.hamcrest.Matchers.containsString("Contact an administrator")));
    }

    @Test
    @WithMockUser(username = "viewer", roles = {"VIEWER"})
    void viewerCannotAccessManualWorkspace() throws Exception {
        mockMvc.perform(get("/certificates/manual"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithAnonymousUser
    void anonymousUsersAreDeniedAccessToManualWorkspace() throws Exception {
        mockMvc.perform(get("/certificates/manual"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithAnonymousUser
    void anonymousUsersAreDeniedAccessToPdfPreview() throws Exception {
        mockMvc.perform(post("/certificates/manual/preview").with(csrf())
                .param("certificateNumber", "CRM-HRBW-001")
                .param("serialNumber", "HRBW-001")
                .param("scale", "Rockwell HRBW"))
            .andExpect(status().isUnauthorized());
    }

    private ManualCertificateDraft sampleDraft() {
        return new ManualCertificateDraft("DRAFT-001", sampleForm(), "operator", "operator", LocalDateTime.of(2026, 7, 1, 10, 0), LocalDateTime.of(2026, 7, 1, 10, 30));
    }

    private ManualCertificateForm sampleForm() {
        return ManualCertificateForm.builder()
            .certificateNumber("CRM-HRBW-001")
            .serialNumber("HRBW-001")
            .issueDate(LocalDate.of(2026, 7, 1))
            .certificateTypeCode("HRBW")
            .scale("Rockwell HRBW")
            .validity("12 months")
            .materialDescription("Certified reference hardness block")
            .manufactureDate(LocalDate.of(2026, 1, 1))
            .blockDimensions("64 mm x 64 mm x 14.5 mm")
            .manufacturerDetails("Reference program manufacturer")
            .purposeText("Purpose text")
            .applicationsText("Applications text")
            .measurementMethodText("Measurement method text")
            .characterizationText("Characterization text")
            .uncertaintyValue(new BigDecimal("0.5"))
            .uncertaintyExplanation("Uncertainty text")
            .uncertaintyEquationText("U = k x uc")
            .traceabilityText("Traceability text")
            .manufacturingText("Manufacturing text")
            .instructionsText("Instructions text")
            .markingText("Marking text")
            .storageText("Storage text")
            .generalCommentsText("General comments")
            .organizationName("CRM Laboratory")
            .organizationAddress("123 Laboratory Road")
            .organizationWebsite("https://crm.example.test")
            .organizationEmail("info@example.test")
            .organizationContacts("Metrology desk")
            .accreditationBody("NABL")
            .accreditationNumber("12345")
            .signatoryName("Dr. Ada")
            .signatoryTitle("Laboratory Director")
            .signatoryQualification("PhD")
            .assignedValue(new BigDecimal("90.0"))
            .averageValue(new BigDecimal("90.0"))
            .rangeOrRepeatability("Range 0.2 HRBW")
            .uncertaintyDisplayText("Expanded uncertainty +/-0.5 HRBW")
            .physicalSpecifications(List.of(PhysicalSpecificationRowForm.builder()
                .parameter("Diameter")
                .astmRequirement("64.0 mm")
                .isoIsRequirement("64.0 mm")
                .actualObservedValue("64.0 mm")
                .sequence(1)
                .visible(true)
                .build()))
            .testingCycles(List.of(TestingCycleRowForm.builder()
                .testCycle("Cycle 1")
                .tolerance("+/-0.5 HRBW")
                .sequence(1)
                .visible(true)
                .build()))
            .repeatabilityRows(List.of(RepeatabilityRowForm.builder()
                .location("Centre")
                .reading("90.2")
                .sequence(1)
                .visible(true)
                .build()))
            .build();
    }

    private ManualCertificateReviewModel sampleReviewModel() {
        ManualCertificateReviewResult reviewResult = new ManualCertificateReviewResult(true, List.of(), List.of(), "Complete");
        CertificateReportContext reportContext = new CertificateReportContext(
            null,
            new ReportSummary("CRM-HRBW-001", "HRBW-001", LocalDate.of(2026, 7, 1), new BigDecimal("90.0"), new BigDecimal("0.5"), null, null, "DRAFT", "HRBW"),
            new OrganizationProfile("CRM Laboratory", "123 Laboratory Road", "https://crm.example.test", "info@example.test"),
            new BrandingAsset("/branding/logo.png", "/branding/header.png", "/branding/footer.png", "/branding/watermark.png", "/branding/signature.png"),
            new AccreditationProfile("NABL", "12345", "HRBW calibration scope"),
            new ReportTemplateVersion("HRBW", "1.0", "APPROVED", "en", "PORTRAIT", "A4", true, "APPROVED", "reports/certificate-template-v2.jrxml"),
            new WatermarkProfile("APPROVED", "Approved", "/branding/watermark.png"),
            new ReportWatermarkInformation("APPROVED", "Approved", "/branding/watermark.png"),
            List.of(),
            List.of(),
            List.of(),
            new VerificationInformation("/verify/CRM-HRBW-001", "CRM-HRBW-001|HRBW|HRBW", "CRM-HRBW-001", "HRBW"),
            new SignatoryInformation("Dr. Ada", "Laboratory Director", "PhD", "/branding/signature.png", "APPROVED"),
            new ReportFooter(LocalDateTime.now(), "Approved", "Page 1"),
            List.of()
        );
        return new ManualCertificateReviewModel(sampleForm(), reviewResult, reportContext, List.of(), List.of());
    }

    private ManualCertificatePdfArtifact samplePdfArtifact(String fileName, int version) {
        return new ManualCertificatePdfArtifact(new byte[] {0x25, 0x50, 0x44, 0x46}, fileName, "application/pdf", 42L, version);
    }
}

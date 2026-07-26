package com.crm.certificate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.dto.CertificateCreateRequest;
import com.crm.certificate.dto.CertificateFileResponse;
import com.crm.certificate.dto.CertificateResponse;
import com.crm.certificate.dto.CertificateSearchRequest;
import com.crm.certificate.dto.CertificateUpdateRequest;
import com.crm.certificate.dto.RepeatabilityMeasurementResponse;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.repository.CertificateTemplateRepository;
import com.crm.certificate.manual.service.ManualCertificateDraftService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.service.CertificateService;
import com.crm.certificate.service.ReportService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;

@WebMvcTest(CertificateController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "operator", roles = {"OPERATOR"})
class CertificateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CertificateService certificateService;

    @MockBean
    private CertificateTemplateRepository certificateTemplateRepository;

    @MockBean
    private ReportService reportService;

    @MockBean
    private AuditService auditService;

    @MockBean
    private ManualCertificateDraftService manualCertificateDraftService;

    @Test
    void listCertificatesRendersListView() throws Exception {
        given(certificateService.searchCertificatesPage(any(CertificateSearchRequest.class)))
            .willReturn(new PageImpl<>(List.of(sampleResponse(1L)), PageRequest.of(0, 20), 1));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));
        given(manualCertificateDraftService.listDrafts()).willReturn(List.of());

        mockMvc.perform(get("/certificates"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/list"))
            .andExpect(model().attributeExists(
                "certificates",
                "certificatePage",
                "templates",
                "statuses",
                "manualDraftCount",
                "manualDrafts"
            ));
    }

    @Test
    void searchCertificatesRendersFilteredListView() throws Exception {
        given(certificateService.searchCertificatesPage(any(CertificateSearchRequest.class)))
            .willReturn(new PageImpl<>(List.of(sampleResponse(2L)), PageRequest.of(0, 20), 1));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/search")
                .param("certificateNumber", "DMT/HV1/2026/001")
                .param("serialNumber", "SN-001")
                .param("issueDate", "2026-06-21")
                .param("assignedValue", "12.500000")
                .param("authorizedSignatoryName", "Dr. Ada")
                .param("status", "DRAFT"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/list"))
            .andExpect(model().attributeExists("certificates", "certificatePage", "templates", "statuses"));

        var searchRequestCaptor = org.mockito.ArgumentCaptor.forClass(CertificateSearchRequest.class);
        verify(certificateService).searchCertificatesPage(searchRequestCaptor.capture());
        CertificateSearchRequest searchRequest = searchRequestCaptor.getValue();
        assertThat(searchRequest.getCertificateNumber()).isEqualTo("DMT/HV1/2026/001");
        assertThat(searchRequest.getSerialNumber()).isEqualTo("SN-001");
        assertThat(searchRequest.getIssueDate()).isEqualTo(LocalDate.of(2026, 6, 21));
        assertThat(searchRequest.getIssueDateFrom()).isEqualTo(LocalDate.of(2026, 6, 21));
        assertThat(searchRequest.getIssueDateTo()).isEqualTo(LocalDate.of(2026, 6, 21));
        assertThat(searchRequest.getAssignedValue()).isEqualTo(new BigDecimal("12.500000"));
        assertThat(searchRequest.getAuthorizedSignatoryName()).isEqualTo("Dr. Ada");
        assertThat(searchRequest.getStatus()).isEqualTo("DRAFT");
    }

    @Test
    void searchCertificatesShowsEmptyStateWhenNoMatchesFound() throws Exception {
        given(certificateService.searchCertificatesPage(any(CertificateSearchRequest.class)))
            .willReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/search")
                .param("certificateNumber", "MISSING"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/list"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("No certificates found.")));

        verify(auditService).logAuditEvent(isNull(), eq("SEARCH"), eq("operator"), any(String.class));
    }

    @Test
    void showCreateFormRendersCreateView() throws Exception {
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/new"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/create"))
            .andExpect(model().attributeExists("certificateCreateRequest", "templates", "statuses"));
    }

    @Test
    void showCreateFormSupportsCreateAlias() throws Exception {
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/create"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/create"))
            .andExpect(model().attributeExists("certificateCreateRequest", "templates", "statuses"));
    }

    @Test
    void createCertificateRedirectsOnSuccess() throws Exception {
        given(certificateService.createCertificate(any(CertificateCreateRequest.class), eq("operator")))
            .willReturn(sampleResponse(10L));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(post("/certificates").with(csrf())
                .param("certificateNumber", "DMT/HV1/2026/001")
                .param("serialNumber", "SN-001")
                .param("issueDate", "2026-06-21")
                .param("assignedValue", "12.500000")
                .param("uncertainty", "0.010000")
                .param("diameter", "10.000000")
                .param("thickness", "2.000000")
                .param("authorizedSignatoryName", "Dr. Ada")
                .param("authorizedSignatoryTitle", "Lab Head")
                .param("authorizedSignatorySignaturePath", "/signatures/ada.png")
                .param("templateId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/certificates/10"))
            .andExpect(flash().attributeExists("successMessage"));

        verify(certificateService).createCertificate(any(CertificateCreateRequest.class), eq("operator"));
    }

    @Test
    void createCertificateShowsValidationErrorsForMissingFields() throws Exception {
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(post("/certificates").with(csrf())
                .param("certificateNumber", "")
                .param("serialNumber", ""))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/create"))
            .andExpect(model().hasErrors())
            .andExpect(model().attributeExists("templates", "statuses"));
    }

    @Test
    void viewCertificateRendersViewPage() throws Exception {
        given(certificateService.getCertificateById(1L)).willReturn(Optional.of(sampleResponse(1L)));
        given(auditService.getAuditTrail(1L)).willReturn(List.of(sampleAuditEvent(1L)));

        mockMvc.perform(get("/certificates/1"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/view"))
            .andExpect(model().attributeExists("certificate", "auditTrail"));

        verify(auditService).getAuditTrail(1L);
        verify(auditService).logAuditEvent(eq(1L), eq("VIEW"), eq("operator"), any(String.class));
    }

    @Test
    void previewPdfReturnsPdfBytes() throws Exception {
        given(reportService.getPdfFile(1L, null)).willReturn(Optional.of(samplePdfBytes()));
        given(reportService.getLatestPdfFile(1L)).willReturn(Optional.of(sampleFileResponse(1L, 1)));

        mockMvc.perform(get("/certificates/1/pdf"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("inline")))
            .andExpect(content().bytes(samplePdfBytes()));

        verify(auditService).logAuditEvent(eq(1L), eq("VIEW"), eq("operator"), any(String.class));
    }

    @Test
    void previewPdfGeneratesAndServesLatestVersionWhenMissing() throws Exception {
        given(reportService.getPdfFile(1L, null)).willReturn(Optional.empty(), Optional.of(samplePdfBytes()));
        given(reportService.getLatestPdfFile(1L)).willReturn(Optional.of(sampleFileResponse(1L, 2)));

        mockMvc.perform(get("/certificates/1/pdf"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(content().bytes(samplePdfBytes()));

        verify(reportService).generateAndSavePdf(1L, "operator");
        verify(auditService).logAuditEvent(eq(1L), eq("VIEW"), eq("operator"), any(String.class));
    }

    @Test
    void downloadPdfReturnsAttachment() throws Exception {
        given(reportService.getPdfFile(1L, null)).willReturn(Optional.of(samplePdfBytes()));
        given(reportService.getLatestPdfFile(1L)).willReturn(Optional.of(sampleFileResponse(1L, 1)));

        mockMvc.perform(get("/certificates/1/pdf/download"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
            .andExpect(content().bytes(samplePdfBytes()));

        verify(auditService).logAuditEvent(eq(1L), eq("DOWNLOAD_PDF"), eq("operator"), any(String.class));
    }

    @Test
    void printPdfReturnsInlinePdfWithPrintModeHeader() throws Exception {
        given(reportService.getPdfFile(1L, null)).willReturn(Optional.of(samplePdfBytes()));
        given(reportService.getLatestPdfFile(1L)).willReturn(Optional.of(sampleFileResponse(1L, 1)));

        mockMvc.perform(get("/certificates/1/pdf/print"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string("X-Print-Mode", "true"))
            .andExpect(content().bytes(samplePdfBytes()));

        verify(auditService).logAuditEvent(eq(1L), eq("PRINT_PDF"), eq("operator"), any(String.class));
    }

    @Test
    void versionedPdfDownloadReturnsAttachment() throws Exception {
        given(reportService.getPdfFile(1L, 1)).willReturn(Optional.of(samplePdfBytes()));
        given(reportService.getPdfVersionHistory(1L)).willReturn(List.of(sampleFileResponse(1L, 1)));

        mockMvc.perform(get("/certificates/1/files/1/download"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
            .andExpect(content().bytes(samplePdfBytes()));

        verify(auditService).logAuditEvent(eq(1L), eq("DOWNLOAD_PDF"), eq("operator"), any(String.class));
    }

    @Test
    void versionedPdfPreviewReturnsInlinePdf() throws Exception {
        given(reportService.getPdfFile(1L, 2)).willReturn(Optional.of(samplePdfBytes()));
        given(reportService.getPdfVersionHistory(1L)).willReturn(List.of(sampleFileResponse(1L, 2), sampleFileResponse(1L, 1)));

        mockMvc.perform(get("/certificates/1/files/2/preview"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("inline")))
            .andExpect(content().bytes(samplePdfBytes()));

        verify(auditService).logAuditEvent(eq(1L), eq("VIEW"), eq("operator"), any(String.class));
    }

    @Test
    @WithAnonymousUser
    void previewPdfRedirectsToLoginWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/certificates/1/pdf"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "viewer", roles = {"VIEWER"})
    void previewPdfIsForbiddenForViewerRole() throws Exception {
        mockMvc.perform(get("/certificates/1/pdf"))
            .andExpect(status().isForbidden());
    }

    @Test
    void listPdfFilesRendersHistoryView() throws Exception {
        given(certificateService.getCertificateById(1L)).willReturn(Optional.of(sampleResponse(1L)));
        given(reportService.getPdfVersionHistory(1L)).willReturn(List.of(sampleFileResponse(1L, 2), sampleFileResponse(1L, 1)));

        mockMvc.perform(get("/certificates/1/files"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/files"))
            .andExpect(model().attributeExists("certificate", "files"));

        verify(auditService).logAuditEvent(eq(1L), eq("VIEW"), eq("operator"), any(String.class));
    }

    @Test
    void editFormRendersEditPage() throws Exception {
        given(certificateService.getCertificateById(1L)).willReturn(Optional.of(sampleResponse(1L)));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/1/edit"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/edit"))
            .andExpect(model().attributeExists("certificate", "certificateUpdateRequest", "templates", "statuses"));

        verify(auditService).logAuditEvent(eq(1L), eq("VIEW"), eq("operator"), any(String.class));
    }

    @Test
    void updateCertificateRedirectsOnSuccess() throws Exception {
        given(certificateService.getCertificateById(1L)).willReturn(Optional.of(sampleResponse(1L)));
        given(certificateService.updateCertificate(eq(1L), any(CertificateUpdateRequest.class), eq("operator")))
            .willReturn(sampleResponse(1L));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(post("/certificates/1/edit").with(csrf())
                .param("issueDate", "2026-06-22")
                .param("assignedValue", "13.000000")
                .param("uncertainty", "0.020000")
                .param("diameter", "10.100000")
                .param("thickness", "2.100000")
                .param("authorizedSignatoryName", "Dr. Ada")
                .param("authorizedSignatoryTitle", "Lab Head")
                .param("authorizedSignatorySignaturePath", "/signatures/ada.png")
                .param("status", "APPROVED"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/certificates/1"))
            .andExpect(flash().attributeExists("successMessage"));

        verify(certificateService).updateCertificate(eq(1L), any(CertificateUpdateRequest.class), eq("operator"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminCanArchiveCertificateFromUiRoute() throws Exception {
        given(certificateService.archiveCertificate(1L, "admin")).willReturn(sampleResponse(1L));

        mockMvc.perform(post("/certificates/1/archive").with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/certificates/1"))
            .andExpect(flash().attribute("successMessage", "Certificate archived successfully."));

        verify(certificateService).archiveCertificate(1L, "admin");
    }

    @Test
    void operatorCannotArchiveCertificate() throws Exception {
        mockMvc.perform(post("/certificates/1/archive").with(csrf()))
            .andExpect(status().isForbidden());
    }

    private CertificateResponse sampleResponse(Long id) {
        return CertificateResponse.builder()
            .id(id)
            .certificateNumber("DMT/HV1/2026/001")
            .serialNumber("SN-001")
            .issueDate(LocalDate.of(2026, 6, 21))
            .assignedValue(new BigDecimal("12.500000"))
            .uncertainty(new BigDecimal("0.010000"))
            .diameter(new BigDecimal("10.000000"))
            .thickness(new BigDecimal("2.000000"))
            .authorizedSignatoryName("Dr. Ada")
            .authorizedSignatoryTitle("Lab Head")
            .authorizedSignatorySignaturePath("/signatures/ada.png")
            .certificateStatus("DRAFT")
            .templateCode("HV1")
            .templateId(1L)
            .measurements(List.of(RepeatabilityMeasurementResponse.builder()
                .id(1L)
                .location("Center")
                .diagonalReading(new BigDecimal("12.500000"))
                .hardnessValue(new BigDecimal("540.000000"))
                .build()))
            .build();
    }

    private AuditEvent sampleAuditEvent(Long certificateId) {
        return AuditEvent.builder()
            .id(1L)
            .action("VIEW")
            .actor("operator")
            .timestamp(LocalDateTime.of(2026, 6, 22, 9, 30))
            .details("Viewed certificate details")
            .certificate(null)
            .build();
    }

    private CertificateTemplate sampleTemplate() {
        return CertificateTemplate.builder()
            .id(1L)
            .templateCode("HV1")
            .templateName("HV1")
            .active(true)
            .build();
    }

    private CertificateFileResponse sampleFileResponse(Long certificateId, int version) {
        return CertificateFileResponse.builder()
            .id((long) version)
            .fileName("DMT_HV1_2026_001-v" + version + ".pdf")
            .contentType("application/pdf")
            .fileSize(2048L)
            .filePath("certificates/" + certificateId + "/v" + version + ".pdf")
            .fileVersion(version)
            .generatedAt(LocalDateTime.of(2026, 6, 22, 1, 45))
            .certificateId(certificateId)
            .certificateNumber("DMT/HV1/2026/001")
            .downloadUrl("/certificates/" + certificateId + "/files/" + version + "/download")
            .previewUrl("/certificates/" + certificateId + "/files/" + version + "/preview")
            .printUrl("/certificates/" + certificateId + "/files/" + version + "/print")
            .build();
    }

    private byte[] samplePdfBytes() {
        return new byte[] {37, 80, 68, 70, 45, 49, 46, 52};
    }
}



package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.manual.service.ManualCertificateDraftService;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.service.CertificateService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.isNull;

@WebMvcTest(DashboardController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "operator", roles = {"OPERATOR"})
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CertificateService certificateService;

    @MockBean
    private AuditService auditService;

    @MockBean
    private ManualCertificateDraftService manualCertificateDraftService;

    @Test
    void dashboardRendersMetricsAndRecentActivity() throws Exception {
        given(certificateService.countByStatus(CertificateStatus.DRAFT)).willReturn(2L);
        given(certificateService.countByStatus(CertificateStatus.APPROVED)).willReturn(3L);
        given(certificateService.countByStatus(CertificateStatus.PDF_GENERATED)).willReturn(4L);
        given(certificateService.countByStatus(CertificateStatus.ARCHIVED)).willReturn(1L);
        given(auditService.getRecentAuditEvents(8)).willReturn(List.of(sampleAuditEvent()));
        given(manualCertificateDraftService.listDrafts()).willReturn(List.of());

        mockMvc.perform(get("/dashboard"))
            .andExpect(status().isOk())
            .andExpect(view().name("dashboard"))
            .andExpect(model().attributeExists(
                "totalCertificates",
                "draftCertificates",
                "approvedCertificates",
                "pdfGeneratedCertificates",
                "archivedCertificates",
                "manualDraftCount",
                "manualDrafts",
                "recentActivity",
                "quickActions"
            ));

        verify(auditService).logAuditEvent(isNull(), eq("VIEW"), eq("operator"), anyString());
    }

    private AuditEvent sampleAuditEvent() {
        return AuditEvent.builder()
            .id(1L)
            .action("SEARCH")
            .actor("operator")
            .timestamp(LocalDateTime.of(2026, 6, 22, 10, 15))
            .details("Searched certificates")
            .certificate(Certificate.builder().id(1L).certificateNumber("DMT/HV1/2026/001").build())
            .build();
    }
}



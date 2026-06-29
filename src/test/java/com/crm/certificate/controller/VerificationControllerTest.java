package com.crm.certificate.controller;

import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.crm.certificate.dto.CertificateResponse;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.service.CertificateService;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import com.crm.certificate.config.SecurityConfig;

@WebMvcTest(VerificationController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "operator", roles = {"OPERATOR"})
class VerificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CertificateService certificateService;

    @MockBean
    private AuditService auditService;

    @Test
    void verifyCertificateReturnsValidCertificateMetadata() throws Exception {
        CertificateResponse certificate = CertificateResponse.builder()
            .id(1L)
            .certificateNumber("DMT-HV1-2026-001")
            .issueDate(LocalDate.of(2026, 6, 21))
            .certificateStatus("APPROVED")
            .templateCode("HV1")
            .build();

        given(certificateService.getCertificateByCertificateNumber("DMT-HV1-2026-001"))
            .willReturn(Optional.of(certificate));
        given(certificateService.verifyCertificate("DMT-HV1-2026-001")).willReturn(true);

        mockMvc.perform(get("/verify/DMT-HV1-2026-001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.certificateNumber").value("DMT-HV1-2026-001"))
            .andExpect(jsonPath("$.metadata.status").value("APPROVED"))
            .andExpect(jsonPath("$.metadata.templateCode").value("HV1"))
            .andExpect(jsonPath("$.metadata.validityStatus").value("VALID"));

        verify(auditService).logAuditEvent(eq(1L), eq("VERIFY"), eq("operator"), any(String.class));
    }

    @Test
    void verifyCertificateReturnsNotFoundForUnknownCertificate() throws Exception {
        given(certificateService.getCertificateByCertificateNumber("MISSING")).willReturn(Optional.empty());

        mockMvc.perform(get("/verify/MISSING"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.code").value("CERTIFICATE_NOT_FOUND"))
            .andExpect(jsonPath("$.metadata.validityStatus").value("NOT_FOUND"));

        verify(auditService).logAuditEvent(isNull(), eq("VERIFY"), eq("operator"), any(String.class));
    }

    @Test
    @WithAnonymousUser
    void verifyEndpointRedirectsToLoginWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/verify/DMT-HV1-2026-001"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "viewer", roles = {"VIEWER"})
    void verifyEndpointIsForbiddenForViewerRole() throws Exception {
        mockMvc.perform(get("/verify/DMT-HV1-2026-001"))
            .andExpect(status().isForbidden());
    }
}



package com.example.demo.certificate.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.demo.certificate.dto.CertificateResponse;
import com.example.demo.certificate.service.AuditService;
import com.example.demo.certificate.service.CertificateService;
import com.example.demo.config.SecurityConfig;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VerificationPageController.class)
@Import(SecurityConfig.class)
@WithMockUser(username = "operator", roles = {"OPERATOR"})
class VerificationPageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CertificateService certificateService;

    @MockBean
    private AuditService auditService;

    @Test
    void verificationPageRendersWhenCertificateExists() throws Exception {
        given(certificateService.getCertificateByCertificateNumber("DMT/HV1/2026/001"))
            .willReturn(Optional.of(sampleResponse()));
        given(certificateService.verifyCertificate("DMT/HV1/2026/001")).willReturn(true);

        mockMvc.perform(get("/verification").param("certificateNumber", "DMT/HV1/2026/001"))
            .andExpect(status().isOk())
            .andExpect(view().name("verification"))
            .andExpect(model().attributeExists("certificateNumber", "certificate", "isValid"));

        verify(auditService).logAuditEvent(eq(1L), eq("VIEW"), eq("operator"), org.mockito.ArgumentMatchers.anyString());
    }

    private CertificateResponse sampleResponse() {
        return CertificateResponse.builder()
            .id(1L)
            .certificateNumber("DMT/HV1/2026/001")
            .serialNumber("SN-001")
            .issueDate(LocalDate.of(2026, 6, 21))
            .assignedValue(new BigDecimal("12.500000"))
            .uncertainty(new BigDecimal("0.010000"))
            .diameter(new BigDecimal("10.000000"))
            .thickness(new BigDecimal("2.000000"))
            .certificateStatus("APPROVED")
            .templateCode("HV1")
            .build();
    }
}

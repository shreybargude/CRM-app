package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.CertificateTypeController;
import com.crm.certificate.admin.dto.CertificateTypeView;
import com.crm.certificate.admin.service.CertificateTypeService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CertificateTypeController.class)
@Import(SecurityConfig.class)
class CertificateTypeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CertificateTypeService certificateTypeService;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void listRendersCertificateTypes() throws Exception {
        given(certificateTypeService.searchCertificateTypes(any())).willReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of(sampleView())));

        mockMvc.perform(get("/admin/certificate-types"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-certificate-types"))
            .andExpect(model().attributeExists("certificateTypes", "search"));

        verify(auditService).logAuditEvent(null, "VIEW", "admin", "Viewed certificate types");
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void saveRedirectsAfterSuccess() throws Exception {
        given(certificateTypeService.saveCertificateType(any(), any())).willReturn(sampleView());

        mockMvc.perform(post("/admin/certificate-types").with(csrf())
                .param("typeCode", "HV1")
                .param("typeName", "HV1")
                .param("displayOrder", "1")
                .param("active", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/certificate-types"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void createFormSupportsBackwardCompatibleAlias() throws Exception {
        mockMvc.perform(get("/admin/certificate-types/create"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-certificate-type-form"));
    }

    private CertificateTypeView sampleView() {
        return CertificateTypeView.builder()
            .id(1L)
            .typeCode("HV1")
            .typeName("HV1")
            .displayOrder(1)
            .active(true)
            .createdAt(LocalDateTime.of(2026, 7, 1, 10, 0))
            .updatedAt(LocalDateTime.of(2026, 7, 1, 10, 0))
            .build();
    }
}

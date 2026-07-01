package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.TemplateController;
import com.crm.certificate.admin.dto.TemplateView;
import com.crm.certificate.admin.service.TemplateService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TemplateController.class)
@Import(SecurityConfig.class)
class TemplateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TemplateService templateService;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listWorks() throws Exception {
        given(templateService.searchTemplates(any(), any(), any(Integer.class), any(Integer.class), any(), any()))
            .willReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of(sample())));

        mockMvc.perform(get("/admin/templates"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-templates"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveRedirects() throws Exception {
        given(templateService.saveTemplate(any(), any())).willReturn(sample());

        mockMvc.perform(post("/admin/templates")
                .param("templateCode", "HV1")
                .param("templateName", "HV1")
                .param("certificateType", "HV1")
                .param("version", "1.0")
                .param("effectiveDate", "2026-07-01"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/templates"));
    }

    private TemplateView sample() {
        return TemplateView.builder()
            .id(1L)
            .templateCode("HV1")
            .templateName("HV1")
            .certificateType("HV1")
            .version("1.0")
            .effectiveDate(LocalDate.now())
            .active(true)
            .published(true)
            .previewAvailable(true)
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }
}

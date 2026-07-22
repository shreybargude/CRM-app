package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.ReportSectionController;
import com.crm.certificate.admin.dto.ReportSectionForm;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.admin.service.ReportSectionDefinitionService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReportSectionController.class)
@Import(SecurityConfig.class)
class ReportSectionControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private ReportSectionDefinitionService service;
    @MockBean private AuditService auditService;
    @MockBean private ReportSectionDefinitionRepository repository;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listWorks() throws Exception {
        given(service.search(null, null, 0, 20)).willReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of()));
        mockMvc.perform(get("/admin/report-sections"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-sections"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveRedirects() throws Exception {
        given(service.save(any(ReportSectionForm.class), any())).willReturn(ReportSectionForm.builder().id(1L).build());
        given(repository.existsBySectionCodeAndIdNot("HEADER", null)).willReturn(false);
        given(repository.existsByDisplayOrderAndIdNot(1, null)).willReturn(false);
        mockMvc.perform(post("/admin/report-sections").with(csrf()).param("sectionCode", "HEADER").param("sectionName", "Header").param("displayOrder", "1"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveShowsValidationErrors() throws Exception {
        given(repository.existsBySectionCodeAndIdNot("HEADER", null)).willReturn(true);
        mockMvc.perform(post("/admin/report-sections").with(csrf()).param("sectionCode", "HEADER").param("sectionName", "Header").param("displayOrder", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-section-form"));
    }
}

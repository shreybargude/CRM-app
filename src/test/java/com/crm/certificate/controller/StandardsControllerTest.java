package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.StandardsController;
import com.crm.certificate.admin.dto.StandardReferenceForm;
import com.crm.certificate.admin.service.StandardReferenceService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StandardsController.class)
@Import(SecurityConfig.class)
class StandardsControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private StandardReferenceService service;
    @MockBean private AuditService auditService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listWorks() throws Exception {
        given(service.search(null, null, 0, 20, "displayOrder", "ASC")).willReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of()));
        mockMvc.perform(get("/admin/standards"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-standards"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveRedirects() throws Exception {
        given(service.save(any(StandardReferenceForm.class), any())).willReturn(StandardReferenceForm.builder().id(1L).build());
        mockMvc.perform(post("/admin/standards").with(csrf())
                .param("standardCode", "ISO 6506")
                .param("revision", "2026")
                .param("standardTitle", "Hardness")
                .param("standardBody", "ISO")
                .param("displayOrder", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/standards"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveValidationFails() throws Exception {
        mockMvc.perform(post("/admin/standards").with(csrf()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-standard-form"));
    }
}

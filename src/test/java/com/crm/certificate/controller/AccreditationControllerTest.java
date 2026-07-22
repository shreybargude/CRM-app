package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.AccreditationController;
import com.crm.certificate.admin.dto.AccreditationProfileForm;
import com.crm.certificate.admin.service.AccreditationProfileService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AccreditationController.class)
@Import(SecurityConfig.class)
class AccreditationControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private AccreditationProfileService service;
    @MockBean private AuditService auditService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void viewWorks() throws Exception {
        given(service.search(null, null, 0, 20)).willReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of()));
        mockMvc.perform(get("/admin/accreditation"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-accreditation"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveRedirects() throws Exception {
        given(service.save(any(AccreditationProfileForm.class), any())).willReturn(AccreditationProfileForm.builder().id(1L).build());
        mockMvc.perform(post("/admin/accreditation").with(csrf())
                .param("accreditationBody", "NABL")
                .param("accreditationNumber", "ABC-123")
                .param("scope", "Hardness testing"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/accreditation"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveValidationFails() throws Exception {
        mockMvc.perform(post("/admin/accreditation").with(csrf()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-accreditation-form"));
    }
}

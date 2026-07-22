package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.SignatoryController;
import com.crm.certificate.admin.dto.SignatoryProfileForm;
import com.crm.certificate.admin.service.SignatoryProfileService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SignatoryController.class)
@Import(SecurityConfig.class)
class SignatoryControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private SignatoryProfileService service;
    @MockBean private AuditService auditService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listWorks() throws Exception {
        given(service.search(null, 0, 20)).willReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of()));
        mockMvc.perform(get("/admin/signatories"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-signatories"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveRedirects() throws Exception {
        given(service.save(any(SignatoryProfileForm.class), any())).willReturn(SignatoryProfileForm.builder().id(1L).build());
        mockMvc.perform(post("/admin/signatories").with(csrf())
                .param("name", "Jane Doe")
                .param("title", "Lead Signatory")
                .param("qualification", "PhD")
                .param("displayOrder", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/signatories"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void uploadRedirects() throws Exception {
        given(service.uploadSignature(any(Long.class), any(SignatoryProfileForm.class), any())).willReturn(SignatoryProfileForm.builder().id(1L).build());
        MockMultipartFile file = new MockMultipartFile("signatureFile", "signature.png", "image/png", new byte[] {1});
        mockMvc.perform(multipart("/admin/signatories/1/upload").file(file).with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/signatories/1"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveValidationFails() throws Exception {
        mockMvc.perform(post("/admin/signatories").with(csrf()))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-signatory-form"));
    }
}

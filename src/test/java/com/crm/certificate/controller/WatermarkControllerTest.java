package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.WatermarkController;
import com.crm.certificate.admin.repository.WatermarkProfileRepository;
import com.crm.certificate.admin.dto.WatermarkProfileForm;
import com.crm.certificate.admin.service.WatermarkProfileService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WatermarkController.class)
@Import(SecurityConfig.class)
class WatermarkControllerTest {
    @Autowired private MockMvc mockMvc;
    @MockBean private WatermarkProfileService service;
    @MockBean private AuditService auditService;
    @MockBean private WatermarkProfileRepository repository;

    @Test
    @WithMockUser(roles = "ADMIN")
    void listWorks() throws Exception {
        given(service.search(0, 20)).willReturn(new org.springframework.data.domain.PageImpl<>(java.util.List.of()));
        mockMvc.perform(get("/admin/watermarks"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-watermarks"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveRedirects() throws Exception {
        given(service.save(any(WatermarkProfileForm.class), any())).willReturn(WatermarkProfileForm.builder().id(1L).build());
        given(repository.existsByWatermarkCodeAndIdNot("DRAFT", null)).willReturn(false);
        MockMultipartFile file = new MockMultipartFile("watermarkFile", "watermark.png", "image/png", new byte[] {1, 2, 3});
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/admin/watermarks").file(file).with(csrf()).param("watermarkCode", "DRAFT").param("displayText", "Draft").param("displayOrder", "1"))
            .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void saveShowsValidationErrors() throws Exception {
        given(repository.existsByWatermarkCodeAndIdNot("DRAFT", null)).willReturn(true);
        mockMvc.perform(post("/admin/watermarks").with(csrf()).param("watermarkCode", "DRAFT").param("displayText", "Draft").param("displayOrder", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-watermark-form"));
    }
}

package com.crm.certificate.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.BrandingAssetController;
import com.crm.certificate.admin.dto.BrandingAssetPreview;
import com.crm.certificate.admin.dto.BrandingAssetView;
import com.crm.certificate.admin.entity.BrandingAssetType;
import com.crm.certificate.admin.service.BrandingAssetService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BrandingAssetController.class)
@Import(SecurityConfig.class)
class BrandingAssetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BrandingAssetService brandingAssetService;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void viewRendersAssetsPage() throws Exception {
        given(brandingAssetService.findAll()).willReturn(List.of(sampleView()));

        mockMvc.perform(get("/admin/branding-assets"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-branding-assets"))
            .andExpect(model().attributeExists("brandingAssetForm", "brandingAssets"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void uploadRedirectsAfterSuccess() throws Exception {
        given(brandingAssetService.save(any(), any())).willReturn(sampleView());
        MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", new byte[] {1, 2, 3});

        mockMvc.perform(multipart("/admin/branding-assets")
                .file(file)
                .with(csrf())
                .param("assetType", "LOGO")
                .param("active", "true")
                .param("displayOrder", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/branding-assets"))
            .andExpect(flash().attributeExists("successMessage"));

        verify(brandingAssetService).save(any(), any());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void previewReturnsImageBytes() throws Exception {
        given(brandingAssetService.preview(1L, "admin")).willReturn(new BrandingAssetPreview(new byte[] {1, 2, 3}, "image/png"));

        mockMvc.perform(get("/admin/branding-assets/1/preview"))
            .andExpect(status().isOk())
            .andExpect(content().contentType("image/png"));
    }

    private BrandingAssetView sampleView() {
        return BrandingAssetView.builder()
            .id(1L)
            .assetType(BrandingAssetType.LOGO)
            .assetName("logo.png")
            .assetPath("/admin/branding-assets/LOGO/logo.png")
            .contentType("image/png")
            .fileSize(123L)
            .active(true)
            .displayOrder(1)
            .previewUrl("/admin/branding-assets/1/preview")
            .build();
    }
}

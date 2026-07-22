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

import com.crm.certificate.admin.controller.OrganizationProfileController;
import com.crm.certificate.admin.dto.OrganizationProfileForm;
import com.crm.certificate.admin.dto.OrganizationProfileView;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.service.AuditService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrganizationProfileController.class)
@Import(SecurityConfig.class)
class OrganizationProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrganizationProfileService organizationProfileService;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void viewRendersCurrentProfile() throws Exception {
        given(organizationProfileService.getCurrentProfileView()).willReturn(Optional.of(sampleView()));

        mockMvc.perform(get("/admin/organization-profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-organization-profile"))
            .andExpect(model().attributeExists("organizationProfileForm", "organizationProfileView"));

        verify(auditService).logAuditEvent(null, "VIEW", "admin", "Viewed organization profile");
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void saveShowsValidationErrorsWhenRequiredFieldsMissing() throws Exception {
        given(organizationProfileService.getCurrentProfileView()).willReturn(Optional.empty());

        mockMvc.perform(post("/admin/organization-profile").with(csrf())
                .param("laboratoryName", "")
                .param("addressLine1", "")
                .param("city", "")
                .param("state", "")
                .param("postalCode", "")
                .param("country", "")
                .param("phone", "")
                .param("email", "")
                .param("website", ""))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-organization-profile"))
            .andExpect(model().hasErrors());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void saveRedirectsAfterSuccessfulSubmit() throws Exception {
        given(organizationProfileService.saveProfile(any(OrganizationProfileForm.class), any(String.class)))
            .willReturn(sampleView());

        mockMvc.perform(post("/admin/organization-profile").with(csrf())
                .param("laboratoryName", "CRM Laboratory Services")
                .param("addressLine1", "123 Lab Street")
                .param("city", "Mumbai")
                .param("state", "MH")
                .param("postalCode", "400001")
                .param("country", "India")
                .param("phone", "+91-9999999999")
                .param("email", "quality@example.com")
                .param("website", "https://example.com")
                .param("active", "true"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/organization-profile"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void deactivateRedirectsAfterSuccess() throws Exception {
        given(organizationProfileService.deactivateProfile(7L, "admin")).willReturn(sampleView());

        mockMvc.perform(post("/admin/organization-profile/7/deactivate").with(csrf()))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/admin/organization-profile"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    private OrganizationProfileView sampleView() {
        return OrganizationProfileView.builder()
            .id(7L)
            .laboratoryName("CRM Laboratory Services")
            .addressLine1("123 Lab Street")
            .city("Mumbai")
            .state("MH")
            .postalCode("400001")
            .country("India")
            .phone("+91-9999999999")
            .email("quality@example.com")
            .website("https://example.com")
            .formattedAddress("123 Lab Street\nMumbai, MH 400001\nIndia")
            .active(true)
            .createdAt(LocalDateTime.of(2026, 6, 30, 10, 0))
            .updatedAt(LocalDateTime.of(2026, 6, 30, 10, 0))
            .build();
    }
}

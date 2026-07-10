package com.crm.certificate.admin.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.dto.AdminDashboardCard;
import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.admin.dto.AdminQuickAction;
import com.crm.certificate.admin.service.AdminDashboardService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.service.AuditService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdminDashboardController.class)
@Import(SecurityConfig.class)
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdminDashboardService adminDashboardService;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void dashboardRendersSummaryAndActivityFeed() throws Exception {
        given(adminDashboardService.getDashboardOverview()).willReturn(sampleDashboard());

        mockMvc.perform(get("/admin"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-dashboard"))
            .andExpect(model().attributeExists("dashboard"));

        verify(auditService).logAuditEvent(isNull(), eq("VIEW"), eq("admin"), anyString());
    }

    @Test
    @WithMockUser(username = "operator", roles = {"OPERATOR"})
    void dashboardIsForbiddenForNonAdminUsers() throws Exception {
        mockMvc.perform(get("/admin"))
            .andExpect(status().isForbidden());
    }

    @Test
    void dashboardRedirectsUnauthenticatedUsersToLogin() throws Exception {
        mockMvc.perform(get("/admin"))
            .andExpect(status().isUnauthorized());
    }

    private AdminDashboardViewModel sampleDashboard() {
        return new AdminDashboardViewModel(
            List.of(
                new AdminDashboardCard("Organization Profile", "Configured", "Laboratory identity and contact details", "Configured", "text-bg-success"),
                new AdminDashboardCard("Branding Assets", "5 active", "Logos, headers, footers, signatures, watermarks", "Ready", "text-bg-success")
            ),
            List.of(sampleAuditEvent()),
            List.of(
                new AdminQuickAction("Configuration Summary", "Jump to the master-data health overview", "#summary", "btn-outline-primary")
            )
        );
    }

    private AuditEvent sampleAuditEvent() {
        return AuditEvent.builder()
            .id(1L)
            .action("VIEW")
            .actor("admin")
            .timestamp(LocalDateTime.of(2026, 6, 30, 10, 15))
            .details("Viewed administration dashboard")
            .build();
    }
}

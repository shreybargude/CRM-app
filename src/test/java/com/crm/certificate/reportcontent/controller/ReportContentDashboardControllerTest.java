package com.crm.certificate.reportcontent.controller;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.dto.AdminDashboardCard;
import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.admin.dto.AdminQuickAction;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.reportcontent.service.ReportContentDashboardService;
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

@WebMvcTest(ReportContentDashboardController.class)
@Import(SecurityConfig.class)
class ReportContentDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportContentDashboardService reportContentDashboardService;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void dashboardRendersExpectedViewAndModel() throws Exception {
        given(reportContentDashboardService.getDashboardOverview()).willReturn(sampleDashboard());

        mockMvc.perform(get("/admin/report-content"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-dashboard"))
            .andExpect(model().attributeExists("dashboard"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Report Content Dashboard")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Phase 1 readiness")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("/admin/report-content")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Recent report-content activity")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Quick actions")));

        verify(auditService).logAuditEvent(isNull(), eq("VIEW"), eq("admin"), anyString());
    }

    @Test
    @WithMockUser(username = "operator", roles = {"OPERATOR"})
    void dashboardIsForbiddenForNonAdminUsers() throws Exception {
        mockMvc.perform(get("/admin/report-content"))
            .andExpect(status().isForbidden());
    }

    @Test
    void dashboardFollowsExistingAnonymousAccessBehavior() throws Exception {
        mockMvc.perform(get("/admin/report-content"))
            .andExpect(status().isUnauthorized());
    }

    private AdminDashboardViewModel sampleDashboard() {
        return new AdminDashboardViewModel(
            List.of(
                new AdminDashboardCard("Phase 1 readiness", "Ready", "Dashboard and shared navigation scaffolding are in place", "Scaffold", "text-bg-success"),
                new AdminDashboardCard("Recent audit activity", "1", "Loaded from the existing audit source", "Live", "text-bg-info")
            ),
            List.of(sampleAuditEvent()),
            List.of(
                new AdminQuickAction("Administration Dashboard", "Return to the master-data overview", "/admin", "btn-brand"),
                new AdminQuickAction("Report Content Dashboard", "Open the Feature 005 workspace", "/admin/report-content", "btn-outline-primary")
            )
        );
    }

    private AuditEvent sampleAuditEvent() {
        return AuditEvent.builder()
            .id(1L)
            .action("VIEW")
            .actor("admin")
            .timestamp(LocalDateTime.of(2026, 6, 30, 10, 15))
            .details("Viewed report content dashboard")
            .build();
    }
}

package com.crm.certificate.reportcontent.service;

import com.crm.certificate.admin.dto.AdminDashboardCard;
import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.admin.dto.AdminQuickAction;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.service.AuditService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReportContentDashboardServiceImpl implements ReportContentDashboardService {

    private static final int RECENT_ACTIVITY_LIMIT = 8;

    private final AuditService auditService;

    public ReportContentDashboardServiceImpl(AuditService auditService) {
        this.auditService = auditService;
    }

    @Override
    public AdminDashboardViewModel getDashboardOverview() {
        List<AuditEvent> recentActivity = auditService.getRecentAuditEvents(RECENT_ACTIVITY_LIMIT);
        return new AdminDashboardViewModel(
            buildSummaryCards(recentActivity),
            recentActivity,
            buildQuickActions()
        );
    }

    private List<AdminDashboardCard> buildSummaryCards(List<AuditEvent> recentActivity) {
        return List.of(
            new AdminDashboardCard(
                "Phase 1 readiness",
                "Ready",
                "Dashboard and shared navigation scaffolding are in place",
                "Scaffold",
                "text-bg-success"
            ),
            new AdminDashboardCard(
                "Recent audit activity",
                String.valueOf(recentActivity.size()),
                "Loaded from the existing audit source",
                recentActivity.isEmpty() ? "Quiet" : "Live",
                recentActivity.isEmpty() ? "text-bg-secondary" : "text-bg-info"
            ),
            new AdminDashboardCard(
                "Access model",
                "ADMIN",
                "Protected /admin/report-content access",
                "Restricted",
                "text-bg-warning"
            ),
            new AdminDashboardCard(
                "Navigation entry points",
                String.valueOf(buildQuickActions().size()),
                "Available from the administration dashboard and sidebar",
                "Ready",
                "text-bg-success"
            )
        );
    }

    private List<AdminQuickAction> buildQuickActions() {
        return List.of(
            new AdminQuickAction(
                "Administration Dashboard",
                "Return to the master-data overview",
                "/admin",
                "btn-brand"
            ),
            new AdminQuickAction(
                "Report Content Workspace",
                "Open the Feature 005 dashboard and content list",
                "/admin/report-content",
                "btn-outline-primary"
            ),
            new AdminQuickAction(
                "Create Report Content",
                "Open the governed content form",
                "/admin/report-content/create",
                "btn-outline-success"
            ),
            new AdminQuickAction(
                "Certificate Workspace",
                "Move back to operational certificate workflows",
                "/dashboard",
                "btn-outline-secondary"
            )
        );
    }
}

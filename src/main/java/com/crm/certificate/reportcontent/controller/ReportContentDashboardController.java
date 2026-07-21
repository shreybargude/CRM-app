package com.crm.certificate.reportcontent.controller;

import com.crm.certificate.reportcontent.service.ReportContentDashboardService;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/report-content")
public class ReportContentDashboardController {

    private final ReportContentDashboardService reportContentDashboardService;
    private final AuditService auditService;

    public ReportContentDashboardController(
        ReportContentDashboardService reportContentDashboardService,
        AuditService auditService
    ) {
        this.reportContentDashboardService = reportContentDashboardService;
        this.auditService = auditService;
    }

    @GetMapping({"", "/"})
    public String dashboard(Principal principal, Model model) {
        model.addAttribute("dashboard", reportContentDashboardService.getDashboardOverview());
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed report content dashboard");
        return "admin-report-content-dashboard";
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }
}

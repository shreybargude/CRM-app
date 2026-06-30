package com.crm.certificate.admin.controller;

import com.crm.certificate.admin.service.AdminDashboardService;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;
    private final AuditService auditService;

    public AdminDashboardController(AdminDashboardService adminDashboardService, AuditService auditService) {
        this.adminDashboardService = adminDashboardService;
        this.auditService = auditService;
    }

    @GetMapping({"", "/"})
    public String dashboard(Principal principal, Model model) {
        model.addAttribute("dashboard", adminDashboardService.getDashboardOverview());
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed administration dashboard");
        return "admin-dashboard";
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }
}

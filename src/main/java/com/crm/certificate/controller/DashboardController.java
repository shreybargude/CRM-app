package com.crm.certificate.controller;

import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.manual.model.ManualCertificateDraft;
import com.crm.certificate.manual.service.ManualCertificateDraftService;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.service.CertificateService;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final CertificateService certificateService;
    private final AuditService auditService;
    private final ManualCertificateDraftService manualCertificateDraftService;

    public DashboardController(
        CertificateService certificateService,
        AuditService auditService,
        ManualCertificateDraftService manualCertificateDraftService
    ) {
        this.certificateService = certificateService;
        this.auditService = auditService;
        this.manualCertificateDraftService = manualCertificateDraftService;
    }

    @GetMapping
    public String dashboard(Principal principal, Model model) {
        long draftCertificates = certificateService.countByStatus(CertificateStatus.DRAFT);
        long approvedCertificates = certificateService.countByStatus(CertificateStatus.APPROVED);
        long pdfGeneratedCertificates = certificateService.countByStatus(CertificateStatus.PDF_GENERATED);
        long archivedCertificates = certificateService.countByStatus(CertificateStatus.ARCHIVED);
        long totalCertificates = Arrays.stream(CertificateStatus.values())
            .mapToLong(certificateService::countByStatus)
            .sum();

        List<AuditEvent> recentActivity = auditService.getRecentAuditEvents(8);
        List<ManualCertificateDraft> manualDrafts = manualCertificateDraftService.listDrafts();

        model.addAttribute("totalCertificates", totalCertificates);
        model.addAttribute("draftCertificates", draftCertificates);
        model.addAttribute("approvedCertificates", approvedCertificates);
        model.addAttribute("pdfGeneratedCertificates", pdfGeneratedCertificates);
        model.addAttribute("archivedCertificates", archivedCertificates);
        model.addAttribute("recentActivity", recentActivity);
        model.addAttribute("manualDraftCount", manualDrafts.size());
        model.addAttribute("manualDrafts", manualDrafts.stream().limit(3).toList());
        model.addAttribute("quickActions", List.of(
            new QuickAction("Create Professional Certificate", "/certificates/manual", "Start the complete HRBW certificate workflow"),
            new QuickAction("Resume Draft", "/certificates/manual#drafts", "Continue a saved professional certificate"),
            new QuickAction("Certificate Library", "/certificates", "Review generated certificates, files, and archive status"),
            new QuickAction("Legacy Certificate Form", "/certificates/create", "Use the backward-compatible certificate entry form")
        ));

        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed dashboard");
        return "dashboard";
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }

    private record QuickAction(String label, String href, String description) {}
}



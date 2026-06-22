package com.example.demo.certificate.controller;

import com.example.demo.certificate.dto.CertificateResponse;
import com.example.demo.certificate.service.AuditActions;
import com.example.demo.certificate.service.AuditService;
import com.example.demo.certificate.service.CertificateService;
import java.security.Principal;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class VerificationPageController {

    private final CertificateService certificateService;
    private final AuditService auditService;

    public VerificationPageController(CertificateService certificateService, AuditService auditService) {
        this.certificateService = certificateService;
        this.auditService = auditService;
    }

    @GetMapping("/verification")
    public String verificationPage(@RequestParam(required = false) String certificateNumber, Principal principal, Model model) {
        model.addAttribute("certificateNumber", certificateNumber);
        Optional<CertificateResponse> certificate = Optional.empty();
        if (certificateNumber != null && !certificateNumber.isBlank()) {
            certificate = certificateService.getCertificateByCertificateNumber(certificateNumber.trim());
        }
        model.addAttribute("certificate", certificate.orElse(null));
        model.addAttribute("isValid", certificate.map(c -> certificateService.verifyCertificate(c.getCertificateNumber())).orElse(false));
        if (certificateNumber != null && !certificateNumber.isBlank()) {
            auditService.logAuditEvent(
                certificate.map(CertificateResponse::getId).orElse(null),
                AuditActions.VIEW,
                resolveActor(principal),
                "Viewed certificate verification screen for " + certificateNumber
            );
        }
        return "verification";
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }
}

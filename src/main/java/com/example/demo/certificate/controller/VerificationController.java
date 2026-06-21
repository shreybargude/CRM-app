package com.example.demo.certificate.controller;

import com.example.demo.certificate.dto.CertificateResponse;
import com.example.demo.certificate.dto.VerificationResponse;
import com.example.demo.certificate.service.AuditActions;
import com.example.demo.certificate.service.AuditService;
import com.example.demo.certificate.service.CertificateService;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VerificationController {

    private final CertificateService certificateService;
    private final AuditService auditService;

    public VerificationController(CertificateService certificateService, AuditService auditService) {
        this.certificateService = certificateService;
        this.auditService = auditService;
    }

    @GetMapping("/verify/{certificateNumber}")
    public ResponseEntity<VerificationResponse> verifyCertificate(@PathVariable String certificateNumber, Principal principal) {
        return certificateService.getCertificateByCertificateNumber(certificateNumber)
            .map(certificate -> {
                ResponseEntity<VerificationResponse> response = ResponseEntity.ok(buildFoundResponse(certificate));
                auditService.logAuditEvent(certificate.getId(), AuditActions.VERIFY, resolveActor(principal), "Verified certificate " + certificateNumber);
                return response;
            })
            .orElseGet(() -> {
                auditService.logAuditEvent(null, AuditActions.VERIFY, resolveActor(principal), "Verification failed for missing certificate " + certificateNumber);
                return ResponseEntity.status(404).body(buildMissingResponse(certificateNumber));
            });
    }

    private VerificationResponse buildFoundResponse(CertificateResponse certificate) {
        boolean valid = certificateService.verifyCertificate(certificate.getCertificateNumber());
        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("issueDate", certificate.getIssueDate());
        metadata.put("status", certificate.getCertificateStatus());
        metadata.put("templateCode", certificate.getTemplateCode());
        metadata.put("validityStatus", valid ? "VALID" : "NOT_VALID");

        return VerificationResponse.builder()
            .success(valid)
            .code(valid ? "CERTIFICATE_VALID" : "CERTIFICATE_NOT_VALID")
            .message(valid ? "Certificate is valid." : "Certificate exists but is not valid.")
            .timestamp(LocalDateTime.now())
            .certificateId(certificate.getId())
            .certificateNumber(certificate.getCertificateNumber())
            .metadata(metadata)
            .build();
    }

    private VerificationResponse buildMissingResponse(String certificateNumber) {
        return VerificationResponse.builder()
            .success(false)
            .code("CERTIFICATE_NOT_FOUND")
            .message("Certificate was not found.")
            .timestamp(LocalDateTime.now())
            .certificateNumber(certificateNumber)
            .httpStatus(404)
            .metadata(Map.of("validityStatus", "NOT_FOUND"))
            .build();
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }
}

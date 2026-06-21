package com.example.demo.certificate.controller;

import com.example.demo.certificate.dto.CertificateCreateRequest;
import com.example.demo.certificate.dto.CertificateResponse;
import com.example.demo.certificate.dto.CertificateSearchRequest;
import com.example.demo.certificate.dto.CertificateUpdateRequest;
import com.example.demo.certificate.entity.CertificateStatus;
import com.example.demo.certificate.exception.CertificateException;
import com.example.demo.certificate.exception.CertificateNotFoundException;
import com.example.demo.certificate.exception.DuplicateCertificateException;
import com.example.demo.certificate.exception.InvalidCertificateException;
import com.example.demo.certificate.exception.TemplateNotFoundException;
import com.example.demo.certificate.repository.CertificateTemplateRepository;
import com.example.demo.certificate.service.AuditService;
import com.example.demo.certificate.service.AuditServiceImpl;
import com.example.demo.certificate.service.CertificateService;
import com.example.demo.certificate.service.ReportService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/certificates")
public class CertificateController {

    private final CertificateService certificateService;
    private final CertificateTemplateRepository certificateTemplateRepository;
    private final ReportService reportService;
    private final AuditService auditService;

    public CertificateController(
        CertificateService certificateService,
        CertificateTemplateRepository certificateTemplateRepository,
        ReportService reportService,
        AuditService auditService
    ) {
        this.certificateService = certificateService;
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.reportService = reportService;
        this.auditService = auditService;
    }

    @GetMapping
    public String listCertificates(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        Model model
    ) {
        populateListModel(model, certificateService.listCertificates(page, size), page, size);
        return "certificates/list";
    }

    @GetMapping("/search")
    public String searchCertificates(
        @RequestParam(required = false) String certificateNumber,
        @RequestParam(required = false) String serialNumber,
        @RequestParam(required = false) String issueDate,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        Model model
    ) {
        LocalDate parsedIssueDate = parseIssueDate(issueDate);
        CertificateSearchRequest searchRequest = CertificateSearchRequest.builder()
            .certificateNumber(certificateNumber)
            .serialNumber(serialNumber)
            .issueDateFrom(parsedIssueDate)
            .issueDateTo(parsedIssueDate)
            .status(status)
            .page(page)
            .pageSize(size)
            .build();

        populateListModel(model, certificateService.searchCertificates(searchRequest), page, size);
        model.addAttribute("certificateNumber", certificateNumber);
        model.addAttribute("serialNumber", serialNumber);
        model.addAttribute("issueDate", issueDate);
        model.addAttribute("status", status);
        return "certificates/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("certificateCreateRequest")) {
            model.addAttribute("certificateCreateRequest", new CertificateCreateRequest());
        }
        populateSharedFormModel(model);
        return "certificates/create";
    }

    @PostMapping
    public String createCertificate(
        @Valid @ModelAttribute("certificateCreateRequest") CertificateCreateRequest request,
        BindingResult bindingResult,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateSharedFormModel(model);
            return "certificates/create";
        }
        try {
            CertificateResponse created = certificateService.createCertificate(request);
            redirectAttributes.addFlashAttribute("successMessage", "Certificate created successfully.");
            return "redirect:/certificates/" + created.getId();
        } catch (InvalidCertificateException | DuplicateCertificateException | TemplateNotFoundException ex) {
            return handleFormError("certificates/create", model, request, ex.getMessage());
        } catch (CertificateException ex) {
            return handleFormError("certificates/create", model, request, ex.getMessage());
        }
    }

    @GetMapping("/{id}")
    public String viewCertificate(@PathVariable Long id, Model model) {
        CertificateResponse certificate = certificateService.getCertificateById(id)
            .orElseThrow(() -> new CertificateNotFoundException(id));
        model.addAttribute("certificate", certificate);
        return "certificates/view";
    }

    @GetMapping("/{id}/files")
    public String listPdfFiles(@PathVariable Long id, Model model) {
        CertificateResponse certificate = certificateService.getCertificateById(id)
            .orElseThrow(() -> new CertificateNotFoundException(id));
        model.addAttribute("certificate", certificate);
        model.addAttribute("files", reportService.getPdfVersionHistory(id));
        return "certificates/files";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> previewPdf(@PathVariable Long id) {
        return buildPdfResponse(id, false, false);
    }

    @GetMapping("/{id}/pdf/download")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        return buildPdfResponse(id, true, false);
    }

    @GetMapping("/{id}/pdf/print")
    public ResponseEntity<byte[]> printPdf(@PathVariable Long id) {
        return buildPdfResponse(id, false, true);
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        CertificateResponse certificate = certificateService.getCertificateById(id)
            .orElseThrow(() -> new CertificateNotFoundException(id));
        if (!model.containsAttribute("certificateUpdateRequest")) {
            model.addAttribute("certificateUpdateRequest", toUpdateRequest(certificate));
        }
        model.addAttribute("certificate", certificate);
        populateSharedFormModel(model);
        return "certificates/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateCertificate(
        @PathVariable Long id,
        @Valid @ModelAttribute("certificateUpdateRequest") CertificateUpdateRequest request,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        try {
            CertificateResponse updated = certificateService.updateCertificate(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Certificate updated successfully.");
            return "redirect:/certificates/" + updated.getId();
        } catch (InvalidCertificateException | DuplicateCertificateException | TemplateNotFoundException ex) {
            CertificateResponse certificate = certificateService.getCertificateById(id)
                .orElseThrow(() -> new CertificateNotFoundException(id));
            model.addAttribute("certificate", certificate);
            populateSharedFormModel(model);
            model.addAttribute("certificateUpdateRequest", request);
            model.addAttribute("errorMessage", ex.getMessage());
            return "certificates/edit";
        } catch (CertificateException ex) {
            CertificateResponse certificate = certificateService.getCertificateById(id)
                .orElseThrow(() -> new CertificateNotFoundException(id));
            model.addAttribute("certificate", certificate);
            populateSharedFormModel(model);
            model.addAttribute("certificateUpdateRequest", request);
            model.addAttribute("errorMessage", ex.getMessage());
            return "certificates/edit";
        }
    }

    private void populateSharedFormModel(Model model) {
        model.addAttribute("templates", certificateTemplateRepository.findAllOrderByTemplateCode());
        model.addAttribute("statuses", CertificateStatus.values());
    }

    private void populateListModel(Model model, List<CertificateResponse> certificates, int page, int size) {
        model.addAttribute("certificates", certificates);
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        populateSharedFormModel(model);
    }

    private String handleFormError(String viewName, Model model, CertificateCreateRequest request, String message) {
        model.addAttribute("certificateCreateRequest", request);
        model.addAttribute("errorMessage", message);
        populateSharedFormModel(model);
        return viewName;
    }

    private LocalDate parseIssueDate(String issueDate) {
        if (issueDate == null || issueDate.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(issueDate);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private ResponseEntity<byte[]> buildPdfResponse(Long id, boolean attachment, boolean printMode) {
        byte[] pdfBytes = resolvePdfBytes(id);
        auditService.logAuditEvent(
            id,
            printMode ? "PRINT_PDF" : (attachment ? "DOWNLOAD_PDF" : "PREVIEW_PDF"),
            AuditServiceImpl.SYSTEM_ACTOR,
            "Served PDF for certificate " + id
        );
        String fileName = reportService.getLatestPdfFile(id)
            .map(file -> file.getFileName())
            .orElseGet(() -> buildDefaultPdfFileName(id));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentLength(pdfBytes.length);
        headers.setContentDisposition((attachment ? ContentDisposition.attachment() : ContentDisposition.inline())
            .filename(fileName, StandardCharsets.UTF_8)
            .build());
        headers.add("X-Print-Mode", Boolean.toString(printMode));

        return ResponseEntity.ok()
            .headers(headers)
            .body(pdfBytes);
    }

    private byte[] resolvePdfBytes(Long certificateId) {
        return reportService.getPdfFile(certificateId, null)
            .orElseGet(() -> {
                reportService.generateAndSavePdf(certificateId);
                return reportService.getPdfFile(certificateId, null)
                    .orElseThrow(() -> new CertificateNotFoundException(certificateId));
            });
    }

    private String buildDefaultPdfFileName(Long certificateId) {
        return "certificate-" + certificateId + ".pdf";
    }

    private CertificateUpdateRequest toUpdateRequest(CertificateResponse certificate) {
        return CertificateUpdateRequest.builder()
            .issueDate(certificate.getIssueDate())
            .assignedValue(certificate.getAssignedValue())
            .uncertainty(certificate.getUncertainty())
            .diameter(certificate.getDiameter())
            .thickness(certificate.getThickness())
            .authorizedSignatoryName(certificate.getAuthorizedSignatoryName())
            .authorizedSignatoryTitle(certificate.getAuthorizedSignatoryTitle())
            .authorizedSignatorySignaturePath(certificate.getAuthorizedSignatorySignaturePath())
            .isActive(certificate.getIsActive())
            .status(certificate.getCertificateStatus())
            .build();
    }
}

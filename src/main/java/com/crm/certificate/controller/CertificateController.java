package com.crm.certificate.controller;

import com.crm.certificate.dto.CertificateCreateRequest;
import com.crm.certificate.dto.CertificateResponse;
import com.crm.certificate.dto.CertificateSearchRequest;
import com.crm.certificate.dto.CertificateUpdateRequest;
import com.crm.certificate.dto.RepeatabilityMeasurementRequest;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.exception.CertificateException;
import com.crm.certificate.exception.CertificateNotFoundException;
import com.crm.certificate.exception.DuplicateCertificateException;
import com.crm.certificate.exception.InvalidCertificateException;
import com.crm.certificate.exception.TemplateNotFoundException;
import com.crm.certificate.manual.service.ManualCertificateDraftService;
import com.crm.certificate.repository.CertificateTemplateRepository;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.service.CertificateService;
import com.crm.certificate.service.ReportService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.data.domain.Page;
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
    private final ManualCertificateDraftService manualCertificateDraftService;

    public CertificateController(
        CertificateService certificateService,
        CertificateTemplateRepository certificateTemplateRepository,
        ReportService reportService,
        AuditService auditService,
        ManualCertificateDraftService manualCertificateDraftService
    ) {
        this.certificateService = certificateService;
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.reportService = reportService;
        this.auditService = auditService;
        this.manualCertificateDraftService = manualCertificateDraftService;
    }

    @GetMapping
    public String listCertificates(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "issueDateDesc") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortOrder,
        Principal principal,
        Model model
    ) {
        CertificateSearchRequest searchRequest = CertificateSearchRequest.builder()
            .page(page)
            .pageSize(size)
            .sortBy(sortBy)
            .sortOrder(sortOrder)
            .build();
        Page<CertificateResponse> certificatePage = certificateService.searchCertificatesPage(searchRequest);
        populateListModel(model, certificatePage);
        model.addAttribute("certificateNumber", null);
        model.addAttribute("serialNumber", null);
        model.addAttribute("issueDate", null);
        model.addAttribute("assignedValue", null);
        model.addAttribute("authorizedSignatoryName", null);
        model.addAttribute("status", null);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortOrder", sortOrder);
        model.addAttribute("paginationBaseUrl", "/certificates");
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed certificate list");
        return "certificates/list";
    }

    @GetMapping("/search")
    public String searchCertificates(
        @RequestParam(required = false) String certificateNumber,
        @RequestParam(required = false) String serialNumber,
        @RequestParam(required = false) String issueDate,
        @RequestParam(required = false) String assignedValue,
        @RequestParam(required = false) String authorizedSignatoryName,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "issueDateDesc") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortOrder,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        Principal principal,
        Model model
    ) {
        LocalDate parsedIssueDate = parseIssueDate(issueDate);
        CertificateSearchRequest searchRequest = CertificateSearchRequest.builder()
            .certificateNumber(certificateNumber)
            .serialNumber(serialNumber)
            .issueDate(parsedIssueDate)
            .issueDateFrom(parsedIssueDate)
            .issueDateTo(parsedIssueDate)
            .assignedValue(parseDecimal(assignedValue))
            .status(status)
            .authorizedSignatoryName(authorizedSignatoryName)
            .page(page)
            .pageSize(size)
            .sortBy(sortBy)
            .sortOrder(sortOrder)
            .build();

        Page<CertificateResponse> certificatePage = certificateService.searchCertificatesPage(searchRequest);
        populateListModel(model, certificatePage);
        model.addAttribute("certificateNumber", certificateNumber);
        model.addAttribute("serialNumber", serialNumber);
        model.addAttribute("issueDate", issueDate);
        model.addAttribute("assignedValue", assignedValue);
        model.addAttribute("authorizedSignatoryName", authorizedSignatoryName);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortOrder", sortOrder);
        model.addAttribute("paginationBaseUrl", "/certificates/search");
        auditService.logAuditEvent(null, AuditActions.SEARCH, resolveActor(principal),
            "Searched certificates with filters: certificateNumber=" + certificateNumber
                + ", serialNumber=" + serialNumber
                + ", issueDate=" + issueDate
                + ", assignedValue=" + assignedValue
                + ", authorizedSignatoryName=" + authorizedSignatoryName
                + ", status=" + status);
        return "certificates/list";
    }

    @GetMapping({"/new", "/create"})
    public String showCreateForm(Principal principal, Model model) {
        if (!model.containsAttribute("certificateCreateRequest")) {
            model.addAttribute("certificateCreateRequest", createDefaultCreateRequest());
        }
        populateSharedFormModel(model);
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed certificate create form");
        return "certificates/create";
    }

    @PostMapping
    public String createCertificate(
        @Valid @ModelAttribute("certificateCreateRequest") CertificateCreateRequest request,
        BindingResult bindingResult,
        Principal principal,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateSharedFormModel(model);
            return "certificates/create";
        }
        try {
            CertificateResponse created = certificateService.createCertificate(request, resolveActor(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Certificate created successfully.");
            return "redirect:/certificates/" + created.getId();
        } catch (InvalidCertificateException | DuplicateCertificateException | TemplateNotFoundException ex) {
            return handleFormError("certificates/create", model, request, ex.getMessage());
        } catch (CertificateException ex) {
            return handleFormError("certificates/create", model, request, ex.getMessage());
        }
    }

    @GetMapping("/{id}")
    public String viewCertificate(@PathVariable Long id, Principal principal, Model model) {
        CertificateResponse certificate = certificateService.getCertificateById(id)
            .orElseThrow(() -> new CertificateNotFoundException(id));
        model.addAttribute("certificate", certificate);
        model.addAttribute("auditTrail", auditService.getAuditTrail(id));
        auditService.logAuditEvent(id, AuditActions.VIEW, resolveActor(principal), "Viewed certificate details");
        return "certificates/view";
    }

    @GetMapping("/{id}/files")
    public String listPdfFiles(@PathVariable Long id, Principal principal, Model model) {
        CertificateResponse certificate = certificateService.getCertificateById(id)
            .orElseThrow(() -> new CertificateNotFoundException(id));
        model.addAttribute("certificate", certificate);
        model.addAttribute("files", reportService.getPdfVersionHistory(id));
        auditService.logAuditEvent(id, AuditActions.VIEW, resolveActor(principal), "Viewed PDF version history");
        return "certificates/files";
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> previewPdf(@PathVariable Long id, Principal principal) {
        return buildPdfResponse(id, null, false, false, principal);
    }

    @GetMapping("/{id}/pdf/download")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id, Principal principal) {
        return buildPdfResponse(id, null, true, false, principal);
    }

    @GetMapping("/{id}/pdf/print")
    public ResponseEntity<byte[]> printPdf(@PathVariable Long id, Principal principal) {
        return buildPdfResponse(id, null, false, true, principal);
    }

    @GetMapping("/{id}/files/{version}/preview")
    public ResponseEntity<byte[]> previewPdfVersion(@PathVariable Long id, @PathVariable Integer version, Principal principal) {
        return buildPdfResponse(id, version, false, false, principal);
    }

    @GetMapping("/{id}/files/{version}/download")
    public ResponseEntity<byte[]> downloadPdfVersion(@PathVariable Long id, @PathVariable Integer version, Principal principal) {
        return buildPdfResponse(id, version, true, false, principal);
    }

    @GetMapping("/{id}/files/{version}/print")
    public ResponseEntity<byte[]> printPdfVersion(@PathVariable Long id, @PathVariable Integer version, Principal principal) {
        return buildPdfResponse(id, version, false, true, principal);
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Principal principal, Model model) {
        CertificateResponse certificate = certificateService.getCertificateById(id)
            .orElseThrow(() -> new CertificateNotFoundException(id));
        if (!model.containsAttribute("certificateUpdateRequest")) {
            model.addAttribute("certificateUpdateRequest", toUpdateRequest(certificate));
        }
        model.addAttribute("certificate", certificate);
        populateSharedFormModel(model);
        auditService.logAuditEvent(id, AuditActions.VIEW, resolveActor(principal), "Viewed certificate edit form");
        return "certificates/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateCertificate(
        @PathVariable Long id,
        @Valid @ModelAttribute("certificateUpdateRequest") CertificateUpdateRequest request,
        BindingResult bindingResult,
        Principal principal,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            CertificateResponse certificate = certificateService.getCertificateById(id)
                .orElseThrow(() -> new CertificateNotFoundException(id));
            model.addAttribute("certificate", certificate);
            populateSharedFormModel(model);
            model.addAttribute("errorMessage", "Please fix the validation errors and try again.");
            return "certificates/edit";
        }
        try {
            CertificateResponse updated = certificateService.updateCertificate(id, request, resolveActor(principal));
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

    @PostMapping("/{id}/archive")
    public String archiveCertificate(
        @PathVariable Long id,
        Principal principal,
        RedirectAttributes redirectAttributes
    ) {
        certificateService.archiveCertificate(id, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Certificate archived successfully.");
        return "redirect:/certificates/" + id;
    }

    private void populateSharedFormModel(Model model) {
        model.addAttribute("templates", certificateTemplateRepository.findAllOrderByTemplateCode());
        model.addAttribute("statuses", CertificateStatus.values());
    }

    private void populateListModel(Model model, Page<CertificateResponse> certificatePage) {
        var manualDrafts = manualCertificateDraftService.listDrafts();
        model.addAttribute("certificatePage", certificatePage);
        model.addAttribute("certificates", certificatePage.getContent());
        model.addAttribute("page", certificatePage.getNumber());
        model.addAttribute("size", certificatePage.getSize());
        model.addAttribute("hasPreviousPage", certificatePage.hasPrevious());
        model.addAttribute("hasNextPage", certificatePage.hasNext());
        model.addAttribute("totalPages", certificatePage.getTotalPages());
        model.addAttribute("totalElements", certificatePage.getTotalElements());
        model.addAttribute("manualDraftCount", manualDrafts.size());
        model.addAttribute("manualDrafts", manualDrafts);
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

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private ResponseEntity<byte[]> buildPdfResponse(Long id, Integer version, boolean attachment, boolean printMode, Principal principal) {
        String actor = resolveActor(principal);
        byte[] pdfBytes = resolvePdfBytes(id, version, actor);
        String action = printMode
            ? AuditActions.PRINT_PDF
            : (attachment ? AuditActions.DOWNLOAD_PDF : AuditActions.VIEW);
        auditService.logAuditEvent(
            id,
            action,
            actor,
            "Served PDF" + (version == null ? "" : " version " + version) + " for certificate " + id
        );
        String fileName = resolvePdfFileName(id, version);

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

    private byte[] resolvePdfBytes(Long certificateId, Integer version, String actor) {
        if (version != null) {
            return reportService.getPdfFile(certificateId, version)
                .orElseThrow(() -> new CertificateNotFoundException(certificateId));
        }
        return reportService.getPdfFile(certificateId, null)
            .orElseGet(() -> {
                reportService.generateAndSavePdf(certificateId, actor);
                return reportService.getPdfFile(certificateId, null)
                    .orElseThrow(() -> new CertificateNotFoundException(certificateId));
            });
    }

    private String buildDefaultPdfFileName(Long certificateId) {
        return "certificate-" + certificateId + ".pdf";
    }

    private String resolvePdfFileName(Long certificateId, Integer version) {
        if (version == null) {
            return reportService.getLatestPdfFile(certificateId)
                .map(file -> file.getFileName())
                .orElseGet(() -> buildDefaultPdfFileName(certificateId));
        }
        return reportService.getPdfVersionHistory(certificateId).stream()
            .filter(file -> version.equals(file.getFileVersion()))
            .map(file -> file.getFileName())
            .findFirst()
            .orElseGet(() -> buildDefaultPdfFileName(certificateId));
    }

    private CertificateUpdateRequest toUpdateRequest(CertificateResponse certificate) {
        List<RepeatabilityMeasurementRequest> measurements = certificate.getMeasurements() == null || certificate.getMeasurements().isEmpty()
            ? new ArrayList<>(List.of(RepeatabilityMeasurementRequest.builder().build()))
            : certificate.getMeasurements().stream()
                .map(measurement -> RepeatabilityMeasurementRequest.builder()
                    .location(measurement.getLocation())
                    .diagonalReading(measurement.getDiagonalReading())
                    .hardnessValue(measurement.getHardnessValue())
                    .build())
                .toList();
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
            .measurements(measurements)
            .replaceMeasurements(true)
            .build();
    }

    private CertificateCreateRequest createDefaultCreateRequest() {
        CertificateCreateRequest request = new CertificateCreateRequest();
        request.setMeasurements(new ArrayList<>(List.of(RepeatabilityMeasurementRequest.builder().build())));
        return request;
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }
}



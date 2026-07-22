package com.crm.certificate.reportcontent.controller;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.reportcontent.dto.ReportContentForm;
import com.crm.certificate.reportcontent.dto.ReportContentSearchForm;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.model.ReportContentHistoryView;
import com.crm.certificate.reportcontent.model.ReportContentPreviewView;
import com.crm.certificate.reportcontent.model.ReportContentView;
import com.crm.certificate.reportcontent.service.ReportContentAdministrationService;
import com.crm.certificate.reportcontent.service.ReportContentDashboardService;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.server.ResponseStatusException;
import org.springframework.util.StringUtils;

@Controller
@RequestMapping("/admin/report-content")
public class ReportContentDashboardController {

    private final ReportContentDashboardService reportContentDashboardService;
    private final ReportContentAdministrationService reportContentAdministrationService;
    private final CertificateTypeRepository certificateTypeRepository;
    private final ReportSectionDefinitionRepository reportSectionDefinitionRepository;
    private final AuditService auditService;

    public ReportContentDashboardController(
        ReportContentDashboardService reportContentDashboardService,
        ReportContentAdministrationService reportContentAdministrationService,
        CertificateTypeRepository certificateTypeRepository,
        ReportSectionDefinitionRepository reportSectionDefinitionRepository,
        AuditService auditService
    ) {
        this.reportContentDashboardService = reportContentDashboardService;
        this.reportContentAdministrationService = reportContentAdministrationService;
        this.certificateTypeRepository = certificateTypeRepository;
        this.reportSectionDefinitionRepository = reportSectionDefinitionRepository;
        this.auditService = auditService;
    }

    @GetMapping({"", "/"})
    public String dashboard(@ModelAttribute("search") ReportContentSearchForm searchForm, Principal principal, Model model) {
        populateDashboardModel(model, searchForm);
        auditService.logAuditEvent(null, isSearch(searchForm) ? AuditActions.SEARCH : AuditActions.VIEW, resolveActor(principal), "Viewed report content dashboard");
        return "admin-report-content-dashboard";
    }

    @GetMapping("/create")
    public String create(Model model, Principal principal) {
        ensureCreateForm(model);
        populateLookupData(model);
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed report content create form");
        return "admin-report-content-form";
    }

    @PostMapping
    public String save(
        @Valid @ModelAttribute("reportContentForm") ReportContentForm form,
        BindingResult bindingResult,
        Principal principal,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateCreateForm(model, form);
            return "admin-report-content-form";
        }

        try {
            ReportContentView saved = reportContentAdministrationService.create(form, resolveActor(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Report content created successfully.");
            return "redirect:/admin/report-content/" + saved.definitionId();
        } catch (ReportContentValidationException | ReportContentConflictException ex) {
            bindingResult.reject("reportContent", ex.getMessage());
            populateCreateForm(model, form);
            return "admin-report-content-form";
        }
    }

    @GetMapping("/{id}")
    public String view(
        @PathVariable Long id,
        @RequestParam(required = false) Integer versionNumber,
        Principal principal,
        Model model
    ) {
        try {
            ReportContentView reportContent = reportContentAdministrationService.getContentView(id, versionNumber);
            populateDetailModel(model, reportContent, reportContentAdministrationService.getHistory(id));
            auditService.logAuditEvent(id, AuditActions.VIEW, resolveActor(principal), "Viewed report content definition");
            return "admin-report-content-view";
        } catch (ReportContentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @GetMapping("/{id}/edit")
    public String edit(
        @PathVariable Long id,
        @RequestParam(required = false) Integer versionNumber,
        Principal principal,
        Model model
    ) {
        try {
            ReportContentForm form = reportContentAdministrationService.prepareEditForm(id, versionNumber);
            populateEditForm(model, id, form);
            auditService.logAuditEvent(id, AuditActions.VIEW, resolveActor(principal), "Viewed report content edit form");
            return "admin-report-content-form";
        } catch (ReportContentValidationException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        } catch (ReportContentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{id}")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("reportContentForm") ReportContentForm form,
        BindingResult bindingResult,
        Principal principal,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateEditForm(model, id, form);
            return "admin-report-content-form";
        }

        try {
            ReportContentView updated = reportContentAdministrationService.update(id, form, resolveActor(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Report content updated successfully.");
            return "redirect:/admin/report-content/" + updated.definitionId();
        } catch (ReportContentValidationException | ReportContentConflictException ex) {
            bindingResult.reject("reportContent", ex.getMessage());
            populateEditForm(model, id, form);
            return "admin-report-content-form";
        }
    }

    @GetMapping("/{id}/preview")
    public String preview(
        @PathVariable Long id,
        @RequestParam(required = false) Integer versionNumber,
        Principal principal,
        Model model
    ) {
        try {
            ReportContentPreviewView preview = reportContentAdministrationService.preview(id, versionNumber);
            model.addAttribute("preview", preview);
            model.addAttribute("reportContent", preview.contentView());
            auditService.logAuditEvent(id, AuditActions.PREVIEW, resolveActor(principal), "Previewed report content");
            return "admin-report-content-preview";
        } catch (ReportContentValidationException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        } catch (ReportContentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{id}/preview")
    public String previewSubmit(
        @PathVariable Long id,
        @RequestParam(required = false) Integer versionNumber,
        RedirectAttributes redirectAttributes
    ) {
        redirectAttributes.addAttribute("versionNumber", versionNumber);
        return "redirect:/admin/report-content/" + id + "/preview";
    }

    @GetMapping("/{id}/versions")
    public String history(@PathVariable Long id, Principal principal, Model model) {
        try {
            ReportContentHistoryView history = reportContentAdministrationService.getHistory(id);
            model.addAttribute("history", history);
            auditService.logAuditEvent(id, AuditActions.VIEW, resolveActor(principal), "Viewed report content version history");
            return "admin-report-content-history";
        } catch (ReportContentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{id}/activate")
    public String activate(
        @PathVariable Long id,
        @RequestParam(required = false) Integer versionNumber,
        Principal principal,
        RedirectAttributes redirectAttributes
    ) {
        try {
            ReportContentView content = reportContentAdministrationService.activate(id, versionNumber, resolveActor(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Report content activated successfully.");
            return "redirect:/admin/report-content/" + content.definitionId();
        } catch (ReportContentValidationException | ReportContentConflictException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/report-content/" + id + "/versions";
        } catch (ReportContentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(
        @PathVariable Long id,
        @RequestParam(required = false) Integer versionNumber,
        Principal principal,
        RedirectAttributes redirectAttributes
    ) {
        try {
            ReportContentView content = reportContentAdministrationService.deactivate(id, versionNumber, resolveActor(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Report content deactivated successfully.");
            return "redirect:/admin/report-content/" + content.definitionId();
        } catch (ReportContentValidationException | ReportContentConflictException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/report-content/" + id + "/versions";
        } catch (ReportContentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    @PostMapping("/reorder")
    public String reorder(
        @RequestParam Long definitionId,
        @RequestParam Integer displayOrder,
        Principal principal,
        RedirectAttributes redirectAttributes
    ) {
        try {
            reportContentAdministrationService.reorder(definitionId, displayOrder, resolveActor(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Report content order updated successfully.");
            return "redirect:/admin/report-content";
        } catch (ReportContentValidationException | ReportContentConflictException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/admin/report-content";
        } catch (ReportContentNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage(), ex);
        }
    }

    private void populateDashboardModel(Model model, ReportContentSearchForm searchForm) {
        model.addAttribute("dashboard", reportContentDashboardService.getDashboardOverview());
        model.addAttribute("contentItems", reportContentAdministrationService.searchContent(searchForm));
        model.addAttribute("search", searchForm == null ? new ReportContentSearchForm() : searchForm);
        populateLookupData(model);
    }

    private void populateFormModel(Model model) {
        model.addAttribute("contentScopes", Arrays.asList(ReportContentScope.values()));
        model.addAttribute("sectionRequirements", Arrays.asList(SectionRequirement.values()));
        model.addAttribute("contentFormats", Arrays.asList(ReportContentFormat.values()));
        model.addAttribute("renderTypes", Arrays.asList(ReportRenderType.values()));
        model.addAttribute("blockTypes", Arrays.asList(ReportContentBlockType.values()));
        model.addAttribute(
            "statuses",
            Arrays.asList(ReportContentStatus.values())
        );
        model.addAttribute(
            "workflowStatuses",
            List.of(ReportContentStatus.DRAFT, ReportContentStatus.REVIEW, ReportContentStatus.APPROVED)
        );
    }

    private void populateLookupData(Model model) {
        populateFormModel(model);
        model.addAttribute("certificateTypes", certificateTypeRepository.findAllByOrderByDisplayOrderAscTypeCodeAsc());
        model.addAttribute("reportSections", reportSectionDefinitionRepository.findAll(Sort.by(Sort.Direction.ASC, "displayOrder")));
    }

    private void ensureCreateForm(Model model) {
        if (!model.containsAttribute("reportContentForm")) {
            model.addAttribute("reportContentForm", reportContentAdministrationService.prepareCreateForm());
        }
        model.addAttribute("formAction", "/admin/report-content");
    }

    private void populateCreateForm(Model model, ReportContentForm form) {
        model.addAttribute("reportContentForm", form);
        model.addAttribute("formAction", "/admin/report-content");
        populateLookupData(model);
    }

    private void populateEditForm(Model model, Long id, ReportContentForm form) {
        model.addAttribute("reportContentForm", form);
        model.addAttribute("formAction", "/admin/report-content/" + id);
        populateLookupData(model);
    }

    private void populateDetailModel(Model model, ReportContentView reportContent, ReportContentHistoryView history) {
        model.addAttribute("reportContent", reportContent);
        model.addAttribute("history", history);
        model.addAttribute("currentVersion", reportContent.versionNumber());
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }

    private boolean isSearch(ReportContentSearchForm searchForm) {
        if (searchForm == null) {
            return false;
        }
        return StringUtils.hasText(searchForm.getQuery())
            || StringUtils.hasText(searchForm.getContentCode())
            || StringUtils.hasText(searchForm.getContentName())
            || searchForm.getCertificateTypeId() != null
            || searchForm.getReportSectionId() != null
            || searchForm.getStatus() != null
            || searchForm.getVersionNumber() != null
            || searchForm.getContentScope() != null;
    }
}

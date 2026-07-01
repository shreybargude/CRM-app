package com.crm.certificate.admin.controller;

import com.crm.certificate.admin.dto.CertificateTypeForm;
import com.crm.certificate.admin.dto.CertificateTypeSearchRequest;
import com.crm.certificate.admin.service.CertificateTypeService;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.data.domain.Page;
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
@RequestMapping("/admin/certificate-types")
public class CertificateTypeController {

    private final CertificateTypeService certificateTypeService;
    private final AuditService auditService;

    public CertificateTypeController(CertificateTypeService certificateTypeService, AuditService auditService) {
        this.certificateTypeService = certificateTypeService;
        this.auditService = auditService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String typeCode,
                       @RequestParam(required = false) String typeName,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(defaultValue = "displayOrder") String sortBy,
                       @RequestParam(defaultValue = "ASC") String sortOrder,
                       Principal principal,
                       Model model) {
        CertificateTypeSearchRequest request = CertificateTypeSearchRequest.builder()
            .typeCode(typeCode)
            .typeName(typeName)
            .page(page)
            .size(size)
            .sortBy(sortBy)
            .sortOrder(sortOrder)
            .build();
        populateListModel(model, certificateTypeService.searchCertificateTypes(request));
        model.addAttribute("search", request);
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed certificate types");
        return "admin-certificate-types";
    }

    @GetMapping("/new")
    public String createForm(Principal principal, Model model) {
        if (!model.containsAttribute("certificateTypeForm")) {
            model.addAttribute("certificateTypeForm", CertificateTypeForm.builder().active(true).build());
        }
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed certificate type create form");
        return "admin-certificate-type-form";
    }

    @GetMapping("/create")
    public String createAlias(Principal principal, Model model) {
        return createForm(principal, model);
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("certificateTypeForm") CertificateTypeForm form,
                       BindingResult bindingResult,
                       Principal principal,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin-certificate-type-form";
        }
        try {
            certificateTypeService.saveCertificateType(form, resolveActor(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Certificate type saved successfully.");
            return "redirect:/admin/certificate-types";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("certificateType", ex.getMessage());
            return "admin-certificate-type-form";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("certificateType", certificateTypeService.getCertificateType(id));
        auditService.logAuditEvent(id, AuditActions.VIEW, resolveActor(principal), "Viewed certificate type details");
        return "admin-certificate-type-view";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Principal principal, Model model) {
        if (!model.containsAttribute("certificateTypeForm")) {
            model.addAttribute("certificateTypeForm", toForm(certificateTypeService.getCertificateType(id)));
        }
        model.addAttribute("certificateType", certificateTypeService.getCertificateType(id));
        auditService.logAuditEvent(id, AuditActions.VIEW, resolveActor(principal), "Viewed certificate type edit form");
        return "admin-certificate-type-form";
    }

    @PostMapping("/{id}/activate")
    public String activate(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        certificateTypeService.activateCertificateType(id, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Certificate type activated successfully.");
        return "redirect:/admin/certificate-types/" + id;
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        certificateTypeService.deactivateCertificateType(id, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Certificate type deactivated successfully.");
        return "redirect:/admin/certificate-types/" + id;
    }

    private void populateListModel(Model model, Page<?> page) {
        model.addAttribute("certificateTypePage", page);
        model.addAttribute("certificateTypes", page.getContent());
        model.addAttribute("page", page.getNumber());
        model.addAttribute("size", page.getSize());
        model.addAttribute("hasPreviousPage", page.hasPrevious());
        model.addAttribute("hasNextPage", page.hasNext());
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalElements", page.getTotalElements());
    }

    private CertificateTypeForm toForm(com.crm.certificate.admin.dto.CertificateTypeView view) {
        return CertificateTypeForm.builder()
            .id(view.id())
            .typeCode(view.typeCode())
            .typeName(view.typeName())
            .description(view.description())
            .layoutKey(view.layoutKey())
            .defaultTemplateCode(view.defaultTemplateCode())
            .defaultWatermarkState(view.defaultWatermarkState())
            .active(view.active())
            .displayOrder(view.displayOrder())
            .notes(view.notes())
            .build();
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }
}

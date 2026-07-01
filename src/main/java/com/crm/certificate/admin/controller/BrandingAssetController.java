package com.crm.certificate.admin.controller;

import com.crm.certificate.admin.dto.BrandingAssetForm;
import com.crm.certificate.admin.dto.BrandingAssetPreview;
import com.crm.certificate.admin.service.BrandingAssetService;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import jakarta.validation.Valid;
import java.security.Principal;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/branding-assets")
public class BrandingAssetController {

    private final BrandingAssetService brandingAssetService;
    private final AuditService auditService;

    public BrandingAssetController(BrandingAssetService brandingAssetService, AuditService auditService) {
        this.brandingAssetService = brandingAssetService;
        this.auditService = auditService;
    }

    @GetMapping
    public String view(Model model, Principal principal) {
        model.addAttribute("brandingAssetForm", BrandingAssetForm.builder().active(true).displayOrder(1).build());
        model.addAttribute("brandingAssets", brandingAssetService.findAll());
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed branding assets");
        return "admin-branding-assets";
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String save(
        @Valid @ModelAttribute("brandingAssetForm") BrandingAssetForm form,
        BindingResult bindingResult,
        Principal principal,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (form.getFile() == null || form.getFile().isEmpty()) {
            bindingResult.rejectValue("file", "file.required", "File is required");
        } else {
            validateFile(form, bindingResult);
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("brandingAssets", brandingAssetService.findAll());
            return "admin-branding-assets";
        }
        brandingAssetService.save(form, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Branding asset saved successfully.");
        return "redirect:/admin/branding-assets";
    }

    @PostMapping("/{id}/activate")
    public String activate(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        brandingAssetService.activate(id, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Branding asset activated successfully.");
        return "redirect:/admin/branding-assets";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        brandingAssetService.deactivate(id, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Branding asset deactivated successfully.");
        return "redirect:/admin/branding-assets";
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<byte[]> preview(@PathVariable Long id, Principal principal) {
        BrandingAssetPreview preview = brandingAssetService.preview(id, resolveActor(principal));
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(preview.contentType()))
            .body(preview.content());
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }

    private void validateFile(BrandingAssetForm form, BindingResult bindingResult) {
        if (form.getFile().getSize() > 5L * 1024 * 1024) {
            bindingResult.rejectValue("file", "file.size", "File must be 5 MB or smaller");
        }
        String contentType = form.getFile().getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            bindingResult.rejectValue("file", "file.type", "Only image files are allowed");
        }
    }
}

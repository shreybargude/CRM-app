package com.crm.certificate.admin.controller;

import com.crm.certificate.admin.dto.OrganizationProfileForm;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import jakarta.validation.Valid;
import java.security.Principal;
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
@RequestMapping("/admin/organization-profile")
public class OrganizationProfileController {

    private final OrganizationProfileService organizationProfileService;
    private final AuditService auditService;

    public OrganizationProfileController(OrganizationProfileService organizationProfileService, AuditService auditService) {
        this.organizationProfileService = organizationProfileService;
        this.auditService = auditService;
    }

    @GetMapping
    public String view(Principal principal, Model model) {
        OrganizationProfileForm form = organizationProfileService.getCurrentProfileView()
            .map(this::toForm)
            .orElseGet(this::emptyForm);
        model.addAttribute("organizationProfileForm", form);
        model.addAttribute("organizationProfileView", organizationProfileService.getCurrentProfileView().orElse(null));
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(principal), "Viewed organization profile");
        return "admin-organization-profile";
    }

    @PostMapping
    public String save(
        @Valid @ModelAttribute("organizationProfileForm") OrganizationProfileForm form,
        BindingResult bindingResult,
        Principal principal,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("organizationProfileView", organizationProfileService.getCurrentProfileView().orElse(null));
            return "admin-organization-profile";
        }

        organizationProfileService.saveProfile(form, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Organization profile saved successfully.");
        return "redirect:/admin/organization-profile";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        organizationProfileService.deactivateProfile(id, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Organization profile deactivated successfully.");
        return "redirect:/admin/organization-profile";
    }

    private OrganizationProfileForm emptyForm() {
        return OrganizationProfileForm.builder().active(true).build();
    }

    private OrganizationProfileForm toForm(com.crm.certificate.admin.dto.OrganizationProfileView view) {
        return OrganizationProfileForm.builder()
            .id(view.id())
            .laboratoryName(view.laboratoryName())
            .addressLine1(view.addressLine1())
            .addressLine2(view.addressLine2())
            .city(view.city())
            .state(view.state())
            .postalCode(view.postalCode())
            .country(view.country())
            .phone(view.phone())
            .email(view.email())
            .website(view.website())
            .accreditationSummary(view.accreditationSummary())
            .active(view.active())
            .build();
    }

    private String resolveActor(Principal principal) {
        return principal == null ? AuditActions.SYSTEM_ACTOR : principal.getName();
    }
}

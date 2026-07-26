package com.crm.certificate.manual.controller;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificatePdfArtifact;
import com.crm.certificate.manual.model.ManualCertificateDraft;
import com.crm.certificate.manual.model.ManualCertificateReviewModel;
import com.crm.certificate.manual.service.ManualCertificateDraftService;
import com.crm.certificate.manual.service.ManualCertificatePdfService;
import com.crm.certificate.manual.service.ManualCertificateReviewService;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/certificates/manual")
public class ManualCertificateController {

    private final ManualCertificateDraftService draftService;
    private final ManualCertificateReviewService reviewService;
    private final ManualCertificatePdfService pdfService;

    public ManualCertificateController(
        ManualCertificateDraftService draftService,
        ManualCertificateReviewService reviewService,
        ManualCertificatePdfService pdfService
    ) {
        this.draftService = draftService;
        this.reviewService = reviewService;
        this.pdfService = pdfService;
    }

    @GetMapping
    public String workspace(@ModelAttribute("manualCertificateForm") ManualCertificateForm form, Model model) {
        if (!form.hasIdentityValues()) {
            form = reviewService.createDefaultForm();
        }
        populateWorkspaceModel(model, form, null);
        return "certificates/manual";
    }

    @GetMapping("/{draftId}")
    public String openDraft(@PathVariable String draftId, Model model, RedirectAttributes redirectAttributes) {
        ManualCertificateDraft draft = draftService.findDraft(draftId).orElse(null);
        if (draft == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Draft not found.");
            return "redirect:/certificates/manual";
        }
        populateWorkspaceModel(model, draft.form(), null);
        model.addAttribute("selectedDraftId", draftId);
        return "certificates/manual";
    }

    @PostMapping("/drafts")
    public String saveDraft(
        @ModelAttribute("manualCertificateForm") ManualCertificateForm form,
        Principal principal,
        RedirectAttributes redirectAttributes
    ) {
        ManualCertificateDraft draft = draftService.saveDraft(form, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Draft saved.");
        return "redirect:/certificates/manual/" + draft.draftId();
    }

    @PostMapping("/drafts/{draftId}")
    public String updateDraft(
        @PathVariable String draftId,
        @ModelAttribute("manualCertificateForm") ManualCertificateForm form,
        Principal principal,
        RedirectAttributes redirectAttributes
    ) {
        draftService.updateDraft(draftId, form, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Draft updated.");
        return "redirect:/certificates/manual/" + draftId;
    }

    @PostMapping("/drafts/{draftId}/delete")
    public String deleteDraft(
        @PathVariable String draftId,
        Principal principal,
        RedirectAttributes redirectAttributes
    ) {
        draftService.deleteDraft(draftId, resolveActor(principal));
        redirectAttributes.addFlashAttribute("successMessage", "Draft deleted.");
        return "redirect:/certificates/manual";
    }

    @PostMapping("/review")
    public String review(
        @ModelAttribute("manualCertificateForm") ManualCertificateForm form,
        Principal principal,
        Model model
    ) {
        ManualCertificateReviewModel reviewModel = reviewService.review(form, resolveActor(principal));
        populateWorkspaceModel(model, reviewModel.form(), reviewModel);
        return "certificates/manual";
    }

    @PostMapping("/drafts/{draftId}/review")
    public String reviewDraft(
        @PathVariable String draftId,
        Principal principal,
        Model model,
        RedirectAttributes redirectAttributes
    ) {
        ManualCertificateDraft draft = draftService.findDraft(draftId).orElse(null);
        if (draft == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Draft not found.");
            return "redirect:/certificates/manual";
        }
        ManualCertificateReviewModel reviewModel = reviewService.review(draft.form(), resolveActor(principal));
        populateWorkspaceModel(model, reviewModel.form(), reviewModel);
        model.addAttribute("selectedDraftId", draftId);
        return "certificates/manual";
    }

    @PostMapping("/preview")
    public ResponseEntity<byte[]> preview(
        @ModelAttribute("manualCertificateForm") ManualCertificateForm form,
        Principal principal
    ) {
        ManualCertificatePdfArtifact artifact = pdfService.preview(form, resolveActor(principal));
        return buildPdfResponse(artifact, false);
    }

    @PostMapping("/generate")
    public ResponseEntity<byte[]> generate(
        @ModelAttribute("manualCertificateForm") ManualCertificateForm form,
        Principal principal
    ) {
        ManualCertificatePdfArtifact artifact = pdfService.generate(form, resolveActor(principal));
        return buildPdfResponse(artifact, true);
    }

    @ModelAttribute("manualCertificateForm")
    public ManualCertificateForm manualCertificateForm() {
        return reviewService.createDefaultForm();
    }

    @ModelAttribute("drafts")
    public List<ManualCertificateDraft> drafts() {
        return draftService.listDrafts();
    }

    private void populateWorkspaceModel(Model model, ManualCertificateForm form, ManualCertificateReviewModel reviewModel) {
        model.addAttribute("manualCertificateForm", form);
        model.addAttribute("drafts", draftService.listDrafts());
        model.addAttribute("reviewModel", reviewModel);
        model.addAttribute("activeSection", "manual-workspace");
    }

    private ResponseEntity<byte[]> buildPdfResponse(ManualCertificatePdfArtifact artifact, boolean attachment) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentLength(artifact.pdfBytes().length);
        headers.setContentDisposition((attachment ? ContentDisposition.attachment() : ContentDisposition.inline())
            .filename(artifact.fileName(), StandardCharsets.UTF_8)
            .build());
        headers.add("X-Manual-Pdf-Version", String.valueOf(artifact.fileVersion()));
        headers.add("X-Manual-Certificate-Id", artifact.certificateId() == null ? "" : artifact.certificateId().toString());
        return ResponseEntity.ok()
            .headers(headers)
            .body(artifact.pdfBytes());
    }

    private String resolveActor(Principal principal) {
        return principal == null ? "system" : principal.getName();
    }
}

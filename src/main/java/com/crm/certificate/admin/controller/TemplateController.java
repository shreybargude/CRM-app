package com.crm.certificate.admin.controller;

import com.crm.certificate.admin.dto.TemplateForm;
import com.crm.certificate.admin.dto.TemplateHistoryView;
import com.crm.certificate.admin.service.TemplateService;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/templates")
public class TemplateController {
    private final TemplateService templateService; private final AuditService auditService;
    public TemplateController(TemplateService templateService, AuditService auditService) { this.templateService = templateService; this.auditService = auditService; }
    @GetMapping public String list(@RequestParam(required=false) String templateCode,@RequestParam(required=false) String templateName,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(defaultValue="templateCode") String sortBy,@RequestParam(defaultValue="ASC") String sortOrder, Principal p, Model m){ m.addAttribute("pageData", templateService.searchTemplates(templateCode,templateName,page,size,sortBy,sortOrder)); m.addAttribute("search", TemplateForm.builder().build()); auditService.logAuditEvent(null, AuditActions.VIEW, actor(p), "Viewed templates"); return "admin-templates"; }
    @GetMapping("/new") public String create(Model m, Principal p){ if(!m.containsAttribute("templateForm")) m.addAttribute("templateForm", TemplateForm.builder().active(true).previewAvailable(true).build()); auditService.logAuditEvent(null, AuditActions.VIEW, actor(p), "Viewed template create form"); return "admin-template-form"; }
    @GetMapping("/{id}") public String view(@PathVariable Long id, Model m, Principal p){ m.addAttribute("template", templateService.getTemplate(id)); auditService.logAuditEvent(id, AuditActions.VIEW, actor(p), "Viewed template details"); return "admin-template-view"; }
    @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model m, Principal p){ m.addAttribute("templateForm", toForm(templateService.getTemplate(id))); m.addAttribute("template", templateService.getTemplate(id)); auditService.logAuditEvent(id, AuditActions.VIEW, actor(p), "Viewed template edit form"); return "admin-template-form"; }
    @PostMapping public String save(@Valid @ModelAttribute("templateForm") TemplateForm form, BindingResult br, Principal p, Model m, RedirectAttributes ra){ if(br.hasErrors()) return "admin-template-form"; try{ templateService.saveTemplate(form, actor(p)); ra.addFlashAttribute("successMessage","Template saved successfully."); return "redirect:/admin/templates"; } catch(IllegalArgumentException ex){ br.reject("template", ex.getMessage()); return "admin-template-form"; } }
    @PostMapping("/{id}/activate") public String activate(@PathVariable Long id, Principal p, RedirectAttributes ra){ templateService.activate(id, actor(p)); ra.addFlashAttribute("successMessage","Template activated successfully."); return "redirect:/admin/templates/"+id; }
    @PostMapping("/{id}/deactivate") public String deactivate(@PathVariable Long id, Principal p, RedirectAttributes ra){ templateService.deactivate(id, actor(p)); ra.addFlashAttribute("successMessage","Template deactivated successfully."); return "redirect:/admin/templates/"+id; }
    @GetMapping("/{id}/preview") public String preview(@PathVariable Long id, Principal p, Model m){ m.addAttribute("template", templateService.preview(id, actor(p))); return "admin-template-preview"; }
    @GetMapping("/{id}/history") public String history(@PathVariable Long id, Principal p, Model m){ m.addAttribute("templateHistory", templateService.getTemplateHistory(id)); m.addAttribute("template", templateService.getTemplate(id)); auditService.logAuditEvent(id, AuditActions.VIEW, actor(p), "Viewed template history"); return "admin-template-history"; }
    @GetMapping("/history/{historyId}") public String historyEntry(@PathVariable Long historyId, Principal p, Model m){ TemplateHistoryView history = templateService.getTemplateHistoryEntry(historyId); m.addAttribute("history", history); auditService.logAuditEvent(history.templateId(), AuditActions.VIEW, actor(p), "Viewed template version history entry"); return "admin-template-history-view"; }
    @PostMapping("/{id}/upload") public String upload(@PathVariable Long id, @ModelAttribute("templateForm") TemplateForm form, Principal p, RedirectAttributes ra){ templateService.uploadTemplate(id, form, actor(p)); ra.addFlashAttribute("successMessage","JRXML uploaded successfully."); return "redirect:/admin/templates/"+id; }
    private String actor(Principal p){ return p == null ? AuditActions.SYSTEM_ACTOR : p.getName(); }
    private TemplateForm toForm(com.crm.certificate.admin.dto.TemplateView v){ return TemplateForm.builder().id(v.id()).templateCode(v.templateCode()).templateName(v.templateName()).certificateType(v.certificateType()).version(v.version()).effectiveDate(v.effectiveDate()).published(v.published()).active(v.active()).previewAvailable(v.previewAvailable()).notes(v.notes()).build(); }
}

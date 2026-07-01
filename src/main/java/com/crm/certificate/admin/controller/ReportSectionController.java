package com.crm.certificate.admin.controller;
import com.crm.certificate.admin.dto.*; import com.crm.certificate.admin.service.*; import com.crm.certificate.service.*; import jakarta.validation.Valid; import java.security.Principal; import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.validation.BindingResult; import org.springframework.web.bind.annotation.*;
@Controller @RequestMapping("/admin/report-sections")
public class ReportSectionController { private final ReportSectionDefinitionService service; private final AuditService audit; public ReportSectionController(ReportSectionDefinitionService service, AuditService audit){this.service=service;this.audit=audit;}
 @GetMapping public String list(Model m, Principal p){m.addAttribute("sections", service.search(0,20)); audit.logAuditEvent(null,AuditActions.VIEW,actor(p),"Viewed report sections"); return "admin-report-sections";}
 @GetMapping("/new") public String create(Model m){m.addAttribute("sectionForm", ReportSectionForm.builder().enabled(true).visible(true).active(true).build()); return "admin-report-section-form";}
 @PostMapping public String save(@Valid @ModelAttribute("sectionForm") ReportSectionForm f, BindingResult br, Principal p){ if(br.hasErrors()) return "admin-report-section-form"; service.save(f,actor(p)); return "redirect:/admin/report-sections";}
 @GetMapping("/{id}") public String view(@PathVariable Long id, Model m, Principal p){m.addAttribute("section", service.get(id)); audit.logAuditEvent(id,AuditActions.VIEW,actor(p),"Viewed report section"); return "admin-report-section-view";}
 @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model m){m.addAttribute("sectionForm", service.get(id)); return "admin-report-section-form";}
 @PostMapping("/{id}/activate") public String activate(@PathVariable Long id, Principal p){service.activate(id,actor(p)); return "redirect:/admin/report-sections/"+id;}
 @PostMapping("/{id}/deactivate") public String deactivate(@PathVariable Long id, Principal p){service.deactivate(id,actor(p)); return "redirect:/admin/report-sections/"+id;}
 @PostMapping("/{id}/reorder") public String reorder(@PathVariable Long id,@RequestParam Integer displayOrder, Principal p){service.reorder(id,displayOrder,actor(p)); return "redirect:/admin/report-sections/"+id;}
 private String actor(Principal p){ return p==null?AuditActions.SYSTEM_ACTOR:p.getName();}}

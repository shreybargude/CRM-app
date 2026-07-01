package com.crm.certificate.admin.controller;
import com.crm.certificate.admin.dto.*; import com.crm.certificate.admin.service.*; import com.crm.certificate.service.*; import jakarta.validation.Valid; import java.security.Principal; import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.validation.BindingResult; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin/standards")
public class StandardsController { private final StandardReferenceService service; private final AuditService audit; public StandardsController(StandardReferenceService service, AuditService audit){this.service=service;this.audit=audit;}
 @GetMapping public String list(Model m, Principal p){m.addAttribute("standards", service.search(null,null,0,20,"displayOrder","ASC")); audit.logAuditEvent(null,AuditActions.VIEW,actor(p),"Viewed standards"); return "admin-standards";}
 @GetMapping("/new") public String create(Model m){m.addAttribute("standardForm", StandardReferenceForm.builder().active(true).build()); return "admin-standard-form";}
 @PostMapping public String save(@Valid @ModelAttribute("standardForm") StandardReferenceForm f, BindingResult br, Principal p, RedirectAttributes ra){ if(br.hasErrors()) return "admin-standard-form"; service.save(f,actor(p)); ra.addFlashAttribute("successMessage","Standard saved successfully."); return "redirect:/admin/standards";}
 @GetMapping("/{id}") public String view(@PathVariable Long id, Model m, Principal p){m.addAttribute("standard", service.get(id)); audit.logAuditEvent(id,AuditActions.VIEW,actor(p),"Viewed standard"); return "admin-standard-view";}
 @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model m){m.addAttribute("standardForm", service.get(id)); return "admin-standard-form";}
 @PostMapping("/{id}/activate") public String activate(@PathVariable Long id, Principal p){service.activate(id,actor(p)); return "redirect:/admin/standards/"+id;}
 @PostMapping("/{id}/deactivate") public String deactivate(@PathVariable Long id, Principal p){service.deactivate(id,actor(p)); return "redirect:/admin/standards/"+id;}
 private String actor(Principal p){ return p==null?AuditActions.SYSTEM_ACTOR:p.getName();}}

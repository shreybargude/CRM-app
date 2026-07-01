package com.crm.certificate.admin.controller;
import com.crm.certificate.admin.dto.*; import com.crm.certificate.admin.service.*; import com.crm.certificate.service.*; import jakarta.validation.Valid; import java.security.Principal; import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.validation.BindingResult; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin/signatories")
public class SignatoryController { private final SignatoryProfileService service; private final AuditService audit; public SignatoryController(SignatoryProfileService service, AuditService audit){this.service=service;this.audit=audit;}
 @GetMapping public String list(Model m, Principal p){m.addAttribute("signatories", service.search(null,0,20)); audit.logAuditEvent(null,AuditActions.VIEW,actor(p),"Viewed signatories"); return "admin-signatories";}
 @GetMapping("/new") public String create(Model m){m.addAttribute("signatoryForm", SignatoryProfileForm.builder().active(true).build()); return "admin-signatory-form";}
 @PostMapping public String save(@Valid @ModelAttribute("signatoryForm") SignatoryProfileForm f, BindingResult br, Principal p, RedirectAttributes ra){ if(br.hasErrors()) return "admin-signatory-form"; service.save(f,actor(p)); ra.addFlashAttribute("successMessage","Signatory saved successfully."); return "redirect:/admin/signatories";}
 @GetMapping("/{id}") public String view(@PathVariable Long id, Model m, Principal p){m.addAttribute("signatory", service.get(id)); audit.logAuditEvent(id,AuditActions.VIEW,actor(p),"Viewed signatory"); return "admin-signatory-view";}
 @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model m){m.addAttribute("signatoryForm", service.get(id)); return "admin-signatory-form";}
 @PostMapping("/{id}/activate") public String activate(@PathVariable Long id, Principal p){service.activate(id,actor(p)); return "redirect:/admin/signatories/"+id;}
 @PostMapping("/{id}/deactivate") public String deactivate(@PathVariable Long id, Principal p){service.deactivate(id,actor(p)); return "redirect:/admin/signatories/"+id;}
 @PostMapping("/{id}/upload") public String upload(@PathVariable Long id, @ModelAttribute("signatoryForm") SignatoryProfileForm form, Principal p){service.uploadSignature(id, form, actor(p)); return "redirect:/admin/signatories/"+id;}
 private String actor(Principal p){ return p==null?AuditActions.SYSTEM_ACTOR:p.getName();}}

package com.crm.certificate.admin.controller;
import com.crm.certificate.admin.dto.*; import com.crm.certificate.admin.service.*; import com.crm.certificate.service.*; import jakarta.validation.Valid; import java.security.Principal; import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.validation.BindingResult; import org.springframework.web.bind.annotation.*;
@Controller @RequestMapping("/admin/watermarks")
public class WatermarkController { private final WatermarkProfileService service; private final AuditService audit; public WatermarkController(WatermarkProfileService service, AuditService audit){this.service=service;this.audit=audit;}
 @GetMapping public String list(Model m, Principal p){m.addAttribute("watermarks", service.search(0,20)); audit.logAuditEvent(null,AuditActions.VIEW,actor(p),"Viewed watermarks"); return "admin-watermarks";}
 @GetMapping("/new") public String create(Model m){m.addAttribute("watermarkForm", WatermarkProfileForm.builder().active(true).build()); return "admin-watermark-form";}
 @PostMapping public String save(@Valid @ModelAttribute("watermarkForm") WatermarkProfileForm f, BindingResult br, Principal p){ if(br.hasErrors()) return "admin-watermark-form"; service.save(f,actor(p)); return "redirect:/admin/watermarks";}
 @GetMapping("/{id}") public String view(@PathVariable Long id, Model m, Principal p){m.addAttribute("watermark", service.get(id)); audit.logAuditEvent(id,AuditActions.VIEW,actor(p),"Viewed watermark"); return "admin-watermark-view";}
 @GetMapping("/{id}/edit") public String edit(@PathVariable Long id, Model m){m.addAttribute("watermarkForm", service.get(id)); return "admin-watermark-form";}
 @PostMapping("/{id}/activate") public String activate(@PathVariable Long id, Principal p){service.activate(id,actor(p)); return "redirect:/admin/watermarks/"+id;}
 @PostMapping("/{id}/deactivate") public String deactivate(@PathVariable Long id, Principal p){service.deactivate(id,actor(p)); return "redirect:/admin/watermarks/"+id;}
 @GetMapping("/{id}/preview") public String preview(@PathVariable Long id, Principal p, Model m){m.addAttribute("watermark", service.preview(id,actor(p))); return "admin-watermark-view";}
 private String actor(Principal p){ return p==null?AuditActions.SYSTEM_ACTOR:p.getName();}}

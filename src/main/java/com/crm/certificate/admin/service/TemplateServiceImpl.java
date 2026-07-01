package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.TemplateForm;
import com.crm.certificate.admin.dto.TemplateView;
import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.exception.TemplateNotFoundException;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import com.crm.certificate.admin.repository.TemplateSpecifications;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.exception.StorageException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class TemplateServiceImpl implements TemplateService {
    private final CertificateTemplateRepository templateRepository;
    private final CertificateRepository certificateRepository;
    private final AuditService auditService;
    public TemplateServiceImpl(CertificateTemplateRepository templateRepository, CertificateRepository certificateRepository, AuditService auditService) {
        this.templateRepository = templateRepository; this.certificateRepository = certificateRepository; this.auditService = auditService;
    }
    @Override @Transactional(readOnly = true)
    public Page<TemplateView> searchTemplates(String code, String name, int page, int size, String sortBy, String sortOrder) {
        Sort.Direction dir = "DESC".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = switch (StringUtils.hasText(sortBy) ? sortBy.trim().toLowerCase(Locale.ROOT) : "templatecode") {
            case "templatename" -> Sort.by(dir, "templateName");
            case "version" -> Sort.by(dir, "version");
            case "updatedat" -> Sort.by(dir, "updatedAt");
            default -> Sort.by(dir, "templateCode").and(Sort.by(Sort.Order.desc("version")));
        };
        return templateRepository.findAll(TemplateSpecifications.byCodeOrName(code, name), PageRequest.of(Math.max(page,0), Math.max(size,1), sort)).map(this::toView);
    }
    @Override @Transactional(readOnly = true)
    public TemplateView getTemplate(Long id) { return toView(templateRepository.findById(id).orElseThrow(() -> new TemplateNotFoundException(id))); }
    @Override
    public TemplateView saveTemplate(TemplateForm form, String actor) {
        if (form.getId() == null && templateRepository.findByTemplateCode(form.getTemplateCode()).isPresent()) throw new IllegalArgumentException("Template code must be unique.");
        if (form.getId() == null && form.getPublished() != null && form.getPublished() && templateRepository.findByTemplateCode(form.getTemplateCode()).filter(CertificateTemplate::getActive).isPresent()) throw new IllegalArgumentException("Duplicate active version not allowed.");
        CertificateTemplate template = form.getId() == null ? new CertificateTemplate() : templateRepository.findById(form.getId()).orElseGet(CertificateTemplate::new);
        boolean create = template.getId() == null;
        template.setTemplateCode(form.getTemplateCode().trim().toUpperCase(Locale.ROOT));
        template.setTemplateName(form.getTemplateName().trim());
        if (template.getJrxml() == null && form.getJrxmlFile() != null && !form.getJrxmlFile().isEmpty()) {
            template.setJrxml(readJrxml(form.getJrxmlFile()));
        }
        template.setVersion(form.getVersion());
        template.setEffectiveDate(form.getEffectiveDate());
        template.setPublished(Boolean.TRUE.equals(form.getPublished()));
        template.setActive(Boolean.TRUE.equals(form.getActive()));
        template.setPreviewAvailable(Boolean.TRUE.equals(form.getPreviewAvailable()));
        template.setCreatedBy(create ? actor : template.getCreatedBy());
        template.setUpdatedBy(actor);
        CertificateTemplate saved = templateRepository.save(template);
        auditService.logAuditEvent(null, create ? AuditActions.CREATE : AuditActions.UPDATE, actor, (create ? "Created" : "Updated") + " template " + saved.getTemplateCode());
        return toView(saved);
    }

    @Override
    public TemplateView uploadTemplate(Long id, TemplateForm form, String actor) {
        CertificateTemplate template = templateRepository.findById(id).orElseThrow(() -> new TemplateNotFoundException(id));
        template.setJrxml(readJrxml(form.getJrxmlFile()));
        template.setPreviewAvailable(true);
        template.setUpdatedBy(actor);
        CertificateTemplate saved = templateRepository.save(template);
        auditService.logAuditEvent(null, AuditActions.UPLOAD, actor, "Uploaded JRXML for template " + saved.getTemplateCode());
        return toView(saved);
    }
    @Override
    public TemplateView activate(Long id, String actor) {
        CertificateTemplate t = templateRepository.findById(id).orElseThrow(() -> new TemplateNotFoundException(id));
        t.setActive(true); t.setPublished(true); t.setUpdatedBy(actor);
        CertificateTemplate saved = templateRepository.save(t);
        auditService.logAuditEvent(null, AuditActions.ACTIVATE, actor, "Activated template " + saved.getTemplateCode());
        return toView(saved);
    }
    @Override
    public TemplateView deactivate(Long id, String actor) {
        CertificateTemplate t = templateRepository.findById(id).orElseThrow(() -> new TemplateNotFoundException(id));
        t.setActive(false); t.setUpdatedBy(actor);
        CertificateTemplate saved = templateRepository.save(t);
        auditService.logAuditEvent(null, AuditActions.DEACTIVATE, actor, "Deactivated template " + saved.getTemplateCode());
        return toView(saved);
    }
    @Override
    public TemplateView preview(Long id, String actor) {
        CertificateTemplate t = templateRepository.findById(id).orElseThrow(() -> new TemplateNotFoundException(id));
        auditService.logAuditEvent(null, AuditActions.VIEW, actor, "Previewed template " + t.getTemplateCode());
        return toView(t);
    }
    private TemplateView toView(CertificateTemplate t) {
        boolean inUse = certificateRepository.findByCertificateTemplate_IdAndIsActiveTrue(t.getId()).size() > 0;
        return TemplateView.builder().id(t.getId()).templateCode(t.getTemplateCode()).templateName(t.getTemplateName()).certificateType(t.getTemplateCode()).version(t.getVersion()).effectiveDate(t.getEffectiveDate()).published(Boolean.TRUE.equals(t.getPublished())).active(Boolean.TRUE.equals(t.getActive())).previewAvailable(Boolean.TRUE.equals(t.getPreviewAvailable())).description(null).notes(t.getNotes()).createdAt(t.getCreatedAt()).createdBy(t.getCreatedBy()).updatedAt(t.getUpdatedAt()).updatedBy(t.getUpdatedBy()).inUse(inUse).build();
    }

    private String readJrxml(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("JRXML file is required.");
            }
            String jrxml = new String(file.getBytes(), StandardCharsets.UTF_8);
            if (!jrxml.contains("<jasperReport")) {
                throw new IllegalArgumentException("Invalid JRXML content.");
            }
            return jrxml;
        } catch (IOException ex) {
            throw new StorageException("Unable to read JRXML file", ex);
        }
    }
}

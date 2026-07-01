package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.CertificateTypeForm;
import com.crm.certificate.admin.dto.CertificateTypeSearchRequest;
import com.crm.certificate.admin.dto.CertificateTypeView;
import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.CertificateTypeSpecifications;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class CertificateTypeServiceImpl implements CertificateTypeService {

    private final CertificateTypeRepository repository;
    private final AuditService auditService;

    public CertificateTypeServiceImpl(CertificateTypeRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CertificateTypeView> searchCertificateTypes(CertificateTypeSearchRequest request) {
        CertificateTypeSearchRequest criteria = request == null ? new CertificateTypeSearchRequest() : request;
        Pageable pageable = PageRequest.of(Math.max(criteria.getPage(), 0), Math.max(criteria.getSize(), 1), buildSort(criteria));
        return repository.findAll(CertificateTypeSpecifications.bySearchRequest(criteria), pageable).map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public CertificateTypeView getCertificateType(Long id) {
        return toView(repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Certificate type not found: " + id)));
    }

    @Override
    public CertificateTypeView saveCertificateType(CertificateTypeForm form, String actor) {
        validateUniqueFields(form);
        CertificateTypeEntity entity = form.getId() == null ? new CertificateTypeEntity() : repository.findById(form.getId()).orElseGet(CertificateTypeEntity::new);
        boolean creating = entity.getId() == null;
        if (!creating && !Boolean.TRUE.equals(entity.getActive()) && Boolean.TRUE.equals(form.getActive())) {
            throw new IllegalArgumentException("Inactive certificate type cannot be reactivated from this workflow.");
        }
        applyForm(entity, form, actor);
        CertificateTypeEntity saved = repository.save(entity);
        auditService.logAuditEvent(null, creating ? AuditActions.CREATE : AuditActions.UPDATE, resolveActor(actor),
            (creating ? "Created" : "Updated") + " certificate type " + saved.getTypeCode());
        return toView(saved);
    }

    @Override
    public CertificateTypeView activateCertificateType(Long id, String actor) {
        CertificateTypeEntity entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Certificate type not found: " + id));
        entity.setActive(true);
        entity.setUpdatedBy(resolveActor(actor));
        CertificateTypeEntity saved = repository.save(entity);
        auditService.logAuditEvent(null, AuditActions.ACTIVATE, resolveActor(actor), "Activated certificate type " + saved.getTypeCode());
        return toView(saved);
    }

    @Override
    public CertificateTypeView deactivateCertificateType(Long id, String actor) {
        CertificateTypeEntity entity = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Certificate type not found: " + id));
        entity.setActive(false);
        entity.setUpdatedBy(resolveActor(actor));
        CertificateTypeEntity saved = repository.save(entity);
        auditService.logAuditEvent(null, AuditActions.DEACTIVATE, resolveActor(actor), "Deactivated certificate type " + saved.getTypeCode());
        return toView(saved);
    }

    private void validateUniqueFields(CertificateTypeForm form) {
        Long id = form.getId();
        boolean codeExists = StringUtils.hasText(form.getTypeCode())
            && (id == null ? repository.existsByTypeCodeIgnoreCase(form.getTypeCode()) : repository.existsByTypeCodeIgnoreCaseAndIdNot(form.getTypeCode(), id));
        if (codeExists) {
            throw new IllegalArgumentException("Certificate type code must be unique.");
        }
        boolean orderExists = form.getDisplayOrder() != null
            && (id == null ? repository.existsByDisplayOrder(form.getDisplayOrder()) : repository.existsByDisplayOrderAndIdNot(form.getDisplayOrder(), id));
        if (orderExists) {
            throw new IllegalArgumentException("Display order must be unique.");
        }
    }

    private void applyForm(CertificateTypeEntity entity, CertificateTypeForm form, String actor) {
        entity.setTypeCode(normalize(form.getTypeCode()));
        entity.setTypeName(form.getTypeName().trim());
        entity.setDescription(form.getDescription());
        entity.setLayoutKey(form.getLayoutKey());
        entity.setDefaultTemplateCode(form.getDefaultTemplateCode());
        entity.setDefaultWatermarkState(form.getDefaultWatermarkState());
        entity.setActive(Boolean.TRUE.equals(form.getActive()));
        entity.setDisplayOrder(form.getDisplayOrder());
        entity.setNotes(form.getNotes());
        entity.setCreatedBy(entity.getId() == null ? resolveActor(actor) : entity.getCreatedBy());
        entity.setUpdatedBy(resolveActor(actor));
    }

    private CertificateTypeView toView(CertificateTypeEntity entity) {
        return CertificateTypeView.builder()
            .id(entity.getId())
            .typeCode(entity.getTypeCode())
            .typeName(entity.getTypeName())
            .description(entity.getDescription())
            .layoutKey(entity.getLayoutKey())
            .defaultTemplateCode(entity.getDefaultTemplateCode())
            .defaultWatermarkState(entity.getDefaultWatermarkState())
            .active(Boolean.TRUE.equals(entity.getActive()))
            .displayOrder(entity.getDisplayOrder())
            .notes(entity.getNotes())
            .createdAt(entity.getCreatedAt())
            .createdBy(entity.getCreatedBy())
            .updatedAt(entity.getUpdatedAt())
            .updatedBy(entity.getUpdatedBy())
            .build();
    }

    private Sort buildSort(CertificateTypeSearchRequest request) {
        String sortBy = StringUtils.hasText(request.getSortBy()) ? request.getSortBy().trim().toLowerCase(Locale.ROOT) : "displayorder";
        String sortOrder = StringUtils.hasText(request.getSortOrder()) ? request.getSortOrder().trim().toUpperCase(Locale.ROOT) : "ASC";
        Sort.Direction direction = "DESC".equals(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return switch (sortBy) {
            case "typecode" -> Sort.by(direction, "typeCode");
            case "typename" -> Sort.by(direction, "typeName");
            case "active" -> Sort.by(direction, "active");
            default -> Sort.by(direction, "displayOrder").and(Sort.by(Sort.Order.asc("typeCode")));
        };
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase(Locale.ROOT) : value;
    }

    private String resolveActor(String actor) {
        return StringUtils.hasText(actor) ? actor : AuditActions.SYSTEM_ACTOR;
    }
}

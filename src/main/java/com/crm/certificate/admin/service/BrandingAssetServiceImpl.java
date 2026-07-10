package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.BrandingAssetForm;
import com.crm.certificate.admin.dto.BrandingAssetPreview;
import com.crm.certificate.admin.dto.BrandingAssetView;
import com.crm.certificate.admin.entity.BrandingAssetEntity;
import com.crm.certificate.admin.entity.BrandingAssetType;
import com.crm.certificate.admin.exception.BrandingAssetNotFoundException;
import com.crm.certificate.admin.repository.BrandingAssetRepository;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.exception.StorageException;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class BrandingAssetServiceImpl implements BrandingAssetService {

    private final BrandingAssetRepository repository;
    private final AuditService auditService;

    public BrandingAssetServiceImpl(BrandingAssetRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandingAssetView> findAll() {
        return repository.findAllByOrderByAssetTypeAscDisplayOrderAscUpdatedAtDesc().stream().map(this::toView).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BrandingAssetView> findById(Long id) {
        return repository.findById(id).map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BrandingAssetView> findActiveByType(BrandingAssetType assetType) {
        return repository.findFirstByAssetTypeAndActiveTrueOrderByUpdatedAtDesc(assetType).map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandingAssetView> findActiveAssets() {
        return repository.findByActiveTrueOrderByUpdatedAtDesc().stream().map(this::toView).toList();
    }

    @Override
    public BrandingAssetView save(BrandingAssetForm form, String actor) {
        BrandingAssetEntity entity = form.getId() == null ? new BrandingAssetEntity() : repository.findById(form.getId()).orElseGet(BrandingAssetEntity::new);
        boolean creating = entity.getId() == null;
        applyForm(entity, form, actor);
        BrandingAssetEntity saved = repository.save(entity);
        auditService.logAuditEvent(null, creating ? AuditActions.CREATE : AuditActions.UPDATE, resolveActor(actor),
            (creating ? "Created" : "Updated") + " branding asset " + saved.getAssetType() + ":" + saved.getAssetName());
        auditService.logAuditEvent(null, AuditActions.UPLOAD, resolveActor(actor), "Uploaded branding asset " + saved.getAssetType() + ":" + saved.getAssetName());
        return toView(saved);
    }

    @Override
    public BrandingAssetView activate(Long id, String actor) {
        BrandingAssetEntity entity = repository.findById(id).orElseThrow(() -> new BrandingAssetNotFoundException(id));
        entity.setActive(true);
        entity.setUpdatedBy(resolveActor(actor));
        BrandingAssetEntity saved = repository.save(entity);
        auditService.logAuditEvent(null, AuditActions.ACTIVATE, resolveActor(actor), "Activated branding asset " + saved.getAssetType() + ":" + saved.getAssetName());
        return toView(saved);
    }

    @Override
    public BrandingAssetView deactivate(Long id, String actor) {
        BrandingAssetEntity entity = repository.findById(id).orElseThrow(() -> new BrandingAssetNotFoundException(id));
        entity.setActive(false);
        entity.setUpdatedBy(resolveActor(actor));
        BrandingAssetEntity saved = repository.save(entity);
        auditService.logAuditEvent(null, AuditActions.DEACTIVATE, resolveActor(actor), "Deactivated branding asset " + saved.getAssetType() + ":" + saved.getAssetName());
        return toView(saved);
    }

    @Override
    public BrandingAssetPreview preview(Long id, String actor) {
        BrandingAssetEntity entity = repository.findById(id).orElseThrow(() -> new BrandingAssetNotFoundException(id));
        auditService.logAuditEvent(null, AuditActions.VIEW, resolveActor(actor), "Previewed branding asset " + entity.getAssetType() + ":" + entity.getAssetName());
        return new BrandingAssetPreview(entity.getFileBlob(), entity.getContentType());
    }

    private void applyForm(BrandingAssetEntity entity, BrandingAssetForm form, String actor) {
        MultipartFile file = form.getFile();
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Branding asset file is required.");
        }
        entity.setAssetType(form.getAssetType());
        entity.setAssetName(StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : form.getAssetType().name().toLowerCase());
        entity.setAssetPath("/admin/branding-assets/" + entity.getAssetType() + "/" + entity.getAssetName());
        entity.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        entity.setFileSize(file.getSize());
        entity.setFileBlob(readBytes(file));
        entity.setActive(Boolean.TRUE.equals(form.getActive()));
        entity.setDisplayOrder(form.getDisplayOrder() == null ? 1 : form.getDisplayOrder());
        entity.setCreatedBy(entity.getId() == null ? resolveActor(actor) : entity.getCreatedBy());
        entity.setUpdatedBy(resolveActor(actor));
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new StorageException("Unable to read uploaded branding asset", ex);
        }
    }

    private BrandingAssetView toView(BrandingAssetEntity entity) {
        return BrandingAssetView.builder()
            .id(entity.getId())
            .assetType(entity.getAssetType())
            .assetName(entity.getAssetName())
            .assetPath(entity.getAssetPath())
            .contentType(entity.getContentType())
            .fileSize(entity.getFileSize())
            .active(Boolean.TRUE.equals(entity.getActive()))
            .displayOrder(entity.getDisplayOrder())
            .createdAt(entity.getCreatedAt())
            .createdBy(entity.getCreatedBy())
            .updatedAt(entity.getUpdatedAt())
            .updatedBy(entity.getUpdatedBy())
            .previewUrl("/admin/branding-assets/" + entity.getId() + "/preview")
            .build();
    }

    private String resolveActor(String actor) {
        return StringUtils.hasText(actor) ? actor : AuditActions.SYSTEM_ACTOR;
    }
}

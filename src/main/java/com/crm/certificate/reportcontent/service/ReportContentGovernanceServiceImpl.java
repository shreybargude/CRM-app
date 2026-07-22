package com.crm.certificate.reportcontent.service;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.reportcontent.dto.ReportContentBlockRequest;
import com.crm.certificate.reportcontent.dto.ReportContentDefinitionRequest;
import com.crm.certificate.reportcontent.dto.ReportContentVersionRequest;
import com.crm.certificate.reportcontent.entity.ReportContentBlockEntity;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.repository.ReportContentBlockRepository;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.reportcontent.repository.ReportContentVersionRepository;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class ReportContentGovernanceServiceImpl implements ReportContentGovernanceService {

    private static final Map<ReportRenderType, Set<ReportContentBlockType>> RENDER_TYPE_COMPATIBILITY = createCompatibilityMatrix();

    private final ReportContentDefinitionRepository definitionRepository;
    private final ReportContentVersionRepository versionRepository;
    private final ReportContentBlockRepository blockRepository;
    private final CertificateTypeRepository certificateTypeRepository;
    private final ReportSectionDefinitionRepository reportSectionDefinitionRepository;
    private final AuditService auditService;

    public ReportContentGovernanceServiceImpl(
        ReportContentDefinitionRepository definitionRepository,
        ReportContentVersionRepository versionRepository,
        ReportContentBlockRepository blockRepository,
        CertificateTypeRepository certificateTypeRepository,
        ReportSectionDefinitionRepository reportSectionDefinitionRepository,
        AuditService auditService
    ) {
        this.definitionRepository = definitionRepository;
        this.versionRepository = versionRepository;
        this.blockRepository = blockRepository;
        this.certificateTypeRepository = certificateTypeRepository;
        this.reportSectionDefinitionRepository = reportSectionDefinitionRepository;
        this.auditService = auditService;
    }

    @Override
    public ReportContentDefinitionEntity createDefinition(ReportContentDefinitionRequest request, String actor) {
        validateDefinitionRequest(request);
        ensureContentCodeUnique(request.contentCode(), null);
        ensureDisplayOrderAvailable(request, null);

        ReportSectionDefinitionEntity reportSection = reportSectionDefinitionRepository.findById(request.reportSectionId())
            .orElseThrow(() -> new ReportContentNotFoundException("Report section not found: " + request.reportSectionId()));
        CertificateTypeEntity certificateType = resolveCertificateType(request.contentScope(), request.certificateTypeId());

        ReportContentDefinitionEntity definition = ReportContentDefinitionEntity.builder()
            .contentCode(normalizeCode(request.contentCode()))
            .contentName(trimToNull(request.contentName()))
            .contentScope(request.contentScope())
            .certificateType(certificateType)
            .reportSection(reportSection)
            .sectionRequirement(request.sectionRequirement())
            .renderType(request.renderType())
            .visible(request.visible() == null || request.visible())
            .displayOrder(request.displayOrder())
            .active(request.active() == null || request.active())
            .createdBy(resolveActor(actor))
            .updatedBy(resolveActor(actor))
            .build();

        ReportContentDefinitionEntity saved = definitionRepository.save(definition);
        auditService.logAuditEvent(null, AuditActions.CREATE, resolveActor(actor), "Created report content definition " + saved.getContentCode());
        return saved;
    }

    @Override
    public ReportContentDefinitionEntity updateDefinition(Long definitionId, ReportContentDefinitionRequest request, String actor) {
        ReportContentDefinitionEntity definition = getDefinition(definitionId);
        validateDefinitionRequest(request);
        ensureContentCodeUnique(request.contentCode(), definition.getId());
        ensureDisplayOrderAvailable(request, definition.getId());

        ReportSectionDefinitionEntity reportSection = reportSectionDefinitionRepository.findById(request.reportSectionId())
            .orElseThrow(() -> new ReportContentNotFoundException("Report section not found: " + request.reportSectionId()));
        CertificateTypeEntity certificateType = resolveCertificateType(request.contentScope(), request.certificateTypeId());

        definition.setContentCode(normalizeCode(request.contentCode()));
        definition.setContentName(trimToNull(request.contentName()));
        definition.setContentScope(request.contentScope());
        definition.setCertificateType(certificateType);
        definition.setReportSection(reportSection);
        definition.setSectionRequirement(request.sectionRequirement());
        definition.setRenderType(request.renderType());
        definition.setVisible(request.visible() == null || request.visible());
        definition.setDisplayOrder(request.displayOrder());
        definition.setActive(request.active() == null || request.active());
        definition.setUpdatedBy(resolveActor(actor));

        ReportContentDefinitionEntity saved = definitionRepository.save(definition);
        auditService.logAuditEvent(null, AuditActions.UPDATE, resolveActor(actor), "Updated report content definition " + saved.getContentCode());
        return saved;
    }

    @Override
    public ReportContentDefinitionEntity reorderDefinition(Long definitionId, Integer displayOrder, String actor) {
        if (displayOrder == null || displayOrder < 1) {
            throw new ReportContentValidationException("Display order must be a positive integer.");
        }

        ReportContentDefinitionEntity definition = getDefinition(definitionId);
        ReportContentDefinitionRequest request = new ReportContentDefinitionRequest(
            definition.getContentCode(),
            definition.getContentName(),
            definition.getContentScope(),
            definition.getCertificateType() == null ? null : definition.getCertificateType().getId(),
            definition.getReportSection() == null ? null : definition.getReportSection().getId(),
            definition.getSectionRequirement(),
            definition.getRenderType(),
            definition.getVisible(),
            displayOrder,
            definition.getActive()
        );
        ensureDisplayOrderAvailable(request, definition.getId());

        definition.setDisplayOrder(displayOrder);
        definition.setUpdatedBy(resolveActor(actor));
        ReportContentDefinitionEntity saved = definitionRepository.save(definition);
        auditService.logAuditEvent(null, AuditActions.REORDER, resolveActor(actor), "Reordered report content definition " + saved.getContentCode());
        return saved;
    }

    @Override
    public ReportContentVersionEntity createInitialVersion(
        Long definitionId,
        ReportContentVersionRequest request,
        List<ReportContentBlockRequest> blocks,
        String actor
    ) {
        ReportContentDefinitionEntity definition = getDefinition(definitionId);
        if (!definition.getVersions().isEmpty()) {
            throw new ReportContentConflictException("Initial version already exists for definition " + definition.getContentCode());
        }
        return createVersionInternal(definition, 1, request, blocks, actor, true);
    }

    @Override
    public ReportContentVersionEntity createVersion(
        Long definitionId,
        ReportContentVersionRequest request,
        List<ReportContentBlockRequest> blocks,
        String actor
    ) {
        ReportContentDefinitionEntity definition = getDefinition(definitionId);
        int nextVersion = versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(definitionId).stream()
            .findFirst()
            .map(version -> version.getVersionNumber() + 1)
            .orElse(1);
        return createVersionInternal(definition, nextVersion, request, blocks, actor, false);
    }

    @Override
    public ReportContentVersionEntity updateVersion(
        Long versionId,
        ReportContentVersionRequest request,
        List<ReportContentBlockRequest> blocks,
        String actor
    ) {
        ReportContentVersionEntity version = getVersion(versionId);
        ensureMutable(version);
        validateVersionRequest(request);

        version.setTitle(trimToNull(request.title()));
        version.setSummary(trimToNull(request.summary()));
        version.setRichTextContent(validateRichText(request.richTextContent()));
        if (request.contentFormat() != null) {
            version.setContentFormat(request.contentFormat());
        }
        version.setEffectiveFrom(request.effectiveFrom());
        version.setEffectiveTo(request.effectiveTo());
        version.setUpdatedBy(resolveActor(actor));

        if (blocks != null) {
            replaceBlocksInternal(version, blocks, actor);
        }

        ReportContentVersionEntity saved = versionRepository.save(version);
        auditService.logAuditEvent(null, AuditActions.UPDATE, resolveActor(actor), "Updated report content version " + versionIdentity(saved));
        return saved;
    }

    @Override
    public List<ReportContentBlockEntity> replaceBlocks(Long versionId, List<ReportContentBlockRequest> blocks, String actor) {
        ReportContentVersionEntity version = getVersion(versionId);
        ensureMutable(version);
        replaceBlocksInternal(version, blocks, actor);
        ReportContentVersionEntity saved = versionRepository.save(version);
        auditService.logAuditEvent(null, AuditActions.UPDATE, resolveActor(actor), "Reordered report content blocks for " + versionIdentity(saved));
        return saved.getBlocks();
    }

    @Override
    public ReportContentVersionEntity submitForReview(Long versionId, String actor) {
        return transitionVersionStatus(versionId, ReportContentStatus.REVIEW, actor);
    }

    @Override
    public ReportContentVersionEntity approveVersion(Long versionId, String actor) {
        return transitionVersionStatus(versionId, ReportContentStatus.APPROVED, actor);
    }

    @Override
    public ReportContentVersionEntity activateVersion(Long versionId, LocalDate effectiveFrom, LocalDate effectiveTo, String actor) {
        ReportContentVersionEntity version = getVersion(versionId);
        if (version.getStatus() == ReportContentStatus.ACTIVE) {
            throw new ReportContentValidationException("Active version cannot be edited in place.");
        }
        if (version.getStatus() != ReportContentStatus.APPROVED) {
            throw new ReportContentValidationException("Only approved versions can be activated.");
        }
        LocalDate resolvedEffectiveFrom = effectiveFrom == null ? LocalDate.now() : effectiveFrom;
        validateEffectiveDateRange(resolvedEffectiveFrom, effectiveTo);
        ensureRenderableContent(version);
        ensureNoActiveOverlap(version, resolvedEffectiveFrom, effectiveTo);

        version.setEffectiveFrom(resolvedEffectiveFrom);
        version.setEffectiveTo(effectiveTo);
        version.setStatus(ReportContentStatus.ACTIVE);
        version.setApprovedAt(version.getApprovedAt() == null ? LocalDateTime.now() : version.getApprovedAt());
        version.setPublishedAt(LocalDateTime.now());
        version.setUpdatedBy(resolveActor(actor));
        ReportContentVersionEntity saved = versionRepository.save(version);
        auditService.logAuditEvent(null, AuditActions.ACTIVATE, resolveActor(actor), "Activated report content version " + versionIdentity(saved));
        return saved;
    }

    @Override
    public ReportContentVersionEntity supersedeVersion(Long versionId, String actor) {
        ReportContentVersionEntity version = getVersion(versionId);
        if (version.getStatus() != ReportContentStatus.ACTIVE && version.getStatus() != ReportContentStatus.APPROVED) {
            throw new ReportContentValidationException("Only active or approved versions can be superseded.");
        }
        version.setStatus(ReportContentStatus.SUPERSEDED);
        if (version.getEffectiveTo() == null) {
            LocalDate effectiveTo = version.getEffectiveFrom() == null
                ? LocalDate.now()
                : version.getEffectiveFrom().isAfter(LocalDate.now()) ? version.getEffectiveFrom() : LocalDate.now();
            version.setEffectiveTo(effectiveTo);
        }
        version.setUpdatedBy(resolveActor(actor));
        ReportContentVersionEntity saved = versionRepository.save(version);
        auditService.logAuditEvent(null, AuditActions.DEACTIVATE, resolveActor(actor), "Superseded report content version " + versionIdentity(saved));
        return saved;
    }

    @Override
    public ReportContentVersionEntity archiveVersion(Long versionId, String actor) {
        ReportContentVersionEntity version = getVersion(versionId);
        if (version.getStatus() != ReportContentStatus.SUPERSEDED) {
            throw new ReportContentValidationException("Only superseded versions can be archived.");
        }
        version.setStatus(ReportContentStatus.ARCHIVED);
        version.setUpdatedBy(resolveActor(actor));
        ReportContentVersionEntity saved = versionRepository.save(version);
        auditService.logAuditEvent(null, AuditActions.ARCHIVE, resolveActor(actor), "Archived report content version " + versionIdentity(saved));
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public ReportContentDefinitionEntity getDefinition(Long id) {
        return definitionRepository.findById(id)
            .orElseThrow(() -> new ReportContentNotFoundException("Report content definition not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public ReportContentVersionEntity getVersion(Long id) {
        return versionRepository.findById(id)
            .orElseThrow(() -> new ReportContentNotFoundException("Report content version not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportContentVersionEntity> listVersions(Long definitionId) {
        return versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(definitionId);
    }

    @Override
    public ReportContentVersionEntity transitionVersionStatus(Long versionId, ReportContentStatus targetStatus, String actor) {
        ReportContentVersionEntity version = getVersion(versionId);
        validateStatusTransition(version.getStatus(), targetStatus);

        if (targetStatus == ReportContentStatus.APPROVED) {
            version.setApprovedAt(LocalDateTime.now());
            version.setApprovedBy(resolveActor(actor));
        } else if (targetStatus == ReportContentStatus.ARCHIVED) {
            if (version.getStatus() != ReportContentStatus.SUPERSEDED) {
                throw new ReportContentValidationException("Only superseded versions can be archived.");
            }
        }

        version.setStatus(targetStatus);
        version.setUpdatedBy(resolveActor(actor));
        ReportContentVersionEntity saved = versionRepository.save(version);
        auditService.logAuditEvent(null, actionForStatus(targetStatus), resolveActor(actor), "Transitioned report content version " + versionIdentity(saved) + " to " + targetStatus);
        return saved;
    }

    private ReportContentVersionEntity createVersionInternal(
        ReportContentDefinitionEntity definition,
        int versionNumber,
        ReportContentVersionRequest request,
        List<ReportContentBlockRequest> blocks,
        String actor,
        boolean initialVersion
    ) {
        validateVersionRequest(request);
        ensureVersionNumberUnique(definition.getId(), versionNumber, null);

        ReportContentVersionEntity version = ReportContentVersionEntity.builder()
            .reportContentDefinition(definition)
            .versionNumber(versionNumber)
            .status(ReportContentStatus.DRAFT)
            .contentFormat(request.contentFormat() == null ? ReportContentFormat.PLAIN_TEXT : request.contentFormat())
            .title(trimToNull(request.title()))
            .summary(trimToNull(request.summary()))
            .richTextContent(validateRichText(request.richTextContent()))
            .effectiveFrom(request.effectiveFrom())
            .effectiveTo(request.effectiveTo())
            .createdBy(resolveActor(actor))
            .updatedBy(resolveActor(actor))
            .build();

        replaceBlocksInternal(version, blocks, actor);
        ReportContentVersionEntity saved = versionRepository.save(version);
        auditService.logAuditEvent(null, AuditActions.CREATE, resolveActor(actor), (initialVersion ? "Created initial " : "Created ") + "report content version " + versionIdentity(saved));
        return saved;
    }

    private void replaceBlocksInternal(ReportContentVersionEntity version, List<ReportContentBlockRequest> blocks, String actor) {
        if (blocks == null) {
            return;
        }

        ReportContentDefinitionEntity definition = version.getReportContentDefinition();
        validateBlocks(definition, blocks);

        version.getBlocks().clear();
        blocks.stream()
            .sorted(Comparator.comparing(ReportContentBlockRequest::sequence))
            .forEach(request -> {
                ReportContentBlockEntity block = ReportContentBlockEntity.builder()
                    .reportContentVersion(version)
                    .blockType(request.blockType())
                    .sequence(request.sequence())
                    .textContent(validateBlockText(request))
                    .bulletLevel(request.bulletLevel())
                    .visible(request.visible() == null || request.visible())
                    .imagePath(validateImagePath(request))
                    .contentType(trimToNull(request.contentType()))
                    .altText(trimToNull(request.altText()))
                    .createdBy(resolveActor(actor))
                    .updatedBy(resolveActor(actor))
                    .build();
                version.getBlocks().add(block);
            });
    }

    private void validateDefinitionRequest(ReportContentDefinitionRequest request) {
        if (request == null) {
            throw new ReportContentValidationException("Report content definition request is required.");
        }
        if (!StringUtils.hasText(request.contentCode())) {
            throw new ReportContentValidationException("Content code is required.");
        }
        if (!StringUtils.hasText(request.contentName())) {
            throw new ReportContentValidationException("Content name is required.");
        }
        if (request.contentScope() == null) {
            throw new ReportContentValidationException("Content scope is required.");
        }
        if (request.reportSectionId() == null) {
            throw new ReportContentValidationException("Report section is required.");
        }
        if (request.sectionRequirement() == null) {
            throw new ReportContentValidationException("Section requirement is required.");
        }
        if (request.renderType() == null) {
            throw new ReportContentValidationException("Render type is required.");
        }
        if (request.displayOrder() == null || request.displayOrder() < 1) {
            throw new ReportContentValidationException("Display order must be a positive integer.");
        }
        if (request.contentScope() == ReportContentScope.CERTIFICATE_TYPE && request.certificateTypeId() == null) {
            throw new ReportContentValidationException("Certificate type is required for certificate-type scoped content.");
        }
        if (request.contentScope() == ReportContentScope.GLOBAL && request.certificateTypeId() != null) {
            throw new ReportContentValidationException("Global content must not reference a certificate type.");
        }
    }

    private void validateVersionRequest(ReportContentVersionRequest request) {
        if (request == null) {
            throw new ReportContentValidationException("Report content version request is required.");
        }
        if (request.contentFormat() == null) {
            throw new ReportContentValidationException("Content format is required.");
        }
        validateContentByFormat(request.contentFormat(), request.richTextContent());
        validateEffectiveDateRange(request.effectiveFrom(), request.effectiveTo());
    }

    private void validateBlocks(ReportContentDefinitionEntity definition, List<ReportContentBlockRequest> blocks) {
        if (blocks.isEmpty()) {
            return;
        }
        Set<Integer> sequences = new HashSet<>();
        for (ReportContentBlockRequest block : blocks) {
            if (block == null) {
                throw new ReportContentValidationException("Block definition is required.");
            }
            if (block.blockType() == null) {
                throw new ReportContentValidationException("Block type is required.");
            }
            if (block.sequence() == null || block.sequence() < 1) {
                throw new ReportContentValidationException("Block sequence must be a positive integer.");
            }
            if (!sequences.add(block.sequence())) {
                throw new ReportContentConflictException("Duplicate block sequence " + block.sequence() + " is not allowed.");
            }
            if (definition.getSectionRequirement() == SectionRequirement.SYSTEM
                && isNarrativeBlock(block.blockType())) {
                throw new ReportContentValidationException("SYSTEM sections cannot accept editable narrative blocks.");
            }
            if (block.blockType() == ReportContentBlockType.IMAGE) {
                validateImagePath(block);
            } else {
                validateSafeRichContent(block.textContent());
            }
            validateBlockCompatibility(definition.getRenderType(), block.blockType());
            if ((block.blockType() == ReportContentBlockType.BULLET_LIST || block.blockType() == ReportContentBlockType.NUMBERED_LIST)
                && block.bulletLevel() != null
                && block.bulletLevel() < 1) {
                throw new ReportContentValidationException("Bullet level must be a positive integer.");
            }
        }
    }

    private void ensureRenderableContent(ReportContentVersionEntity version) {
        boolean hasRenderableBlocks = version.getBlocks().stream()
            .filter(block -> Boolean.TRUE.equals(block.getVisible()))
            .anyMatch(block -> block.getBlockType() == ReportContentBlockType.IMAGE
                || StringUtils.hasText(block.getTextContent()));
        boolean hasNarrativeContent = StringUtils.hasText(version.getRichTextContent());
        if (version.getReportContentDefinition().getSectionRequirement() == SectionRequirement.REQUIRED
            && !hasRenderableBlocks
            && !hasNarrativeContent) {
            throw new ReportContentValidationException("Required content cannot be activated empty.");
        }
    }

    private void ensureNoActiveOverlap(ReportContentVersionEntity version, LocalDate effectiveFrom, LocalDate effectiveTo) {
        List<ReportContentVersionEntity> activeVersions = versionRepository.findActiveVersionsByDefinitionId(version.getReportContentDefinition().getId());
        LocalDate candidateStart = effectiveFrom == null ? LocalDate.now() : effectiveFrom;
        LocalDate candidateEnd = effectiveTo == null ? LocalDate.MAX : effectiveTo;
        for (ReportContentVersionEntity existing : activeVersions) {
            if (existing.getId().equals(version.getId())) {
                continue;
            }
            LocalDate existingStart = existing.getEffectiveFrom() == null ? LocalDate.MIN : existing.getEffectiveFrom();
            LocalDate existingEnd = existing.getEffectiveTo() == null ? LocalDate.MAX : existing.getEffectiveTo();
            if (!candidateEnd.isBefore(existingStart) && !candidateStart.isAfter(existingEnd)) {
                throw new ReportContentConflictException(
                    "Overlapping ACTIVE effective periods for definition " + version.getReportContentDefinition().getContentCode() + " are not allowed."
                );
            }
        }
    }

    private void validateStatusTransition(ReportContentStatus currentStatus, ReportContentStatus targetStatus) {
        if (currentStatus == targetStatus) {
            throw new ReportContentValidationException("Version is already in status " + targetStatus + ".");
        }

        boolean valid = switch (currentStatus) {
            case DRAFT -> targetStatus == ReportContentStatus.REVIEW;
            case REVIEW -> targetStatus == ReportContentStatus.DRAFT || targetStatus == ReportContentStatus.APPROVED;
            case APPROVED -> targetStatus == ReportContentStatus.ACTIVE || targetStatus == ReportContentStatus.SUPERSEDED;
            case ACTIVE -> targetStatus == ReportContentStatus.SUPERSEDED;
            case SUPERSEDED -> targetStatus == ReportContentStatus.ARCHIVED;
            case ARCHIVED -> false;
        };

        if (!valid) {
            throw new ReportContentValidationException("Transition from " + currentStatus + " to " + targetStatus + " is not allowed.");
        }
    }

    private void ensureMutable(ReportContentVersionEntity version) {
        if (version.getStatus() == ReportContentStatus.ACTIVE || version.getStatus() == ReportContentStatus.ARCHIVED) {
            throw new ReportContentValidationException("Active or archived versions cannot be edited in place.");
        }
    }

    private void ensureImmutable(ReportContentVersionEntity version) {
        if (version.getStatus() == ReportContentStatus.ACTIVE) {
            throw new ReportContentValidationException("Active versions are immutable.");
        }
    }

    private void ensureContentCodeUnique(String contentCode, Long currentId) {
        boolean exists = currentId == null
            ? definitionRepository.existsByContentCodeIgnoreCase(contentCode)
            : definitionRepository.existsByContentCodeIgnoreCaseAndIdNot(contentCode, currentId);
        if (exists) {
            throw new ReportContentConflictException("Content code must be globally unique.");
        }
    }

    private void ensureVersionNumberUnique(Long definitionId, int versionNumber, Long currentId) {
        boolean exists = currentId == null
            ? versionRepository.findByReportContentDefinition_IdAndVersionNumber(definitionId, versionNumber).isPresent()
            : versionRepository.existsByReportContentDefinition_IdAndVersionNumberAndIdNot(definitionId, versionNumber, currentId);
        if (exists) {
            throw new ReportContentConflictException("Version must be unique within the report content definition.");
        }
    }

    private void ensureDisplayOrderAvailable(ReportContentDefinitionRequest request, Long currentId) {
        boolean exists;
        if (request.contentScope() == ReportContentScope.GLOBAL) {
            exists = currentId == null
                ? definitionRepository.existsByReportSection_IdAndContentScopeAndDisplayOrder(
                    request.reportSectionId(),
                    request.contentScope(),
                    request.displayOrder()
                )
                : definitionRepository.existsByReportSection_IdAndContentScopeAndDisplayOrderAndIdNot(
                    request.reportSectionId(),
                    request.contentScope(),
                    request.displayOrder(),
                    currentId
                );
        } else {
            exists = currentId == null
                ? definitionRepository.existsByReportSection_IdAndContentScopeAndCertificateType_IdAndDisplayOrder(
                    request.reportSectionId(),
                    request.contentScope(),
                    request.certificateTypeId(),
                    request.displayOrder()
                )
                : definitionRepository.existsByReportSection_IdAndContentScopeAndCertificateType_IdAndDisplayOrderAndIdNot(
                    request.reportSectionId(),
                    request.contentScope(),
                    request.certificateTypeId(),
                    request.displayOrder(),
                    currentId
                );
        }
        if (exists) {
            throw new ReportContentConflictException("Display order must be deterministic within the governed scope.");
        }
    }

    private CertificateTypeEntity resolveCertificateType(ReportContentScope scope, Long certificateTypeId) {
        if (scope == ReportContentScope.GLOBAL) {
            return null;
        }
        return certificateTypeRepository.findById(certificateTypeId)
            .orElseThrow(() -> new ReportContentNotFoundException("Certificate type not found: " + certificateTypeId));
    }

    private void validateSafeRichContent(String content) {
        if (!StringUtils.hasText(content)) {
            return;
        }
        String lower = content.toLowerCase(Locale.ROOT);
        if (lower.contains("<script")
            || lower.contains("</script")
            || lower.contains("<style")
            || lower.contains("</style")
            || lower.contains("<iframe")
            || lower.contains("</iframe")
            || lower.contains("javascript:")
            || lower.contains("onerror=")
            || lower.contains("onload=")
            || lower.contains("onclick=")
            || lower.contains("data:")
            || lower.contains("http://")
            || lower.contains("https://")) {
            throw new ReportContentValidationException("Unsafe rich content was rejected.");
        }
        String sanitized = lower
            .replaceAll("(?is)</?(p|br|strong|b|em|i|ul|ol|li)\\s*/?>", "")
            .replace("\n", "")
            .replace("\r", "");
        if (sanitized.contains("<") || sanitized.contains(">")) {
            throw new ReportContentValidationException("Only approved formatting tags are allowed.");
        }
    }

    private void validateContentByFormat(ReportContentFormat contentFormat, String content) {
        if (contentFormat == ReportContentFormat.PLAIN_TEXT) {
            validatePlainText(content);
            return;
        }
        validateSafeRichContent(content);
    }

    private void validatePlainText(String content) {
        if (!StringUtils.hasText(content)) {
            return;
        }
        String lower = content.toLowerCase(Locale.ROOT);
        if (lower.contains("<")
            || lower.contains("<script")
            || lower.contains("</script")
            || lower.contains("<style")
            || lower.contains("</style")
            || lower.contains("<iframe")
            || lower.contains("javascript:")) {
            throw new ReportContentValidationException("Plain text content cannot contain markup.");
        }
    }

    private String validateRichText(String content) {
        validateSafeRichContent(content);
        return trimToNull(content);
    }

    private String validateBlockText(ReportContentBlockRequest request) {
        if (request.blockType() == ReportContentBlockType.IMAGE) {
            return null;
        }
        if (!StringUtils.hasText(request.textContent())) {
            throw new ReportContentValidationException("Text content is required for narrative blocks.");
        }
        validateSafeRichContent(request.textContent());
        return request.textContent().trim();
    }

    private String validateImagePath(ReportContentBlockRequest request) {
        if (request.blockType() != ReportContentBlockType.IMAGE) {
            return null;
        }
        if (!StringUtils.hasText(request.imagePath())) {
            throw new ReportContentValidationException("Image path is required for image blocks.");
        }
        String imagePath = request.imagePath().trim();
        String lower = imagePath.toLowerCase(Locale.ROOT);
        if (lower.contains("://") && !lower.startsWith("classpath:")) {
            throw new ReportContentValidationException("Unapproved external resources are not allowed.");
        }
        return imagePath;
    }

    private void validateBlockCompatibility(ReportRenderType renderType, ReportContentBlockType blockType) {
        Set<ReportContentBlockType> compatibleBlockTypes = RENDER_TYPE_COMPATIBILITY.get(renderType);
        if (compatibleBlockTypes == null || !compatibleBlockTypes.contains(blockType)) {
            throw new ReportContentValidationException(
                "Render type " + renderType + " is not compatible with block type " + blockType + "."
            );
        }
    }

    private static Map<ReportRenderType, Set<ReportContentBlockType>> createCompatibilityMatrix() {
        Map<ReportRenderType, Set<ReportContentBlockType>> compatibility = new EnumMap<>(ReportRenderType.class);
        compatibility.put(ReportRenderType.PARAGRAPH, Set.of(ReportContentBlockType.PARAGRAPH));
        compatibility.put(ReportRenderType.BULLET_LIST, Set.of(ReportContentBlockType.BULLET_LIST));
        compatibility.put(ReportRenderType.NUMBERED_LIST, Set.of(ReportContentBlockType.NUMBERED_LIST));
        compatibility.put(ReportRenderType.NOTE, Set.of(ReportContentBlockType.NOTE));
        compatibility.put(ReportRenderType.IMAGE, Set.of(ReportContentBlockType.IMAGE));
        compatibility.put(
            ReportRenderType.TECHNICAL_SPECIFICATIONS,
            Set.of(
                ReportContentBlockType.PARAGRAPH,
                ReportContentBlockType.BULLET_LIST,
                ReportContentBlockType.NUMBERED_LIST,
                ReportContentBlockType.NOTE,
                ReportContentBlockType.IMAGE
            )
        );
        compatibility.put(
            ReportRenderType.REPEATABILITY_TABLE,
            Set.of(
                ReportContentBlockType.PARAGRAPH,
                ReportContentBlockType.BULLET_LIST,
                ReportContentBlockType.NUMBERED_LIST,
                ReportContentBlockType.NOTE,
                ReportContentBlockType.IMAGE
            )
        );
        compatibility.put(
            ReportRenderType.VERIFICATION,
            Set.of(
                ReportContentBlockType.PARAGRAPH,
                ReportContentBlockType.NOTE,
                ReportContentBlockType.IMAGE
            )
        );
        compatibility.put(
            ReportRenderType.SIGNATORY,
            Set.of(
                ReportContentBlockType.PARAGRAPH,
                ReportContentBlockType.NOTE,
                ReportContentBlockType.IMAGE
            )
        );
        compatibility.put(
            ReportRenderType.FOOTER,
            Set.of(
                ReportContentBlockType.PARAGRAPH,
                ReportContentBlockType.NOTE,
                ReportContentBlockType.IMAGE
            )
        );
        return Map.copyOf(compatibility);
    }

    private void validateEffectiveDateRange(LocalDate effectiveFrom, LocalDate effectiveTo) {
        if (effectiveFrom != null && effectiveTo != null && effectiveTo.isBefore(effectiveFrom)) {
            throw new ReportContentValidationException("Effective to date cannot be before the effective from date.");
        }
    }

    private String versionIdentity(ReportContentVersionEntity version) {
        return version.getReportContentDefinition().getContentCode() + " v" + version.getVersionNumber();
    }

    private String resolveActor(String actor) {
        return StringUtils.hasText(actor) ? actor.trim() : AuditActions.SYSTEM_ACTOR;
    }

    private String normalizeCode(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private boolean isNarrativeBlock(ReportContentBlockType blockType) {
        return blockType == ReportContentBlockType.PARAGRAPH
            || blockType == ReportContentBlockType.BULLET_LIST
            || blockType == ReportContentBlockType.NUMBERED_LIST
            || blockType == ReportContentBlockType.NOTE;
    }

    private String actionForStatus(ReportContentStatus status) {
        return switch (status) {
            case REVIEW, APPROVED -> AuditActions.UPDATE;
            case ACTIVE -> AuditActions.ACTIVATE;
            case SUPERSEDED -> AuditActions.DEACTIVATE;
            case ARCHIVED -> AuditActions.ARCHIVE;
            case DRAFT -> AuditActions.CREATE;
        };
    }
}

package com.crm.certificate.reportcontent.service;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.reportcontent.dto.ReportContentBlockForm;
import com.crm.certificate.reportcontent.dto.ReportContentBlockRequest;
import com.crm.certificate.reportcontent.dto.ReportContentDefinitionRequest;
import com.crm.certificate.reportcontent.dto.ReportContentForm;
import com.crm.certificate.reportcontent.dto.ReportContentSearchForm;
import com.crm.certificate.reportcontent.dto.ReportContentVersionRequest;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentHistoryView;
import com.crm.certificate.reportcontent.model.ReportContentListItem;
import com.crm.certificate.reportcontent.model.ReportContentPreviewView;
import com.crm.certificate.reportcontent.model.ReportContentVersionTimelineItem;
import com.crm.certificate.reportcontent.model.ReportContentView;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.reportcontent.repository.ReportContentVersionRepository;
import com.crm.certificate.service.AuditActions;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class ReportContentAdministrationServiceImpl implements ReportContentAdministrationService {

    private static final int DEFAULT_BLOCK_ROWS = 5;

    private final ReportContentDefinitionRepository definitionRepository;
    private final ReportContentVersionRepository versionRepository;
    private final ReportContentGovernanceService governanceService;
    private final ReportContentResolutionService resolutionService;
    private final SectionCompositionService sectionCompositionService;
    private final RendererSelectionService rendererSelectionService;
    private final CertificateTypeRepository certificateTypeRepository;
    private final ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    public ReportContentAdministrationServiceImpl(
        ReportContentDefinitionRepository definitionRepository,
        ReportContentVersionRepository versionRepository,
        ReportContentGovernanceService governanceService,
        ReportContentResolutionService resolutionService,
        SectionCompositionService sectionCompositionService,
        RendererSelectionService rendererSelectionService,
        CertificateTypeRepository certificateTypeRepository,
        ReportSectionDefinitionRepository reportSectionDefinitionRepository
    ) {
        this.definitionRepository = definitionRepository;
        this.versionRepository = versionRepository;
        this.governanceService = governanceService;
        this.resolutionService = resolutionService;
        this.sectionCompositionService = sectionCompositionService;
        this.rendererSelectionService = rendererSelectionService;
        this.certificateTypeRepository = certificateTypeRepository;
        this.reportSectionDefinitionRepository = reportSectionDefinitionRepository;
    }

    @Override
    public List<ReportContentListItem> searchContent(ReportContentSearchForm searchForm) {
        ReportContentSearchForm criteria = searchForm == null ? new ReportContentSearchForm() : searchForm;
        return definitionRepository.findAllByOrderByDisplayOrderAscContentCodeAscIdAsc().stream()
            .map(ReportContentListItem::from)
            .filter(item -> matchesFilters(item, criteria))
            .sorted(listOrdering())
            .toList();
    }

    @Override
    public ReportContentForm prepareCreateForm() {
        ReportContentForm form = new ReportContentForm();
        form.setContentScope(com.crm.certificate.reportcontent.enums.ReportContentScope.GLOBAL);
        form.setContentFormat(ReportContentFormat.STRUCTURED);
        form.setStatus(ReportContentStatus.DRAFT);
        form.setVisible(Boolean.TRUE);
        form.setActive(Boolean.TRUE);
        form.setBlocks(blankBlockForms(DEFAULT_BLOCK_ROWS));
        return form;
    }

    @Override
    public ReportContentForm prepareEditForm(Long definitionId, Integer versionNumber) {
        ReportContentVersionEntity version = resolveMutableVersion(definitionId, versionNumber);
        ReportContentView contentView = toContentView(version);
        ReportContentForm form = fromContentView(contentView);
        if (form.getBlocks().isEmpty()) {
            form.setBlocks(blankBlockForms(DEFAULT_BLOCK_ROWS));
        } else {
            form.getBlocks().addAll(blankBlockForms(Math.max(1, DEFAULT_BLOCK_ROWS - form.getBlocks().size())));
        }
        return form;
    }

    @Override
    public ReportContentView getContentView(Long definitionId, Integer versionNumber) {
        return toContentView(resolveVersion(definitionId, versionNumber));
    }

    @Override
    public ReportContentHistoryView getHistory(Long definitionId) {
        ReportContentDefinitionEntity definition = getDefinition(definitionId);
        ReportContentView currentView = getCurrentContentView(definitionId);
        List<ReportContentVersionTimelineItem> versions = versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(definitionId).stream()
            .map(version -> new ReportContentVersionTimelineItem(
                version.getId(),
                version.getVersionNumber(),
                version.getStatus(),
                version.getEffectiveFrom(),
                version.getEffectiveTo(),
                version.getCreatedAt(),
                version.getUpdatedAt(),
                version.getApprovedAt(),
                version.getPublishedAt(),
                version.getCreatedBy(),
                version.getUpdatedBy(),
                version.getApprovedBy(),
                badgeClass(version.getStatus()),
                currentView != null && Objects.equals(currentView.versionNumber(), version.getVersionNumber()),
                isEditable(version.getStatus()),
                version.getStatus() == ReportContentStatus.APPROVED,
                version.getStatus() == ReportContentStatus.ACTIVE || version.getStatus() == ReportContentStatus.APPROVED,
                true
            ))
            .toList();
        return new ReportContentHistoryView(currentView, versions);
    }

    @Override
    public ReportContentPreviewView preview(Long definitionId, Integer versionNumber) {
        ReportContentVersionEntity version = resolvePreviewVersion(definitionId, versionNumber);
        ReportContentView contentView = toContentView(version);
        List<ComposedReportSection> composedSections = sectionCompositionService.composeSections(List.of(contentView));
        List<RenderedReportSection> renderedSections = composedSections.stream()
            .map(section -> rendererSelectionService.render(section.renderType(), section))
            .toList();
        return new ReportContentPreviewView(contentView, composedSections, renderedSections);
    }

    @Override
    @Transactional
    public ReportContentView create(ReportContentForm form, String actor) {
        ReportContentForm safeForm = normalizeForm(form);
        ReportContentDefinitionEntity definition = governanceService.createDefinition(toDefinitionRequest(safeForm), actor);
        ReportContentVersionEntity version = governanceService.createInitialVersion(
            definition.getId(),
            toVersionRequest(safeForm),
            toBlockRequests(safeForm),
            actor
        );
        version = applyRequestedStatus(version, safeForm.getStatus(), actor);
        return toContentView(version);
    }

    @Override
    @Transactional
    public ReportContentView update(Long definitionId, ReportContentForm form, String actor) {
        ReportContentForm safeForm = normalizeForm(form);
        ReportContentVersionEntity version = resolveMutableVersion(definitionId, safeForm.getVersionNumber());
        governanceService.updateDefinition(definitionId, toDefinitionRequest(safeForm), actor);
        version = governanceService.updateVersion(
            version.getId(),
            toVersionRequest(safeForm),
            toBlockRequests(safeForm),
            actor
        );
        version = applyRequestedStatus(version, safeForm.getStatus(), actor);
        return toContentView(version);
    }

    @Override
    @Transactional
    public ReportContentView activate(Long definitionId, Integer versionNumber, String actor) {
        ReportContentVersionEntity version = resolveActionVersion(definitionId, versionNumber);
        ReportContentVersionEntity saved = governanceService.activateVersion(version.getId(), version.getEffectiveFrom(), version.getEffectiveTo(), actor);
        return toContentView(saved);
    }

    private ReportContentForm normalizeForm(ReportContentForm form) {
        if (form == null) {
            throw new ReportContentValidationException("Report content form is required.");
        }
        if (form.getBlocks() == null) {
            form.setBlocks(new ArrayList<>());
        }
        if (form.getStatus() == null) {
            form.setStatus(ReportContentStatus.DRAFT);
        }
        if (form.getContentFormat() == null) {
            form.setContentFormat(ReportContentFormat.STRUCTURED);
        }
        if (form.getVisible() == null) {
            form.setVisible(Boolean.TRUE);
        }
        if (form.getActive() == null) {
            form.setActive(Boolean.TRUE);
        }
        return form;
    }

    @Override
    @Transactional
    public ReportContentView deactivate(Long definitionId, Integer versionNumber, String actor) {
        ReportContentVersionEntity version = resolveActionVersion(definitionId, versionNumber);
        ReportContentVersionEntity saved = governanceService.supersedeVersion(version.getId(), actor);
        return toContentView(saved);
    }

    @Override
    @Transactional
    public ReportContentView reorder(Long definitionId, Integer displayOrder, String actor) {
        ReportContentDefinitionEntity definition = governanceService.reorderDefinition(definitionId, displayOrder, actor);
        return getCurrentContentView(definition.getId());
    }

    private ReportContentDefinitionEntity getDefinition(Long definitionId) {
        return definitionRepository.findById(definitionId)
            .orElseThrow(() -> new ReportContentNotFoundException("Report content definition not found: " + definitionId));
    }

    private ReportContentVersionEntity resolveVersion(Long definitionId, Integer versionNumber) {
        if (versionNumber != null) {
            return versionRepository.findByReportContentDefinition_IdAndVersionNumber(definitionId, versionNumber)
                .orElseThrow(() -> new ReportContentNotFoundException(
                    "Report content version not found for definition " + definitionId + " and version " + versionNumber
                ));
        }
        return versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(definitionId).stream()
            .findFirst()
            .orElseThrow(() -> new ReportContentNotFoundException("Report content definition has no versions: " + definitionId));
    }

    private ReportContentVersionEntity resolvePreviewVersion(Long definitionId, Integer versionNumber) {
        return resolveVersion(definitionId, versionNumber);
    }

    private ReportContentVersionEntity resolveMutableVersion(Long definitionId, Integer versionNumber) {
        ReportContentVersionEntity version = versionNumber == null
            ? resolveLatestEditableVersion(definitionId)
            : resolveVersion(definitionId, versionNumber);
        if (version.getStatus() == ReportContentStatus.ACTIVE || version.getStatus() == ReportContentStatus.ARCHIVED) {
            throw new ReportContentValidationException("Active or archived versions cannot be edited in place.");
        }
        return version;
    }

    private ReportContentVersionEntity resolveActionVersion(Long definitionId, Integer versionNumber) {
        ReportContentVersionEntity version = resolveVersion(definitionId, versionNumber);
        if (version.getStatus() != ReportContentStatus.APPROVED && version.getStatus() != ReportContentStatus.ACTIVE) {
            throw new ReportContentValidationException("Only approved or active versions can be mutated.");
        }
        return version;
    }

    private ReportContentVersionEntity resolveLatestEditableVersion(Long definitionId) {
        return versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(definitionId).stream()
            .filter(version -> version.getStatus() == ReportContentStatus.DRAFT
                || version.getStatus() == ReportContentStatus.REVIEW
                || version.getStatus() == ReportContentStatus.APPROVED)
            .findFirst()
            .orElseThrow(() -> new ReportContentValidationException("No editable report content version is available."));
    }

    private ReportContentView getCurrentContentView(Long definitionId) {
        return toContentView(resolveVersion(definitionId, null));
    }

    private ReportContentView toContentView(ReportContentVersionEntity version) {
        return ReportContentView.from(version);
    }

    private ReportContentForm fromContentView(ReportContentView view) {
        ReportContentForm form = new ReportContentForm();
        form.setDefinitionId(view.definitionId());
        form.setVersionId(null);
        form.setVersionNumber(view.versionNumber());
        form.setContentCode(view.contentCode());
        form.setContentName(view.contentName());
        form.setContentScope(view.contentScope());
        form.setCertificateTypeId(view.certificateTypeId());
        form.setReportSectionId(view.reportSectionId());
        form.setSectionRequirement(view.sectionRequirement());
        form.setRenderType(view.renderType());
        form.setVisible(view.visible());
        form.setActive(view.active());
        form.setDisplayOrder(view.displayOrder());
        form.setContentFormat(view.contentFormat());
        form.setTitle(view.title());
        form.setSummary(view.summary());
        form.setRichTextContent(view.richTextContent());
        form.setStatus(view.status());
        form.setEffectiveFrom(view.effectiveFrom());
        form.setEffectiveTo(view.effectiveTo());
        form.setBlocks(view.blocks().stream().map(block -> ReportContentBlockForm.builder()
            .id(block.id())
            .blockType(block.blockType())
            .sequence(block.sequence())
            .textContent(block.textContent())
            .bulletLevel(block.bulletLevel())
            .visible(block.visible())
            .imagePath(block.imagePath())
            .contentType(block.contentType())
            .altText(block.altText())
            .build()).collect(Collectors.toCollection(ArrayList::new)));
        return form;
    }

    private ReportContentDefinitionRequest toDefinitionRequest(ReportContentForm form) {
        return new com.crm.certificate.reportcontent.dto.ReportContentDefinitionRequest(
            trimToNull(form.getContentCode()),
            trimToNull(form.getContentName()),
            form.getContentScope(),
            form.getCertificateTypeId(),
            form.getReportSectionId(),
            form.getSectionRequirement(),
            form.getRenderType(),
            form.getVisible(),
            form.getDisplayOrder(),
            form.getActive()
        );
    }

    private ReportContentVersionRequest toVersionRequest(ReportContentForm form) {
        return new ReportContentVersionRequest(
            trimToNull(form.getTitle()),
            trimToNull(form.getSummary()),
            trimToNull(form.getRichTextContent()),
            form.getContentFormat(),
            form.getEffectiveFrom(),
            form.getEffectiveTo()
        );
    }

    private List<ReportContentBlockRequest> toBlockRequests(ReportContentForm form) {
        return normalizeBlocks(form.getBlocks()).stream()
            .map(block -> new ReportContentBlockRequest(
                block.getBlockType(),
                block.getSequence(),
                trimToNull(block.getTextContent()),
                block.getBulletLevel(),
                block.getVisible(),
                trimToNull(block.getImagePath()),
                trimToNull(block.getContentType()),
                trimToNull(block.getAltText())
            ))
            .toList();
    }

    private ReportContentVersionEntity applyRequestedStatus(ReportContentVersionEntity version, ReportContentStatus requestedStatus, String actor) {
        ReportContentStatus targetStatus = requestedStatus == null ? ReportContentStatus.DRAFT : requestedStatus;
        if (version.getStatus() == targetStatus) {
            return version;
        }

        if (targetStatus == ReportContentStatus.DRAFT) {
            if (version.getStatus() == ReportContentStatus.REVIEW) {
                return governanceService.transitionVersionStatus(version.getId(), ReportContentStatus.DRAFT, actor);
            }
            throw new ReportContentValidationException("Transition to DRAFT is not allowed from " + version.getStatus() + ".");
        }
        if (targetStatus == ReportContentStatus.REVIEW) {
            if (version.getStatus() == ReportContentStatus.DRAFT) {
                return governanceService.submitForReview(version.getId(), actor);
            }
            throw new ReportContentValidationException("Transition to REVIEW is not allowed from " + version.getStatus() + ".");
        }
        if (targetStatus == ReportContentStatus.APPROVED) {
            if (version.getStatus() == ReportContentStatus.DRAFT) {
                version = governanceService.submitForReview(version.getId(), actor);
            }
            if (version.getStatus() != ReportContentStatus.APPROVED) {
                version = governanceService.approveVersion(version.getId(), actor);
            }
            return version;
        }
        throw new ReportContentValidationException("Unsupported version status: " + targetStatus + ".");
    }

    private List<ReportContentBlockForm> normalizeBlocks(List<ReportContentBlockForm> blocks) {
        if (blocks == null) {
            return List.of();
        }
        return blocks.stream()
            .filter(Objects::nonNull)
            .filter(this::hasMeaningfulBlockData)
            .sorted(Comparator.comparing(ReportContentBlockForm::getSequence, Comparator.nullsLast(Integer::compareTo)))
            .toList();
    }

    private List<ReportContentBlockForm> blankBlockForms(int count) {
        List<ReportContentBlockForm> blockForms = new ArrayList<>();
        for (int index = 1; index <= count; index++) {
            blockForms.add(ReportContentBlockForm.builder()
                .sequence(index)
                .visible(Boolean.TRUE)
                .build());
        }
        return blockForms;
    }

    private boolean hasMeaningfulBlockData(ReportContentBlockForm block) {
        return block.getBlockType() != null
            || block.getSequence() != null
            || StringUtils.hasText(block.getTextContent())
            || block.getBulletLevel() != null
            || Boolean.FALSE.equals(block.getVisible())
            || StringUtils.hasText(block.getImagePath())
            || StringUtils.hasText(block.getContentType())
            || StringUtils.hasText(block.getAltText());
    }

    private boolean matchesFilters(ReportContentListItem item, ReportContentSearchForm searchForm) {
        if (searchForm.getContentScope() != null && item.contentScope() != searchForm.getContentScope()) {
            return false;
        }
        if (searchForm.getCertificateTypeId() != null && !Objects.equals(item.certificateTypeId(), searchForm.getCertificateTypeId())) {
            return false;
        }
        if (searchForm.getReportSectionId() != null && !Objects.equals(item.reportSectionId(), searchForm.getReportSectionId())) {
            return false;
        }
        if (searchForm.getStatus() != null && item.status() != searchForm.getStatus()) {
            return false;
        }
        if (searchForm.getVersionNumber() != null && !Objects.equals(item.versionNumber(), searchForm.getVersionNumber())) {
            return false;
        }
        if (StringUtils.hasText(searchForm.getContentCode())
            && !containsIgnoreCase(item.contentCode(), searchForm.getContentCode())) {
            return false;
        }
        if (StringUtils.hasText(searchForm.getContentName())
            && !containsIgnoreCase(item.contentName(), searchForm.getContentName())) {
            return false;
        }
        if (StringUtils.hasText(searchForm.getQuery())
            && !containsIgnoreCase(item.contentCode(), searchForm.getQuery())
            && !containsIgnoreCase(item.contentName(), searchForm.getQuery())
            && !containsIgnoreCase(item.sectionCode(), searchForm.getQuery())
            && !containsIgnoreCase(item.sectionName(), searchForm.getQuery())
            && !containsIgnoreCase(item.certificateTypeCode(), searchForm.getQuery())
            && !containsIgnoreCase(item.certificateTypeName(), searchForm.getQuery())) {
            return false;
        }
        return true;
    }

    private Comparator<ReportContentListItem> listOrdering() {
        return Comparator
            .comparing(ReportContentListItem::reportSectionDisplayOrder, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(ReportContentListItem::displayOrder, Comparator.nullsLast(Integer::compareTo))
            .thenComparing(ReportContentListItem::contentCode, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
            .thenComparing(ReportContentListItem::versionNumber, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(ReportContentListItem::definitionId, Comparator.nullsLast(Long::compareTo));
    }

    private boolean isEditable(ReportContentStatus status) {
        return status == ReportContentStatus.DRAFT
            || status == ReportContentStatus.REVIEW
            || status == ReportContentStatus.APPROVED;
    }

    private String badgeClass(ReportContentStatus status) {
        return switch (status) {
            case DRAFT -> "text-bg-secondary";
            case REVIEW -> "text-bg-warning";
            case APPROVED -> "text-bg-info";
            case ACTIVE -> "text-bg-success";
            case SUPERSEDED -> "text-bg-dark";
            case ARCHIVED -> "text-bg-light";
        };
    }

    private boolean containsIgnoreCase(String value, String fragment) {
        return StringUtils.hasText(value)
            && StringUtils.hasText(fragment)
            && value.toLowerCase(Locale.ROOT).contains(fragment.toLowerCase(Locale.ROOT));
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}

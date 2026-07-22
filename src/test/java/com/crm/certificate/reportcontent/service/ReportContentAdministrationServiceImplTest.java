package com.crm.certificate.reportcontent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.reportcontent.dto.ReportContentBlockForm;
import com.crm.certificate.reportcontent.dto.ReportContentForm;
import com.crm.certificate.reportcontent.dto.ReportContentSearchForm;
import com.crm.certificate.reportcontent.entity.ReportContentBlockEntity;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentBlockEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportBlock;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentHistoryView;
import com.crm.certificate.reportcontent.model.ReportContentListItem;
import com.crm.certificate.reportcontent.model.ReportContentPreviewView;
import com.crm.certificate.reportcontent.model.ReportContentView;
import com.crm.certificate.reportcontent.model.ReportContentVersionTimelineItem;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.reportcontent.repository.ReportContentVersionRepository;
import com.crm.certificate.service.AuditService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportContentAdministrationServiceImplTest {

    @Mock
    private ReportContentDefinitionRepository definitionRepository;

    @Mock
    private ReportContentVersionRepository versionRepository;

    @Mock
    private ReportContentGovernanceService governanceService;

    @Mock
    private ReportContentResolutionService resolutionService;

    @Mock
    private SectionCompositionService sectionCompositionService;

    @Mock
    private RendererSelectionService rendererSelectionService;

    @Mock
    private CertificateTypeRepository certificateTypeRepository;

    @Mock
    private ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    @Test
    void searchContentAppliesFiltersAndOrdering() {
        ReportContentDefinitionEntity first = definition(1L, "PURPOSE_BLOCK", "Purpose block", 1, "PURPOSE");
        ReportContentDefinitionEntity second = definition(2L, "SUPPORT_BLOCK", "Support block", 2, "SUPPORT");
        given(definitionRepository.findAllByOrderByDisplayOrderAscContentCodeAscIdAsc()).willReturn(List.of(second, first));

        ReportContentAdministrationService service = service();
        List<ReportContentListItem> results = service.searchContent(ReportContentSearchForm.builder()
            .query("purpose")
            .build());

        assertThat(results).extracting(ReportContentListItem::contentCode).containsExactly("PURPOSE_BLOCK");
        verify(definitionRepository).findAllByOrderByDisplayOrderAscContentCodeAscIdAsc();
    }

    @Test
    void prepareEditFormUsesLatestEditableVersion() {
        ReportContentDefinitionEntity definition = definition(1L, "PURPOSE_BLOCK", "Purpose block", 1, "PURPOSE");
        ReportContentVersionEntity active = version(definition, 3, ReportContentStatus.ACTIVE);
        ReportContentVersionEntity review = version(definition, 2, ReportContentStatus.REVIEW);
        given(versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(1L)).willReturn(List.of(active, review));

        ReportContentAdministrationService service = service();
        ReportContentForm form = service.prepareEditForm(1L, null);

        assertThat(form.getVersionNumber()).isEqualTo(2);
        assertThat(form.getStatus()).isEqualTo(ReportContentStatus.REVIEW);
    }

    @Test
    void previewUsesCompositionAndRendererPipeline() {
        ReportContentVersionEntity version = version(definition(1L, "PURPOSE_BLOCK", "Purpose block", 1, "PURPOSE"), 1, ReportContentStatus.DRAFT);
        ReportContentView view = ReportContentView.from(version);
        ComposedReportSection composedSection = new ComposedReportSection(
            20L,
            "PURPOSE",
            "Purpose",
            SectionRequirement.OPTIONAL,
            ReportRenderType.PARAGRAPH,
            1,
            true,
            List.of(view),
            List.of(view.blocks().getFirst())
        );
        RenderedReportSection renderedSection = new RenderedReportSection(
            20L,
            "PURPOSE",
            "Purpose",
            SectionRequirement.OPTIONAL,
            ReportRenderType.PARAGRAPH,
            1,
            true,
            List.of(new RenderedReportBlock(1L, ReportContentBlockType.PARAGRAPH, 1, "<p>Customer facing content</p>", null, true, null, null, null))
        );
        given(versionRepository.findByReportContentDefinition_IdAndVersionNumber(1L, 1)).willReturn(Optional.of(version));
        given(sectionCompositionService.composeSections(anyList())).willReturn(List.of(composedSection));
        given(rendererSelectionService.render(ReportRenderType.PARAGRAPH, composedSection)).willReturn(renderedSection);

        ReportContentAdministrationService service = service();
        ReportContentPreviewView preview = service.preview(1L, 1);

        assertThat(preview.contentView().definitionId()).isEqualTo(1L);
        assertThat(preview.composedSections()).hasSize(1);
        assertThat(preview.renderedSections()).hasSize(1);
        verify(sectionCompositionService).composeSections(anyList());
        verify(rendererSelectionService).render(ReportRenderType.PARAGRAPH, composedSection);
    }

    @Test
    void createDelegatesThroughGovernanceAndReturnsSavedContent() {
        ReportContentDefinitionEntity definition = definition(1L, "PURPOSE_BLOCK", "Purpose block", 1, "PURPOSE");
        ReportContentVersionEntity version = version(definition, 1, ReportContentStatus.DRAFT);
        given(governanceService.createDefinition(any(), eq("admin"))).willReturn(definition);
        given(governanceService.createInitialVersion(eq(1L), any(), anyList(), eq("admin"))).willReturn(version);

        ReportContentAdministrationService service = service();
        ReportContentView saved = service.create(sampleForm(), "admin");

        assertThat(saved.definitionId()).isEqualTo(1L);
        assertThat(saved.versionNumber()).isEqualTo(1);
        verify(governanceService).createDefinition(any(), eq("admin"));
        verify(governanceService).createInitialVersion(eq(1L), any(), anyList(), eq("admin"));
        verify(governanceService, never()).updateDefinition(anyLong(), any(), any());
    }

    @Test
    void updateDelegatesThroughGovernanceAndSupportsRequestedLifecycle() {
        ReportContentDefinitionEntity definition = definition(1L, "PURPOSE_BLOCK", "Purpose block", 1, "PURPOSE");
        ReportContentVersionEntity editable = version(definition, 2, ReportContentStatus.REVIEW);
        given(versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(1L)).willReturn(List.of(editable));
        given(governanceService.updateDefinition(eq(1L), any(), eq("admin"))).willReturn(definition);
        given(governanceService.updateVersion(eq(102L), any(), anyList(), eq("admin"))).willReturn(editable);

        ReportContentForm updateForm = sampleForm();
        updateForm.setStatus(ReportContentStatus.REVIEW);

        ReportContentAdministrationService service = service();
        ReportContentView saved = service.update(1L, updateForm, "admin");

        assertThat(saved.status()).isEqualTo(ReportContentStatus.REVIEW);
        verify(governanceService).updateDefinition(eq(1L), any(), eq("admin"));
        verify(governanceService).updateVersion(eq(102L), any(), anyList(), eq("admin"));
        verify(governanceService, never()).approveVersion(anyLong(), any());
    }

    @Test
    void activateDeactivateAndReorderDelegateThroughGovernance() {
        ReportContentDefinitionEntity definition = definition(1L, "PURPOSE_BLOCK", "Purpose block", 1, "PURPOSE");
        ReportContentVersionEntity approved = version(definition, 2, ReportContentStatus.APPROVED);
        ReportContentVersionEntity active = version(definition, 2, ReportContentStatus.ACTIVE);
        ReportContentVersionEntity superseded = version(definition, 2, ReportContentStatus.SUPERSEDED);
        given(versionRepository.findByReportContentDefinition_IdAndVersionNumber(1L, 2)).willReturn(Optional.of(approved));
        given(versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(1L)).willReturn(List.of(approved));
        given(governanceService.activateVersion(102L, approved.getEffectiveFrom(), approved.getEffectiveTo(), "admin")).willReturn(active);
        given(governanceService.supersedeVersion(102L, "admin")).willReturn(superseded);
        given(governanceService.reorderDefinition(1L, 3, "admin")).willReturn(definition);

        ReportContentAdministrationService service = service();
        assertThat(service.activate(1L, 2, "admin").status()).isEqualTo(ReportContentStatus.ACTIVE);
        assertThat(service.deactivate(1L, 2, "admin").status()).isEqualTo(ReportContentStatus.SUPERSEDED);
        assertThat(service.reorder(1L, 3, "admin").definitionId()).isEqualTo(1L);
    }

    @Test
    void previewIsReadOnlyAndRejectsMissingVersion() {
        given(versionRepository.findByReportContentDefinition_IdAndVersionNumber(1L, 1)).willReturn(Optional.empty());

        ReportContentAdministrationService service = service();

        assertThatThrownBy(() -> service.preview(1L, 1))
            .isInstanceOf(ReportContentNotFoundException.class)
            .hasMessageContaining("not found");
        verifyNoInteractions(governanceService);
    }

    private ReportContentAdministrationService service() {
        return new ReportContentAdministrationServiceImpl(
            definitionRepository,
            versionRepository,
            governanceService,
            resolutionService,
            sectionCompositionService,
            rendererSelectionService,
            certificateTypeRepository,
            reportSectionDefinitionRepository
        );
    }

    private ReportContentDefinitionEntity definition(Long id, String code, String name, Integer displayOrder, String sectionCode) {
        ReportSectionDefinitionEntity section = ReportSectionDefinitionEntity.builder()
            .id(20L)
            .sectionCode(sectionCode)
            .sectionName(sectionCode + " section")
            .displayOrder(1)
            .enabled(true)
            .requiredFlag(false)
            .visible(true)
            .active(true)
            .build();
        return ReportContentDefinitionEntity.builder()
            .id(id)
            .contentCode(code)
            .contentName(name)
            .contentScope(ReportContentScope.GLOBAL)
            .reportSection(section)
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .displayOrder(displayOrder)
            .visible(true)
            .active(true)
            .versions(new ArrayList<>())
            .build();
    }

    private ReportContentVersionEntity version(ReportContentDefinitionEntity definition, int versionNumber, ReportContentStatus status) {
        ReportContentVersionEntity version = ReportContentVersionEntity.builder()
            .id((long) (versionNumber + 100))
            .reportContentDefinition(definition)
            .versionNumber(versionNumber)
            .status(status)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Purpose")
            .summary("Purpose summary")
            .richTextContent("<p>Customer facing content</p>")
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .blocks(new ArrayList<>())
            .build();
        if (definition.getVersions() != null) {
            definition.getVersions().add(version);
        }
        version.getBlocks().add(ReportContentBlockEntity.builder()
            .id((long) (versionNumber + 500))
            .reportContentVersion(version)
            .blockType(ReportContentBlockType.PARAGRAPH)
            .sequence(1)
            .textContent("<p>Customer facing content</p>")
            .visible(true)
            .build());
        return version;
    }

    private ReportContentForm sampleForm() {
        return ReportContentForm.builder()
            .definitionId(1L)
            .versionId(101L)
            .versionNumber(null)
            .contentCode("PURPOSE_BLOCK")
            .contentName("Purpose block")
            .contentScope(ReportContentScope.GLOBAL)
            .reportSectionId(20L)
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .visible(true)
            .active(true)
            .displayOrder(1)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Purpose")
            .summary("Purpose summary")
            .richTextContent("<p>Customer facing content</p>")
            .status(ReportContentStatus.DRAFT)
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .blocks(List.of(ReportContentBlockForm.builder()
                .blockType(ReportContentBlockType.PARAGRAPH)
                .sequence(1)
                .textContent("<p>Customer facing content</p>")
                .visible(true)
                .build()))
            .build();
    }
}

package com.crm.certificate.reportcontent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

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
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.repository.ReportContentBlockRepository;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportContentGovernanceServiceImplTest {

    @Mock
    private ReportContentDefinitionRepository definitionRepository;

    @Mock
    private ReportContentVersionRepository versionRepository;

    @Mock
    private ReportContentBlockRepository blockRepository;

    @Mock
    private CertificateTypeRepository certificateTypeRepository;

    @Mock
    private ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    @Mock
    private AuditService auditService;

    @Test
    void createDefinitionRejectsDuplicateContentCode() {
        given(definitionRepository.existsByContentCodeIgnoreCase("purpose_block")).willReturn(true);
        ReportContentGovernanceService service = service();

        assertThatThrownBy(() -> service.createDefinition(definitionRequest(), "admin"))
            .isInstanceOf(ReportContentConflictException.class)
            .hasMessageContaining("globally unique");

        verify(definitionRepository, never()).save(any());
    }

    @Test
    void createInitialVersionCreatesOrderedBlocksAndLogsAudit() {
        ReportContentDefinitionEntity definition = definition();
        given(definitionRepository.findById(1L)).willReturn(Optional.of(definition));
        given(versionRepository.save(any(ReportContentVersionEntity.class))).willAnswer(invocation -> {
            ReportContentVersionEntity version = invocation.getArgument(0);
            version.setId(9L);
            version.getBlocks().forEach(block -> block.setId((long) (block.getSequence() + 20)));
            return version;
        });
        ReportContentGovernanceService service = service();

        ReportContentVersionEntity saved = service.createInitialVersion(
            1L,
            versionRequest(),
            List.of(
                blockRequest(2, "Second block"),
                blockRequest(1, "First block")
            ),
            "admin"
        );

        assertThat(saved.getVersionNumber()).isEqualTo(1);
        assertThat(saved.getStatus()).isEqualTo(ReportContentStatus.DRAFT);
        assertThat(saved.getBlocks()).extracting(ReportContentBlockEntity::getSequence).containsExactly(1, 2);
        verify(auditService).logAuditEvent(
            org.mockito.ArgumentMatchers.isNull(),
            org.mockito.ArgumentMatchers.eq("CREATE"),
            org.mockito.ArgumentMatchers.eq("admin"),
            org.mockito.ArgumentMatchers.contains("Created initial report content version PURPOSE_BLOCK v1")
        );
    }

    @Test
    void updateVersionRejectsActiveVersionMutations() {
        ReportContentVersionEntity version = version(ReportContentStatus.ACTIVE, definition());
        given(versionRepository.findById(1L)).willReturn(Optional.of(version));
        ReportContentGovernanceService service = service();

        assertThatThrownBy(() -> service.updateVersion(1L, versionRequest(), List.of(blockRequest(1, "Updated")), "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("cannot be edited in place");
    }

    @Test
    void activateVersionRejectsEmptyRequiredContent() {
        ReportContentDefinitionEntity definition = definition();
        definition.setSectionRequirement(SectionRequirement.REQUIRED);
        ReportContentVersionEntity version = version(ReportContentStatus.APPROVED, definition);
        version.setRichTextContent(null);
        version.setBlocks(new ArrayList<>());
        given(versionRepository.findById(1L)).willReturn(Optional.of(version));
        ReportContentGovernanceService service = service();

        assertThatThrownBy(() -> service.activateVersion(1L, LocalDate.of(2026, 1, 1), null, "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("cannot be activated empty");

        verify(versionRepository, never()).save(any());
    }

    @Test
    void activateVersionRejectsOverlappingActiveVersions() {
        ReportContentDefinitionEntity definition = definition();
        ReportContentVersionEntity candidate = version(ReportContentStatus.APPROVED, definition);
        candidate.setEffectiveFrom(null);
        candidate.setEffectiveTo(null);
        ReportContentVersionEntity overlap = version(ReportContentStatus.ACTIVE, definition);
        overlap.setId(2L);
        overlap.setEffectiveFrom(LocalDate.of(2026, 1, 1));
        overlap.setEffectiveTo(LocalDate.of(2026, 12, 31));
        given(versionRepository.findById(1L)).willReturn(Optional.of(candidate));
        given(versionRepository.findActiveVersionsByDefinitionId(1L)).willReturn(List.of(overlap));
        ReportContentGovernanceService service = service();

        assertThatThrownBy(() -> service.activateVersion(1L, LocalDate.of(2026, 6, 1), null, "admin"))
            .isInstanceOf(ReportContentConflictException.class)
            .hasMessageContaining("Overlapping ACTIVE effective periods");
    }

    @Test
    void replaceBlocksRejectsNarrativeBlocksForSystemSections() {
        ReportContentDefinitionEntity definition = definition();
        definition.setSectionRequirement(SectionRequirement.SYSTEM);
        ReportContentVersionEntity version = version(ReportContentStatus.DRAFT, definition);
        given(versionRepository.findById(1L)).willReturn(Optional.of(version));
        ReportContentGovernanceService service = service();

        assertThatThrownBy(() -> service.replaceBlocks(1L, List.of(blockRequest(1, "Narrative")), "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("SYSTEM sections cannot accept editable narrative blocks");
    }

    @Test
    void lifecycleTransitionsFollowApprovedSequence() {
        ReportContentDefinitionEntity definition = definition();
        ReportContentVersionEntity version = version(ReportContentStatus.DRAFT, definition);
        given(versionRepository.findById(1L)).willReturn(Optional.of(version));
        given(versionRepository.save(any(ReportContentVersionEntity.class))).willAnswer(invocation -> invocation.getArgument(0));
        ReportContentGovernanceService service = service();

        ReportContentVersionEntity review = service.submitForReview(1L, "admin");
        assertThat(review.getStatus()).isEqualTo(ReportContentStatus.REVIEW);

        given(versionRepository.findById(1L)).willReturn(Optional.of(review));
        ReportContentVersionEntity approved = service.approveVersion(1L, "admin");
        assertThat(approved.getStatus()).isEqualTo(ReportContentStatus.APPROVED);
    }

    private ReportContentGovernanceService service() {
        return new ReportContentGovernanceServiceImpl(
            definitionRepository,
            versionRepository,
            blockRepository,
            certificateTypeRepository,
            reportSectionDefinitionRepository,
            auditService
        );
    }

    private ReportContentDefinitionRequest definitionRequest() {
        return new ReportContentDefinitionRequest(
            "purpose_block",
            "Purpose block",
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            Boolean.TRUE,
            1,
            Boolean.TRUE
        );
    }

    private ReportContentDefinitionEntity definition() {
        ReportSectionDefinitionEntity section = ReportSectionDefinitionEntity.builder()
            .id(20L)
            .sectionCode("PURPOSE")
            .sectionName("Purpose")
            .displayOrder(1)
            .enabled(true)
            .requiredFlag(false)
            .visible(true)
            .active(true)
            .build();
        CertificateTypeEntity certificateType = CertificateTypeEntity.builder()
            .id(10L)
            .typeCode("HV1")
            .typeName("Hardness HV1")
            .active(true)
            .displayOrder(1)
            .build();
        return ReportContentDefinitionEntity.builder()
            .id(1L)
            .contentCode("PURPOSE_BLOCK")
            .contentName("Purpose block")
            .contentScope(ReportContentScope.CERTIFICATE_TYPE)
            .certificateType(certificateType)
            .reportSection(section)
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .displayOrder(1)
            .active(true)
            .versions(new ArrayList<>())
            .build();
    }

    private ReportContentVersionRequest versionRequest() {
        return new ReportContentVersionRequest(
            "Purpose",
            "Purpose summary",
            "<p>Customer facing content</p>",
            ReportContentFormat.STRUCTURED,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        );
    }

    private ReportContentVersionEntity version(ReportContentStatus status, ReportContentDefinitionEntity definition) {
        return ReportContentVersionEntity.builder()
            .id(1L)
            .reportContentDefinition(definition)
            .versionNumber(1)
            .status(status)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Purpose")
            .summary("Purpose summary")
            .richTextContent("<p>Customer facing content</p>")
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .blocks(new ArrayList<>())
            .build();
    }

    private ReportContentBlockRequest blockRequest(int sequence, String text) {
        return new ReportContentBlockRequest(
            ReportContentBlockType.PARAGRAPH,
            sequence,
            text,
            null,
            Boolean.TRUE,
            null,
            null,
            null
        );
    }
}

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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportContentGovernanceValidationAdditionalTest {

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
    void createDefinitionRejectsCertificateTypeScopedContentWithoutCertificateType() {
        ReportContentGovernanceService service = service();

        ReportContentDefinitionRequest request = new ReportContentDefinitionRequest(
            "purpose_block",
            "Purpose block",
            ReportContentScope.CERTIFICATE_TYPE,
            null,
            20L,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            Boolean.TRUE,
            1,
            Boolean.TRUE
        );

        assertThatThrownBy(() -> service.createDefinition(request, "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("Certificate type is required for certificate-type scoped content");
        verify(reportSectionDefinitionRepository, never()).findById(any());
        verify(certificateTypeRepository, never()).findById(any());
    }

    @Test
    void createDefinitionRejectsGlobalContentWithCertificateTypeReference() {
        ReportContentGovernanceService service = service();

        ReportContentDefinitionRequest request = new ReportContentDefinitionRequest(
            "purpose_block",
            "Purpose block",
            ReportContentScope.GLOBAL,
            10L,
            20L,
            SectionRequirement.REQUIRED,
            ReportRenderType.PARAGRAPH,
            Boolean.TRUE,
            1,
            Boolean.TRUE
        );

        assertThatThrownBy(() -> service.createDefinition(request, "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("Global content must not reference a certificate type");
        verify(reportSectionDefinitionRepository, never()).findById(any());
        verify(certificateTypeRepository, never()).findById(any());
    }

    @Test
    void createInitialVersionRejectsInvalidEffectiveDateRange() {
        ReportContentDefinitionEntity definition = definition();
        given(definitionRepository.findById(1L)).willReturn(Optional.of(definition));
        ReportContentGovernanceService service = service();

        ReportContentVersionRequest request = new ReportContentVersionRequest(
            "Title",
            "Summary",
            "<p>Markup</p>",
            ReportContentFormat.STRUCTURED,
            LocalDate.of(2026, 12, 31),
            LocalDate.of(2026, 1, 1)
        );

        assertThatThrownBy(() -> service.createInitialVersion(1L, request, List.of(blockRequest(1, "Text")), "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("Effective to date cannot be before the effective from date");
        verify(versionRepository, never()).save(any());
    }

    @Test
    void createInitialVersionRejectsPlainTextMarkup() {
        ReportContentDefinitionEntity definition = definition();
        given(definitionRepository.findById(1L)).willReturn(Optional.of(definition));
        ReportContentGovernanceService service = service();

        ReportContentVersionRequest request = new ReportContentVersionRequest(
            "Title",
            "Summary",
            "<p>Markup</p>",
            ReportContentFormat.PLAIN_TEXT,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        );

        assertThatThrownBy(() -> service.createInitialVersion(1L, request, List.of(blockRequest(1, "Text")), "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("Plain text content cannot contain markup");
        verify(versionRepository, never()).save(any());
    }

    @Test
    void createInitialVersionRejectsIncompatibleBlockTypeForRenderType() {
        ReportContentDefinitionEntity definition = definition();
        definition.setRenderType(ReportRenderType.PARAGRAPH);
        given(definitionRepository.findById(1L)).willReturn(Optional.of(definition));
        ReportContentGovernanceService service = service();

        assertThatThrownBy(() -> service.createInitialVersion(1L, versionRequest(), List.of(blockRequest(1, ReportContentBlockType.BULLET_LIST, "Text")), "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("not compatible");
    }

    @Test
    void createInitialVersionRejectsDuplicateBlockSequences() {
        ReportContentDefinitionEntity definition = definition();
        given(definitionRepository.findById(1L)).willReturn(Optional.of(definition));
        ReportContentGovernanceService service = service();

        assertThatThrownBy(() -> service.createInitialVersion(
            1L,
            versionRequest(),
            List.of(blockRequest(1, "Text one"), blockRequest(1, "Text two")),
            "admin"
        )).isInstanceOf(ReportContentConflictException.class)
            .hasMessageContaining("Duplicate block sequence");
    }

    @Test
    void updateVersionRejectsInvalidLifecycleTransition() {
        ReportContentDefinitionEntity definition = definition();
        ReportContentVersionEntity version = version(ReportContentStatus.ACTIVE, definition);
        given(versionRepository.findById(1L)).willReturn(Optional.of(version));
        ReportContentGovernanceService service = service();

        assertThatThrownBy(() -> service.submitForReview(1L, "admin"))
            .isInstanceOf(ReportContentValidationException.class)
            .hasMessageContaining("Transition from ACTIVE to REVIEW is not allowed");
    }

    @Test
    void validationFailureDoesNotMutateRequestValues() {
        ReportContentDefinitionEntity definition = definition();
        given(definitionRepository.findById(1L)).willReturn(Optional.of(definition));
        ReportContentGovernanceService service = service();

        ReportContentVersionRequest request = new ReportContentVersionRequest(
            "Title",
            "Summary",
            "<script>alert(1)</script>",
            ReportContentFormat.STRUCTURED,
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31)
        );

        assertThatThrownBy(() -> service.createInitialVersion(1L, request, List.of(blockRequest(1, "Text")), "admin"))
            .isInstanceOf(ReportContentValidationException.class);

        assertThat(request.title()).isEqualTo("Title");
        assertThat(request.summary()).isEqualTo("Summary");
        assertThat(request.richTextContent()).isEqualTo("<script>alert(1)</script>");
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
            .renderType(ReportRenderType.TECHNICAL_SPECIFICATIONS)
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
        return blockRequest(sequence, ReportContentBlockType.PARAGRAPH, text);
    }

    private ReportContentBlockRequest blockRequest(int sequence, ReportContentBlockType blockType, String text) {
        return new ReportContentBlockRequest(
            blockType,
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

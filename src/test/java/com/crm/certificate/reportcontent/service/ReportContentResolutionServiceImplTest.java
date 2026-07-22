package com.crm.certificate.reportcontent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.reportcontent.repository.ReportContentVersionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportContentResolutionServiceImplTest {

    @Mock
    private ReportContentDefinitionRepository definitionRepository;

    @Mock
    private ReportContentVersionRepository versionRepository;

    @Mock
    private CertificateTypeRepository certificateTypeRepository;

    @Mock
    private ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    @Test
    void resolveContentReturnsCertificateTypeSpecificContentWhenAvailable() {
        CertificateTypeEntity certificateType = certificateType(10L, "HV1");
        ReportSectionDefinitionEntity section = section(20L, "PURPOSE");
        ReportContentDefinitionEntity specificDefinition = definition(101L, ReportContentScope.CERTIFICATE_TYPE, certificateType, section, 1);
        ReportContentVersionEntity specificVersion = version(201L, specificDefinition, 3, ReportContentStatus.ACTIVE);

        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportSectionDefinitionRepository.findBySectionCodeIgnoreCase("PURPOSE")).willReturn(Optional.of(section));
        given(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L
        )).willReturn(List.of(specificDefinition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(101L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of(specificVersion));

        ReportContentResolutionService service = service();
        List<ReportContentVersionEntity> resolved = service.resolveContent("HV1", "PURPOSE", LocalDate.of(2026, 6, 1));

        assertThat(resolved).extracting(ReportContentVersionEntity::getId).containsExactly(201L);
        verify(definitionRepository, never()).findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            eq(ReportContentScope.GLOBAL),
            anyLong()
        );
    }

    @Test
    void resolveContentDoesNotFallbackToGlobalWhenSpecificContentExists() {
        CertificateTypeEntity certificateType = certificateType(10L, "HV1");
        ReportSectionDefinitionEntity section = section(20L, "PURPOSE");
        ReportContentDefinitionEntity specificDefinition = definition(101L, ReportContentScope.CERTIFICATE_TYPE, certificateType, section, 1);
        ReportContentVersionEntity specificVersion = version(201L, specificDefinition, 3, ReportContentStatus.ACTIVE);

        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportSectionDefinitionRepository.findBySectionCodeIgnoreCase("PURPOSE")).willReturn(Optional.of(section));
        given(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L
        )).willReturn(List.of(specificDefinition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(101L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of(specificVersion));

        ReportContentResolutionService service = service();
        List<ReportContentVersionEntity> resolved = service.resolveContent("HV1", "PURPOSE", LocalDate.of(2026, 6, 1));

        assertThat(resolved).hasSize(1);
        verify(definitionRepository, never()).findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            eq(ReportContentScope.GLOBAL),
            anyLong()
        );
    }

    @Test
    void resolveContentFallsBackToGlobalContentWhenSpecificContentIsMissing() {
        CertificateTypeEntity certificateType = certificateType(10L, "HV1");
        ReportSectionDefinitionEntity section = section(20L, "PURPOSE");
        ReportContentDefinitionEntity specificDefinition = definition(101L, ReportContentScope.CERTIFICATE_TYPE, certificateType, section, 1);
        ReportContentDefinitionEntity globalDefinition = definition(102L, ReportContentScope.GLOBAL, null, section, 2);
        ReportContentVersionEntity globalVersion = version(202L, globalDefinition, 2, ReportContentStatus.ACTIVE);

        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportSectionDefinitionRepository.findBySectionCodeIgnoreCase("PURPOSE")).willReturn(Optional.of(section));
        given(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L
        )).willReturn(List.of(specificDefinition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(101L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of());
        given(definitionRepository.findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.GLOBAL,
            20L
        )).willReturn(List.of(globalDefinition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(102L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of(globalVersion));

        ReportContentResolutionService service = service();
        List<ReportContentVersionEntity> resolved = service.resolveContent("HV1", "PURPOSE", LocalDate.of(2026, 6, 1));

        assertThat(resolved).extracting(ReportContentVersionEntity::getId).containsExactly(202L);
    }

    @Test
    void resolveContentReturnsEmptyWhenNoEligibleContentExists() {
        CertificateTypeEntity certificateType = certificateType(10L, "HV1");
        ReportSectionDefinitionEntity section = section(20L, "PURPOSE");
        ReportContentDefinitionEntity specificDefinition = definition(101L, ReportContentScope.CERTIFICATE_TYPE, certificateType, section, 1);

        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportSectionDefinitionRepository.findBySectionCodeIgnoreCase("PURPOSE")).willReturn(Optional.of(section));
        given(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L
        )).willReturn(List.of(specificDefinition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(101L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of());
        given(definitionRepository.findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.GLOBAL,
            20L
        )).willReturn(List.of());

        ReportContentResolutionService service = service();
        List<ReportContentVersionEntity> resolved = service.resolveContent("HV1", "PURPOSE", LocalDate.of(2026, 6, 1));

        assertThat(resolved).isEmpty();
    }

    @Test
    void resolveContentRejectsOverlappingCertificateTypeVersions() {
        CertificateTypeEntity certificateType = certificateType(10L, "HV1");
        ReportSectionDefinitionEntity section = section(20L, "PURPOSE");
        ReportContentDefinitionEntity specificDefinition = definition(101L, ReportContentScope.CERTIFICATE_TYPE, certificateType, section, 1);
        ReportContentVersionEntity first = version(201L, specificDefinition, 2, ReportContentStatus.ACTIVE);
        ReportContentVersionEntity second = version(202L, specificDefinition, 3, ReportContentStatus.ACTIVE);

        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportSectionDefinitionRepository.findBySectionCodeIgnoreCase("PURPOSE")).willReturn(Optional.of(section));
        given(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L
        )).willReturn(List.of(specificDefinition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(101L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of(second, first));

        ReportContentResolutionService service = service();

        assertThatThrownBy(() -> service.resolveContent("HV1", "PURPOSE", LocalDate.of(2026, 6, 1)))
            .isInstanceOf(ReportContentConflictException.class)
            .hasMessageContaining("Overlapping ACTIVE effective periods");
    }

    @Test
    void resolveContentRejectsOverlappingGlobalVersions() {
        CertificateTypeEntity certificateType = certificateType(10L, "HV1");
        ReportSectionDefinitionEntity section = section(20L, "PURPOSE");
        ReportContentDefinitionEntity globalDefinition = definition(102L, ReportContentScope.GLOBAL, null, section, 1);
        ReportContentVersionEntity first = version(201L, globalDefinition, 2, ReportContentStatus.ACTIVE);
        ReportContentVersionEntity second = version(202L, globalDefinition, 3, ReportContentStatus.ACTIVE);

        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportSectionDefinitionRepository.findBySectionCodeIgnoreCase("PURPOSE")).willReturn(Optional.of(section));
        given(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L
        )).willReturn(List.of());
        given(definitionRepository.findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.GLOBAL,
            20L
        )).willReturn(List.of(globalDefinition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(102L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of(first, second));

        ReportContentResolutionService service = service();

        assertThatThrownBy(() -> service.resolveContent("HV1", "PURPOSE", LocalDate.of(2026, 6, 1)))
            .isInstanceOf(ReportContentConflictException.class)
            .hasMessageContaining("Overlapping ACTIVE effective periods");
    }

    @Test
    void resolveContentIsDeterministicIndependentOfDefinitionOrdering() {
        CertificateTypeEntity certificateType = certificateType(10L, "HV1");
        ReportSectionDefinitionEntity section = section(20L, "PURPOSE");
        ReportContentDefinitionEntity laterDefinition = definition(102L, ReportContentScope.GLOBAL, null, section, 20);
        ReportContentDefinitionEntity earlierDefinition = definition(101L, ReportContentScope.GLOBAL, null, section, 10);
        ReportContentVersionEntity laterVersion = version(202L, laterDefinition, 2, ReportContentStatus.ACTIVE);
        ReportContentVersionEntity earlierVersion = version(201L, earlierDefinition, 1, ReportContentStatus.ACTIVE);

        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportSectionDefinitionRepository.findBySectionCodeIgnoreCase("PURPOSE")).willReturn(Optional.of(section));
        given(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L
        )).willReturn(List.of());
        given(definitionRepository.findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.GLOBAL,
            20L
        )).willReturn(List.of(laterDefinition, earlierDefinition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(101L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of(earlierVersion));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(102L, LocalDate.of(2026, 6, 1)))
            .willReturn(List.of(laterVersion));

        ReportContentResolutionService service = service();
        List<ReportContentVersionEntity> resolved = service.resolveContent("HV1", "PURPOSE", LocalDate.of(2026, 6, 1));

        assertThat(resolved).extracting(ReportContentVersionEntity::getId).containsExactly(201L, 202L);
    }

    @Test
    void resolveActiveContentDoesNotMutateLifecycleState() {
        CertificateTypeEntity certificateType = certificateType(10L, "HV1");
        ReportSectionDefinitionEntity section = section(20L, "PURPOSE");
        ReportContentDefinitionEntity definition = definition(101L, ReportContentScope.CERTIFICATE_TYPE, certificateType, section, 1);
        ReportContentVersionEntity activeVersion = version(201L, definition, 1, ReportContentStatus.ACTIVE);
        activeVersion.setEffectiveFrom(LocalDate.of(2020, 1, 1));
        activeVersion.setEffectiveTo(LocalDate.of(2030, 12, 31));

        given(certificateTypeRepository.findByTypeCodeIgnoreCase("HV1")).willReturn(Optional.of(certificateType));
        given(reportSectionDefinitionRepository.findBySectionCodeIgnoreCase("PURPOSE")).willReturn(Optional.of(section));
        given(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            10L,
            20L
        )).willReturn(List.of(definition));
        given(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(eq(101L), any(LocalDate.class)))
            .willReturn(List.of(activeVersion));

        ReportContentResolutionService service = service();
        List<ReportContentVersionEntity> resolved = service.resolveActiveContent("HV1", "PURPOSE");

        assertThat(resolved).extracting(ReportContentVersionEntity::getId).containsExactly(201L);
        verify(versionRepository, never()).save(any());
        verify(definitionRepository, never()).save(any());
    }

    @Test
    void resolvePreviewContentReturnsHistoricalVersionWithoutMutation() {
        ReportContentDefinitionEntity definition = definition(101L, ReportContentScope.GLOBAL, null, section(20L, "PURPOSE"), 1);
        ReportContentVersionEntity previewVersion = version(201L, definition, 4, ReportContentStatus.ARCHIVED);

        given(versionRepository.findByReportContentDefinition_IdAndVersionNumber(101L, 4)).willReturn(Optional.of(previewVersion));

        ReportContentResolutionService service = service();
        Optional<ReportContentVersionEntity> resolved = service.resolvePreviewContent(101L, 4);

        assertThat(resolved).containsSame(previewVersion);
        verify(versionRepository, never()).save(any());
        verifyNoInteractions(definitionRepository);
    }

    @ParameterizedTest
    @EnumSource(value = ReportContentStatus.class, names = {"DRAFT", "REVIEW", "APPROVED", "ACTIVE", "SUPERSEDED", "ARCHIVED"})
    void resolvePreviewContentReturnsRequestedLifecycleVersionWithoutMutation(ReportContentStatus status) {
        ReportContentDefinitionEntity definition = definition(101L, ReportContentScope.GLOBAL, null, section(20L, "PURPOSE"), 1);
        ReportContentVersionEntity previewVersion = version(201L, definition, 4, status);

        given(versionRepository.findByReportContentDefinition_IdAndVersionNumber(101L, 4)).willReturn(Optional.of(previewVersion));

        ReportContentResolutionService service = service();
        Optional<ReportContentVersionEntity> resolved = service.resolvePreviewContent(101L, 4);

        assertThat(resolved).containsSame(previewVersion);
        verify(versionRepository, never()).save(any());
        verifyNoInteractions(definitionRepository);
    }

    @Test
    void resolveContentRejectsInvalidParameters() {
        ReportContentResolutionService service = service();

        assertThatThrownBy(() -> service.resolveContent(" ", "PURPOSE", LocalDate.of(2026, 6, 1)))
            .isInstanceOf(ReportContentValidationException.class);
        assertThatThrownBy(() -> service.resolveContent("HV1", null, LocalDate.of(2026, 6, 1)))
            .isInstanceOf(ReportContentValidationException.class);
        assertThatThrownBy(() -> service.resolveContent("HV1", "PURPOSE", null))
            .isInstanceOf(ReportContentValidationException.class);
        assertThatThrownBy(() -> service.resolvePreviewContent(null, 1))
            .isInstanceOf(ReportContentValidationException.class);
        assertThatThrownBy(() -> service.resolvePreviewContent(1L, 0))
            .isInstanceOf(ReportContentValidationException.class);
    }

    private ReportContentResolutionService service() {
        return new ReportContentResolutionServiceImpl(
            definitionRepository,
            versionRepository,
            certificateTypeRepository,
            reportSectionDefinitionRepository
        );
    }

    private CertificateTypeEntity certificateType(Long id, String typeCode) {
        return CertificateTypeEntity.builder()
            .id(id)
            .typeCode(typeCode)
            .typeName(typeCode + " type")
            .displayOrder(1)
            .active(true)
            .build();
    }

    private ReportSectionDefinitionEntity section(Long id, String sectionCode) {
        return ReportSectionDefinitionEntity.builder()
            .id(id)
            .sectionCode(sectionCode)
            .sectionName(sectionCode + " section")
            .displayOrder(1)
            .enabled(true)
            .requiredFlag(false)
            .visible(true)
            .active(true)
            .build();
    }

    private ReportContentDefinitionEntity definition(
        Long id,
        ReportContentScope scope,
        CertificateTypeEntity certificateType,
        ReportSectionDefinitionEntity section,
        int displayOrder
    ) {
        return ReportContentDefinitionEntity.builder()
            .id(id)
            .contentCode("CONTENT_" + id)
            .contentName("Content " + id)
            .contentScope(scope)
            .certificateType(certificateType)
            .reportSection(section)
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .visible(true)
            .displayOrder(displayOrder)
            .active(true)
            .build();
    }

    private ReportContentVersionEntity version(
        Long id,
        ReportContentDefinitionEntity definition,
        int versionNumber,
        ReportContentStatus status
    ) {
        return ReportContentVersionEntity.builder()
            .id(id)
            .reportContentDefinition(definition)
            .versionNumber(versionNumber)
            .status(status)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Title " + id)
            .summary("Summary " + id)
            .richTextContent("<p>Safe content</p>")
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .build();
    }
}

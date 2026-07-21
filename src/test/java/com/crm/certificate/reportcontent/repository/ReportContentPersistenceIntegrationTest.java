package com.crm.certificate.reportcontent.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.reportcontent.entity.ReportContentBlockEntity;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest(properties = {
    "spring.flyway.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ReportContentPersistenceIntegrationTest {

    @Autowired
    private ReportContentDefinitionRepository definitionRepository;

    @Autowired
    private ReportContentVersionRepository versionRepository;

    @Autowired
    private ReportContentBlockRepository blockRepository;

    @Autowired
    private CertificateTypeRepository certificateTypeRepository;

    @Autowired
    private ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    @Test
    void persistsRelationshipsAndOrderedBlocks() {
        CertificateTypeEntity certificateType = certificateTypeRepository.save(certificateType());
        ReportSectionDefinitionEntity section = reportSectionDefinitionRepository.save(section());

        ReportContentDefinitionEntity definition = definitionRepository.save(definition(certificateType, section));
        ReportContentVersionEntity version = versionRepository.save(version(definition));
        blockRepository.saveAll(List.of(
            block(version, 2, "Second"),
            block(version, 1, "First")
        ));

        ReportContentDefinitionEntity loadedDefinition = definitionRepository.findByContentCodeIgnoreCase("PURPOSE_BLOCK")
            .orElseThrow();
        assertThat(loadedDefinition.getCertificateType().getTypeCode()).isEqualTo("HV1");
        assertThat(loadedDefinition.getReportSection().getSectionCode()).isEqualTo("PURPOSE");
        assertThat(versionRepository.findByReportContentDefinition_IdOrderByVersionNumberDesc(loadedDefinition.getId()))
            .extracting(ReportContentVersionEntity::getVersionNumber)
            .containsExactly(1);
        assertThat(blockRepository.findByReportContentVersion_IdOrderBySequenceAscIdAsc(version.getId()))
            .extracting(ReportContentBlockEntity::getSequence)
            .containsExactly(1, 2);
    }

    @Test
    void rejectsDuplicateContentCode() {
        CertificateTypeEntity certificateType = certificateTypeRepository.save(certificateType());
        ReportSectionDefinitionEntity section = reportSectionDefinitionRepository.save(section());
        definitionRepository.save(definition(certificateType, section));

        ReportContentDefinitionEntity duplicate = definition(certificateType, section);
        duplicate.setContentName("Duplicate");

        assertThatThrownBy(() -> {
            definitionRepository.saveAndFlush(duplicate);
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsDuplicateVersionNumberPerDefinition() {
        CertificateTypeEntity certificateType = certificateTypeRepository.save(certificateType());
        ReportSectionDefinitionEntity section = reportSectionDefinitionRepository.save(section());
        ReportContentDefinitionEntity definition = definitionRepository.save(definition(certificateType, section));
        versionRepository.save(version(definition));

        ReportContentVersionEntity duplicate = version(definition);
        duplicate.setSummary("Duplicate version");

        assertThatThrownBy(() -> {
            versionRepository.saveAndFlush(duplicate);
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void supportsGlobalAndCertificateTypeScopedPersistence() {
        ReportSectionDefinitionEntity section = reportSectionDefinitionRepository.save(section());
        CertificateTypeEntity certificateType = certificateTypeRepository.save(certificateType());

        ReportContentDefinitionEntity global = definition(null, section);
        global.setContentScope(ReportContentScope.GLOBAL);
        global.setCertificateType(null);
        global.setContentCode("GLOBAL_SCOPE");
        global.setDisplayOrder(2);
        definitionRepository.saveAndFlush(global);

        ReportContentDefinitionEntity certificateScoped = definition(certificateType, section);
        definitionRepository.saveAndFlush(certificateScoped);

        assertThat(definitionRepository.findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.GLOBAL,
            section.getId()
        )).extracting(ReportContentDefinitionEntity::getContentCode).containsExactly("GLOBAL_SCOPE");
        assertThat(definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
            ReportContentScope.CERTIFICATE_TYPE,
            certificateType.getId(),
            section.getId()
        )).extracting(ReportContentDefinitionEntity::getContentCode).containsExactly("PURPOSE_BLOCK");
    }

    @Test
    void findActiveVersionsByGenerationDateHonoursUpperBoundary() {
        CertificateTypeEntity certificateType = certificateTypeRepository.save(certificateType());
        ReportSectionDefinitionEntity section = reportSectionDefinitionRepository.save(section());
        ReportContentDefinitionEntity definition = definitionRepository.save(definition(certificateType, section));

        ReportContentVersionEntity active = version(definition);
        active.setVersionNumber(1);
        active.setStatus(ReportContentStatus.ACTIVE);
        active.setEffectiveFrom(LocalDate.of(2026, 1, 1));
        active.setEffectiveTo(LocalDate.of(2026, 6, 1));
        versionRepository.saveAndFlush(active);

        ReportContentVersionEntity draft = version(definition);
        draft.setVersionNumber(2);
        draft.setStatus(ReportContentStatus.DRAFT);
        draft.setEffectiveFrom(LocalDate.of(2026, 1, 1));
        draft.setEffectiveTo(LocalDate.of(2026, 6, 1));
        versionRepository.saveAndFlush(draft);

        assertThat(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(definition.getId(), LocalDate.of(2026, 6, 1)))
            .extracting(ReportContentVersionEntity::getVersionNumber)
            .containsExactly(1);
    }

    @Test
    void findActiveVersionsByGenerationDateSupportsNullEffectiveFromAndOpenEndedEffectiveTo() {
        CertificateTypeEntity certificateType = certificateTypeRepository.save(certificateType());
        ReportSectionDefinitionEntity section = reportSectionDefinitionRepository.save(section());
        ReportContentDefinitionEntity definition = definitionRepository.save(definition(certificateType, section));

        ReportContentVersionEntity active = version(definition);
        active.setVersionNumber(1);
        active.setStatus(ReportContentStatus.ACTIVE);
        active.setEffectiveFrom(null);
        active.setEffectiveTo(null);
        versionRepository.saveAndFlush(active);

        ReportContentVersionEntity draft = version(definition);
        draft.setVersionNumber(2);
        draft.setStatus(ReportContentStatus.DRAFT);
        draft.setEffectiveFrom(null);
        draft.setEffectiveTo(null);
        versionRepository.saveAndFlush(draft);

        assertThat(versionRepository.findActiveVersionsByDefinitionAndGenerationDate(definition.getId(), LocalDate.of(2026, 6, 1)))
            .extracting(ReportContentVersionEntity::getVersionNumber)
            .containsExactly(1);
    }

    private CertificateTypeEntity certificateType() {
        return CertificateTypeEntity.builder()
            .typeCode("HV1")
            .typeName("Hardness HV1")
            .displayOrder(1)
            .active(true)
            .build();
    }

    private ReportSectionDefinitionEntity section() {
        return ReportSectionDefinitionEntity.builder()
            .sectionCode("PURPOSE")
            .sectionName("Purpose")
            .displayOrder(1)
            .enabled(true)
            .requiredFlag(false)
            .visible(true)
            .active(true)
            .build();
    }

    private ReportContentDefinitionEntity definition(CertificateTypeEntity certificateType, ReportSectionDefinitionEntity section) {
        return ReportContentDefinitionEntity.builder()
            .contentCode("PURPOSE_BLOCK")
            .contentName("Purpose block")
            .contentScope(certificateType == null ? ReportContentScope.GLOBAL : ReportContentScope.CERTIFICATE_TYPE)
            .certificateType(certificateType)
            .reportSection(section)
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .visible(true)
            .displayOrder(1)
            .active(true)
            .build();
    }

    private ReportContentVersionEntity version(ReportContentDefinitionEntity definition) {
        return ReportContentVersionEntity.builder()
            .reportContentDefinition(definition)
            .versionNumber(1)
            .status(ReportContentStatus.DRAFT)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Purpose")
            .summary("Purpose summary")
            .richTextContent("<p>Customer facing content</p>")
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .build();
    }

    private ReportContentBlockEntity block(ReportContentVersionEntity version, int sequence, String text) {
        return ReportContentBlockEntity.builder()
            .reportContentVersion(version)
            .blockType(ReportContentBlockType.PARAGRAPH)
            .sequence(sequence)
            .textContent(text)
            .visible(true)
            .build();
    }
}

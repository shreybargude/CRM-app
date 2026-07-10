package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.crm.certificate.admin.dto.ReportSectionForm;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.admin.service.ReportSectionDefinitionServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;

@ExtendWith(MockitoExtension.class)
class ReportSectionDefinitionServiceImplTest {

    @Mock
    private ReportSectionDefinitionRepository repository;

    @Mock
    private AuditService auditService;

    @Test
    void searchFiltersByCodeAndName() {
        ReportSectionDefinitionServiceImpl service = new ReportSectionDefinitionServiceImpl(repository, auditService);
        given(repository.findAll(any(org.springframework.data.jpa.domain.Specification.class), any(org.springframework.data.domain.Pageable.class)))
            .willReturn(new PageImpl<>(java.util.List.of(sampleEntity())));

        var page = service.search("header", "header", 0, 20);

        assertThat(page.getContent()).hasSize(1);
    }

    @Test
    void deactivateDisablesSection() {
        ReportSectionDefinitionServiceImpl service = new ReportSectionDefinitionServiceImpl(repository, auditService);
        ReportSectionDefinitionEntity entity = sampleEntity();
        given(repository.findById(1L)).willReturn(Optional.of(entity));
        given(repository.save(any(ReportSectionDefinitionEntity.class))).willAnswer(inv -> inv.getArgument(0));

        var form = service.deactivate(1L, "admin");

        assertThat(form.getEnabled()).isFalse();
        assertThat(form.getActive()).isTrue();
    }

    private ReportSectionDefinitionEntity sampleEntity() {
        return ReportSectionDefinitionEntity.builder()
            .id(1L)
            .sectionCode("HEADER")
            .sectionName("Header")
            .displayOrder(1)
            .enabled(true)
            .requiredFlag(false)
            .visible(true)
            .active(true)
            .build();
    }
}

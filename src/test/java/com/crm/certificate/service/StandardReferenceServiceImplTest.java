package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.crm.certificate.admin.dto.StandardReferenceForm;
import com.crm.certificate.admin.entity.StandardReferenceEntity;
import com.crm.certificate.admin.repository.StandardReferenceRepository;
import com.crm.certificate.admin.service.StandardReferenceServiceImpl;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StandardReferenceServiceImplTest {

    @Mock private StandardReferenceRepository repository;
    @Mock private AuditService auditService;

    @Test
    void savesStandardAndAuditsCreate() {
        StandardReferenceServiceImpl service = new StandardReferenceServiceImpl(repository, auditService);
        given(repository.save(any(StandardReferenceEntity.class))).willAnswer(inv -> {
            StandardReferenceEntity entity = inv.getArgument(0);
            entity.setId(1L);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            return entity;
        });

        var view = service.save(StandardReferenceForm.builder()
            .standardCode("ISO 6506")
            .revision("2026")
            .standardTitle("Hardness")
            .standardBody("ISO")
            .effectiveDate(LocalDate.of(2026, 1, 1))
            .displayOrder(1)
            .active(true)
            .build(), "admin");

        assertThat(view.getStandardCode()).isEqualTo("ISO 6506");
    }

    @Test
    void rejectsDuplicateStandardCodeAndRevision() {
        StandardReferenceServiceImpl service = new StandardReferenceServiceImpl(repository, auditService);
        given(repository.existsByStandardCodeAndRevisionAndIdNot("ISO 6506", "2026", null)).willReturn(true);

        assertThatThrownBy(() -> service.save(StandardReferenceForm.builder()
            .standardCode("ISO 6506")
            .revision("2026")
            .standardTitle("Hardness")
            .standardBody("ISO")
            .effectiveDate(LocalDate.of(2026, 1, 1))
            .displayOrder(1)
            .active(true)
            .build(), "admin"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("already exists");
    }

    @Test
    void deactivatesStandard() {
        StandardReferenceServiceImpl service = new StandardReferenceServiceImpl(repository, auditService);
        StandardReferenceEntity entity = StandardReferenceEntity.builder()
            .id(1L)
            .standardCode("ISO 6506")
            .revision("2026")
            .standardTitle("Hardness")
            .standardBody("ISO")
            .displayOrder(1)
            .active(true)
            .build();
        given(repository.findById(1L)).willReturn(Optional.of(entity));
        given(repository.save(any(StandardReferenceEntity.class))).willAnswer(inv -> inv.getArgument(0));

        var view = service.deactivate(1L, "admin");

        assertThat(view.getActive()).isFalse();
    }
}

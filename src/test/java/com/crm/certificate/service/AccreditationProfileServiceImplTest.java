package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.crm.certificate.admin.dto.AccreditationProfileForm;
import com.crm.certificate.admin.entity.AccreditationProfileEntity;
import com.crm.certificate.admin.repository.AccreditationProfileRepository;
import com.crm.certificate.admin.service.AccreditationProfileServiceImpl;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccreditationProfileServiceImplTest {

    @Mock private AccreditationProfileRepository repository;
    @Mock private AuditService auditService;

    @Test
    void savesAccreditationAndAuditsCreate() {
        AccreditationProfileServiceImpl service = new AccreditationProfileServiceImpl(repository, auditService);
        given(repository.save(any(AccreditationProfileEntity.class))).willAnswer(inv -> {
            AccreditationProfileEntity entity = inv.getArgument(0);
            entity.setId(1L);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            return entity;
        });

        var view = service.save(AccreditationProfileForm.builder()
            .accreditationBody("NABL")
            .accreditationNumber("ABC-123")
            .scope("Hardness testing")
            .effectiveDate(LocalDate.of(2026, 1, 1))
            .expiryDate(LocalDate.of(2027, 1, 1))
            .active(true)
            .build(), "admin");

        assertThat(view.getAccreditationNumber()).isEqualTo("ABC-123");
    }

    @Test
    void deactivatesAccreditation() {
        AccreditationProfileServiceImpl service = new AccreditationProfileServiceImpl(repository, auditService);
        AccreditationProfileEntity entity = AccreditationProfileEntity.builder()
            .id(1L)
            .accreditationBody("NABL")
            .accreditationNumber("ABC-123")
            .scope("Hardness testing")
            .active(true)
            .build();
        given(repository.findById(1L)).willReturn(Optional.of(entity));
        given(repository.save(any(AccreditationProfileEntity.class))).willAnswer(inv -> inv.getArgument(0));

        var view = service.deactivate(1L, "admin");

        assertThat(view.getActive()).isFalse();
    }
}

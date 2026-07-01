package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.crm.certificate.admin.dto.CertificateTypeForm;
import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.service.CertificateTypeServiceImpl;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CertificateTypeServiceImplTest {

    @Mock
    private CertificateTypeRepository repository;

    @Mock
    private AuditService auditService;

    @Test
    void savesCertificateTypeAndAuditsCreate() {
        CertificateTypeServiceImpl service = new CertificateTypeServiceImpl(repository, auditService);
        CertificateTypeForm form = CertificateTypeForm.builder()
            .typeCode("HV1")
            .typeName("HV1")
            .displayOrder(1)
            .active(true)
            .build();

        given(repository.existsByTypeCodeIgnoreCase("HV1")).willReturn(false);
        given(repository.existsByDisplayOrder(1)).willReturn(false);
        given(repository.save(any(CertificateTypeEntity.class))).willAnswer(invocation -> {
            CertificateTypeEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            entity.setCreatedAt(LocalDateTime.of(2026, 7, 1, 10, 0));
            entity.setUpdatedAt(LocalDateTime.of(2026, 7, 1, 10, 0));
            return entity;
        });

        var view = service.saveCertificateType(form, "admin");

        assertThat(view.typeCode()).isEqualTo("HV1");
        verify(auditService).logAuditEvent(null, "CREATE", "admin", "Created certificate type HV1");
    }

    @Test
    void deactivatesCertificateTypeAndAuditsAction() {
        CertificateTypeEntity entity = CertificateTypeEntity.builder()
            .id(1L)
            .typeCode("HV1")
            .typeName("HV1")
            .displayOrder(1)
            .active(true)
            .build();
        given(repository.findById(1L)).willReturn(Optional.of(entity));
        given(repository.save(any(CertificateTypeEntity.class))).willAnswer(invocation -> invocation.getArgument(0));

        CertificateTypeServiceImpl service = new CertificateTypeServiceImpl(repository, auditService);
        var view = service.deactivateCertificateType(1L, "admin");

        assertThat(view.active()).isFalse();
        verify(auditService).logAuditEvent(null, "DEACTIVATE", "admin", "Deactivated certificate type HV1");
    }
}

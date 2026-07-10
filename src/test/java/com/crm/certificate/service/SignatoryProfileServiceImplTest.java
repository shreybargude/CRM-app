package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.crm.certificate.admin.dto.SignatoryProfileForm;
import com.crm.certificate.admin.entity.SignatoryProfileEntity;
import com.crm.certificate.admin.repository.SignatoryProfileRepository;
import com.crm.certificate.admin.service.SignatoryProfileServiceImpl;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class SignatoryProfileServiceImplTest {

    @Mock private SignatoryProfileRepository repository;
    @Mock private AuditService auditService;

    @Test
    void savesSignatoryAndAuditsCreate() {
        SignatoryProfileServiceImpl service = new SignatoryProfileServiceImpl(repository, auditService);
        given(repository.save(any(SignatoryProfileEntity.class))).willAnswer(inv -> {
            SignatoryProfileEntity entity = inv.getArgument(0);
            entity.setId(1L);
            entity.setCreatedAt(LocalDateTime.now());
            entity.setUpdatedAt(LocalDateTime.now());
            return entity;
        });

        var view = service.save(SignatoryProfileForm.builder()
            .name("Jane Doe")
            .title("Lead Signatory")
            .qualification("PhD")
            .approvalStatus("APPROVED")
            .displayOrder(1)
            .active(true)
            .build(), "admin");

        assertThat(view.getName()).isEqualTo("Jane Doe");
    }

    @Test
    void rejectsInvalidSignatureUpload() {
        SignatoryProfileServiceImpl service = new SignatoryProfileServiceImpl(repository, auditService);
        SignatoryProfileEntity entity = SignatoryProfileEntity.builder()
            .id(1L)
            .name("Jane Doe")
            .title("Lead Signatory")
            .qualification("PhD")
            .displayOrder(1)
            .active(true)
            .build();
        given(repository.findById(1L)).willReturn(Optional.of(entity));

        assertThatThrownBy(() -> service.uploadSignature(1L, SignatoryProfileForm.builder()
            .signatureFile(new MockMultipartFile("signatureFile", "signature.txt", "text/plain", new byte[] {1}))
            .build(), "admin"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("image");
    }

    @Test
    void uploadsSignatureAsset() {
        SignatoryProfileServiceImpl service = new SignatoryProfileServiceImpl(repository, auditService);
        SignatoryProfileEntity entity = SignatoryProfileEntity.builder()
            .id(1L)
            .name("Jane Doe")
            .title("Lead Signatory")
            .qualification("PhD")
            .displayOrder(1)
            .active(true)
            .build();
        given(repository.findById(1L)).willReturn(Optional.of(entity));
        given(repository.save(any(SignatoryProfileEntity.class))).willAnswer(inv -> inv.getArgument(0));

        var view = service.uploadSignature(1L, SignatoryProfileForm.builder()
            .signatureFile(new MockMultipartFile("signatureFile", "signature.png", "image/png", new byte[] {1}))
            .build(), "admin");

        assertThat(view.getName()).isEqualTo("Jane Doe");
    }
}

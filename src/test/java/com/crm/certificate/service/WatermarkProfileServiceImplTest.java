package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.crm.certificate.admin.dto.WatermarkProfileForm;
import com.crm.certificate.admin.entity.WatermarkProfileEntity;
import com.crm.certificate.admin.repository.WatermarkProfileRepository;
import com.crm.certificate.admin.service.WatermarkProfileServiceImpl;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class WatermarkProfileServiceImplTest {

    @Mock
    private WatermarkProfileRepository repository;

    @Mock
    private AuditService auditService;

    @Test
    void rejectsNonImageUploads() {
        WatermarkProfileServiceImpl service = new WatermarkProfileServiceImpl(repository, auditService);
        WatermarkProfileForm form = WatermarkProfileForm.builder()
            .watermarkCode("CONF")
            .displayText("Confidential")
            .displayOrder(1)
            .watermarkFile(new MockMultipartFile("watermarkFile", "watermark.txt", "text/plain", "plain".getBytes()))
            .build();

        assertThatThrownBy(() -> service.save(form, "admin"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Only image files are allowed");
    }

    @Test
    void deactivateIsIdempotent() {
        WatermarkProfileServiceImpl service = new WatermarkProfileServiceImpl(repository, auditService);
        WatermarkProfileEntity entity = WatermarkProfileEntity.builder()
            .id(1L)
            .watermarkCode("CONF")
            .displayText("Confidential")
            .active(false)
            .displayOrder(1)
            .build();
        given(repository.findById(1L)).willReturn(Optional.of(entity));

        var form = service.deactivate(1L, "admin");

        assertThat(form.getActive()).isFalse();
    }
}

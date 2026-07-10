package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.crm.certificate.admin.dto.BrandingAssetForm;
import com.crm.certificate.admin.dto.BrandingAssetPreview;
import com.crm.certificate.admin.entity.BrandingAssetEntity;
import com.crm.certificate.admin.entity.BrandingAssetType;
import com.crm.certificate.admin.repository.BrandingAssetRepository;
import com.crm.certificate.admin.service.BrandingAssetServiceImpl;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class BrandingAssetServiceImplTest {

    @Mock
    private BrandingAssetRepository repository;

    @Mock
    private AuditService auditService;

    @Test
    void savesBrandingAssetAndAuditsUpload() {
        BrandingAssetServiceImpl service = new BrandingAssetServiceImpl(repository, auditService);
        MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", "image-bytes".getBytes(StandardCharsets.UTF_8));
        BrandingAssetForm form = BrandingAssetForm.builder()
            .assetType(BrandingAssetType.LOGO)
            .file(file)
            .active(true)
            .displayOrder(1)
            .build();

        given(repository.save(any(BrandingAssetEntity.class))).willAnswer(invocation -> {
            BrandingAssetEntity entity = invocation.getArgument(0);
            entity.setId(11L);
            return entity;
        });

        var view = service.save(form, "admin");

        assertThat(view.id()).isEqualTo(11L);
        assertThat(view.assetType()).isEqualTo(BrandingAssetType.LOGO);
        verify(auditService).logAuditEvent(null, "CREATE", "admin", "Created branding asset LOGO:logo.png");
        verify(auditService).logAuditEvent(null, "UPLOAD", "admin", "Uploaded branding asset LOGO:logo.png");
    }

    @Test
    void rejectsEmptyBrandingAssetUpload() {
        BrandingAssetServiceImpl service = new BrandingAssetServiceImpl(repository, auditService);
        MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", new byte[0]);
        BrandingAssetForm form = BrandingAssetForm.builder()
            .assetType(BrandingAssetType.LOGO)
            .file(file)
            .active(true)
            .displayOrder(1)
            .build();

        assertThatThrownBy(() -> service.save(form, "admin"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("file is required");
    }

    @Test
    void previewReturnsStoredBytesAndAuditsView() {
        BrandingAssetEntity entity = BrandingAssetEntity.builder()
            .id(11L)
            .assetType(BrandingAssetType.LOGO)
            .assetName("logo.png")
            .contentType("image/png")
            .fileBlob(new byte[] {1, 2, 3})
            .active(true)
            .build();
        given(repository.findById(11L)).willReturn(Optional.of(entity));

        BrandingAssetServiceImpl service = new BrandingAssetServiceImpl(repository, auditService);
        BrandingAssetPreview preview = service.preview(11L, "admin");

        assertThat(preview.content()).containsExactly(1, 2, 3);
        assertThat(preview.contentType()).isEqualTo("image/png");
        verify(auditService).logAuditEvent(null, "VIEW", "admin", "Previewed branding asset LOGO:logo.png");
    }
}

package com.crm.certificate.admin.dto;

import com.crm.certificate.admin.entity.BrandingAssetType;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record BrandingAssetView(
    Long id,
    BrandingAssetType assetType,
    String assetName,
    String assetPath,
    String contentType,
    Long fileSize,
    boolean active,
    Integer displayOrder,
    LocalDateTime createdAt,
    String createdBy,
    LocalDateTime updatedAt,
    String updatedBy,
    String previewUrl
) {
}

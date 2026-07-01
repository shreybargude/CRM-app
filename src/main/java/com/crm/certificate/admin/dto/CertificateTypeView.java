package com.crm.certificate.admin.dto;

import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record CertificateTypeView(
    Long id,
    String typeCode,
    String typeName,
    String description,
    String layoutKey,
    String defaultTemplateCode,
    String defaultWatermarkState,
    boolean active,
    Integer displayOrder,
    String notes,
    LocalDateTime createdAt,
    String createdBy,
    LocalDateTime updatedAt,
    String updatedBy
) {
}

package com.crm.certificate.admin.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record TemplateView(
    Long id,
    String templateCode,
    String templateName,
    String certificateType,
    String version,
    LocalDate effectiveDate,
    boolean published,
    boolean active,
    boolean previewAvailable,
    String description,
    String notes,
    LocalDateTime createdAt,
    String createdBy,
    LocalDateTime updatedAt,
    String updatedBy,
    boolean inUse
) {}

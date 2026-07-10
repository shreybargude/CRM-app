package com.crm.certificate.admin.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record TemplateHistoryView(
    Long id,
    Long templateId,
    String templateCode,
    String templateName,
    String version,
    LocalDate effectiveDate,
    boolean published,
    boolean active,
    boolean previewAvailable,
    String notes,
    String snapshotAction,
    LocalDateTime createdAt,
    String createdBy
) {
}

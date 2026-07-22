package com.crm.certificate.reportcontent.model;

import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReportContentVersionTimelineItem(
    Long versionId,
    Integer versionNumber,
    ReportContentStatus status,
    LocalDate effectiveFrom,
    LocalDate effectiveTo,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    LocalDateTime approvedAt,
    LocalDateTime publishedAt,
    String createdBy,
    String updatedBy,
    String approvedBy,
    String statusBadgeClass,
    boolean current,
    boolean editable,
    boolean activatable,
    boolean deactivatable,
    boolean previewable
) {

    public Long getVersionId() {
        return versionId;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public ReportContentStatus getStatus() {
        return status;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public String getStatusBadgeClass() {
        return statusBadgeClass;
    }

    public boolean isCurrent() {
        return current;
    }

    public boolean isEditable() {
        return editable;
    }

    public boolean isActivatable() {
        return activatable;
    }

    public boolean isDeactivatable() {
        return deactivatable;
    }

    public boolean isPreviewable() {
        return previewable;
    }
}

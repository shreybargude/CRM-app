package com.crm.certificate.reportcontent.model;

import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record ReportContentListItem(
    Long definitionId,
    Long versionId,
    String contentCode,
    String contentName,
    ReportContentScope contentScope,
    Long certificateTypeId,
    String certificateTypeCode,
    String certificateTypeName,
    Long reportSectionId,
    String sectionCode,
    String sectionName,
    Integer reportSectionDisplayOrder,
    SectionRequirement sectionRequirement,
    ReportRenderType renderType,
    Integer displayOrder,
    Boolean visible,
    Boolean active,
    Integer versionNumber,
    ReportContentStatus status,
    ReportContentFormat contentFormat,
    LocalDate effectiveFrom,
    LocalDate effectiveTo,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy,
    String statusBadgeClass,
    boolean editable,
    boolean activatable,
    boolean deactivatable,
    boolean previewable
) {

    public Long getDefinitionId() {
        return definitionId;
    }

    public Long getVersionId() {
        return versionId;
    }

    public String getContentCode() {
        return contentCode;
    }

    public String getContentName() {
        return contentName;
    }

    public ReportContentScope getContentScope() {
        return contentScope;
    }

    public Long getCertificateTypeId() {
        return certificateTypeId;
    }

    public String getCertificateTypeCode() {
        return certificateTypeCode;
    }

    public String getCertificateTypeName() {
        return certificateTypeName;
    }

    public Long getReportSectionId() {
        return reportSectionId;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public String getSectionName() {
        return sectionName;
    }

    public Integer getReportSectionDisplayOrder() {
        return reportSectionDisplayOrder;
    }

    public SectionRequirement getSectionRequirement() {
        return sectionRequirement;
    }

    public ReportRenderType getRenderType() {
        return renderType;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public Boolean getVisible() {
        return visible;
    }

    public Boolean getActive() {
        return active;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public ReportContentStatus getStatus() {
        return status;
    }

    public ReportContentFormat getContentFormat() {
        return contentFormat;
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

    public String getCreatedBy() {
        return createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public String getStatusBadgeClass() {
        return statusBadgeClass;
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

    public static ReportContentListItem from(ReportContentDefinitionEntity definition) {
        Objects.requireNonNull(definition, "definition");
        ReportContentVersionEntity latestVersion = definition.getVersions() == null
            ? null
            : definition.getVersions().stream()
                .max(Comparator.comparing(ReportContentVersionEntity::getVersionNumber, Comparator.nullsLast(Integer::compareTo))
                    .thenComparing(ReportContentVersionEntity::getId, Comparator.nullsLast(Long::compareTo)))
                .orElse(null);

        Long certificateTypeId = definition.getCertificateType() == null ? null : definition.getCertificateType().getId();
        String certificateTypeCode = definition.getCertificateType() == null ? null : definition.getCertificateType().getTypeCode();
        String certificateTypeName = definition.getCertificateType() == null ? null : definition.getCertificateType().getTypeName();
        Long reportSectionId = definition.getReportSection() == null ? null : definition.getReportSection().getId();
        String sectionCode = definition.getReportSection() == null ? null : definition.getReportSection().getSectionCode();
        String sectionName = definition.getReportSection() == null ? null : definition.getReportSection().getSectionName();
        Integer reportSectionDisplayOrder = definition.getReportSection() == null ? null : definition.getReportSection().getDisplayOrder();

        return new ReportContentListItem(
            definition.getId(),
            latestVersion == null ? null : latestVersion.getId(),
            definition.getContentCode(),
            definition.getContentName(),
            definition.getContentScope(),
            certificateTypeId,
            certificateTypeCode,
            certificateTypeName,
            reportSectionId,
            sectionCode,
            sectionName,
            reportSectionDisplayOrder,
            definition.getSectionRequirement(),
            definition.getRenderType(),
            definition.getDisplayOrder(),
            definition.getVisible(),
            definition.getActive(),
            latestVersion == null ? null : latestVersion.getVersionNumber(),
            latestVersion == null ? null : latestVersion.getStatus(),
            latestVersion == null ? null : latestVersion.getContentFormat(),
            latestVersion == null ? null : latestVersion.getEffectiveFrom(),
            latestVersion == null ? null : latestVersion.getEffectiveTo(),
            latestVersion == null ? null : latestVersion.getCreatedAt(),
            latestVersion == null ? null : latestVersion.getUpdatedAt(),
            latestVersion == null ? null : latestVersion.getCreatedBy(),
            latestVersion == null ? null : latestVersion.getUpdatedBy(),
            latestVersion == null ? "text-bg-secondary" : badgeClass(latestVersion.getStatus()),
            latestVersion != null && isEditable(latestVersion.getStatus()),
            latestVersion != null && latestVersion.getStatus() == ReportContentStatus.APPROVED,
            latestVersion != null && (latestVersion.getStatus() == ReportContentStatus.ACTIVE || latestVersion.getStatus() == ReportContentStatus.APPROVED),
            latestVersion != null
        );
    }

    private static String badgeClass(ReportContentStatus status) {
        return switch (status) {
            case DRAFT -> "text-bg-secondary";
            case REVIEW -> "text-bg-warning";
            case APPROVED -> "text-bg-info";
            case ACTIVE -> "text-bg-success";
            case SUPERSEDED -> "text-bg-dark";
            case ARCHIVED -> "text-bg-light";
        };
    }

    private static boolean isEditable(ReportContentStatus status) {
        return status == ReportContentStatus.DRAFT
            || status == ReportContentStatus.REVIEW
            || status == ReportContentStatus.APPROVED;
    }
}

package com.crm.certificate.reportcontent.model;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import org.springframework.util.StringUtils;

public record ReportContentView(
    Long definitionId,
    String contentCode,
    String contentName,
    ReportContentScope contentScope,
    Long certificateTypeId,
    String certificateTypeCode,
    Long reportSectionId,
    String sectionCode,
    String sectionName,
    SectionRequirement sectionRequirement,
    ReportRenderType renderType,
    Integer displayOrder,
    Boolean visible,
    Boolean active,
    Integer versionNumber,
    ReportContentStatus status,
    ReportContentFormat contentFormat,
    String title,
    String summary,
    String richTextContent,
    LocalDate effectiveFrom,
    LocalDate effectiveTo,
    List<ReportContentBlockView> blocks
) {

    public ReportContentView {
        blocks = blocks == null ? List.of() : List.copyOf(blocks.stream()
            .sorted(Comparator.comparing(ReportContentBlockView::sequence, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(ReportContentBlockView::id, Comparator.nullsLast(Long::compareTo)))
            .toList());
        if (visible == null) {
            visible = Boolean.TRUE;
        }
        if (active == null) {
            active = Boolean.TRUE;
        }
    }

    public boolean hasRenderableContent() {
        if (!Boolean.TRUE.equals(visible)) {
            return false;
        }
        if (StringUtils.hasText(richTextContent)) {
            return true;
        }
        return blocks.stream().anyMatch(ReportContentBlockView::isRenderable);
    }

    public static ReportContentView from(ReportContentVersionEntity version) {
        Objects.requireNonNull(version, "version");
        var definition = version.getReportContentDefinition();
        CertificateTypeEntity certificateType = definition.getCertificateType();
        ReportSectionDefinitionEntity reportSection = definition.getReportSection();
        return new ReportContentView(
            definition.getId(),
            definition.getContentCode(),
            definition.getContentName(),
            definition.getContentScope(),
            certificateType == null ? null : certificateType.getId(),
            certificateType == null ? null : certificateType.getTypeCode(),
            reportSection == null ? null : reportSection.getId(),
            reportSection == null ? null : reportSection.getSectionCode(),
            reportSection == null ? null : reportSection.getSectionName(),
            definition.getSectionRequirement(),
            definition.getRenderType(),
            definition.getDisplayOrder(),
            definition.getVisible(),
            definition.getActive(),
            version.getVersionNumber(),
            version.getStatus(),
            version.getContentFormat(),
            version.getTitle(),
            version.getSummary(),
            version.getRichTextContent(),
            version.getEffectiveFrom(),
            version.getEffectiveTo(),
            version.getBlocks() == null
                ? List.of()
                : version.getBlocks().stream().map(ReportContentBlockView::from).toList()
        );
    }
}

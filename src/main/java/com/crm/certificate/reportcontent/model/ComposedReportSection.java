package com.crm.certificate.reportcontent.model;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import java.util.Comparator;
import java.util.List;

public record ComposedReportSection(
    Long reportSectionId,
    String sectionCode,
    String sectionName,
    SectionRequirement sectionRequirement,
    ReportRenderType renderType,
    Integer displayOrder,
    Boolean visible,
    List<ReportContentView> contentViews,
    List<ReportContentBlockView> blocks
) {

    public ComposedReportSection {
        contentViews = contentViews == null ? List.of() : List.copyOf(contentViews);
        blocks = blocks == null ? List.of() : List.copyOf(blocks.stream()
            .sorted(Comparator.comparing(ReportContentBlockView::sequence, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(ReportContentBlockView::id, Comparator.nullsLast(Long::compareTo)))
            .toList());
        if (visible == null) {
            visible = Boolean.TRUE;
        }
    }

    public boolean isRenderable() {
        return contentViews.stream().anyMatch(ReportContentView::hasRenderableContent);
    }

    public boolean isSystemSection() {
        return sectionRequirement == SectionRequirement.SYSTEM;
    }

    public boolean isOptional() {
        return sectionRequirement == SectionRequirement.OPTIONAL;
    }

    public boolean isRequired() {
        return sectionRequirement == SectionRequirement.REQUIRED;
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

    public List<ReportContentView> getContentViews() {
        return contentViews;
    }

    public List<ReportContentBlockView> getBlocks() {
        return blocks;
    }
}

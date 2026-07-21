package com.crm.certificate.reportcontent.model;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import java.util.Comparator;
import java.util.List;

public record RenderedReportSection(
    Long reportSectionId,
    String sectionCode,
    String sectionName,
    SectionRequirement sectionRequirement,
    ReportRenderType renderType,
    Integer displayOrder,
    Boolean visible,
    List<RenderedReportBlock> blocks
) {

    public RenderedReportSection {
        blocks = blocks == null ? List.of() : List.copyOf(blocks.stream()
            .sorted(Comparator.comparing(RenderedReportBlock::sequence, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(RenderedReportBlock::id, Comparator.nullsLast(Long::compareTo)))
            .toList());
        if (visible == null) {
            visible = Boolean.TRUE;
        }
    }
}

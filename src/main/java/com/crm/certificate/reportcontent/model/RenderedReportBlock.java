package com.crm.certificate.reportcontent.model;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;

public record RenderedReportBlock(
    Long id,
    ReportContentBlockType blockType,
    Integer sequence,
    String textContent,
    Integer bulletLevel,
    Boolean visible,
    String imagePath,
    String contentType,
    String altText
) {
}

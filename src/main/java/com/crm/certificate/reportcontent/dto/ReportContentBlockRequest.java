package com.crm.certificate.reportcontent.dto;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;

public record ReportContentBlockRequest(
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

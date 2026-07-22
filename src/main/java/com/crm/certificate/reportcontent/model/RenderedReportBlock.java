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

    public Long getId() {
        return id;
    }

    public ReportContentBlockType getBlockType() {
        return blockType;
    }

    public Integer getSequence() {
        return sequence;
    }

    public String getTextContent() {
        return textContent;
    }

    public Integer getBulletLevel() {
        return bulletLevel;
    }

    public Boolean getVisible() {
        return visible;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getContentType() {
        return contentType;
    }

    public String getAltText() {
        return altText;
    }
}

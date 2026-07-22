package com.crm.certificate.reportcontent.model;

import com.crm.certificate.reportcontent.entity.ReportContentBlockEntity;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import java.util.Objects;
import org.springframework.util.StringUtils;

public record ReportContentBlockView(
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

    public ReportContentBlockView {
        if (visible == null) {
            visible = Boolean.TRUE;
        }
    }

    public boolean isRenderable() {
        if (!Boolean.TRUE.equals(visible)) {
            return false;
        }
        if (blockType == ReportContentBlockType.IMAGE) {
            return StringUtils.hasText(imagePath);
        }
        return StringUtils.hasText(textContent);
    }

    public static ReportContentBlockView from(ReportContentBlockEntity entity) {
        Objects.requireNonNull(entity, "entity");
        return new ReportContentBlockView(
            entity.getId(),
            entity.getBlockType(),
            entity.getSequence(),
            entity.getTextContent(),
            entity.getBulletLevel(),
            entity.getVisible(),
            entity.getImagePath(),
            entity.getContentType(),
            entity.getAltText()
        );
    }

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

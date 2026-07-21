package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportBlock;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import java.util.List;
import java.util.Objects;

abstract class AbstractDefaultReportSectionRenderer implements ReportSectionRenderer {

    private final ReportRenderType renderType;

    protected AbstractDefaultReportSectionRenderer(ReportRenderType renderType) {
        this.renderType = renderType;
    }

    @Override
    public ReportRenderType getRenderType() {
        return renderType;
    }

    @Override
    public RenderedReportSection render(ComposedReportSection section) {
        Objects.requireNonNull(section, "section");
        if (!supports(section.renderType())) {
            throw new ReportContentValidationException("Renderer " + renderType + " cannot render section type " + section.renderType());
        }
        return new RenderedReportSection(
            section.reportSectionId(),
            section.sectionCode(),
            section.sectionName(),
            section.sectionRequirement(),
            renderType,
            section.displayOrder(),
            section.visible(),
            section.blocks().stream().map(this::renderBlock).toList()
        );
    }

    protected RenderedReportBlock renderBlock(com.crm.certificate.reportcontent.model.ReportContentBlockView block) {
        Objects.requireNonNull(block, "block");
        validateBlockSupport(block.blockType());
        return new RenderedReportBlock(
            block.id(),
            block.blockType(),
            block.sequence(),
            block.textContent(),
            block.bulletLevel(),
            block.visible(),
            block.imagePath(),
            block.contentType(),
            block.altText()
        );
    }

    protected void validateBlockSupport(ReportContentBlockType blockType) {
        if (blockType == null) {
            throw new ReportContentValidationException("Block type is required.");
        }
        if (renderType == ReportRenderType.IMAGE) {
            if (blockType != ReportContentBlockType.IMAGE) {
                throw new ReportContentValidationException("Image sections can only render image blocks.");
            }
            return;
        }
        if (renderType == ReportRenderType.PARAGRAPH
            || renderType == ReportRenderType.BULLET_LIST
            || renderType == ReportRenderType.NUMBERED_LIST
            || renderType == ReportRenderType.NOTE) {
            if (blockType != renderTypeAsBlockType()) {
                throw new ReportContentValidationException("Renderer " + renderType + " cannot render block type " + blockType + ".");
            }
            return;
        }
        if (renderType == ReportRenderType.FOOTER) {
            if (blockType == ReportContentBlockType.IMAGE) {
                return;
            }
            if (blockType != ReportContentBlockType.PARAGRAPH && blockType != ReportContentBlockType.NOTE) {
                throw new ReportContentValidationException("Footer sections can only render paragraph, note, or image blocks.");
            }
            return;
        }
        if (blockType == ReportContentBlockType.IMAGE) {
            return;
        }
        if (blockType != ReportContentBlockType.PARAGRAPH
            && blockType != ReportContentBlockType.BULLET_LIST
            && blockType != ReportContentBlockType.NUMBERED_LIST
            && blockType != ReportContentBlockType.NOTE) {
            throw new ReportContentValidationException("Unsupported block type " + blockType + " for renderer " + renderType + ".");
        }
    }

    private ReportContentBlockType renderTypeAsBlockType() {
        return switch (renderType) {
            case PARAGRAPH -> ReportContentBlockType.PARAGRAPH;
            case BULLET_LIST -> ReportContentBlockType.BULLET_LIST;
            case NUMBERED_LIST -> ReportContentBlockType.NUMBERED_LIST;
            case NOTE -> ReportContentBlockType.NOTE;
            default -> throw new IllegalStateException("No direct block type mapping for " + renderType);
        };
    }
}

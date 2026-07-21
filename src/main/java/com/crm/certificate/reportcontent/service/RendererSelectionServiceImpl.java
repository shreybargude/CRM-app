package com.crm.certificate.reportcontent.service;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.renderer.ReportSectionRenderer;
import com.crm.certificate.reportcontent.renderer.RendererRegistry;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RendererSelectionServiceImpl implements RendererSelectionService {

    private final RendererRegistry rendererRegistry;

    public RendererSelectionServiceImpl(RendererRegistry rendererRegistry) {
        this.rendererRegistry = rendererRegistry;
    }

    @Override
    public ReportSectionRenderer selectRenderer(ReportRenderType renderType) {
        if (!rendererRegistry.supports(renderType)) {
            throw new ReportContentNotFoundException("No renderer exists for render type " + renderType + ".");
        }
        ReportSectionRenderer renderer = rendererRegistry.getRenderer(renderType);
        if (!renderer.supports(renderType)) {
            throw new ReportContentValidationException("Renderer registry returned an unsupported renderer for " + renderType + ".");
        }
        return renderer;
    }

    @Override
    public RenderedReportSection render(ReportRenderType renderType, ComposedReportSection section) {
        Objects.requireNonNull(section, "section");
        if (renderType == null) {
            throw new ReportContentValidationException("Render type is required.");
        }
        if (section.renderType() != null && section.renderType() != renderType) {
            throw new ReportContentValidationException("Section render type " + section.renderType() + " does not match " + renderType + ".");
        }
        return selectRenderer(renderType).render(section);
    }
}

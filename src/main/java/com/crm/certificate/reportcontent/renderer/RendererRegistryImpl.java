package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class RendererRegistryImpl implements RendererRegistry {

    private final Map<ReportRenderType, ReportSectionRenderer> renderers = new EnumMap<>(ReportRenderType.class);

    public RendererRegistryImpl(List<ReportSectionRenderer> defaultRenderers) {
        defaultRenderers.forEach(renderer -> register(renderer.getRenderType(), renderer));
    }

    @Override
    public synchronized void register(ReportRenderType renderType, ReportSectionRenderer renderer) {
        if (renderType == null) {
            throw new ReportContentValidationException("Render type is required.");
        }
        Objects.requireNonNull(renderer, "renderer");
        if (renderer.getRenderType() != renderType) {
            throw new ReportContentValidationException("Renderer type mismatch for " + renderType + ".");
        }
        if (renderers.containsKey(renderType)) {
            throw new ReportContentConflictException("Renderer already registered for " + renderType + ".");
        }
        renderers.put(renderType, renderer);
    }

    @Override
    public synchronized ReportSectionRenderer getRenderer(ReportRenderType renderType) {
        if (!supports(renderType)) {
            throw new ReportContentNotFoundException("No renderer registered for render type " + renderType + ".");
        }
        return renderers.get(renderType);
    }

    @Override
    public synchronized boolean supports(ReportRenderType renderType) {
        return renderType != null && renderers.containsKey(renderType);
    }
}

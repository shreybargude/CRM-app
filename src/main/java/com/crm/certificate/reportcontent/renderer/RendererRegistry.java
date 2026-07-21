package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;

public interface RendererRegistry {

    void register(ReportRenderType renderType, ReportSectionRenderer renderer);

    ReportSectionRenderer getRenderer(ReportRenderType renderType);

    boolean supports(ReportRenderType renderType);
}

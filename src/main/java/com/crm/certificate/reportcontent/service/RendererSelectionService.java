package com.crm.certificate.reportcontent.service;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.renderer.ReportSectionRenderer;

public interface RendererSelectionService {

    ReportSectionRenderer selectRenderer(ReportRenderType renderType);

    RenderedReportSection render(ReportRenderType renderType, ComposedReportSection section);
}

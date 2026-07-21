package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportSection;

public interface ReportSectionRenderer {

    ReportRenderType getRenderType();

    default boolean supports(ReportRenderType renderType) {
        return getRenderType() == renderType;
    }

    RenderedReportSection render(ComposedReportSection section);
}

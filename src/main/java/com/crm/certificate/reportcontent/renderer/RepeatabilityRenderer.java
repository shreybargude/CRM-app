package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class RepeatabilityRenderer extends AbstractDefaultReportSectionRenderer {

    public RepeatabilityRenderer() {
        super(ReportRenderType.REPEATABILITY_TABLE);
    }
}

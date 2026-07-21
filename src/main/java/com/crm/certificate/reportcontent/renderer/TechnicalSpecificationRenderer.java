package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class TechnicalSpecificationRenderer extends AbstractDefaultReportSectionRenderer {

    public TechnicalSpecificationRenderer() {
        super(ReportRenderType.TECHNICAL_SPECIFICATIONS);
    }
}

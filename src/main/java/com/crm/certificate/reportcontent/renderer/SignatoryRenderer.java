package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class SignatoryRenderer extends AbstractDefaultReportSectionRenderer {

    public SignatoryRenderer() {
        super(ReportRenderType.SIGNATORY);
    }
}

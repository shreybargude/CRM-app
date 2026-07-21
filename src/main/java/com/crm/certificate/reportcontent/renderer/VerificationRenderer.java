package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class VerificationRenderer extends AbstractDefaultReportSectionRenderer {

    public VerificationRenderer() {
        super(ReportRenderType.VERIFICATION);
    }
}

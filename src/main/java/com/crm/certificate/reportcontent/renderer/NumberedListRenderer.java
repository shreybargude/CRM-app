package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class NumberedListRenderer extends AbstractDefaultReportSectionRenderer {

    public NumberedListRenderer() {
        super(ReportRenderType.NUMBERED_LIST);
    }
}

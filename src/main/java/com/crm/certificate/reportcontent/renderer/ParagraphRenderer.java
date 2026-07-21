package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class ParagraphRenderer extends AbstractDefaultReportSectionRenderer {

    public ParagraphRenderer() {
        super(ReportRenderType.PARAGRAPH);
    }
}

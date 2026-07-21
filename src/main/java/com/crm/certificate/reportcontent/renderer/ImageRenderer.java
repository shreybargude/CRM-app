package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class ImageRenderer extends AbstractDefaultReportSectionRenderer {

    public ImageRenderer() {
        super(ReportRenderType.IMAGE);
    }
}

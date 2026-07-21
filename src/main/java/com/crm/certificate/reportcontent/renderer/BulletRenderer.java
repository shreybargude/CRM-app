package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class BulletRenderer extends AbstractDefaultReportSectionRenderer {

    public BulletRenderer() {
        super(ReportRenderType.BULLET_LIST);
    }
}

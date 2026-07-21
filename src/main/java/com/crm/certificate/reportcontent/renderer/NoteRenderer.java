package com.crm.certificate.reportcontent.renderer;

import com.crm.certificate.reportcontent.enums.ReportRenderType;
import org.springframework.stereotype.Component;

@Component
public class NoteRenderer extends AbstractDefaultReportSectionRenderer {

    public NoteRenderer() {
        super(ReportRenderType.NOTE);
    }
}

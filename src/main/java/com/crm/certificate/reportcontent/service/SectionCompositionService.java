package com.crm.certificate.reportcontent.service;

import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentView;
import java.util.List;

public interface SectionCompositionService {

    List<ComposedReportSection> composeSections(List<ReportContentView> resolvedContentViews);

    List<ComposedReportSection> suppressEmptyOptionalSections(List<ComposedReportSection> composedSections);
}

package com.crm.certificate.reportcontent.model;

import java.util.List;

public record ReportContentPreviewView(
    ReportContentView contentView,
    List<ComposedReportSection> composedSections,
    List<RenderedReportSection> renderedSections
) {

    public ReportContentView getContentView() {
        return contentView;
    }

    public List<ComposedReportSection> getComposedSections() {
        return composedSections;
    }

    public List<RenderedReportSection> getRenderedSections() {
        return renderedSections;
    }
}

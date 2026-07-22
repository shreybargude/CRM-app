package com.crm.certificate.reportcontent.model;

import java.util.List;

public record ReportContentHistoryView(
    ReportContentView currentView,
    List<ReportContentVersionTimelineItem> versions
) {

    public ReportContentView getCurrentView() {
        return currentView;
    }

    public List<ReportContentVersionTimelineItem> getVersions() {
        return versions;
    }
}

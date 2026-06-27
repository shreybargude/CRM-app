package com.crm.certificate.report.context;

import java.util.List;

public record ReportMeasurementGroup(
    String name,
    int displayOrder,
    List<ReportMeasurement> measurements
) {
}

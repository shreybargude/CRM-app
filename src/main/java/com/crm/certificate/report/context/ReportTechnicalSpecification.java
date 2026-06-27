package com.crm.certificate.report.context;

public record ReportTechnicalSpecification(
    String name,
    String value,
    String unit,
    int displayOrder,
    boolean visible
) {
}

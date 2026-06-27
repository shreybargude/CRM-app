package com.crm.certificate.report.metadata;

public record ReportSectionDefinition(
    String sectionCode,
    String sectionName,
    boolean enabled,
    int displayOrder,
    String visibility
) {
}

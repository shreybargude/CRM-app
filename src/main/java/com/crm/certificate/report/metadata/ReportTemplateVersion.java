package com.crm.certificate.report.metadata;

public record ReportTemplateVersion(
    String templateCode,
    String version,
    String status,
    String language,
    String orientation,
    String paperSize,
    boolean published,
    String approvalStatus,
    String jrxmlPath
) {
}

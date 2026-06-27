package com.crm.certificate.report.context;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReportHeader(
    String organizationName,
    String certificateNumber,
    String serialNumber,
    LocalDate issueDate,
    String templateCode,
    String status,
    LocalDateTime generatedAt
) {
}

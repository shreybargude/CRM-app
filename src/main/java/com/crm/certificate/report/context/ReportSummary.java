package com.crm.certificate.report.context;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReportSummary(
    String certificateNumber,
    String serialNumber,
    LocalDate issueDate,
    BigDecimal assignedValue,
    BigDecimal uncertainty,
    BigDecimal diameter,
    BigDecimal thickness,
    String status,
    String templateCode
) {
}

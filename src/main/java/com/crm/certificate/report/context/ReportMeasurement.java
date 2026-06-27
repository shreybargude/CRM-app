package com.crm.certificate.report.context;

import java.math.BigDecimal;

public record ReportMeasurement(
    String location,
    BigDecimal diagonalReading,
    BigDecimal hardnessValue
) {
}

package com.crm.certificate.report.metadata;

public record MeasurementUnit(
    String unitCode,
    String unitName,
    String symbol,
    boolean active
) {
}

package com.crm.certificate.report.metadata;

public record StandardsReference(
    String standardCode,
    String revision,
    String description,
    String standardBody
) {
}

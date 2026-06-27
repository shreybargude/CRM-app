package com.crm.certificate.report.metadata;

public record CertificateTypeDefinition(
    String typeCode,
    String displayName,
    String layoutKey,
    String defaultWatermarkState,
    boolean active,
    int displayOrder
) {
}

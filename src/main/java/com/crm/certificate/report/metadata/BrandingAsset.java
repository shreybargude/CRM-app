package com.crm.certificate.report.metadata;

public record BrandingAsset(
    String logoPath,
    String headerImagePath,
    String footerImagePath,
    String watermarkPath,
    String signaturePath
) {
}

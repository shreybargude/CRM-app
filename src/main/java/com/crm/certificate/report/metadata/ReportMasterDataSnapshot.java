package com.crm.certificate.report.metadata;

import java.util.List;

public record ReportMasterDataSnapshot(
    OrganizationProfile organizationProfile,
    BrandingAsset brandingAsset,
    AccreditationProfile accreditationProfile,
    ReportTemplateVersion templateVersion,
    WatermarkProfile watermarkProfile,
    SignatoryProfile signatoryProfile,
    List<CertificateTypeDefinition> certificateTypes,
    List<MeasurementUnit> measurementUnits,
    List<StandardsReference> standardsReferences,
    List<ReportSectionDefinition> sections
) {
}

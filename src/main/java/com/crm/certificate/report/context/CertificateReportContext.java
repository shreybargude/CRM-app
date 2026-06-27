package com.crm.certificate.report.context;

import com.crm.certificate.report.metadata.AccreditationProfile;
import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportSectionDefinition;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.metadata.StandardsReference;
import com.crm.certificate.report.metadata.WatermarkProfile;
import java.util.List;

public record CertificateReportContext(
    ReportHeader header,
    ReportSummary summary,
    OrganizationProfile organizationProfile,
    BrandingAsset brandingAsset,
    AccreditationProfile accreditationProfile,
    ReportTemplateVersion templateVersion,
    WatermarkProfile watermarkProfile,
    ReportWatermarkInformation watermarkInformation,
    List<ReportTechnicalSpecification> technicalSpecifications,
    List<ReportMeasurementGroup> measurementGroups,
    List<StandardsReference> standardsReferences,
    VerificationInformation verificationInformation,
    SignatoryInformation signatoryInformation,
    ReportFooter footer,
    List<ReportSectionDefinition> sections
) {

    public CertificateReportContext {
        technicalSpecifications = technicalSpecifications == null ? List.of() : List.copyOf(technicalSpecifications);
        measurementGroups = measurementGroups == null ? List.of() : List.copyOf(measurementGroups);
        standardsReferences = standardsReferences == null ? List.of() : List.copyOf(standardsReferences);
        sections = sections == null ? List.of() : List.copyOf(sections);
    }
}

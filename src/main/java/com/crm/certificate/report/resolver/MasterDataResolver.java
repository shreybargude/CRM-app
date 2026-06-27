package com.crm.certificate.report.resolver;

import com.crm.certificate.report.metadata.AccreditationProfile;
import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.CertificateTypeDefinition;
import com.crm.certificate.report.metadata.MeasurementUnit;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.ReportSectionDefinition;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.metadata.SignatoryProfile;
import com.crm.certificate.report.metadata.StandardsReference;
import com.crm.certificate.report.metadata.WatermarkProfile;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class MasterDataResolver {

    private final ReportMasterDataProperties properties;

    public MasterDataResolver(ReportMasterDataProperties properties) {
        this.properties = properties;
    }

    public ReportMasterDataSnapshot resolve() {
        OrganizationProfile organizationProfile = new OrganizationProfile(
            properties.getOrganizationName(),
            properties.getOrganizationAddress(),
            properties.getOrganizationWebsite(),
            properties.getOrganizationEmail()
        );

        BrandingAsset brandingAsset = new BrandingAsset(
            properties.getLogoPath(),
            properties.getHeaderImagePath(),
            properties.getFooterImagePath(),
            properties.getWatermarkPath(),
            properties.getSignaturePath()
        );

        AccreditationProfile accreditationProfile = new AccreditationProfile(
            properties.getAccreditationBody(),
            properties.getAccreditationNumber(),
            properties.getAccreditationScope()
        );

        ReportTemplateVersion templateVersion = new ReportTemplateVersion(
            properties.getTemplateCode(),
            properties.getTemplateVersion(),
            properties.getTemplateStatus(),
            properties.getTemplateLanguage(),
            properties.getTemplateOrientation(),
            properties.getTemplatePaperSize(),
            properties.isTemplatePublished(),
            properties.getTemplateApprovalStatus(),
            properties.getTemplateJrxmlPath()
        );

        WatermarkProfile watermarkProfile = new WatermarkProfile(
            "APPROVED",
            "Approved",
            properties.getWatermarkPath()
        );

        SignatoryProfile signatoryProfile = new SignatoryProfile(
            "Dr. Ada",
            "Laboratory Manager",
            "M.Sc. Physics",
            properties.getSignaturePath(),
            "APPROVED",
            true
        );

        List<CertificateTypeDefinition> certificateTypes = IntStream.range(0, properties.getCertificateTypes().size())
            .mapToObj(index -> {
                String typeCode = properties.getCertificateTypes().get(index);
                return new CertificateTypeDefinition(
                    typeCode,
                    typeCode,
                    typeCode,
                    "APPROVED",
                    true,
                    index + 1
                );
            })
            .toList();

        List<MeasurementUnit> measurementUnits = properties.getMeasurementUnits().stream()
            .map(unit -> new MeasurementUnit(unit, unit, unit, true))
            .toList();

        List<StandardsReference> standardsReferences = properties.getStandardReferences().stream()
            .map(standard -> new StandardsReference(standard, "1", standard, "Reference standard"))
            .toList();

        List<ReportSectionDefinition> sections = properties.getSectionCodes().stream()
            .map(this::toSectionDefinition)
            .toList();

        return new ReportMasterDataSnapshot(
            organizationProfile,
            brandingAsset,
            accreditationProfile,
            templateVersion,
            watermarkProfile,
            signatoryProfile,
            certificateTypes,
            measurementUnits,
            standardsReferences,
            sections
        );
    }

    private ReportSectionDefinition toSectionDefinition(String sectionCode) {
        String normalized = StringUtils.hasText(sectionCode) ? sectionCode.trim() : "SECTION";
        return new ReportSectionDefinition(normalized, normalized, true, 1, "VISIBLE");
    }
}

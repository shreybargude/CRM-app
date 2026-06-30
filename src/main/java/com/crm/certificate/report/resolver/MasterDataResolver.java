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
import com.crm.certificate.admin.service.OrganizationProfileService;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class MasterDataResolver {

    private final ReportMasterDataProperties properties;
    private final OrganizationProfileService organizationProfileService;

    public MasterDataResolver(ReportMasterDataProperties properties, OrganizationProfileService organizationProfileService) {
        this.properties = properties;
        this.organizationProfileService = organizationProfileService;
    }

    public ReportMasterDataSnapshot resolve() {
        OrganizationProfile organizationProfile = organizationProfileService.toReportProfile();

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
            .map(this::toStandardsReference)
            .toList();

        List<ReportSectionDefinition> sections = IntStream.range(0, properties.getSectionCodes().size())
            .mapToObj(index -> toSectionDefinition(properties.getSectionCodes().get(index), index + 1))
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

    private StandardsReference toStandardsReference(String definition) {
        String raw = StringUtils.hasText(definition) ? definition.trim() : "STANDARD";
        String[] parts = raw.split("\\|", -1);
        String standardCode = sanitizePart(parts, 0, raw);
        String revision = sanitizePart(parts, 1, "1");
        String description = sanitizePart(parts, 2, standardCode);
        String standardBody = sanitizePart(parts, 3, "Reference standard");
        return new StandardsReference(standardCode, revision, description, standardBody);
    }

    private ReportSectionDefinition toSectionDefinition(String sectionCode, int index) {
        String raw = StringUtils.hasText(sectionCode) ? sectionCode.trim() : "SECTION";
        String[] parts = raw.split("\\|", -1);
        String normalized = sanitizePart(parts, 0, raw);
        boolean enabled = parts.length < 3 || !StringUtils.hasText(parts[2]) || Boolean.parseBoolean(parts[2].trim());
        int displayOrder = parseInteger(sanitizePart(parts, 3, String.valueOf(index)), index);
        String visibility = sanitizePart(parts, 4, enabled ? "VISIBLE" : "HIDDEN");
        String sectionName = sanitizePart(parts, 1, humanizeSectionName(normalized));
        return new ReportSectionDefinition(normalized, sectionName, enabled, displayOrder, visibility);
    }

    private String sanitizePart(String[] parts, int index, String fallback) {
        if (parts.length <= index || !StringUtils.hasText(parts[index])) {
            return fallback;
        }
        return parts[index].trim();
    }

    private int parseInteger(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private String humanizeSectionName(String sectionCode) {
        if (!StringUtils.hasText(sectionCode)) {
            return "Section";
        }
        return sectionCode.replace('_', ' ').replace('-', ' ');
    }
}

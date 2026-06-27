package com.crm.certificate.report.builder;

import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.RepeatabilityMeasurement;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.context.ReportFooter;
import com.crm.certificate.report.context.ReportHeader;
import com.crm.certificate.report.context.ReportMeasurement;
import com.crm.certificate.report.context.ReportMeasurementGroup;
import com.crm.certificate.report.context.ReportSummary;
import com.crm.certificate.report.context.ReportTechnicalSpecification;
import com.crm.certificate.report.context.ReportWatermarkInformation;
import com.crm.certificate.report.context.SignatoryInformation;
import com.crm.certificate.report.context.VerificationInformation;
import com.crm.certificate.report.metadata.AccreditationProfile;
import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.ReportSectionDefinition;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.metadata.StandardsReference;
import com.crm.certificate.report.metadata.WatermarkProfile;
import com.crm.certificate.report.resolver.BrandingResolver;
import com.crm.certificate.report.resolver.TemplateResolver;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CertificateReportContextBuilder {

    private final TemplateResolver templateResolver;
    private final BrandingResolver brandingResolver;
    private final com.crm.certificate.report.resolver.MasterDataResolver masterDataResolver;

    public CertificateReportContextBuilder(
        TemplateResolver templateResolver,
        BrandingResolver brandingResolver,
        com.crm.certificate.report.resolver.MasterDataResolver masterDataResolver
    ) {
        this.templateResolver = templateResolver;
        this.brandingResolver = brandingResolver;
        this.masterDataResolver = masterDataResolver;
    }

    public CertificateReportContext build(Certificate certificate) {
        ReportMasterDataSnapshot snapshot = masterDataResolver.resolve();
        ReportTemplateVersion templateVersion = templateResolver.resolve(certificate == null ? null : certificate.getCertificateTemplate());
        BrandingAsset brandingAsset = brandingResolver.resolveBranding();
        WatermarkProfile watermarkProfile = brandingResolver.resolveWatermark();

        ReportHeader header = new ReportHeader(
            snapshot.organizationProfile().organizationName(),
            certificate == null ? "" : safeText(certificate.getCertificateNumber()),
            certificate == null ? "" : safeText(certificate.getSerialNumber()),
            certificate == null ? null : certificate.getIssueDate(),
            templateVersion.templateCode(),
            certificate == null || certificate.getStatus() == null ? "" : certificate.getStatus().name(),
            LocalDateTime.now()
        );

        ReportSummary summary = new ReportSummary(
            certificate == null ? "" : safeText(certificate.getCertificateNumber()),
            certificate == null ? "" : safeText(certificate.getSerialNumber()),
            certificate == null ? null : certificate.getIssueDate(),
            certificate == null ? null : certificate.getAssignedValue(),
            certificate == null ? null : certificate.getUncertainty(),
            certificate == null ? null : certificate.getDiameter(),
            certificate == null ? null : certificate.getThickness(),
            certificate == null || certificate.getStatus() == null ? "" : certificate.getStatus().name(),
            templateVersion.templateCode()
        );

        List<ReportMeasurementGroup> measurementGroups = buildMeasurementGroups(certificate);
        List<ReportTechnicalSpecification> technicalSpecifications = buildTechnicalSpecifications(certificate);
        List<StandardsReference> standardsReferences = snapshot.standardsReferences();
        SignatoryInformation signatoryInformation = buildSignatoryInformation(certificate, snapshot);
        VerificationInformation verificationInformation = buildVerificationInformation(certificate, templateVersion);
        ReportWatermarkInformation watermarkInformation = new ReportWatermarkInformation(
            watermarkProfile.stateCode(),
            watermarkProfile.displayText(),
            watermarkProfile.assetPath()
        );

        ReportFooter footer = new ReportFooter(
            LocalDateTime.now(),
            watermarkProfile.displayText(),
            "Page 1"
        );

        return new CertificateReportContext(
            header,
            summary,
            snapshot.organizationProfile(),
            brandingAsset,
            snapshot.accreditationProfile(),
            templateVersion,
            watermarkProfile,
            watermarkInformation,
            technicalSpecifications,
            measurementGroups,
            standardsReferences,
            verificationInformation,
            signatoryInformation,
            footer,
            snapshot.sections()
        );
    }

    private List<ReportMeasurementGroup> buildMeasurementGroups(Certificate certificate) {
        List<ReportMeasurement> measurements = certificate == null || certificate.getRepeatabilityMeasurements() == null
            ? List.of()
            : certificate.getRepeatabilityMeasurements().stream()
                .map(this::toMeasurement)
                .collect(Collectors.toList());

        if (measurements.isEmpty()) {
            return List.of(new ReportMeasurementGroup("Repeatability Measurements", 1, List.of()));
        }

        return List.of(new ReportMeasurementGroup("Repeatability Measurements", 1, measurements));
    }

    private ReportMeasurement toMeasurement(RepeatabilityMeasurement measurement) {
        return new ReportMeasurement(
            measurement == null ? "" : safeText(measurement.getLocation()),
            measurement == null ? null : measurement.getDiagonalReading(),
            measurement == null ? null : measurement.getHardnessValue()
        );
    }

    private List<ReportTechnicalSpecification> buildTechnicalSpecifications(Certificate certificate) {
        if (certificate == null) {
            return List.of();
        }

        return List.of(
            new ReportTechnicalSpecification("Assigned Value", formatNumber(certificate.getAssignedValue()), "HV", 1, true),
            new ReportTechnicalSpecification("Uncertainty", formatNumber(certificate.getUncertainty()), "HV", 2, true),
            new ReportTechnicalSpecification("Diameter", formatNumber(certificate.getDiameter()), "mm", 3, true),
            new ReportTechnicalSpecification("Thickness", formatNumber(certificate.getThickness()), "mm", 4, true)
        );
    }

    private SignatoryInformation buildSignatoryInformation(Certificate certificate, ReportMasterDataSnapshot snapshot) {
        String name = certificate != null && StringUtils.hasText(certificate.getAuthorizedSignatoryName())
            ? certificate.getAuthorizedSignatoryName()
            : snapshot.signatoryProfile().name();
        String title = certificate != null && StringUtils.hasText(certificate.getAuthorizedSignatoryTitle())
            ? certificate.getAuthorizedSignatoryTitle()
            : snapshot.signatoryProfile().title();
        String signaturePath = certificate != null && StringUtils.hasText(certificate.getAuthorizedSignatorySignaturePath())
            ? certificate.getAuthorizedSignatorySignaturePath()
            : snapshot.signatoryProfile().signatureImagePath();

        return new SignatoryInformation(
            name,
            title,
            snapshot.signatoryProfile().qualification(),
            signaturePath,
            snapshot.signatoryProfile().approvalStatus()
        );
    }

    private VerificationInformation buildVerificationInformation(Certificate certificate, ReportTemplateVersion templateVersion) {
        String certificateNumber = certificate == null ? "" : safeText(certificate.getCertificateNumber());
        String qrPayload = "CERT:" + certificateNumber + "|TEMPLATE:" + templateVersion.templateCode();
        String verificationUrl = String.format("/verify/%s", certificateNumber);
        return new VerificationInformation(verificationUrl, qrPayload, certificateNumber, templateVersion.templateCode());
    }

    private String formatNumber(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    private String safeText(String value) {
        return value == null ? "" : value;
    }
}

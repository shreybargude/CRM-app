package com.crm.certificate.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.lenient;

import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.entity.RepeatabilityMeasurement;
import com.crm.certificate.report.builder.CertificateReportContextBuilder;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.report.resolver.BrandingResolver;
import com.crm.certificate.report.resolver.MasterDataResolver;
import com.crm.certificate.report.resolver.TemplateResolver;
import com.crm.certificate.admin.service.BrandingAssetResolver;
import com.crm.certificate.admin.service.OrganizationProfileService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.mockito.Mockito.mock;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CertificateReportContextBuilderTest {

    @Test
    void buildsReportContextFromCertificateAndMasterData() {
        CertificateReportContextBuilder builder = builder();

        CertificateReportContext context = builder.build(sampleCertificate());

        assertThat(context.header().organizationName()).isEqualTo("CRM Laboratory Services");
        assertThat(context.header().certificateNumber()).isEqualTo("DMT/HV1/2026/001");
        assertThat(context.summary().certificateNumber()).isEqualTo("DMT/HV1/2026/001");
        assertThat(context.templateVersion().templateCode()).isEqualTo("HV1");
        assertThat(context.measurementGroups()).hasSize(1);
        assertThat(context.measurementGroups().get(0).measurements()).hasSize(1);
        assertThat(context.technicalSpecifications()).hasSize(4);
        assertThat(context.standardsReferences()).isNotEmpty();
        assertThat(context.watermarkInformation().displayText()).isEqualTo("Approved");
        assertThat(context.verificationInformation().verificationUrl()).isEqualTo("/verify/DMT/HV1/2026/001");
        assertThat(context.verificationInformation().qrPayload()).contains("CERT:DMT/HV1/2026/001");
        assertThat(context.signatoryInformation().name()).isEqualTo("Dr. Ada");
        assertThat(context.footer().watermarkText()).isEqualTo("Approved");
        assertThat(context.sections()).isNotEmpty();
    }

    private CertificateReportContextBuilder builder() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        OrganizationProfileService organizationProfileService = mock(OrganizationProfileService.class);
        lenient().when(organizationProfileService.toReportProfile()).thenReturn(new OrganizationProfile(
            "CRM Laboratory Services",
            "Quality Control Division",
            "https://example.com",
            "quality@example.com"
        )); 
        BrandingAssetResolver brandingAssetResolver = mock(BrandingAssetResolver.class);
        lenient().when(brandingAssetResolver.resolve(any())).thenReturn(java.util.Optional.empty());
        MasterDataResolver masterDataResolver = new MasterDataResolver(properties, organizationProfileService, brandingAssetResolver);
        TemplateResolver templateResolver = new TemplateResolver(masterDataResolver);
        BrandingResolver brandingResolver = new BrandingResolver(masterDataResolver, brandingAssetResolver);
        return new CertificateReportContextBuilder(templateResolver, brandingResolver, masterDataResolver);
    }

    private Certificate sampleCertificate() {
        Certificate certificate = Certificate.builder()
            .id(1L)
            .certificateNumber("DMT/HV1/2026/001")
            .serialNumber("SN-001")
            .issueDate(LocalDate.of(2026, 6, 21))
            .assignedValue(new BigDecimal("12.500000"))
            .uncertainty(new BigDecimal("0.010000"))
            .diameter(new BigDecimal("10.000000"))
            .thickness(new BigDecimal("2.000000"))
            .authorizedSignatoryName("Dr. Ada")
            .authorizedSignatoryTitle("Lab Head")
            .certificateTemplate(CertificateTemplate.builder()
                .id(1L)
                .templateCode("HV1")
                .templateName("Vickers Hardness HV1")
                .active(true)
                .build())
            .status(CertificateStatus.APPROVED)
            .isActive(true)
            .build();

        certificate.getRepeatabilityMeasurements().add(RepeatabilityMeasurement.builder()
            .id(1L)
            .location("Center")
            .diagonalReading(new BigDecimal("12.500000"))
            .hardnessValue(new BigDecimal("540.000000"))
            .build());
        return certificate;
    }
}

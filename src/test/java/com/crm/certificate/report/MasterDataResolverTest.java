package com.crm.certificate.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.admin.service.BrandingAssetResolver;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import com.crm.certificate.report.resolver.MasterDataResolver;
import com.crm.certificate.report.resolver.TemplateResolver;
import java.util.List;
import org.junit.jupiter.api.Test;

class MasterDataResolverTest {

    @Test
    void resolvesConfigurableSectionsAndStandardsFromDelimitedMetadata() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        properties.setSectionCodes(List.of(
            "HEADER|Header Section|true|3|VISIBLE",
            "SUMMARY|Summary Section|false|2|HIDDEN",
            "FOOTER|Footer Section|true|1|VISIBLE"
        ));
        properties.setStandardReferences(List.of(
            "ISO 6507-1|2022|Vickers hardness|ISO",
            "ASTM E384|2019|Microindentation hardness|ASTM"
        ));

        ReportMasterDataSnapshot snapshot = new MasterDataResolver(properties, organizationProfileService(), brandingAssetResolver()).resolve();

        assertThat(snapshot.sections()).hasSize(3);
        assertThat(snapshot.sections().get(0).sectionCode()).isEqualTo("HEADER");
        assertThat(snapshot.sections().get(0).sectionName()).isEqualTo("Header Section");
        assertThat(snapshot.sections().get(0).displayOrder()).isEqualTo(3);
        assertThat(snapshot.sections().get(1).enabled()).isFalse();
        assertThat(snapshot.sections().get(1).visibility()).isEqualTo("HIDDEN");

        assertThat(snapshot.standardsReferences()).hasSize(2);
        assertThat(snapshot.standardsReferences().get(0).standardCode()).isEqualTo("ISO 6507-1");
        assertThat(snapshot.standardsReferences().get(0).revision()).isEqualTo("2022");
        assertThat(snapshot.standardsReferences().get(0).standardBody()).isEqualTo("ISO");
    }

    @Test
    void resolvesAdminManagedSectionsWhenAvailable() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        ReportSectionDefinitionRepository repository = org.mockito.Mockito.mock(ReportSectionDefinitionRepository.class);
        given(repository.findAll()).willReturn(List.of(
            ReportSectionDefinitionEntity.builder()
                .sectionCode("CERTIFICATE_HEADER")
                .sectionName("Header Section")
                .displayOrder(3)
                .enabled(true)
                .visible(true)
                .active(true)
                .build(),
            ReportSectionDefinitionEntity.builder()
                .sectionCode("CERTIFICATE_SUMMARY")
                .sectionName("Summary Section")
                .displayOrder(2)
                .enabled(false)
                .visible(false)
                .active(true)
                .build()
        ));

        ReportMasterDataSnapshot snapshot = new MasterDataResolver(properties, organizationProfileService(), brandingAssetResolver(), repository).resolve();

        assertThat(snapshot.sections()).hasSize(26);
        assertThat(snapshot.sections().get(0).sectionCode()).isEqualTo("CERTIFICATE_HEADER");
        assertThat(snapshot.sections().get(0).displayOrder()).isEqualTo(3);
        assertThat(snapshot.sections().get(0).sectionName()).isEqualTo("Header Section");
        assertThat(snapshot.sections().get(2).enabled()).isFalse();
        assertThat(snapshot.sections().get(2).visibility()).isEqualTo("HIDDEN");
    }

    @Test
    void resolvesTemplateMetadataAndOverridesJrxmlPathFromCertificateTemplate() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        TemplateResolver templateResolver = new TemplateResolver(new MasterDataResolver(properties, organizationProfileService(), brandingAssetResolver()));

        CertificateTemplate template = CertificateTemplate.builder()
            .templateCode("HV1")
            .templateName("Vickers Hardness HV1")
            .jrxml("reports/custom-hv1-template.jrxml")
            .active(true)
            .build();

        ReportTemplateVersion resolved = templateResolver.resolve(template);

        assertThat(resolved.templateCode()).isEqualTo("HV1");
        assertThat(resolved.version()).isEqualTo("1.0");
        assertThat(resolved.language()).isEqualTo("en");
        assertThat(resolved.orientation()).isEqualTo("Portrait");
        assertThat(resolved.paperSize()).isEqualTo("A4");
        assertThat(resolved.published()).isTrue();
        assertThat(resolved.approvalStatus()).isEqualTo("APPROVED");
        assertThat(resolved.jrxmlPath()).isEqualTo("reports/custom-hv1-template.jrxml");
    }

    @Test
    void resolvesVersionedTemplateDescriptorFromCertificateTemplate() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        TemplateResolver templateResolver = new TemplateResolver(new MasterDataResolver(properties, organizationProfileService(), brandingAssetResolver()));

        CertificateTemplate template = CertificateTemplate.builder()
            .templateCode("HV1")
            .templateName("Vickers Hardness HV1")
            .jrxml(
                "version=0.9|status=DRAFT|published=false|path=reports/archive/hv1-v09.jrxml;"
                    + "version=1.0|status=ACTIVE|published=true|path=reports/current/hv1-v10.jrxml"
            )
            .active(true)
            .build();

        ReportTemplateVersion resolved = templateResolver.resolve(template);

        assertThat(resolved.version()).isEqualTo("1.0");
        assertThat(resolved.status()).isEqualTo("ACTIVE");
        assertThat(resolved.published()).isTrue();
        assertThat(resolved.jrxmlPath()).isEqualTo("reports/current/hv1-v10.jrxml");
    }

    @Test
    void snapshotRetainsWatermarkTemplateAndMasterDataConcepts() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();

        ReportMasterDataSnapshot snapshot = new MasterDataResolver(properties, organizationProfileService(), brandingAssetResolver()).resolve();

        assertThat(snapshot.organizationProfile().organizationName()).isEqualTo("CRM Laboratory Services");
        assertThat(snapshot.brandingAsset().watermarkPath()).isEqualTo("/static/images/watermark.png");
        assertThat(snapshot.templateVersion().templateCode()).isEqualTo("CERT");
        assertThat(snapshot.templateVersion().published()).isTrue();
        assertThat(snapshot.watermarkProfile().displayText()).isEqualTo("Approved");
        assertThat(snapshot.certificateTypes()).isNotEmpty();
        assertThat(snapshot.measurementUnits()).isNotEmpty();
    }

    private OrganizationProfileService organizationProfileService() {
        OrganizationProfileService service = mock(OrganizationProfileService.class);
        given(service.toReportProfile()).willReturn(new OrganizationProfile(
            "CRM Laboratory Services",
            "Quality Control Division",
            "https://example.com",
            "quality@example.com"
        ));
        return service;
    }

    private BrandingAssetResolver brandingAssetResolver() {
        BrandingAssetResolver service = mock(BrandingAssetResolver.class);
        given(service.resolve(org.mockito.ArgumentMatchers.any())).willReturn(java.util.Optional.empty());
        return service;
    }
}

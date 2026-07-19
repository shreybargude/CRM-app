package com.crm.certificate.admin.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;

import com.crm.certificate.admin.entity.BrandingAssetType;
import com.crm.certificate.admin.repository.AccreditationProfileRepository;
import com.crm.certificate.admin.repository.BrandingAssetRepository;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.OrganizationProfileRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.admin.repository.SignatoryProfileRepository;
import com.crm.certificate.admin.repository.StandardReferenceRepository;
import com.crm.certificate.admin.repository.WatermarkProfileRepository;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.repository.CertificateTemplateHistoryRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
class AdminDemoDataInitializerSmokeTest {

    @Autowired
    private ReportMasterDataProperties properties;

    @Autowired
    private OrganizationProfileRepository organizationProfileRepository;

    @Autowired
    private BrandingAssetRepository brandingAssetRepository;

    @Autowired
    private CertificateTypeRepository certificateTypeRepository;

    @Autowired
    private StandardReferenceRepository standardReferenceRepository;

    @Autowired
    private SignatoryProfileRepository signatoryProfileRepository;

    @Autowired
    private AccreditationProfileRepository accreditationProfileRepository;

    @Autowired
    private ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    @Autowired
    private WatermarkProfileRepository watermarkProfileRepository;

    @Autowired
    private CertificateTemplateRepository certificateTemplateRepository;

    @Autowired
    private CertificateTemplateHistoryRepository certificateTemplateHistoryRepository;

    @Test
    void seedsDemoAdminDataWhenRepositoriesAreEmpty() {
        assertThat(organizationProfileRepository.count()).isGreaterThan(0);
        assertThat(organizationProfileRepository.findFirstByActiveTrueOrderByUpdatedAtDesc())
            .isPresent()
            .get()
            .satisfies(profile -> assertThat(profile.getLaboratoryName()).isEqualTo(properties.getOrganizationName()));

        assertThat(brandingAssetRepository.count()).isGreaterThanOrEqualTo(5);
        assertThat(brandingAssetRepository.findFirstByAssetTypeAndActiveTrueOrderByUpdatedAtDesc(BrandingAssetType.LOGO))
            .isPresent();

        assertThat(certificateTypeRepository.count()).isGreaterThanOrEqualTo(properties.getCertificateTypes().size());
        assertThat(standardReferenceRepository.count()).isGreaterThanOrEqualTo(properties.getStandardReferences().size());
        assertThat(signatoryProfileRepository.count()).isGreaterThanOrEqualTo(2);
        assertThat(accreditationProfileRepository.count()).isGreaterThan(0);
        assertThat(reportSectionDefinitionRepository.count()).isGreaterThanOrEqualTo(properties.getSectionCodes().size());
        assertThat(watermarkProfileRepository.count()).isGreaterThanOrEqualTo(3);

        CertificateTemplate template = certificateTemplateRepository.findByTemplateCode(properties.getTemplateCode())
            .orElseThrow(() -> new AssertionError("Expected seeded template code " + properties.getTemplateCode()));
        assertThat(template.getTemplateCode()).isEqualTo(properties.getTemplateCode());
        assertThat(certificateTemplateHistoryRepository.findByTemplate_IdOrderByCreatedAtDesc(template.getId()))
            .isNotEmpty();
    }
}

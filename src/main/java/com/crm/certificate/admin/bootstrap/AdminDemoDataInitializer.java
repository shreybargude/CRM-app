package com.crm.certificate.admin.bootstrap;

import com.crm.certificate.admin.entity.AccreditationProfileEntity;
import com.crm.certificate.admin.entity.BrandingAssetEntity;
import com.crm.certificate.admin.entity.BrandingAssetType;
import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.OrganizationProfileEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.entity.SignatoryProfileEntity;
import com.crm.certificate.admin.entity.StandardReferenceEntity;
import com.crm.certificate.admin.entity.WatermarkProfileEntity;
import com.crm.certificate.admin.repository.AccreditationProfileRepository;
import com.crm.certificate.admin.repository.BrandingAssetRepository;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.OrganizationProfileRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.admin.repository.SignatoryProfileRepository;
import com.crm.certificate.admin.repository.StandardReferenceRepository;
import com.crm.certificate.admin.repository.WatermarkProfileRepository;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.entity.CertificateTemplateHistory;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.repository.AuditEventRepository;
import com.crm.certificate.repository.CertificateTemplateHistoryRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@Profile("dev")
@Transactional
public class AdminDemoDataInitializer implements ApplicationRunner {

    private static final String SYSTEM_ACTOR = "SYSTEM";
    private static final byte[] DEMO_IMAGE_BYTES = Base64.getDecoder().decode(
        "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7+G2UAAAAASUVORK5CYII="
    );

    private final ReportMasterDataProperties properties;
    private final OrganizationProfileRepository organizationProfileRepository;
    private final BrandingAssetRepository brandingAssetRepository;
    private final CertificateTypeRepository certificateTypeRepository;
    private final StandardReferenceRepository standardReferenceRepository;
    private final SignatoryProfileRepository signatoryProfileRepository;
    private final AccreditationProfileRepository accreditationProfileRepository;
    private final ReportSectionDefinitionRepository reportSectionDefinitionRepository;
    private final WatermarkProfileRepository watermarkProfileRepository;
    private final CertificateTemplateRepository certificateTemplateRepository;
    private final CertificateTemplateHistoryRepository certificateTemplateHistoryRepository;
    private final AuditEventRepository auditEventRepository;
    private final AuditService auditService;

    public AdminDemoDataInitializer(
        ReportMasterDataProperties properties,
        OrganizationProfileRepository organizationProfileRepository,
        BrandingAssetRepository brandingAssetRepository,
        CertificateTypeRepository certificateTypeRepository,
        StandardReferenceRepository standardReferenceRepository,
        SignatoryProfileRepository signatoryProfileRepository,
        AccreditationProfileRepository accreditationProfileRepository,
        ReportSectionDefinitionRepository reportSectionDefinitionRepository,
        WatermarkProfileRepository watermarkProfileRepository,
        CertificateTemplateRepository certificateTemplateRepository,
        CertificateTemplateHistoryRepository certificateTemplateHistoryRepository,
        AuditEventRepository auditEventRepository,
        AuditService auditService
    ) {
        this.properties = properties;
        this.organizationProfileRepository = organizationProfileRepository;
        this.brandingAssetRepository = brandingAssetRepository;
        this.certificateTypeRepository = certificateTypeRepository;
        this.standardReferenceRepository = standardReferenceRepository;
        this.signatoryProfileRepository = signatoryProfileRepository;
        this.accreditationProfileRepository = accreditationProfileRepository;
        this.reportSectionDefinitionRepository = reportSectionDefinitionRepository;
        this.watermarkProfileRepository = watermarkProfileRepository;
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.certificateTemplateHistoryRepository = certificateTemplateHistoryRepository;
        this.auditEventRepository = auditEventRepository;
        this.auditService = auditService;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedOrganizationProfile();
        seedBrandingAssets();
        seedCertificateTypes();
        seedStandards();
        seedSignatories();
        seedAccreditation();
        seedReportSections();
        seedWatermarks();
        seedTemplate();
        seedAuditTrail();
    }

    private void seedOrganizationProfile() {
        if (organizationProfileRepository.count() > 0) {
            return;
        }
        organizationProfileRepository.save(OrganizationProfileEntity.builder()
            .laboratoryName(properties.getOrganizationName())
            .addressLine1(properties.getOrganizationAddress())
            .addressLine2("Metrology and hardness reference services")
            .city("Mumbai")
            .state("Maharashtra")
            .postalCode("400001")
            .country("India")
            .phone("+91-0000-000-000")
            .email(properties.getOrganizationEmail())
            .website(properties.getOrganizationWebsite())
            .accreditationSummary(properties.getAccreditationBody() + " " + properties.getAccreditationNumber() + " - " + properties.getAccreditationScope())
            .active(true)
            .createdBy(SYSTEM_ACTOR)
            .updatedBy(SYSTEM_ACTOR)
            .build());
    }

    private void seedBrandingAssets() {
        if (brandingAssetRepository.count() > 0) {
            return;
        }
        brandingAssetRepository.saveAll(List.of(
            demoBrandingAsset(BrandingAssetType.LOGO, "logo.png", 1),
            demoBrandingAsset(BrandingAssetType.HEADER_IMAGE, "header.png", 2),
            demoBrandingAsset(BrandingAssetType.FOOTER_IMAGE, "footer.png", 3),
            demoBrandingAsset(BrandingAssetType.SIGNATURE, "signature.png", 4),
            demoBrandingAsset(BrandingAssetType.WATERMARK, "watermark.png", 5)
        ));
    }

    private BrandingAssetEntity demoBrandingAsset(BrandingAssetType type, String assetName, int displayOrder) {
        return BrandingAssetEntity.builder()
            .assetType(type)
            .assetName(assetName)
            .assetPath("/admin/demo/" + assetName)
            .contentType("image/png")
            .fileSize((long) DEMO_IMAGE_BYTES.length)
            .fileBlob(DEMO_IMAGE_BYTES)
            .active(true)
            .displayOrder(displayOrder)
            .createdBy(SYSTEM_ACTOR)
            .updatedBy(SYSTEM_ACTOR)
            .build();
    }

    private void seedCertificateTypes() {
        if (certificateTypeRepository.count() > 0) {
            return;
        }
        List<String> codes = properties.getCertificateTypes();
        for (int index = 0; index < codes.size(); index++) {
            String code = codes.get(index);
            certificateTypeRepository.save(CertificateTypeEntity.builder()
                .typeCode(code)
                .typeName(prettyName(code))
                .description("Demo certificate type for " + prettyName(code))
                .layoutKey(code)
                .defaultTemplateCode(properties.getTemplateCode())
                .defaultWatermarkState("APPROVED")
                .active(true)
                .displayOrder(index + 1)
                .notes("Seeded demo certificate type")
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build());
        }
    }

    private void seedStandards() {
        if (standardReferenceRepository.count() > 0) {
            return;
        }
        List<String> standards = properties.getStandardReferences();
        for (int index = 0; index < standards.size(); index++) {
            String standard = standards.get(index);
            standardReferenceRepository.save(StandardReferenceEntity.builder()
                .standardCode(standard)
                .revision("Rev " + (index + 1))
                .standardTitle(standard + " Reference")
                .standardBody(standard.startsWith("ISO") ? "ISO" : standard.startsWith("ASTM") ? "ASTM" : "BIS")
                .effectiveDate(LocalDate.now().minusYears(1).plusMonths(index))
                .description("Seeded reference for admin demo use")
                .active(true)
                .displayOrder(index + 1)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build());
        }
    }

    private void seedSignatories() {
        if (signatoryProfileRepository.count() > 0) {
            return;
        }
        signatoryProfileRepository.saveAll(List.of(
            SignatoryProfileEntity.builder()
                .name("Dr. Ada Lovelace")
                .title("Laboratory Director")
                .qualification("PhD, Metrology")
                .signatureAssetPath("/admin/demo/signatures/ada.png")
                .signatureContentType("image/png")
                .approvalStatus("APPROVED")
                .active(true)
                .displayOrder(1)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build(),
            SignatoryProfileEntity.builder()
                .name("Mr. Alan Turing")
                .title("Quality Manager")
                .qualification("MSc, Quality Systems")
                .signatureAssetPath("/admin/demo/signatures/alan.png")
                .signatureContentType("image/png")
                .approvalStatus("PENDING")
                .active(false)
                .displayOrder(2)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build()
        ));
    }

    private void seedAccreditation() {
        if (accreditationProfileRepository.count() > 0) {
            return;
        }
        accreditationProfileRepository.save(AccreditationProfileEntity.builder()
            .accreditationBody(properties.getAccreditationBody())
            .accreditationNumber(properties.getAccreditationNumber())
            .scope(properties.getAccreditationScope())
            .effectiveDate(LocalDate.now().minusYears(1))
            .expiryDate(LocalDate.now().plusYears(1))
            .active(true)
            .createdBy(SYSTEM_ACTOR)
            .updatedBy(SYSTEM_ACTOR)
            .build());
    }

    private void seedReportSections() {
        if (reportSectionDefinitionRepository.count() > 0) {
            return;
        }
        List<String> sectionCodes = properties.getSectionCodes();
        for (int index = 0; index < sectionCodes.size(); index++) {
            String sectionCode = sectionCodes.get(index);
            reportSectionDefinitionRepository.save(ReportSectionDefinitionEntity.builder()
                .sectionCode(sectionCode)
                .sectionName(prettyName(sectionCode))
                .description("Seeded report section for admin demo use")
                .displayOrder(index + 1)
                .enabled(true)
                .requiredFlag(index < 5)
                .visible(true)
                .certificateTypesSupported(String.join(", ", properties.getCertificateTypes()))
                .active(true)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build());
        }
    }

    private void seedWatermarks() {
        if (watermarkProfileRepository.count() > 0) {
            return;
        }
        watermarkProfileRepository.saveAll(List.of(
            WatermarkProfileEntity.builder()
                .watermarkCode("DRAFT")
                .displayText("Draft")
                .description("Seeded demo watermark")
                .watermarkImagePath("/admin/demo/watermarks/draft.png")
                .watermarkContentType("image/png")
                .active(true)
                .displayOrder(1)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build(),
            WatermarkProfileEntity.builder()
                .watermarkCode("CONFIDENTIAL")
                .displayText("Confidential")
                .description("Seeded demo watermark")
                .watermarkImagePath("/admin/demo/watermarks/confidential.png")
                .watermarkContentType("image/png")
                .active(true)
                .displayOrder(2)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build(),
            WatermarkProfileEntity.builder()
                .watermarkCode("INTERNAL")
                .displayText("Internal")
                .description("Seeded demo watermark")
                .watermarkImagePath("/admin/demo/watermarks/internal.png")
                .watermarkContentType("image/png")
                .active(false)
                .displayOrder(3)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build()
        ));
    }

    private void seedTemplate() {
        if (certificateTemplateRepository.findByTemplateCode(properties.getTemplateCode()).isPresent()) {
            if (certificateTemplateHistoryRepository.findByTemplate_IdOrderByCreatedAtDesc(
                certificateTemplateRepository.findByTemplateCode(properties.getTemplateCode()).get().getId()).isEmpty()) {
                certificateTemplateRepository.findByTemplateCode(properties.getTemplateCode()).ifPresent(this::seedTemplateHistory);
            }
            return;
        }

        String jrxml = readResource("reports/certificate-template-v2.jrxml");
        CertificateTemplate template = certificateTemplateRepository.save(CertificateTemplate.builder()
            .templateCode(properties.getTemplateCode())
            .templateName("Demo Certificate Template")
            .jrxml(jrxml)
            .version(properties.getTemplateVersion())
            .effectiveDate(LocalDate.now().minusMonths(1))
            .published(true)
            .previewAvailable(true)
            .notes("Seeded demo template")
            .active(true)
            .createdBy(SYSTEM_ACTOR)
            .updatedBy(SYSTEM_ACTOR)
            .build());
        seedTemplateHistory(template);
    }

    private void seedTemplateHistory(CertificateTemplate template) {
        if (!certificateTemplateHistoryRepository.findByTemplate_IdOrderByCreatedAtDesc(template.getId()).isEmpty()) {
            return;
        }
        certificateTemplateHistoryRepository.save(CertificateTemplateHistory.builder()
            .template(template)
            .templateCode(template.getTemplateCode())
            .templateName(template.getTemplateName())
            .version(template.getVersion())
            .jrxml(template.getJrxml())
            .effectiveDate(template.getEffectiveDate())
            .published(Boolean.TRUE.equals(template.getPublished()))
            .active(Boolean.TRUE.equals(template.getActive()))
            .previewAvailable(Boolean.TRUE.equals(template.getPreviewAvailable()))
            .notes(template.getNotes())
            .snapshotAction("CREATE")
            .createdBy(SYSTEM_ACTOR)
            .build());
    }

    private void seedAuditTrail() {
        if (auditEventRepository.count() > 0) {
            return;
        }
        auditService.logAuditEvent(null, AuditActions.CREATE, SYSTEM_ACTOR, "Seeded demo organization profile");
        auditService.logAuditEvent(null, AuditActions.CREATE, SYSTEM_ACTOR, "Seeded demo branding assets");
        auditService.logAuditEvent(null, AuditActions.CREATE, SYSTEM_ACTOR, "Seeded demo certificate governance data");
        auditService.logAuditEvent(null, AuditActions.CREATE, SYSTEM_ACTOR, "Seeded demo standards and signatories");
        auditService.logAuditEvent(null, AuditActions.CREATE, SYSTEM_ACTOR, "Seeded demo accreditation, sections, and watermarks");
    }

    private String readResource(String path) {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to load demo resource: " + path, ex);
        }
    }

    private String prettyName(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        String normalized = value.replace('_', ' ').toLowerCase(Locale.ROOT).trim();
        StringBuilder result = new StringBuilder(normalized.length());
        boolean capitalizeNext = true;
        for (char ch : normalized.toCharArray()) {
            if (Character.isWhitespace(ch)) {
                result.append(ch);
                capitalizeNext = true;
            } else if (capitalizeNext) {
                result.append(Character.toUpperCase(ch));
                capitalizeNext = false;
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }
}

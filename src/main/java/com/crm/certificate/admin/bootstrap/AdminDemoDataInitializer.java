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
import com.crm.certificate.reportcontent.entity.ReportContentBlockEntity;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.repository.AuditEventRepository;
import com.crm.certificate.repository.CertificateTemplateHistoryRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import java.util.ArrayList;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Comparator;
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
    private final ReportContentDefinitionRepository reportContentDefinitionRepository;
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
        ReportContentDefinitionRepository reportContentDefinitionRepository,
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
        this.reportContentDefinitionRepository = reportContentDefinitionRepository;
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
        seedReportContent();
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
        List<String> codes = new ArrayList<>(properties.getCertificateTypes());
        if (codes.stream().noneMatch(code -> "HRBW".equalsIgnoreCase(code))) {
            codes.add(0, "HRBW");
        }
        int nextDisplayOrder = certificateTypeRepository.findAll().stream()
            .map(CertificateTypeEntity::getDisplayOrder)
            .filter(order -> order != null)
            .max(Integer::compareTo)
            .orElse(0) + 1;
        for (int index = 0; index < codes.size(); index++) {
            String code = codes.get(index);
            if (certificateTypeRepository.findByTypeCodeIgnoreCase(code).isPresent()) {
                continue;
            }
            certificateTypeRepository.save(CertificateTypeEntity.builder()
                .typeCode(code)
                .typeName(demoCertificateTypeName(code))
                .description("Demo certificate type for " + prettyName(code))
                .layoutKey(code)
                .defaultTemplateCode(properties.getTemplateCode())
                .defaultWatermarkState("APPROVED")
                .active(true)
                .displayOrder(nextDisplayOrder + index)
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
                .name("Dr. Ada")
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

    private void seedReportContent() {
        List<DemoReportContentSeed> seeds = demoReportContentSeeds();
        for (int index = 0; index < seeds.size(); index++) {
            DemoReportContentSeed seed = seeds.get(index);
            if (reportContentDefinitionRepository.findByContentCodeIgnoreCase(seed.contentCode()).isPresent()) {
                continue;
            }
            ReportSectionDefinitionEntity reportSection = ensureDemoReportSection(seed);
            CertificateTypeEntity hrbwCertificateType = certificateTypeRepository.findByTypeCodeIgnoreCase("HRBW")
                .orElseThrow(() -> new IllegalStateException("Missing HRBW certificate type for demo report content seeding."));

            ReportContentDefinitionEntity definition = ReportContentDefinitionEntity.builder()
                .contentCode(seed.contentCode())
                .contentName(seed.contentName())
                .contentScope(ReportContentScope.CERTIFICATE_TYPE)
                .certificateType(hrbwCertificateType)
                .reportSection(reportSection)
                .sectionRequirement(seed.sectionRequirement())
                .renderType(seed.renderType())
                .visible(true)
                .displayOrder(index + 1)
                .active(true)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build();

            ReportContentVersionEntity version = ReportContentVersionEntity.builder()
                .reportContentDefinition(definition)
                .versionNumber(1)
                .status(ReportContentStatus.ACTIVE)
                .contentFormat(seed.contentFormat())
                .title(seed.contentName())
                .summary(seed.summary())
                .richTextContent(String.join("\n", seed.lines()))
                .approvedBy(SYSTEM_ACTOR)
                .approvedAt(LocalDateTime.now())
                .effectiveFrom(LocalDate.now().minusDays(1))
                .publishedAt(LocalDateTime.now())
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build();

            for (int lineIndex = 0; lineIndex < seed.lines().size(); lineIndex++) {
                String line = seed.lines().get(lineIndex);
                ReportContentBlockEntity block = ReportContentBlockEntity.builder()
                    .reportContentVersion(version)
                    .blockType(seed.blockType())
                    .sequence(lineIndex + 1)
                    .textContent(line)
                    .visible(true)
                    .contentType("text/plain")
                    .createdBy(SYSTEM_ACTOR)
                    .updatedBy(SYSTEM_ACTOR)
                    .build();
                version.getBlocks().add(block);
            }

            definition.getVersions().add(version);
            reportContentDefinitionRepository.save(definition);
        }
    }

    private ReportSectionDefinitionEntity ensureDemoReportSection(DemoReportContentSeed seed) {
        return reportSectionDefinitionRepository.findBySectionCodeIgnoreCase(seed.sectionCode())
            .orElseGet(() -> reportSectionDefinitionRepository.save(ReportSectionDefinitionEntity.builder()
                .sectionCode(seed.sectionCode())
                .sectionName(seed.contentName())
                .description("Seeded demo report section for HRBW certificate content")
                .displayOrder(nextReportSectionDisplayOrder())
                .enabled(true)
                .requiredFlag(seed.sectionRequirement() == SectionRequirement.REQUIRED || seed.sectionRequirement() == SectionRequirement.SYSTEM)
                .visible(true)
                .certificateTypesSupported("HRBW")
                .active(true)
                .createdBy(SYSTEM_ACTOR)
                .updatedBy(SYSTEM_ACTOR)
                .build()));
    }

    private int nextReportSectionDisplayOrder() {
        return reportSectionDefinitionRepository.findAll().stream()
            .map(ReportSectionDefinitionEntity::getDisplayOrder)
            .filter(order -> order != null)
            .max(Comparator.naturalOrder())
            .orElse(0) + 1;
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
        auditService.logAuditEvent(null, AuditActions.CREATE, SYSTEM_ACTOR, "Seeded demo HRBW report content");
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

    private String demoCertificateTypeName(String code) {
        if ("HRBW".equalsIgnoreCase(code)) {
            return "Rockwell HRBW";
        }
        return prettyName(code);
    }

    private List<DemoReportContentSeed> demoReportContentSeeds() {
        return List.of(
            new DemoReportContentSeed(
                "HRBW_CERTIFICATE_IDENTITY",
                "Certificate Identity",
                "CERTIFICATE_IDENTITY",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Certificate identity and governing standards",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Certified Reference Material (CRM) Hardness Test Block Rockwell Scale HRBW",
                    "ISO 17034:2016, ASTM E18:2024, ISO 6508-3:2023",
                    "Certificate No: CRM/HRBW-001/2025",
                    "Serial No: 109824",
                    "Date of issue: 01-08-2025",
                    "Validity: 5 years"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_PURPOSE",
                "Purpose",
                "PURPOSE",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Purpose of the HRBW CRM certificate",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "The Certificate of Certified Reference Material (CRM) for Rockwell Hardness Scale HRBW, conforming to ISO 17034:2016, ISO 33405:2024 and NABL, India requirements, provides the assigned hardness value along with the associated uncertainties related to characterization, homogeneity, and stability.",
                    "It also includes a statement of metrological traceability and a complete specification of the hardness block.",
                    "The Rockwell Hardness Superficial Test Block is issued with dual certification in accordance with ASTM and ISO/IS standards and has a validity period of five years."
                )
            ),
            new DemoReportContentSeed(
                "HRBW_APPLICATIONS",
                "Applications",
                "APPLICATIONS",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Primary CRM use cases",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Indented use of the Certified Reference Material (CRM), Rockwell Hardness HRBW Test Block",
                    "Standardized the hardness testing machine by indirect verification",
                    "Standardized the hardness testing machine by daily verification",
                    "Standardized the hardness testing methods as per ASTM/ISO/IS",
                    "Third-party verification of test method during an audit",
                    "Standardized the indenters for Rockwell Hardness Test"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_MEASUREMENT_METHOD",
                "Measurement Method",
                "MEASUREMENT_METHOD",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Method used to characterize the CRM",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "The Rockwell Hardness HRBW was tested at M/s Deepmet Testing Private Limited (formerly known as Deep Metallurgical Services) using high-precision, one decimal accuracy smart machines operating under accredited test parameters in accordance with ISO/IEC 17025:2017.",
                    "The hardness testing machine was calibrated by direct verification of the test force, test cycle, measurement system, indenter, and indirect verification of the testing machine in accordance with ASTM E18:2024 Annexure 4 and ISO 6508-3:2023.",
                    "All calibration devices used are traceable to National Metrology Institutes (NMI), National Physical Laboratory (NPL), and NABL, India.",
                    "The testing machine was further verified using standard hardness test blocks calibrated by NMI/NPL, India, and by test blocks traceable to NIST (USA) and UKAS (UK)."
                )
            ),
            new DemoReportContentSeed(
                "HRBW_CHARACTERIZATION",
                "Characterization",
                "CHARACTERIZATION",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Characterization and uncertainty basis",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "The certified property value of the Rockwell Hardness HRBW has been established through a non-operationally defined measurand using two methods of demonstrable accuracy of HRBW and Rockwell Superficial HR15TW in an accredited and competent laboratory, Deep Metallurgical Services.",
                    "The uncertainties associated with the property value represent an expanded uncertainty corresponding to a confidence level of 95%, with a typical coverage factor of k = 2.",
                    "The combined uncertainty of the CRM is determined from the root-sum-square of the individual components."
                )
            ),
            new DemoReportContentSeed(
                "HRBW_UNCERTAINTY",
                "Uncertainty Explanation and Equation",
                "UNCERTAINTY",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Uncertainty explanation and governing equation",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "The combined uncertainty, ucrm, is calculated by combining the squared contributions of all individual uncertainty components.",
                    "ucrm = sqrt(u1^2 + u2^2 + u3^2)"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_TRACEABILITY",
                "Metrological Traceability",
                "METROLOGICAL_TRACEABILITY",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Traceability to national metrology",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "The Certified Reference Material (CRM) of Hardness Test Block Rockwell Hardness HRBW equipped with precise measurement capabilities is traceable to the national metrological institute NPL, India.",
                    "Consequently, all measurement results are traceable to the internationally recognized representation of SI units."
                )
            ),
            new DemoReportContentSeed(
                "HRBW_MANUFACTURING",
                "Manufacturing",
                "MANUFACTURING_INFORMATION",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Manufacturing of the CRM hardness block",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "The certified reference Rockwell Hardness HRBW is made from secondary refined and vacuum-degassed low alloy steel.",
                    "This steel block is processed in such a way as to produce uniform and repeatable hardness.",
                    "The physical dimension of the hardness test block conforms to the requirements of ASTM E18-2024 Annexure A4 and ISO 6508-3-2023."
                )
            ),
            new DemoReportContentSeed(
                "HRBW_PHYSICAL_SPECIFICATIONS",
                "Physical Specifications",
                "PHYSICAL_SPECIFICATIONS",
                SectionRequirement.REQUIRED,
                ReportRenderType.TECHNICAL_SPECIFICATIONS,
                ReportContentFormat.STRUCTURED,
                "Physical specification table",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Parameter: Diameter x Thickness, mm | ASTM requirement: >=6.0 <=16 | ISO/IS requirement: >=6 | Actual observed value: 64 mm x 14.5 mm",
                    "Parameter: Test surface area, mm^2 | ASTM requirement: <=2600 max | ISO/IS requirement: - | Actual observed value: 2400 mm^2",
                    "Parameter: Deviation from surface flatness, test & bottom, mm | ASTM requirement: <=0.005 | ISO/IS requirement: <=0.01 | Actual observed value: 0.001",
                    "Parameter: Deviation from surface parallelism, test & bottom, mm | ASTM requirement: <=0.0002 per mm | ISO/IS requirement: <=0.02 | Actual observed value: 0.001",
                    "Parameter: Surface roughness, test mm | ASTM requirement: Ra <=0.003 | ISO/IS requirement: <=0.0003 | Actual observed value: 0.001"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_TESTING_CYCLE",
                "Testing Cycle",
                "TESTING_CYCLE",
                SectionRequirement.REQUIRED,
                ReportRenderType.TECHNICAL_SPECIFICATIONS,
                ReportContentFormat.STRUCTURED,
                "Testing cycle table",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Test cycle: Indenter contact velocity | Tolerance: <=1.0 mm/s",
                    "Test cycle: Dwell time for preliminary force | Tolerance: 2.0 s",
                    "Test cycle: Additional time for additional test force application | Tolerance: 2.0 s",
                    "Test cycle: Dwell time for total test force | Tolerance: 4.0 s",
                    "Test cycle: Dwell time for elastic recovery | Tolerance: 2.0 s",
                    "Test cycle: Read out time | Tolerance: 2.0 s"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_REPEATABILITY_MEASUREMENTS",
                "Repeatability Measurements",
                "REPEATABILITY_MEASUREMENTS",
                SectionRequirement.REQUIRED,
                ReportRenderType.REPEATABILITY_TABLE,
                ReportContentFormat.STRUCTURED,
                "Repeatability table",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Location: Centre of the 1st quadrant | Rockwell HRBW reading: 97.7",
                    "Location: Centre of the 2nd quadrant | Rockwell HRBW reading: 97.8",
                    "Location: Centre of the 3rd quadrant | Rockwell HRBW reading: 98.0",
                    "Location: Centre of the 4th quadrant | Rockwell HRBW reading: 97.7",
                    "Location: Centre | Rockwell HRBW reading: 98.0"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_AVERAGE",
                "Average",
                "AVERAGE",
                SectionRequirement.OPTIONAL,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Average hardness result",
                ReportContentBlockType.PARAGRAPH,
                List.of("Average: 97.8 HRBW")
            ),
            new DemoReportContentSeed(
                "HRBW_RANGE_REPEATABILITY",
                "Range / Repeatability",
                "RANGE_REPEATABILITY",
                SectionRequirement.OPTIONAL,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Repeatability summary",
                ReportContentBlockType.PARAGRAPH,
                List.of("Range / Repeatability: 0.30 HRBW")
            ),
            new DemoReportContentSeed(
                "HRBW_UNCERTAINTY_SUMMARY",
                "Uncertainty",
                "UNCERTAINTY_SUMMARY",
                SectionRequirement.OPTIONAL,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Expanded uncertainty summary",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Uncertainty: +/-10.31 HRBW",
                    "Expanded uncertainty corresponds to a confidence level of 95% with k = 2."
                )
            ),
            new DemoReportContentSeed(
                "HRBW_ASSIGNED_VALUE",
                "Assigned Value",
                "ASSIGNED_VALUE",
                SectionRequirement.OPTIONAL,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Assigned hardness value",
                ReportContentBlockType.PARAGRAPH,
                List.of("Assigned value: 97.8 HRBW")
            ),
            new DemoReportContentSeed(
                "HRBW_INSTRUCTIONS_FOR_USE",
                "Instructions for Use",
                "INSTRUCTIONS_FOR_USE",
                SectionRequirement.OPTIONAL,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Instructions for handling and use",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "The hardness block must be carefully handled using clean gloves and held only by the edge to avoid scratches or corrosion.",
                    "Store the block in its original box at 23 +/- 2 C and <= 50 % RH.",
                    "Use only within the engraved circle for Rockwell Hardness HRBW and keep indentations at least 5 mm apart."
                )
            ),
            new DemoReportContentSeed(
                "HRBW_MARKING",
                "Marking",
                "MARKING",
                SectionRequirement.OPTIONAL,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Marking details",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Certificate No: DMT/HRBW/Lot 1/2025",
                    "Serial Number: 109824",
                    "Size of the block: 64 mm x 14.2 mm thickness",
                    "Logo of the manufacturing agency: DMT",
                    "Date of manufacturing: 01-08-2024",
                    "Validity of CRM: 5 years"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_STORAGE",
                "Storage",
                "STORAGE",
                SectionRequirement.OPTIONAL,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Storage conditions",
                ReportContentBlockType.PARAGRAPH,
            List.of("23 +/- 2 C and <= 50 % RH")
            ),
            new DemoReportContentSeed(
                "HRBW_GENERAL_COMMENTS",
                "General Comment",
                "GENERAL_COMMENTS",
                SectionRequirement.OPTIONAL,
                ReportRenderType.NOTE,
                ReportContentFormat.STRUCTURED,
                "General comment from the reference program",
                ReportContentBlockType.NOTE,
                List.of("This certificate pertains to the above CRM.")
            ),
            new DemoReportContentSeed(
                "HRBW_ORGANIZATION_DETAILS",
                "Organization Details",
                "ORGANIZATION_DETAILS",
                SectionRequirement.REQUIRED,
                ReportRenderType.PARAGRAPH,
                ReportContentFormat.STRUCTURED,
                "Organization and RMP details",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Name of the RMP: Deepmet Testing Private Limited (formerly Deep Metallurgical Services)",
                    "Address of the RMP: 20, New Modella Industrial Estate, Padwal Nagar, Wagle Industrial Estate, Thane, Maharashtra, India, Pin 400604",
                    "Contact details: +91 982216539, 8850348047, 7977222367",
                    "Accreditation body and number: NABL, QCI, India | NABL-CRM-001"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_VERIFICATION_INFORMATION",
                "Certificate Verification",
                "VERIFICATION_INFORMATION",
                SectionRequirement.SYSTEM,
                ReportRenderType.VERIFICATION,
                ReportContentFormat.STRUCTURED,
                "Verification panel",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Certificate Number: CRM-HRBW-001",
                    "Verification URL: /verify/CRM-HRBW-001",
                    "Revision: 1.0",
                    "Issue Date: 01-08-2025"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_AUTHORIZED_SIGNATORY",
                "Authorized Signatory",
                "AUTHORIZED_SIGNATORY",
                SectionRequirement.SYSTEM,
                ReportRenderType.SIGNATORY,
                ReportContentFormat.STRUCTURED,
                "Authorized signatory panel",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Name: K.K. Karmakar",
                    "Designation: For Deepmet Testing Services (Formerly Deep Metallurgical Services)",
                    "Approval Status: APPROVED",
                    "Signature: K.K. Karmakar, Authorized Signatory"
                )
            ),
            new DemoReportContentSeed(
                "HRBW_DISCLAIMER",
                "Disclaimer",
                "DISCLAIMER",
                SectionRequirement.OPTIONAL,
                ReportRenderType.FOOTER,
                ReportContentFormat.STRUCTURED,
                "Certificate disclaimer",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "This certificate, except in full, should not be produced without the written permission of the authorized signatory."
                )
            ),
            new DemoReportContentSeed(
                "HRBW_FOOTER",
                "Footer",
                "FOOTER",
                SectionRequirement.SYSTEM,
                ReportRenderType.FOOTER,
                ReportContentFormat.STRUCTURED,
                "Footer panel",
                ReportContentBlockType.PARAGRAPH,
                List.of(
                    "Deepmet Testing Private Limited (formerly Deep Metallurgical Services)",
                    "20, New Modella Industrial Estate, Padwal Nagar, Wagle Industrial Estate, Thane, Maharashtra, India, Pin 400604",
                    "+91 982216539, 8850348047, 7977222367",
                    "Page X of Y",
                    "This certificate shall not be reproduced except in full without written approval of the issuing laboratory."
                )
            )
        );
    }

    private record DemoReportContentSeed(
        String contentCode,
        String contentName,
        String sectionCode,
        SectionRequirement sectionRequirement,
        ReportRenderType renderType,
        ReportContentFormat contentFormat,
        String summary,
        ReportContentBlockType blockType,
        List<String> lines
    ) {
    }
}

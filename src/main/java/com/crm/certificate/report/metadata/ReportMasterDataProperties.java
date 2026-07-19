package com.crm.certificate.report.metadata;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "crm.certificate.report")
public class ReportMasterDataProperties {

    private String organizationName = "CRM Laboratory Services";
    private String organizationAddress = "Quality Control Division";
    private String organizationWebsite = "https://example.org";
    private String organizationEmail = "quality@example.org";

    private String accreditationBody = "NABL";
    private String accreditationNumber = "NABL-CRM-001";
    private String accreditationScope = "Hardness measurement and certificate issuance";

    private String logoPath = "/static/images/logo.png";
    private String headerImagePath = "/static/images/header.png";
    private String footerImagePath = "/static/images/footer.png";
    private String watermarkPath = "/static/images/watermark.png";
    private String signaturePath = "/static/images/signature.png";

    private String templateCode = "CERT";
    private String templateVersion = "1.0";
    private String templateStatus = "ACTIVE";
    private String templateLanguage = "en";
    private String templateOrientation = "Portrait";
    private String templatePaperSize = "A4";
    private boolean templatePublished = true;
    private String templateApprovalStatus = "APPROVED";
    private String templateJrxmlPath = "reports/certificate-template-v2.jrxml";

    private String verificationBaseUrl = "/verify/%s";

    private List<String> certificateTypes = new ArrayList<>(List.of(
        "HV1",
        "HV5",
        "HV10",
        "HV30",
        "HRA",
        "HRB",
        "HRC",
        "HBW",
        "Brinell",
        "Vickers",
        "Knoop"
    ));

    private List<String> standardReferences = new ArrayList<>(List.of(
        "ISO 6507-1",
        "ASTM E384",
        "BIS 1501"
    ));

    private List<String> measurementUnits = new ArrayList<>(List.of(
        "HV",
        "HRA",
        "HRB",
        "HRC",
        "HBW"
    ));

    private List<String> sectionCodes = new ArrayList<>(List.of(
        "CERTIFICATE_HEADER",
        "CERTIFICATE_IDENTITY",
        "CERTIFICATE_SUMMARY",
        "PRODUCT_INFORMATION",
        "PURPOSE",
        "APPLICATION",
        "SCOPE",
        "TRACEABILITY",
        "MANUFACTURING_INFORMATION",
        "ENVIRONMENTAL_CONDITIONS",
        "TECHNICAL_CHARACTERISTICS",
        "TECHNICAL_SPECIFICATIONS",
        "MEASUREMENT_RESULTS",
        "REPEATABILITY_MEASUREMENTS",
        "STATISTICAL_SUMMARY",
        "INSTRUCTIONS_FOR_USE",
        "STORAGE_INFORMATION",
        "MARKING",
        "PACKAGING",
        "GENERAL_COMMENTS",
        "STANDARDS",
        "REFERENCES",
        "VERIFICATION_INFORMATION",
        "REVISION_INFORMATION",
        "AUTHORIZED_SIGNATORY",
        "FOOTER"
    ));
}

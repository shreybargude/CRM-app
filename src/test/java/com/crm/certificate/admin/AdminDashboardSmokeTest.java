package com.crm.certificate.admin;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.util.UriComponentsBuilder;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.repository.CertificateTemplateHistoryRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import com.crm.certificate.admin.repository.WatermarkProfileRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class AdminDashboardSmokeTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CertificateTemplateRepository certificateTemplateRepository;

    @Autowired
    private CertificateTemplateHistoryRepository certificateTemplateHistoryRepository;

    @Autowired
    private WatermarkProfileRepository watermarkProfileRepository;

    @Test
    void dashboardRendersSeededFallbackData() {
        TestRestTemplate adminRestTemplate = restTemplate.withBasicAuth("admin", "admin123");

        ResponseEntity<String> dashboardResponse = adminRestTemplate.getForEntity(url("/admin"), String.class);
        assertThat(dashboardResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(dashboardResponse.getBody()).contains("Administration dashboard");
        assertThat(dashboardResponse.getBody()).contains("Configuration completeness");
        assertThat(dashboardResponse.getBody()).contains("Organization Profile");
        assertThat(dashboardResponse.getBody()).contains("Branding Assets");
        assertThat(dashboardResponse.getBody()).contains("/admin/report-content");
        assertThat(dashboardResponse.getBody()).contains("/admin/organization-profile");
        assertThat(dashboardResponse.getBody()).contains("/admin/templates");
        assertThat(dashboardResponse.getBody()).contains("/admin/watermarks");
    }

    @Test
    void organizationProfileRendersSeededFallbackData() {
        TestRestTemplate adminRestTemplate = restTemplate.withBasicAuth("admin", "admin123");

        ResponseEntity<String> profileResponse = adminRestTemplate.getForEntity(url("/admin/organization-profile"), String.class);
        assertThat(profileResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(profileResponse.getBody()).contains("Organization profile");
        assertThat(profileResponse.getBody()).contains("CRM Laboratory Services");
        assertThat(profileResponse.getBody()).contains("Quality Control Division");
        assertThat(profileResponse.getBody()).contains("Save Profile");
    }

    @Test
    void standardsAndSignatoriesRenderSeededFallbackData() {
        TestRestTemplate adminRestTemplate = restTemplate.withBasicAuth("admin", "admin123");

        ResponseEntity<String> standardsResponse = adminRestTemplate.getForEntity(url("/admin/standards"), String.class);
        assertThat(standardsResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(standardsResponse.getBody()).contains("ISO 6507-1");
        assertThat(standardsResponse.getBody()).contains("ASTM E384");
        assertThat(standardsResponse.getBody()).contains("Create Standard");

        ResponseEntity<String> signatoriesResponse = adminRestTemplate.getForEntity(url("/admin/signatories"), String.class);
        assertThat(signatoriesResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(signatoriesResponse.getBody()).contains("Dr. Ada Lovelace");
        assertThat(signatoriesResponse.getBody()).contains("Mr. Alan Turing");
        assertThat(signatoriesResponse.getBody()).contains("Upload");
    }

    @Test
    void remainingAdminPagesRenderSeededFallbackData() {
        TestRestTemplate adminRestTemplate = restTemplate.withBasicAuth("admin", "admin123");

        ResponseEntity<String> brandingResponse = adminRestTemplate.getForEntity(url("/admin/branding-assets"), String.class);
        assertThat(brandingResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(brandingResponse.getBody()).contains("Branding assets");
        assertThat(brandingResponse.getBody()).contains("logo.png");
        assertThat(brandingResponse.getBody()).contains("signature.png");

        ResponseEntity<String> certificateTypesResponse = adminRestTemplate.getForEntity(url("/admin/certificate-types"), String.class);
        assertThat(certificateTypesResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(certificateTypesResponse.getBody()).contains("Certificate types");
        assertThat(certificateTypesResponse.getBody()).contains("HV1");
        assertThat(certificateTypesResponse.getBody()).contains("HV5");

        ResponseEntity<String> accreditationResponse = adminRestTemplate.getForEntity(url("/admin/accreditation"), String.class);
        assertThat(accreditationResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(accreditationResponse.getBody()).contains("Accreditation");
        assertThat(accreditationResponse.getBody()).contains("NABL");
        assertThat(accreditationResponse.getBody()).contains("NABL-CRM-001");

        ResponseEntity<String> templatesResponse = adminRestTemplate.getForEntity(url("/admin/templates"), String.class);
        assertThat(templatesResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(templatesResponse.getBody()).contains("Templates");
        assertThat(templatesResponse.getBody()).contains("CERT");
        assertThat(templatesResponse.getBody()).contains("Create Template");

        ResponseEntity<String> reportSectionsResponse = adminRestTemplate.getForEntity(url("/admin/report-sections"), String.class);
        assertThat(reportSectionsResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(reportSectionsResponse.getBody()).contains("Report Sections");
        assertThat(reportSectionsResponse.getBody()).contains("CERTIFICATE_HEADER");
        assertThat(reportSectionsResponse.getBody()).contains("Create");

        ResponseEntity<String> watermarksResponse = adminRestTemplate.getForEntity(url("/admin/watermarks"), String.class);
        assertThat(watermarksResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(watermarksResponse.getBody()).contains("Watermarks");
        assertThat(watermarksResponse.getBody()).contains("DRAFT");
        assertThat(watermarksResponse.getBody()).contains("CONFIDENTIAL");
    }

    @Test
    void templateHistoryRendersSeededFallbackData() {
        TestRestTemplate adminRestTemplate = restTemplate.withBasicAuth("admin", "admin123");

        CertificateTemplate template = certificateTemplateRepository.findByTemplateCode("CERT")
            .orElseThrow(() -> new AssertionError("Expected seeded CERT template"));
        ResponseEntity<String> historyResponse = adminRestTemplate.getForEntity(url("/admin/templates/{id}/history", template.getId()), String.class);
        assertThat(historyResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(historyResponse.getBody()).contains("Template History");
        assertThat(historyResponse.getBody()).contains("CERT");
        assertThat(historyResponse.getBody()).contains("CREATE");

        Long historyId = certificateTemplateHistoryRepository.findByTemplate_IdOrderByCreatedAtDesc(template.getId())
            .stream()
            .findFirst()
            .map(history -> history.getId())
            .orElseThrow(() -> new AssertionError("Expected seeded template history"));
        ResponseEntity<String> historyDetailResponse = adminRestTemplate.getForEntity(
            url("/admin/templates/history/{historyId}", historyId),
            String.class
        );
        assertThat(historyDetailResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(historyDetailResponse.getBody()).contains("Template Version");
        assertThat(historyDetailResponse.getBody()).contains("CREATE");
        assertThat(historyDetailResponse.getBody()).contains("Back to history");
    }

    @Test
    void watermarkPreviewRendersSeededFallbackData() {
        TestRestTemplate adminRestTemplate = restTemplate.withBasicAuth("admin", "admin123");

        Long watermarkId = watermarkProfileRepository.findFirstByWatermarkCodeIgnoreCaseAndActiveTrueOrderByUpdatedAtDesc("DRAFT")
            .or(() -> watermarkProfileRepository.findAll().stream().filter(watermark -> "DRAFT".equalsIgnoreCase(watermark.getWatermarkCode())).findFirst())
            .map(watermark -> watermark.getId())
            .orElseThrow(() -> new AssertionError("Expected seeded DRAFT watermark"));

        ResponseEntity<String> previewResponse = adminRestTemplate.getForEntity(url("/admin/watermarks/{id}/preview", watermarkId), String.class);
        assertThat(previewResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(previewResponse.getBody()).contains("Watermark");
        assertThat(previewResponse.getBody()).contains("DRAFT");
        assertThat(previewResponse.getBody()).contains("Preview");

        ResponseEntity<byte[]> previewImageResponse = adminRestTemplate.getForEntity(
            url("/admin/watermarks/{id}/preview-image", watermarkId),
            byte[].class
        );
        assertThat(previewImageResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    private String url(String path) {
        return UriComponentsBuilder.fromHttpUrl("http://localhost:" + port)
            .path(path)
            .toUriString();
    }

    private String url(String path, Object... uriVariables) {
        return UriComponentsBuilder.fromHttpUrl("http://localhost:" + port)
            .path(path)
            .buildAndExpand(uriVariables)
            .toUriString();
    }
}

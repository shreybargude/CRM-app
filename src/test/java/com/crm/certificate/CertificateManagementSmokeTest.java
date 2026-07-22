package com.crm.certificate;

import static org.assertj.core.api.Assertions.assertThat;

import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.time.LocalDate;
import java.util.UUID;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.boot.test.web.client.TestRestTemplate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class CertificateManagementSmokeTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CertificateTemplateRepository certificateTemplateRepository;

    @Autowired
    private CertificateRepository certificateRepository;

    @Test
    void certificateLifecycleWorksOverHttp() {
        TestRestTemplate authedRestTemplate = restTemplate.withBasicAuth("operator", "operator123");
        CertificateTemplate template = certificateTemplateRepository.findAllOrderByTemplateCode()
            .stream()
            .findFirst()
            .orElseThrow(() -> new AssertionError("Expected at least one certificate template"));

        LocalDate issueDate = LocalDate.now().minusDays(1);
        String certificateNumber = "SMOKE-" + UUID.randomUUID();
        String serialNumber = "SERIAL-" + UUID.randomUUID();
        ResponseEntity<String> createFormResponse = authedRestTemplate.getForEntity(url("/certificates/create"), String.class);
        String csrfToken = extractCsrfToken(createFormResponse.getBody());
        String sessionCookie = extractSessionCookie(createFormResponse.getHeaders());

        ResponseEntity<String> rootResponse = authedRestTemplate.getForEntity(url("/"), String.class);
        if (rootResponse.getStatusCode().is3xxRedirection()) {
            assertThat(rootResponse.getHeaders().getLocation()).isNotNull();
            assertThat(rootResponse.getHeaders().getLocation().getPath()).isEqualTo("/certificates");
        } else {
            assertThat(rootResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(rootResponse.getBody()).contains("Certificates");
        }

        ResponseEntity<String> listResponse = authedRestTemplate.getForEntity(url("/certificates"), String.class);
        assertThat(listResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listResponse.getBody()).contains("Certificates");

        ResponseEntity<String> createResponse = authedRestTemplate.exchange(
            url("/certificates"),
            HttpMethod.POST,
            new HttpEntity<>(buildCreateForm(template.getId(), certificateNumber, serialNumber, issueDate, csrfToken), formHeaders(sessionCookie)),
            String.class
        );
        assertThat(createResponse.getStatusCode().is2xxSuccessful() || createResponse.getStatusCode().is3xxRedirection())
            .isTrue();
        long certificateId = certificateRepository.findByCertificateNumber(certificateNumber)
            .map(certificate -> certificate.getId())
            .orElseThrow(() -> new AssertionError("Created certificate was not persisted"));

        URI createdLocation = createResponse.getHeaders().getLocation();
        if (createdLocation != null) {
            assertThat(createdLocation.getPath()).endsWith("/" + certificateId);
        }

        String createdPath = "/certificates/" + certificateId;

        ResponseEntity<String> detailResponse = authedRestTemplate.getForEntity(url(createdPath), String.class);
        assertThat(detailResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(detailResponse.getBody()).contains(certificateNumber);
        assertThat(detailResponse.getBody()).contains(serialNumber);

        ResponseEntity<String> updateResponse = authedRestTemplate.exchange(
            url("/certificates/{id}/edit", certificateId),
            HttpMethod.POST,
            new HttpEntity<>(buildUpdateForm(issueDate, true, csrfToken), formHeaders(sessionCookie)),
            String.class
        );
        assertThat(updateResponse.getStatusCode().is2xxSuccessful() || updateResponse.getStatusCode().is3xxRedirection())
            .isTrue();

        ResponseEntity<String> verifyResponse = authedRestTemplate.getForEntity(
            url("/verify/{certificateNumber}", certificateNumber),
            String.class
        );
        assertThat(verifyResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((Boolean) JsonPath.read(verifyResponse.getBody(), "$.success")).isTrue();
        assertThat((String) JsonPath.read(verifyResponse.getBody(), "$.code")).isEqualTo("CERTIFICATE_VALID");

        ResponseEntity<byte[]> pdfResponse = authedRestTemplate.exchange(
            url("/certificates/{id}/pdf", certificateId),
            HttpMethod.GET,
            HttpEntity.EMPTY,
            byte[].class
        );
        assertThat(pdfResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(pdfResponse.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(pdfResponse.getBody()).isNotNull();
        assertThat(pdfResponse.getBody().length).isGreaterThan(4);
        assertThat(pdfResponse.getBody()[0]).isEqualTo((byte) 0x25);
        assertThat(pdfResponse.getBody()[1]).isEqualTo((byte) 0x50);
        assertThat(pdfResponse.getBody()[2]).isEqualTo((byte) 0x44);
        assertThat(pdfResponse.getBody()[3]).isEqualTo((byte) 0x46);

        ResponseEntity<String> filesResponse = authedRestTemplate.getForEntity(url("/certificates/{id}/files", certificateId), String.class);
        assertThat(filesResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(filesResponse.getBody()).contains("PDF Versions for");
    }

    private MultiValueMap<String, String> buildCreateForm(
        Long templateId,
        String certificateNumber,
        String serialNumber,
        LocalDate issueDate,
        String csrfToken
    ) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("certificateNumber", certificateNumber);
        form.add("serialNumber", serialNumber);
        form.add("issueDate", issueDate.toString());
        form.add("assignedValue", "12.500000");
        form.add("uncertainty", "0.010000");
        form.add("diameter", "10.000000");
        form.add("thickness", "2.000000");
        form.add("authorizedSignatoryName", "Dr. Ada Lovelace");
        form.add("authorizedSignatoryTitle", "Laboratory Head");
        form.add("authorizedSignatorySignaturePath", "/signatures/ada.png");
        form.add("templateId", templateId.toString());
        form.add("_csrf", csrfToken);
        return form;
    }

    private MultiValueMap<String, String> buildUpdateForm(LocalDate issueDate, boolean approved, String csrfToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("issueDate", issueDate.plusDays(1).toString());
        form.add("assignedValue", "12.750000");
        form.add("uncertainty", "0.015000");
        form.add("diameter", "10.100000");
        form.add("thickness", "2.100000");
        form.add("authorizedSignatoryName", "Dr. Ada Lovelace");
        form.add("authorizedSignatoryTitle", "Laboratory Head");
        form.add("authorizedSignatorySignaturePath", "/signatures/ada.png");
        form.add("status", approved ? "APPROVED" : "DRAFT");
        form.add("isActive", "true");
        form.add("_csrf", csrfToken);
        return form;
    }

    private HttpHeaders formHeaders(String sessionCookie) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        if (sessionCookie != null) {
            headers.add(HttpHeaders.COOKIE, sessionCookie);
        }
        return headers;
    }

    private String extractCsrfToken(String body) {
        if (body == null) {
            throw new AssertionError("Expected create form to render a CSRF token");
        }
        Matcher matcher = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(body);
        if (!matcher.find()) {
            throw new AssertionError("Expected create form to render a CSRF token");
        }
        return matcher.group(1);
    }

    private String extractSessionCookie(HttpHeaders headers) {
        List<String> cookies = headers.get(HttpHeaders.SET_COOKIE);
        if (cookies == null) {
            return null;
        }
        return cookies.stream()
            .filter(cookie -> cookie.startsWith("JSESSIONID="))
            .map(cookie -> cookie.contains(";") ? cookie.substring(0, cookie.indexOf(';')) : cookie)
            .findFirst()
            .orElse(null);
    }

    private String url(String path, Object... uriVariables) {
        return UriComponentsBuilder.fromHttpUrl("http://localhost:" + port)
            .path(path)
            .buildAndExpand(uriVariables)
            .toUriString();
    }
}



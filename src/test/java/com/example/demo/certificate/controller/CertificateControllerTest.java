package com.example.demo.certificate.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.demo.certificate.dto.CertificateCreateRequest;
import com.example.demo.certificate.dto.CertificateResponse;
import com.example.demo.certificate.dto.CertificateSearchRequest;
import com.example.demo.certificate.dto.CertificateUpdateRequest;
import com.example.demo.certificate.entity.CertificateTemplate;
import com.example.demo.certificate.repository.CertificateTemplateRepository;
import com.example.demo.certificate.service.CertificateService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CertificateController.class)
class CertificateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CertificateService certificateService;

    @MockBean
    private CertificateTemplateRepository certificateTemplateRepository;

    @Test
    void listCertificatesRendersListView() throws Exception {
        given(certificateService.listCertificates(0, 20)).willReturn(List.of(sampleResponse(1L)));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/list"))
            .andExpect(model().attributeExists("certificates", "templates", "statuses"));
    }

    @Test
    void searchCertificatesRendersFilteredListView() throws Exception {
        given(certificateService.searchCertificates(any(CertificateSearchRequest.class)))
            .willReturn(List.of(sampleResponse(2L)));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/search")
                .param("certificateNumber", "DMT/HV1/2026/001")
                .param("serialNumber", "SN-001")
                .param("issueDate", "2026-06-21")
                .param("status", "DRAFT"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/list"))
            .andExpect(model().attributeExists("certificates", "templates", "statuses"));

        var searchRequestCaptor = org.mockito.ArgumentCaptor.forClass(CertificateSearchRequest.class);
        verify(certificateService).searchCertificates(searchRequestCaptor.capture());
        CertificateSearchRequest searchRequest = searchRequestCaptor.getValue();
        assertThat(searchRequest.getCertificateNumber()).isEqualTo("DMT/HV1/2026/001");
        assertThat(searchRequest.getSerialNumber()).isEqualTo("SN-001");
        assertThat(searchRequest.getIssueDateFrom()).isEqualTo(LocalDate.of(2026, 6, 21));
        assertThat(searchRequest.getIssueDateTo()).isEqualTo(LocalDate.of(2026, 6, 21));
        assertThat(searchRequest.getStatus()).isEqualTo("DRAFT");
    }

    @Test
    void searchCertificatesShowsEmptyStateWhenNoMatchesFound() throws Exception {
        given(certificateService.searchCertificates(any(CertificateSearchRequest.class)))
            .willReturn(List.of());
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/search")
                .param("certificateNumber", "MISSING"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/list"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("No certificates found.")));
    }

    @Test
    void showCreateFormRendersCreateView() throws Exception {
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/new"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/create"))
            .andExpect(model().attributeExists("certificateCreateRequest", "templates", "statuses"));
    }

    @Test
    void createCertificateRedirectsOnSuccess() throws Exception {
        given(certificateService.createCertificate(any(CertificateCreateRequest.class)))
            .willReturn(sampleResponse(10L));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(post("/certificates")
                .param("certificateNumber", "DMT/HV1/2026/001")
                .param("serialNumber", "SN-001")
                .param("issueDate", "2026-06-21")
                .param("assignedValue", "12.500000")
                .param("uncertainty", "0.010000")
                .param("diameter", "10.000000")
                .param("thickness", "2.000000")
                .param("authorizedSignatoryName", "Dr. Ada")
                .param("authorizedSignatoryTitle", "Lab Head")
                .param("authorizedSignatorySignaturePath", "/signatures/ada.png")
                .param("templateId", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/certificates/10"))
            .andExpect(flash().attributeExists("successMessage"));

        verify(certificateService).createCertificate(any(CertificateCreateRequest.class));
    }

    @Test
    void viewCertificateRendersViewPage() throws Exception {
        given(certificateService.getCertificateById(1L)).willReturn(Optional.of(sampleResponse(1L)));

        mockMvc.perform(get("/certificates/1"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/view"))
            .andExpect(model().attributeExists("certificate"));
    }

    @Test
    void editFormRendersEditPage() throws Exception {
        given(certificateService.getCertificateById(1L)).willReturn(Optional.of(sampleResponse(1L)));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(get("/certificates/1/edit"))
            .andExpect(status().isOk())
            .andExpect(view().name("certificates/edit"))
            .andExpect(model().attributeExists("certificate", "certificateUpdateRequest", "templates", "statuses"));
    }

    @Test
    void updateCertificateRedirectsOnSuccess() throws Exception {
        given(certificateService.getCertificateById(1L)).willReturn(Optional.of(sampleResponse(1L)));
        given(certificateService.updateCertificate(eq(1L), any(CertificateUpdateRequest.class)))
            .willReturn(sampleResponse(1L));
        given(certificateTemplateRepository.findAllOrderByTemplateCode()).willReturn(List.of(sampleTemplate()));

        mockMvc.perform(post("/certificates/1/edit")
                .param("issueDate", "2026-06-22")
                .param("assignedValue", "13.000000")
                .param("uncertainty", "0.020000")
                .param("diameter", "10.100000")
                .param("thickness", "2.100000")
                .param("authorizedSignatoryName", "Dr. Ada")
                .param("authorizedSignatoryTitle", "Lab Head")
                .param("authorizedSignatorySignaturePath", "/signatures/ada.png")
                .param("status", "APPROVED"))
            .andExpect(status().is3xxRedirection())
            .andExpect(view().name("redirect:/certificates/1"))
            .andExpect(flash().attributeExists("successMessage"));

        verify(certificateService).updateCertificate(eq(1L), any(CertificateUpdateRequest.class));
    }

    private CertificateResponse sampleResponse(Long id) {
        return CertificateResponse.builder()
            .id(id)
            .certificateNumber("DMT/HV1/2026/001")
            .serialNumber("SN-001")
            .issueDate(LocalDate.of(2026, 6, 21))
            .assignedValue(new BigDecimal("12.500000"))
            .uncertainty(new BigDecimal("0.010000"))
            .diameter(new BigDecimal("10.000000"))
            .thickness(new BigDecimal("2.000000"))
            .authorizedSignatoryName("Dr. Ada")
            .authorizedSignatoryTitle("Lab Head")
            .authorizedSignatorySignaturePath("/signatures/ada.png")
            .certificateStatus("DRAFT")
            .templateCode("HV1")
            .templateId(1L)
            .build();
    }

    private CertificateTemplate sampleTemplate() {
        return CertificateTemplate.builder()
            .id(1L)
            .templateCode("HV1")
            .templateName("HV1")
            .active(true)
            .build();
    }
}

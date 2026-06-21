package com.example.demo.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.example.demo.certificate.dto.CertificateCreateRequest;
import com.example.demo.certificate.dto.CertificateSearchRequest;
import com.example.demo.certificate.dto.CertificateUpdateRequest;
import com.example.demo.certificate.entity.Certificate;
import com.example.demo.certificate.entity.CertificateStatus;
import com.example.demo.certificate.entity.CertificateTemplate;
import com.example.demo.certificate.exception.DuplicateCertificateException;
import com.example.demo.certificate.repository.CertificateRepository;
import com.example.demo.certificate.repository.CertificateTemplateRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class CertificateServiceImplTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private CertificateTemplateRepository certificateTemplateRepository;

    @Mock
    private AuditService auditService;

    private CertificateServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new CertificateServiceImpl(certificateRepository, certificateTemplateRepository, auditService);
    }

    @Test
    void createCertificatePersistsCertificate() {
        CertificateCreateRequest request = CertificateCreateRequest.builder()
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
            .templateId(1L)
            .isActive(true)
            .build();

        given(certificateRepository.findByCertificateNumber("DMT/HV1/2026/001")).willReturn(Optional.empty());
        given(certificateRepository.findBySerialNumber("SN-001")).willReturn(Optional.empty());
        given(certificateTemplateRepository.findById(1L)).willReturn(Optional.of(sampleTemplate()));
        given(certificateRepository.save(any(Certificate.class))).willAnswer(invocation -> {
            Certificate certificate = invocation.getArgument(0);
            certificate.setId(7L);
            return certificate;
        });

        var response = service.createCertificate(request);

        assertThat(response.getId()).isEqualTo(7L);
        assertThat(response.getCertificateNumber()).isEqualTo("DMT/HV1/2026/001");
        ArgumentCaptor<Certificate> captor = ArgumentCaptor.forClass(Certificate.class);
        verify(certificateRepository).save(captor.capture());
        assertThat(captor.getValue().getCertificateTemplate().getId()).isEqualTo(1L);
        assertThat(captor.getValue().getStatus()).isEqualTo(CertificateStatus.DRAFT);
        verify(auditService).logAuditEvent(7L, "CREATE", "system", "Created certificate DMT/HV1/2026/001");
    }

    @Test
    void createCertificateRejectsDuplicateCertificateNumber() {
        CertificateCreateRequest request = CertificateCreateRequest.builder()
            .certificateNumber("DMT/HV1/2026/001")
            .serialNumber("SN-001")
            .issueDate(LocalDate.of(2026, 6, 21))
            .assignedValue(new BigDecimal("12.500000"))
            .uncertainty(new BigDecimal("0.010000"))
            .diameter(new BigDecimal("10.000000"))
            .thickness(new BigDecimal("2.000000"))
            .authorizedSignatoryName("Dr. Ada")
            .templateId(1L)
            .build();

        given(certificateRepository.findByCertificateNumber("DMT/HV1/2026/001")).willReturn(Optional.of(new Certificate()));

        assertThatThrownBy(() -> service.createCertificate(request))
            .isInstanceOf(DuplicateCertificateException.class);
    }

    @Test
    void updateCertificateCanArchiveRecord() {
        Certificate certificate = sampleCertificate();
        given(certificateRepository.findById(1L)).willReturn(Optional.of(certificate));
        given(certificateRepository.save(any(Certificate.class))).willAnswer(invocation -> invocation.getArgument(0));

        CertificateUpdateRequest request = CertificateUpdateRequest.builder()
            .status("ARCHIVED")
            .build();

        var response = service.updateCertificate(1L, request);

        assertThat(response.getCertificateStatus()).isEqualTo("ARCHIVED");
        assertThat(response.getIsActive()).isFalse();
        verify(auditService).logAuditEvent(1L, "UPDATE", "system", "Updated certificate DMT/HV1/2026/001");
    }

    @Test
    void searchCertificatesFiltersResults() {
        Certificate approved = sampleCertificate();
        approved.setCertificateNumber("DMT/HV1/2026/001");
        approved.setStatus(CertificateStatus.APPROVED);

        Certificate draft = sampleCertificate();
        draft.setCertificateNumber("DMT/HV1/2026/002");
        draft.setStatus(CertificateStatus.DRAFT);

        given(certificateRepository.findAll(
            org.mockito.ArgumentMatchers.<Specification<Certificate>>any(),
            org.mockito.ArgumentMatchers.any(Pageable.class)
        ))
            .willReturn(new PageImpl<>(List.of(approved)));

        List<?> results = service.searchCertificates(CertificateSearchRequest.builder()
            .certificateNumber("001")
            .build());

        assertThat(results).hasSize(1);
        verify(certificateRepository).findAll(
            org.mockito.ArgumentMatchers.<Specification<Certificate>>any(),
            org.mockito.ArgumentMatchers.any(Pageable.class)
        );
    }

    private CertificateTemplate sampleTemplate() {
        return CertificateTemplate.builder()
            .id(1L)
            .templateCode("HV1")
            .templateName("HV1")
            .active(true)
            .build();
    }

    private Certificate sampleCertificate() {
        return Certificate.builder()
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
            .authorizedSignatorySignaturePath("/signatures/ada.png")
            .certificateTemplate(sampleTemplate())
            .status(CertificateStatus.DRAFT)
            .isActive(true)
            .build();
    }
}

package com.example.demo.certificate.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.example.demo.certificate.entity.Certificate;
import com.example.demo.certificate.entity.CertificateFile;
import com.example.demo.certificate.entity.CertificateStatus;
import com.example.demo.certificate.entity.CertificateTemplate;
import com.example.demo.certificate.repository.CertificateFileRepository;
import com.example.demo.certificate.repository.CertificateRepository;
import com.example.demo.certificate.service.AuditService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private CertificateFileRepository certificateFileRepository;

    @Mock
    private AuditService auditService;

    @Test
    void generateAndSavePdfCompletesUnderFiveSecondsAndAuditsGeneration() {
        ReportServiceImpl service = new ReportServiceImpl(certificateRepository, certificateFileRepository, auditService);
        Certificate certificate = sampleCertificate();

        given(certificateRepository.findById(1L)).willReturn(Optional.of(certificate));
        given(certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(1L)).willReturn(Optional.empty());
        given(certificateFileRepository.save(any(CertificateFile.class))).willAnswer(invocation -> {
            CertificateFile file = invocation.getArgument(0);
            file.setId(10L);
            return file;
        });

        var response = assertTimeoutPreemptively(Duration.ofSeconds(5), () -> service.generateAndSavePdf(1L));

        assertThat(response.getFileName()).isEqualTo("DMT-HV1-2026-001-v1.pdf");
        assertThat(response.getFileSize()).isPositive();
        verify(auditService).logAuditEvent(1L, "PDF_GENERATED", "system",
            "Generated PDF version 1 for certificate DMT-HV1-2026-001");
    }

    private Certificate sampleCertificate() {
        return Certificate.builder()
            .id(1L)
            .certificateNumber("DMT-HV1-2026-001")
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
    }
}

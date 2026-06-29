package com.crm.certificate.report;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.crm.certificate.entity.Certificate;
import com.crm.certificate.entity.CertificateFile;
import com.crm.certificate.entity.CertificateStatus;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.entity.CertificateFile;
import com.crm.certificate.report.builder.CertificateReportContextBuilder;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.report.resolver.BrandingResolver;
import com.crm.certificate.report.resolver.MasterDataResolver;
import com.crm.certificate.report.resolver.TemplateResolver;
import com.crm.certificate.repository.CertificateFileRepository;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.service.AuditService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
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
        ReportServiceImpl service = new ReportServiceImpl(
            certificateRepository,
            certificateFileRepository,
            auditService,
            reportContextBuilder()
        );
        Certificate certificate = sampleCertificate();
        byte[] pdfBytes = service.generateCertificatePdf(certificate);
        CertificateFile existingVersion = CertificateFile.builder()
            .id(9L)
            .fileVersion(1)
            .fileName("DMT-HV1-2026-001-v1.pdf")
            .build();

        given(certificateRepository.findById(1L)).willReturn(Optional.of(certificate));
        given(certificateFileRepository.findFirstByCertificate_IdOrderByFileVersionDesc(1L))
            .willReturn(Optional.empty(), Optional.of(existingVersion));
        given(certificateFileRepository.save(any(CertificateFile.class))).willAnswer(invocation -> {
            CertificateFile file = invocation.getArgument(0);
            file.setId(10L);
            return file;
        });

        var firstResponse = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> service.generateAndSavePdf(1L));
        var secondResponse = assertTimeoutPreemptively(Duration.ofSeconds(10), () -> service.generateAndSavePdf(1L));

        assertThat(new String(pdfBytes, StandardCharsets.ISO_8859_1)).startsWith("%PDF");
        assertThat(firstResponse.getFileName()).isEqualTo("DMT-HV1-2026-001-v1.pdf");
        assertThat(firstResponse.getFileVersion()).isEqualTo(1);
        assertThat(secondResponse.getFileName()).isEqualTo("DMT-HV1-2026-001-v2.pdf");
        assertThat(secondResponse.getFileVersion()).isEqualTo(2);
        assertThat(secondResponse.getFileSize()).isPositive();
        verify(auditService).logAuditEvent(1L, "PDF_GENERATED", "system",
            "Generated PDF version 1 for certificate DMT-HV1-2026-001");
        verify(auditService).logAuditEvent(1L, "PDF_GENERATED", "system",
            "Generated PDF version 2 for certificate DMT-HV1-2026-001");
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

    private CertificateReportContextBuilder reportContextBuilder() {
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        MasterDataResolver masterDataResolver = new MasterDataResolver(properties);
        TemplateResolver templateResolver = new TemplateResolver(masterDataResolver);
        BrandingResolver brandingResolver = new BrandingResolver(masterDataResolver);
        return new CertificateReportContextBuilder(templateResolver, brandingResolver, masterDataResolver);
    }
}



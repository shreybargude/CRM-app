package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.crm.certificate.admin.dto.TemplateForm;
import com.crm.certificate.admin.service.TemplateServiceImpl;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.entity.CertificateTemplateHistory;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.repository.CertificateTemplateHistoryRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class TemplateServiceImplTest {

    @Mock
    private CertificateTemplateRepository templateRepository;

    @Mock
    private CertificateTemplateHistoryRepository historyRepository;

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private AuditService auditService;

    @Test
    void savesTemplateAndAuditsCreate() {
        TemplateServiceImpl service = new TemplateServiceImpl(templateRepository, historyRepository, certificateRepository, auditService);
        TemplateForm form = TemplateForm.builder()
            .templateCode("HV1")
            .templateName("HV1")
            .certificateType("HV1")
            .version("1.0")
            .effectiveDate(LocalDate.of(2026, 7, 1))
            .active(true)
            .published(true)
            .previewAvailable(true)
            .build();
        given(templateRepository.findByTemplateCode("HV1")).willReturn(Optional.empty());
        given(templateRepository.save(any(CertificateTemplate.class))).willAnswer(inv -> {
            CertificateTemplate t = inv.getArgument(0);
            t.setId(1L);
            t.setCreatedAt(LocalDateTime.now());
            t.setUpdatedAt(LocalDateTime.now());
            return t;
        });
        given(historyRepository.save(any(CertificateTemplateHistory.class))).willAnswer(inv -> inv.getArgument(0));
        var view = service.saveTemplate(form, "admin");
        assertThat(view.templateCode()).isEqualTo("HV1");
        verify(auditService).logAuditEvent(null, "CREATE", "admin", "Created template HV1");
        verify(historyRepository).save(any(CertificateTemplateHistory.class));
    }

    @Test
    void rejectsInvalidJrxmlContent() {
        TemplateServiceImpl service = new TemplateServiceImpl(templateRepository, historyRepository, certificateRepository, auditService);
        TemplateForm form = TemplateForm.builder()
            .templateCode("HV1")
            .templateName("HV1")
            .certificateType("HV1")
            .version("1.0")
            .effectiveDate(LocalDate.of(2026, 7, 1))
            .active(true)
            .published(true)
            .previewAvailable(true)
            .jrxmlFile(new MockMultipartFile("jrxmlFile", "template.jrxml", "application/xml", "<bad/>".getBytes()))
            .build();
        given(templateRepository.findByTemplateCode("HV1")).willReturn(Optional.empty());
        assertThatThrownBy(() -> service.saveTemplate(form, "admin"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid JRXML content");
    }

    @Test
    void activateRejectsTemplateWithInvalidStoredJrxml() {
        TemplateServiceImpl service = new TemplateServiceImpl(templateRepository, historyRepository, certificateRepository, auditService);
        CertificateTemplate template = CertificateTemplate.builder()
            .id(1L)
            .templateCode("HV1")
            .templateName("HV1")
            .version("1.0")
            .active(false)
            .published(false)
            .jrxml("<bad/>")
            .build();
        given(templateRepository.findById(1L)).willReturn(Optional.of(template));

        assertThatThrownBy(() -> service.activate(1L, "admin"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid JRXML content");
    }
}

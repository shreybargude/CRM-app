package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.crm.certificate.admin.dto.TemplateForm;
import com.crm.certificate.admin.service.TemplateServiceImpl;
import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.repository.CertificateRepository;
import com.crm.certificate.repository.CertificateTemplateRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TemplateServiceImplTest {

    @Mock
    private CertificateTemplateRepository templateRepository;

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private AuditService auditService;

    @Test
    void savesTemplateAndAuditsCreate() {
        TemplateServiceImpl service = new TemplateServiceImpl(templateRepository, certificateRepository, auditService);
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
        var view = service.saveTemplate(form, "admin");
        assertThat(view.templateCode()).isEqualTo("HV1");
        verify(auditService).logAuditEvent(null, "CREATE", "admin", "Created template HV1");
    }
}

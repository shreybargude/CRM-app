package com.crm.certificate.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.crm.certificate.admin.dto.OrganizationProfileForm;
import com.crm.certificate.admin.entity.OrganizationProfileEntity;
import com.crm.certificate.admin.repository.OrganizationProfileRepository;
import com.crm.certificate.admin.service.OrganizationProfileServiceImpl;
import com.crm.certificate.report.metadata.OrganizationProfile;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrganizationProfileServiceImplTest {

    @Mock
    private OrganizationProfileRepository repository;

    @Mock
    private AuditService auditService;

    @Test
    void savesAndReturnsProfileAndAuditsCreate() {
        OrganizationProfileServiceImpl service = new OrganizationProfileServiceImpl(repository, auditService);
        OrganizationProfileForm form = OrganizationProfileForm.builder()
            .laboratoryName("CRM Laboratory Services")
            .addressLine1("123 Lab Street")
            .city("Mumbai")
            .state("MH")
            .postalCode("400001")
            .country("India")
            .phone("+91-9999999999")
            .email("quality@example.com")
            .website("https://example.com")
            .active(true)
            .build();

        given(repository.save(any(OrganizationProfileEntity.class))).willAnswer(invocation -> {
            OrganizationProfileEntity entity = invocation.getArgument(0);
            entity.setId(7L);
            entity.setCreatedAt(LocalDateTime.of(2026, 6, 30, 10, 0));
            entity.setUpdatedAt(LocalDateTime.of(2026, 6, 30, 10, 0));
            return entity;
        });

        var view = service.saveProfile(form, "admin");

        assertThat(view.id()).isEqualTo(7L);
        assertThat(view.laboratoryName()).isEqualTo("CRM Laboratory Services");
        assertThat(view.formattedAddress()).contains("123 Lab Street");
        verify(auditService).logAuditEvent(null, "CREATE", "admin", "Created organization profile CRM Laboratory Services");
    }

    @Test
    void deactivatesProfileAndAuditsDeactivation() {
        OrganizationProfileEntity entity = OrganizationProfileEntity.builder()
            .id(7L)
            .laboratoryName("CRM Laboratory Services")
            .active(true)
            .build();
        given(repository.findById(7L)).willReturn(Optional.of(entity));
        given(repository.save(any(OrganizationProfileEntity.class))).willAnswer(invocation -> invocation.getArgument(0));

        OrganizationProfileServiceImpl service = new OrganizationProfileServiceImpl(repository, auditService);
        var view = service.deactivateProfile(7L, "admin");

        assertThat(view.active()).isFalse();
        verify(auditService).logAuditEvent(null, "DEACTIVATE", "admin", "Deactivated organization profile CRM Laboratory Services");
    }

    @Test
    void resolvesReportProfileFromPersistedEntity() {
        OrganizationProfileEntity entity = OrganizationProfileEntity.builder()
            .id(7L)
            .laboratoryName("CRM Laboratory Services")
            .addressLine1("123 Lab Street")
            .city("Mumbai")
            .state("MH")
            .postalCode("400001")
            .country("India")
            .website("https://example.com")
            .email("quality@example.com")
            .active(true)
            .build();
        given(repository.findFirstByActiveTrueOrderByUpdatedAtDesc()).willReturn(Optional.of(entity));

        OrganizationProfileServiceImpl service = new OrganizationProfileServiceImpl(repository, auditService);
        OrganizationProfile profile = service.toReportProfile();

        assertThat(profile.organizationName()).isEqualTo("CRM Laboratory Services");
        assertThat(profile.organizationAddress()).contains("123 Lab Street");
        assertThat(profile.organizationWebsite()).isEqualTo("https://example.com");
    }
}

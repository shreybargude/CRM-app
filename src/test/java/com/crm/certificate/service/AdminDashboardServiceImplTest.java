package com.crm.certificate.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.crm.certificate.admin.dto.OrganizationProfileView;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.admin.repository.*;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.service.AuditService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class AdminDashboardServiceImplTest {

    @Test
    void getDashboardOverviewBuildsMetadataDrivenSummaryCards() {
        AuditService auditService = mock(AuditService.class);
        ReportMasterDataProperties properties = new ReportMasterDataProperties();
        properties.setOrganizationName("CRM Laboratory Services");
        properties.setOrganizationAddress("Quality Control Division");
        properties.setLogoPath("/static/images/logo.png");
        properties.setHeaderImagePath("/static/images/header.png");
        properties.setFooterImagePath("/static/images/footer.png");
        properties.setSignaturePath("/static/images/signature.png");
        properties.setWatermarkPath("/static/images/watermark.png");
        properties.setTemplateCode("CERT");

        OrganizationProfileService organizationProfileService = mock(OrganizationProfileService.class);
        StandardReferenceRepository standardReferenceRepository = mock(StandardReferenceRepository.class);
        SignatoryProfileRepository signatoryProfileRepository = mock(SignatoryProfileRepository.class);
        AccreditationProfileRepository accreditationProfileRepository = mock(AccreditationProfileRepository.class);
        ReportSectionDefinitionRepository reportSectionDefinitionRepository = mock(ReportSectionDefinitionRepository.class);
        WatermarkProfileRepository watermarkProfileRepository = mock(WatermarkProfileRepository.class);
        given(organizationProfileService.getCurrentProfileView()).willReturn(java.util.Optional.of(
            OrganizationProfileView.builder()
                .id(1L)
                .laboratoryName("CRM Laboratory Services")
                .addressLine1("Quality Control Division")
                .city("Mumbai")
                .state("MH")
                .postalCode("400001")
                .country("India")
                .phone("+91-0000000000")
                .email("quality@example.com")
                .website("https://example.com")
                .formattedAddress("Quality Control Division")
                .active(true)
                .build()
        ));
        given(auditService.getRecentAuditEvents(8)).willReturn(List.of(sampleAuditEvent()));
        given(standardReferenceRepository.count()).willReturn(8L);
        given(signatoryProfileRepository.count()).willReturn(2L);
        given(accreditationProfileRepository.count()).willReturn(1L);
        given(reportSectionDefinitionRepository.count()).willReturn(18L);
        given(watermarkProfileRepository.count()).willReturn(3L);

        AdminDashboardServiceImpl service = new AdminDashboardServiceImpl(
            auditService,
            properties,
            organizationProfileService,
            standardReferenceRepository,
            signatoryProfileRepository,
            accreditationProfileRepository,
            reportSectionDefinitionRepository,
            watermarkProfileRepository
        );

        var overview = service.getDashboardOverview();

        assertThat(overview.summaryCards()).hasSizeGreaterThanOrEqualTo(9);
        assertThat(overview.recentActivity()).hasSize(1);
        assertThat(overview.quickActions()).hasSizeGreaterThanOrEqualTo(9);
        assertThat(overview.summaryCards().get(0).title()).isEqualTo("Organization Profile");
        assertThat(overview.summaryCards().get(0).value()).isEqualTo("Configured");
    }

    private AuditEvent sampleAuditEvent() {
        return AuditEvent.builder()
            .id(1L)
            .action("VIEW")
            .actor("system")
            .timestamp(LocalDateTime.of(2026, 6, 30, 9, 0))
            .details("Viewed administration dashboard")
            .build();
    }
}

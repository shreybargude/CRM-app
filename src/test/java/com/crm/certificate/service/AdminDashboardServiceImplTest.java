package com.crm.certificate.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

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

        given(auditService.getRecentAuditEvents(8)).willReturn(List.of(sampleAuditEvent()));

        AdminDashboardServiceImpl service = new AdminDashboardServiceImpl(auditService, properties);

        var overview = service.getDashboardOverview();

        assertThat(overview.summaryCards()).hasSizeGreaterThanOrEqualTo(9);
        assertThat(overview.recentActivity()).hasSize(1);
        assertThat(overview.quickActions()).hasSize(3);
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

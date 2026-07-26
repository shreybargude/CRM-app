package com.crm.certificate.reportcontent.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.service.AuditService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportContentDashboardServiceImplTest {

    @Mock
    private AuditService auditService;

    @Test
    void buildsDashboardOverviewFromExistingAuditSource() {
        List<AuditEvent> recentActivity = List.of(sampleAuditEvent());
        given(auditService.getRecentAuditEvents(8)).willReturn(recentActivity);

        ReportContentDashboardService service = new ReportContentDashboardServiceImpl(auditService);
        AdminDashboardViewModel dashboard = service.getDashboardOverview();

        assertThat(dashboard.summaryCards()).extracting("title")
            .containsExactly(
                "Phase 1 readiness",
                "Recent audit activity",
                "Access model",
                "Navigation entry points"
            );
        assertThat(dashboard.summaryCards()).extracting("value")
            .containsExactly(
                "Ready",
                "1",
                "ADMIN",
                "4"
            );
        assertThat(dashboard.quickActions()).extracting("href")
            .containsExactly("/admin", "/admin/report-content", "/admin/report-content/create", "/certificates/manual");
        assertThat(dashboard.recentActivity()).containsExactlyElementsOf(recentActivity);

        verify(auditService).getRecentAuditEvents(8);
    }

    private AuditEvent sampleAuditEvent() {
        return AuditEvent.builder()
            .id(1L)
            .action("VIEW")
            .actor("admin")
            .timestamp(LocalDateTime.of(2026, 6, 30, 10, 15))
            .details("Viewed report content dashboard")
            .build();
    }
}

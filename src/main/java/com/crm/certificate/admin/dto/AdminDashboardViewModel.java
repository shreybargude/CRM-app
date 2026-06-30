package com.crm.certificate.admin.dto;

import com.crm.certificate.entity.AuditEvent;
import java.util.List;

public record AdminDashboardViewModel(
    List<AdminDashboardCard> summaryCards,
    List<AuditEvent> recentActivity,
    List<AdminQuickAction> quickActions
) {
}

package com.crm.certificate.admin.dto;

public record AdminDashboardCard(
    String title,
    String value,
    String description,
    String badgeText,
    String badgeClass
) {
}

package com.crm.certificate.admin.dto;

public record AdminQuickAction(
    String label,
    String description,
    String href,
    String buttonClass
) {
}

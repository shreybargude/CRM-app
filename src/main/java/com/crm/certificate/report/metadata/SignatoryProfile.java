package com.crm.certificate.report.metadata;

public record SignatoryProfile(
    String name,
    String title,
    String qualification,
    String signatureImagePath,
    String approvalStatus,
    boolean active
) {
}

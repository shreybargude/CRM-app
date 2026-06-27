package com.crm.certificate.report.context;

public record SignatoryInformation(
    String name,
    String title,
    String qualification,
    String signaturePath,
    String approvalStatus
) {
}

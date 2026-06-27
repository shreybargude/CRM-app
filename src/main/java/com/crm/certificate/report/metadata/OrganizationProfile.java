package com.crm.certificate.report.metadata;

public record OrganizationProfile(
    String organizationName,
    String organizationAddress,
    String organizationWebsite,
    String organizationEmail
) {
}

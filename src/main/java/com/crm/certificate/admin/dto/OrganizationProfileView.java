package com.crm.certificate.admin.dto;

import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record OrganizationProfileView(
    Long id,
    String laboratoryName,
    String addressLine1,
    String addressLine2,
    String city,
    String state,
    String postalCode,
    String country,
    String phone,
    String email,
    String website,
    String accreditationSummary,
    boolean active,
    LocalDateTime createdAt,
    String createdBy,
    LocalDateTime updatedAt,
    String updatedBy,
    String formattedAddress
) {
}

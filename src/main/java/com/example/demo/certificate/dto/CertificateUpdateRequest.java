package com.example.demo.certificate.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO for updating an existing certificate.
 * Used in PUT/PATCH /certificates/{id} endpoint (FR-002).
 * Only non-null fields will be updated.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateUpdateRequest {

    private LocalDate issueDate;

    private BigDecimal assignedValue;

    private BigDecimal uncertainty;

    private BigDecimal diameter;

    private BigDecimal thickness;

    private String authorizedSignatoryName;

    private String authorizedSignatoryTitle;

    private String authorizedSignatorySignaturePath;

    // Status can be updated to match the certificate lifecycle.
    private String status;

    private Boolean isActive;

    // Add or replace measurements
    private List<RepeatabilityMeasurementRequest> measurements;

    @Builder.Default
    private Boolean replaceMeasurements = false;  // If true, replace all; if false, merge
}

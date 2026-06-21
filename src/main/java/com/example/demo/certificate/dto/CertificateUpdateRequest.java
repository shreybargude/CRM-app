package com.example.demo.certificate.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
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

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    @PositiveOrZero(message = "Assigned value must be non-negative")
    private BigDecimal assignedValue;

    @PositiveOrZero(message = "Uncertainty must be non-negative")
    private BigDecimal uncertainty;

    @PositiveOrZero(message = "Diameter must be non-negative")
    private BigDecimal diameter;

    @PositiveOrZero(message = "Thickness must be non-negative")
    private BigDecimal thickness;

    @Size(max = 255, message = "Authorized signatory name must be 255 characters or fewer")
    private String authorizedSignatoryName;

    @Size(max = 255, message = "Authorized signatory title must be 255 characters or fewer")
    private String authorizedSignatoryTitle;

    @Size(max = 1024, message = "Signature path must be 1024 characters or fewer")
    private String authorizedSignatorySignaturePath;

    // Status can be updated to match the certificate lifecycle.
    @Pattern(
        regexp = "^$|^(DRAFT|APPROVED|PDF_GENERATED|ARCHIVED)$",
        message = "Status must be DRAFT, APPROVED, PDF_GENERATED, or ARCHIVED"
    )
    private String status;

    private Boolean isActive;

    // Add or replace measurements
    private List<RepeatabilityMeasurementRequest> measurements;

    @Builder.Default
    private Boolean replaceMeasurements = false;  // If true, replace all; if false, merge
}

package com.example.demo.certificate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO for creating a new certificate.
 * Used in POST /certificates endpoint (FR-001).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateCreateRequest {

    @NotBlank(message = "Certificate number is required")
    private String certificateNumber;

    @NotBlank(message = "Serial number is required")
    private String serialNumber;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    @NotNull(message = "Assigned value is required")
    private BigDecimal assignedValue;

    @NotNull(message = "Uncertainty is required")
    private BigDecimal uncertainty;

    @NotNull(message = "Diameter is required")
    private BigDecimal diameter;

    @NotNull(message = "Thickness is required")
    private BigDecimal thickness;

    @NotBlank(message = "Authorized signatory name is required")
    private String authorizedSignatoryName;

    private String authorizedSignatoryTitle;

    private String authorizedSignatorySignaturePath;

    @NotNull(message = "Template ID is required")
    private Long templateId;

    // Repeatability measurements to be added
    private List<RepeatabilityMeasurementRequest> measurements;

    @Builder.Default
    private Boolean isActive = true;
}

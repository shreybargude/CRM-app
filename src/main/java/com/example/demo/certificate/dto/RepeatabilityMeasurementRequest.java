package com.example.demo.certificate.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for creating/updating repeatability measurements.
 * Used as nested object in CertificateCreateRequest and CertificateUpdateRequest.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepeatabilityMeasurementRequest {

    @NotBlank(message = "Measurement location is required")
    private String location;

    @NotNull(message = "Diagonal reading is required")
    private BigDecimal diagonalReading;

    @NotNull(message = "Hardness value is required")
    private BigDecimal hardnessValue;
}

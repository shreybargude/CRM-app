package com.example.demo.certificate.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for returning repeatability measurement data in responses.
 * Contains read-only fields with audit information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepeatabilityMeasurementResponse {

    private Long id;

    private String location;

    private BigDecimal diagonalReading;

    private BigDecimal hardnessValue;

    private LocalDateTime createdAt;

    private String createdBy;

    // Statistical context
    @Builder.Default
    private BigDecimal deviationFromMean = BigDecimal.ZERO;

    @Builder.Default
    private String qualityIndicator = "ACCEPTABLE";  // ACCEPTABLE, MARGINAL, OUT_OF_SPEC
}

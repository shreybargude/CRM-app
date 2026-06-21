package com.example.demo.certificate.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for certificate response (GET /certificates endpoint).
 * Contains complete certificate information for API clients.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateResponse {

    private Long id;

    private String certificateNumber;

    private String serialNumber;

    private LocalDate issueDate;

    private BigDecimal assignedValue;

    private BigDecimal uncertainty;

    private BigDecimal diameter;

    private BigDecimal thickness;

    private String authorizedSignatoryName;

    private String authorizedSignatoryTitle;

    private String authorizedSignatorySignaturePath;

    @JsonProperty("status")
    private String certificateStatus;

    private String templateCode;

    private Long templateId;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private String createdBy;

    private LocalDateTime updatedAt;

    private String updatedBy;

    // Nested measurements
    private List<RepeatabilityMeasurementResponse> measurements;

    // Nested files with download links
    private List<CertificateFileResponse> files;

    // Statistical information
    @Builder.Default
    private BigDecimal averageHardness = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal hardnessStdDev = BigDecimal.ZERO;

    private String _links;  // HATEOAS links for REST APIs
}

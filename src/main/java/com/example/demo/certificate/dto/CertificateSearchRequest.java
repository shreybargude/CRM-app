package com.example.demo.certificate.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for certificate search/filter criteria.
 * Used in GET /certificates/search endpoint (FR-004).
 * All fields are optional - only provided criteria will be applied.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateSearchRequest {

    // Certificate identification
    private String certificateNumber;

    private String serialNumber;

    // Date range filtering
    private LocalDate issueDate;

    private LocalDate issueDateFrom;

    private LocalDate issueDateTo;

    // Value range filtering
    private BigDecimal assignedValue;

    private BigDecimal assignedValueMin;

    private BigDecimal assignedValueMax;

    // Status filter
    private String status;

    // Signatory filter
    private String authorizedSignatoryName;

    private String authorizedSignatory;

    // Template filter
    private Long templateId;

    private String templateCode;

    // Activity filter
    private Boolean isActive;

    // Pagination
    @Builder.Default
    private Integer page = 0;

    @Builder.Default
    private Integer pageSize = 20;

    // Sorting
    @Builder.Default
    private String sortBy = "issueDateDesc";  // issueDateDesc, certificateNumberAsc, etc.

    @Builder.Default
    private String sortOrder = "DESC";
}

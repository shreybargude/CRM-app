package com.example.demo.certificate.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Generic DTO for verification and operation responses.
 * Used for confirming successful operations like certificate creation, PDF generation, etc.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VerificationResponse {

    @Builder.Default
    private Boolean success = true;

    private String message;

    private String code;  // Operation code: CERTIFICATE_CREATED, PDF_GENERATED, etc.

    private LocalDateTime timestamp;

    // For certificate-related operations
    private Long certificateId;

    private String certificateNumber;

    // For file-related operations
    private Long fileId;

    private String fileName;

    private Long fileSize;

    // For search/list operations
    private Long totalRecords;

    private Integer pageSize;

    private Integer currentPage;

    private Integer totalPages;

    // Validation errors or warnings
    private List<String> errors;

    private List<String> warnings;

    // Additional metadata
    @Builder.Default
    private Map<String, Object> metadata = Map.of();

    // Generated resource URL
    private String resourceUrl;

    // Operation duration (in milliseconds)
    private Long executionTimeMs;

    // Response status code
    @Builder.Default
    private Integer httpStatus = 200;
}

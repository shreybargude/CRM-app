package com.example.demo.certificate.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for certificate file response.
 * Contains file metadata and download links for GET /certificates/{id}/files endpoint.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateFileResponse {

    private Long id;

    private String fileName;

    private String contentType;

    private Long fileSize;

    private String filePath;

    private Integer fileVersion;

    private LocalDateTime generatedAt;

    // Download/access links
    private String downloadUrl;

    private String previewUrl;

    private String printUrl;

    // File status
    @Builder.Default
    private String status = "AVAILABLE";  // AVAILABLE, ARCHIVED, EXPIRED

    // Additional metadata
    private Long certificateId;

    private String certificateNumber;

    private LocalDateTime createdAt;

    private String createdBy;
}

package com.example.demo.certificate.service;

import com.example.demo.certificate.dto.CertificateFileResponse;
import com.example.demo.certificate.entity.Certificate;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for report generation and PDF operations.
 * Handles PDF generation, storage, and retrieval (FR-005).
 */
public interface ReportService {

    /**
     * Generate a PDF certificate from the certificate data.
     * FR-005: Generate PDF certificates with formatted layout and compliance
     *
     * @param certificate the certificate entity containing data to render
     * @return byte array containing the generated PDF
     * @throws IllegalArgumentException if certificate is invalid or incomplete
     * @throws RuntimeException if PDF generation fails
     */
    byte[] generateCertificatePdf(Certificate certificate);

    /**
     * Generate PDF and return as output stream.
     * Allows for streaming large PDFs to clients without loading entire file in memory.
     *
     * @param certificate the certificate entity
     * @param outputStream the output stream to write PDF to
     * @throws Exception if generation or writing fails
     */
    void generateCertificatePdfToStream(Certificate certificate, ByteArrayOutputStream outputStream) throws Exception;

    /**
     * Generate and persist a certificate PDF file.
     * Saves PDF to certificate_files table with versioning.
     *
     * @param certificateId the ID of the certificate
     * @return the created CertificateFile DTO with download URL
     * @throws IllegalArgumentException if certificate not found
     */
    CertificateFileResponse generateAndSavePdf(Long certificateId);

    CertificateFileResponse generateAndSavePdf(Long certificateId, String actor);

    /**
     * Retrieve a PDF file by certificate and version.
     *
     * @param certificateId the certificate ID
     * @param version the file version (null for latest)
     * @return the file as bytes, or empty if not found
     */
    Optional<byte[]> getPdfFile(Long certificateId, Integer version);

    /**
     * Get the latest PDF version for a certificate.
     *
     * @param certificateId the certificate ID
     * @return the file DTO with metadata, or empty if not found
     */
    Optional<CertificateFileResponse> getLatestPdfFile(Long certificateId);

    /**
     * List all PDF versions for a certificate.
     *
     * @param certificateId the certificate ID
     * @return list of file DTOs ordered by version (newest first)
     */
    List<CertificateFileResponse> getPdfVersionHistory(Long certificateId);

    /**
     * Delete a specific version of a PDF file.
     *
     * @param certificateId the certificate ID
     * @param version the file version to delete
     * @throws IllegalArgumentException if file not found
     */
    void deletePdfVersion(Long certificateId, Integer version);

    /**
     * Clean up old PDF versions keeping only the latest N versions.
     *
     * @param certificateId the certificate ID
     * @param keepVersions number of recent versions to keep
     */
    void cleanupOldVersions(Long certificateId, int keepVersions);

    /**
     * Calculate total storage used by all PDF files.
     *
     * @return total size in bytes
     */
    long calculateTotalStorageUsed();

    /**
     * Get download URL for a PDF file.
     *
     * @param certificateId the certificate ID
     * @param version the file version
     * @return the URL string
     */
    String getDownloadUrl(Long certificateId, Integer version);

    /**
     * Get preview URL for a PDF file.
     *
     * @param certificateId the certificate ID
     * @param version the file version
     * @return the URL string
     */
    String getPreviewUrl(Long certificateId, Integer version);

    /**
     * Validate if a certificate is ready for PDF generation.
     * Checks if all required fields are populated.
     *
     * @param certificate the certificate to validate
     * @return true if ready for PDF generation
     */
    boolean isReadyForPdfGeneration(Certificate certificate);

    /**
     * Get storage path for a PDF file.
     * Returns path where file can be stored externally (cloud, network share, etc.).
     *
     * @param certificateId the certificate ID
     * @param version the file version
     * @return the storage path
     */
    String getStoragePath(Long certificateId, Integer version);

    /**
     * Regenerate PDFs for certificates that have been updated.
     * Used for batch regeneration of modified certificates.
     *
     * @param maxCertificates maximum number of certificates to process
     * @return count of PDFs regenerated
     */
    int regenerateModifiedPdfs(int maxCertificates);
}

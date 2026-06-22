package com.example.demo.certificate.service;

import com.example.demo.certificate.dto.CertificateCreateRequest;
import com.example.demo.certificate.dto.CertificateResponse;
import com.example.demo.certificate.dto.CertificateSearchRequest;
import com.example.demo.certificate.dto.CertificateUpdateRequest;
import com.example.demo.certificate.entity.Certificate;
import com.example.demo.certificate.entity.CertificateStatus;

import org.springframework.data.domain.Page;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing certificates.
 * Handles CRUD operations, search, and business logic for certificates (FR-001, FR-002, FR-004).
 */
public interface CertificateService {

    /**
     * Create a new certificate.
     * FR-001: Add/create certified reference material certificates
     *
     * @param request the certificate creation request
     * @return the created certificate as DTO
     * @throws IllegalArgumentException if certificate number or serial already exists
     */
    CertificateResponse createCertificate(CertificateCreateRequest request);

    CertificateResponse createCertificate(CertificateCreateRequest request, String actor);

    /**
     * Retrieve a certificate by ID.
     * FR-002: View/edit certificate details
     *
     * @param id the certificate ID
     * @return the certificate as DTO, or empty if not found
     */
    Optional<CertificateResponse> getCertificateById(Long id);

    /**
     * Retrieve a certificate by certificate number (unique identifier).
     *
     * @param certificateNumber the unique certificate number
     * @return the certificate as DTO, or empty if not found
     */
    Optional<CertificateResponse> getCertificateByCertificateNumber(String certificateNumber);

    /**
     * Retrieve a certificate by serial number.
     *
     * @param serialNumber the unique serial number
     * @return the certificate as DTO, or empty if not found
     */
    Optional<CertificateResponse> getCertificateBySerialNumber(String serialNumber);

    /**
     * Update an existing certificate.
     * FR-002: Update certificate details
     *
     * @param id the certificate ID
     * @param request the update request (selective updates)
     * @return the updated certificate as DTO
     * @throws IllegalArgumentException if certificate not found or update violates constraints
    */
    CertificateResponse updateCertificate(Long id, CertificateUpdateRequest request);

    CertificateResponse updateCertificate(Long id, CertificateUpdateRequest request, String actor);

    /**
     * Delete a certificate.
     * Archives the certificate rather than hard deleting it.
     *
     * @param id the certificate ID
     * @throws IllegalArgumentException if certificate not found
     */
    void deleteCertificate(Long id);

    void deleteCertificate(Long id, String actor);

    /**
     * List all certificates with pagination.
     *
     * @param page zero-based page number
     * @param pageSize number of records per page
     * @return list of certificate DTOs
     */
    List<CertificateResponse> listCertificates(int page, int pageSize);

    /**
     * List all certificates with pagination metadata.
     *
     * @param page zero-based page number
     * @param pageSize number of records per page
     * @return page of certificate DTOs
     */
    Page<CertificateResponse> listCertificatesPage(int page, int pageSize);

    /**
     * Search certificates with advanced criteria.
     * FR-004: Search for certificates by number, serial, date, value, signatory, status
     *
     * @param searchRequest the search criteria
     * @return list of matching certificates as DTOs
     */
    List<CertificateResponse> searchCertificates(CertificateSearchRequest searchRequest);

    /**
     * Search certificates with advanced criteria and pagination metadata.
     *
     * @param searchRequest the search criteria
     * @return page of matching certificates as DTOs
     */
    Page<CertificateResponse> searchCertificatesPage(CertificateSearchRequest searchRequest);

    /**
     * Find certificates by status.
     * Used for filtering draft/approved/pdf-generated/archived certificates.
     *
     * @param status the certificate status
     * @return list of certificates with given status
     */
    List<CertificateResponse> getCertificatesByStatus(CertificateStatus status);

    /**
     * Transition a certificate status.
     *
     * @param id the certificate ID
     * @return the transitioned certificate as DTO
     */
    CertificateResponse revokeCertificate(Long id);

    CertificateResponse revokeCertificate(Long id, String actor);

    /**
     * Archive a certificate.
     *
     * @param id the certificate ID
     * @return the archived certificate as DTO
     */
    CertificateResponse archiveCertificate(Long id);

    CertificateResponse archiveCertificate(Long id, String actor);

    /**
     * Get the raw entity for internal service use (not exposed via API).
     *
     * @param id the certificate ID
     * @return the certificate entity
     */
    Optional<Certificate> getCertificateEntity(Long id);

    /**
     * Count total active certificates.
     *
     * @return total count
     */
    long countActiveCertificates();

    /**
     * Count certificates by status.
     *
     * @param status the status to count
     * @return count of certificates with that status
     */
    long countByStatus(CertificateStatus status);

    /**
     * Verify a certificate exists and is valid.
     * Used for external verification endpoint (FR-003).
     *
     * @param certificateNumber the certificate number to verify
     * @return true if certificate exists and is active, false otherwise
     */
    boolean verifyCertificate(String certificateNumber);
}

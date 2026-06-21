package com.example.demo.certificate.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.example.demo.certificate.entity.Certificate;
import com.example.demo.certificate.entity.CertificateStatus;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long>, JpaSpecificationExecutor<Certificate> {

    /**
     * Find certificate by certificate number (unique)
     */
    Optional<Certificate> findByCertificateNumber(String certificateNumber);

    /**
     * Find certificate by serial number (unique)
     */
    Optional<Certificate> findBySerialNumber(String serialNumber);

    /**
     * Find all certificates by status (FR-004: Search by status)
     */
    List<Certificate> findByStatus(CertificateStatus status);

    /**
     * Find active certificates by template ID
     */
    List<Certificate> findByCertificateTemplate_IdAndIsActiveTrue(Long templateId);

    /**
     * Find certificates by authorized signatory name (FR-004: Search by signatory)
     */
    List<Certificate> findByAuthorizedSignatoryName(String signatory);

    /**
     * Find certificates issued within a date range (FR-004: Search by date)
     */
    @Query("SELECT c FROM Certificate c WHERE c.issueDate BETWEEN :startDate AND :endDate ORDER BY c.issueDate DESC")
    List<Certificate> findByIssueDateRange(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Search certificates by multiple criteria (FR-004: Advanced search)
     */
    @Query("SELECT c FROM Certificate c WHERE " +
            "(:certificateNumber IS NULL OR c.certificateNumber LIKE CONCAT('%', :certificateNumber, '%')) AND " +
            "(:serialNumber IS NULL OR c.serialNumber LIKE CONCAT('%', :serialNumber, '%')) AND " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:startDate IS NULL OR c.issueDate >= :startDate) AND " +
            "(:endDate IS NULL OR c.issueDate <= :endDate) AND " +
            "(:signatory IS NULL OR c.authorizedSignatoryName LIKE CONCAT('%', :signatory, '%')) " +
            "ORDER BY c.issueDate DESC, c.certificateNumber ASC")
    List<Certificate> searchCertificates(
        @Param("certificateNumber") String certificateNumber,
        @Param("serialNumber") String serialNumber,
        @Param("status") CertificateStatus status,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("signatory") String signatory
    );

    /**
     * Find certificates by assigned value range (FR-004: Value-based search)
     */
    @Query("SELECT c FROM Certificate c WHERE c.assignedValue BETWEEN :minValue AND :maxValue ORDER BY c.assignedValue DESC")
    List<Certificate> findByAssignedValueRange(
        @Param("minValue") BigDecimal minValue,
        @Param("maxValue") BigDecimal maxValue
    );

    /**
     * Find active certificates (exclude revoked/archived)
     */
    List<Certificate> findByIsActiveTrueAndStatusNot(CertificateStatus status);

    /**
     * Count certificates by status
     */
    long countByStatus(CertificateStatus status);

    /**
     * Find certificates needing PDF regeneration (status changed but PDF not updated)
     */
    @Query("SELECT c FROM Certificate c WHERE c.status = com.example.demo.certificate.entity.CertificateStatus.APPROVED ORDER BY c.updatedAt ASC")
    List<Certificate> findCertificatesNeedingPdfRegeneration();
}

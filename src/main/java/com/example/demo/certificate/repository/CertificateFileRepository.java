package com.example.demo.certificate.repository;

import com.example.demo.certificate.entity.CertificateFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateFileRepository extends JpaRepository<CertificateFile, Long> {

    /**
     * Find all files for a certificate, ordered by version (newest first)
     */
    @Query("SELECT f FROM CertificateFile f WHERE f.certificate.id = :certificateId ORDER BY f.fileVersion DESC")
    List<CertificateFile> findByCertificateIdOrderByVersionDesc(@Param("certificateId") Long certificateId);

    /**
     * Find latest/current file version for a certificate
     */
    @Query("SELECT f FROM CertificateFile f WHERE f.certificate.id = :certificateId ORDER BY f.fileVersion DESC LIMIT 1")
    Optional<CertificateFile> findLatestVersionByCertificateId(@Param("certificateId") Long certificateId);

    /**
     * Find specific version of a certificate file
     */
    @Query("SELECT f FROM CertificateFile f WHERE f.certificate.id = :certificateId AND f.fileVersion = :version")
    Optional<CertificateFile> findByCertificateIdAndVersion(
        @Param("certificateId") Long certificateId,
        @Param("version") Integer version
    );

    /**
     * Find files generated within a date range (for cleanup/archival)
     */
    List<CertificateFile> findByGeneratedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find files by certificate (for deletion cascade verification)
     */
    List<CertificateFile> findByCertificateId(Long certificateId);

    /**
     * Count total number of files for a certificate
     */
    @Query("SELECT COUNT(f) FROM CertificateFile f WHERE f.certificate.id = :certificateId")
    long countByCertificateId(@Param("certificateId") Long certificateId);

    /**
     * Find large files (for storage management)
     */
    @Query("SELECT f FROM CertificateFile f WHERE f.fileSize > :sizeBytes ORDER BY f.fileSize DESC")
    List<CertificateFile> findLargeFiles(@Param("sizeBytes") Long sizeBytes);

    /**
     * Find files by content type (for filtering PDF vs other formats)
     */
    List<CertificateFile> findByContentType(String contentType);

    /**
     * Calculate total storage used by files
     */
    @Query("SELECT COALESCE(SUM(f.fileSize), 0) FROM CertificateFile f")
    long calculateTotalStorageUsed();
}

package com.example.demo.certificate.repository;

import com.example.demo.certificate.entity.RepeatabilityMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface RepeatabilityMeasurementRepository extends JpaRepository<RepeatabilityMeasurement, Long> {

    /**
     * Find all measurements for a certificate
     */
    List<RepeatabilityMeasurement> findByCertificateId(Long certificateId);

    /**
     * Find measurements by location (e.g., "Center", "Edge")
     */
    @Query("SELECT r FROM RepeatabilityMeasurement r WHERE r.certificate.id = :certificateId AND r.location = :location")
    List<RepeatabilityMeasurement> findByLocationInCertificate(
        @Param("certificateId") Long certificateId,
        @Param("location") String location
    );

    /**
     * Find measurements with hardness value in a range (for statistical analysis)
     */
    @Query("SELECT r FROM RepeatabilityMeasurement r WHERE r.certificate.id = :certificateId AND " +
            "r.hardnessValue BETWEEN :minValue AND :maxValue ORDER BY r.hardnessValue ASC")
    List<RepeatabilityMeasurement> findByHardnessValueRange(
        @Param("certificateId") Long certificateId,
        @Param("minValue") BigDecimal minValue,
        @Param("maxValue") BigDecimal maxValue
    );

    /**
     * Calculate average hardness for a certificate
     */
    @Query("SELECT AVG(r.hardnessValue) FROM RepeatabilityMeasurement r WHERE r.certificate.id = :certificateId")
    BigDecimal calculateAverageHardness(@Param("certificateId") Long certificateId);

    /**
     * Calculate standard deviation of hardness measurements
     */
    @Query("SELECT STDDEV(r.hardnessValue) FROM RepeatabilityMeasurement r WHERE r.certificate.id = :certificateId")
    BigDecimal calculateHardnessStdDev(@Param("certificateId") Long certificateId);

    /**
     * Find minimum hardness value for certificate
     */
    @Query("SELECT MIN(r.hardnessValue) FROM RepeatabilityMeasurement r WHERE r.certificate.id = :certificateId")
    BigDecimal findMinHardnessValue(@Param("certificateId") Long certificateId);

    /**
     * Find maximum hardness value for certificate
     */
    @Query("SELECT MAX(r.hardnessValue) FROM RepeatabilityMeasurement r WHERE r.certificate.id = :certificateId")
    BigDecimal findMaxHardnessValue(@Param("certificateId") Long certificateId);

    /**
     * Count measurements for a certificate
     */
    long countByCertificateId(Long certificateId);

    /**
     * Find all distinct locations measured
     */
    @Query("SELECT DISTINCT r.location FROM RepeatabilityMeasurement r WHERE r.certificate.id = :certificateId")
    List<String> findDistinctLocationsByCertificateId(@Param("certificateId") Long certificateId);

    /**
     * Delete all measurements for a certificate (handled by orphanRemoval, but available if needed)
     */
    @Query("DELETE FROM RepeatabilityMeasurement r WHERE r.certificate.id = :certificateId")
    void deleteAllByRemovalNotNeeded(@Param("certificateId") Long certificateId);
}

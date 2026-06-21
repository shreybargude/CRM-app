package com.example.demo.certificate.repository;

import com.example.demo.certificate.entity.AuditAction;
import com.example.demo.certificate.entity.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    /**
     * Find all audit events for a certificate, ordered by event time (newest first)
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.certificate.id = :certificateId ORDER BY a.eventTime DESC")
    List<AuditEvent> findByCertificateIdOrderByEventTimeDesc(@Param("certificateId") Long certificateId);

    /**
     * Find audit events by action type (e.g., CREATE, UPDATE, GENERATE_PDF)
     */
    List<AuditEvent> findByAction(AuditAction action);

    /**
     * Find audit events for a certificate filtered by action
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.certificate.id = :certificateId AND a.action = :action ORDER BY a.eventTime DESC")
    List<AuditEvent> findByCertificateAndAction(
        @Param("certificateId") Long certificateId,
        @Param("action") AuditAction action
    );

    /**
     * Find audit events within a time range (for audit reports)
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.eventTime BETWEEN :startTime AND :endTime ORDER BY a.eventTime DESC")
    List<AuditEvent> findByEventTimeRange(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * Find audit events by actor (user who performed the action)
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.actor = :actor ORDER BY a.eventTime DESC")
    List<AuditEvent> findByActor(@Param("actor") String actor);

    /**
     * Find audit trail for a certificate within a time range
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.certificate.id = :certificateId AND " +
            "a.eventTime BETWEEN :startTime AND :endTime ORDER BY a.eventTime DESC")
    List<AuditEvent> findCertificateAuditTrail(
        @Param("certificateId") Long certificateId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * Count audit events by action type (for analytics)
     */
    long countByAction(AuditAction action);

    /**
     * Find all audit events where certificate was deleted (certificate_id IS NULL but record preserved)
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.certificate IS NULL ORDER BY a.eventTime DESC")
    List<AuditEvent> findAuditEventsWithDeletedCertificates();

    /**
     * Find recent PDF generation events (for download availability tracking)
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.action IN ('GENERATE_PDF', 'DOWNLOAD_PDF') ORDER BY a.eventTime DESC LIMIT 100")
    List<AuditEvent> findRecentPdfEvents();

    /**
     * Delete audit events older than specified date (for data retention policies)
     */
    @Query("DELETE FROM AuditEvent a WHERE a.eventTime < :cutoffDate")
    void deleteEventsBefore(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Find who last modified a certificate and when
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.certificate.id = :certificateId AND a.action IN ('CREATE', 'UPDATE') " +
            "ORDER BY a.eventTime DESC LIMIT 1")
    AuditEvent findLastModificationEvent(@Param("certificateId") Long certificateId);
}

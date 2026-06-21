package com.example.demo.certificate.repository;

import com.example.demo.certificate.entity.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    /**
     * Find all audit events for a certificate, ordered by event time (newest first)
     */
    List<AuditEvent> findByCertificate_IdOrderByTimestampDesc(Long certificateId);

    /**
     * Find audit events by action type (e.g., CREATE, UPDATE, GENERATE_PDF)
     */
    List<AuditEvent> findByAction(String action);

    /**
     * Find audit events for a certificate filtered by action
     */
    List<AuditEvent> findByCertificate_IdAndActionOrderByTimestampDesc(Long certificateId, String action);

    /**
     * Find audit events within a time range (for audit reports)
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.timestamp BETWEEN :startTime AND :endTime ORDER BY a.timestamp DESC")
    List<AuditEvent> findByTimestampRange(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * Find audit events by actor (user who performed the action)
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.actor = :actor ORDER BY a.timestamp DESC")
    List<AuditEvent> findByActor(@Param("actor") String actor);

    /**
     * Find audit trail for a certificate within a time range
     */
    List<AuditEvent> findByCertificate_IdAndTimestampBetweenOrderByTimestampDesc(
        Long certificateId,
        LocalDateTime startTime,
        LocalDateTime endTime
    );

    /**
     * Count audit events by action type (for analytics)
     */
    long countByAction(String action);

    /**
     * Find all audit events where certificate was deleted (certificate_id IS NULL but record preserved)
     */
    @Query("SELECT a FROM AuditEvent a WHERE a.certificate IS NULL ORDER BY a.timestamp DESC")
    List<AuditEvent> findAuditEventsWithDeletedCertificates();

    /**
     * Find recent PDF generation events (for download availability tracking)
     */
    List<AuditEvent> findTop100ByActionInOrderByTimestampDesc(Collection<String> actions);

    /**
     * Delete audit events older than specified date (for data retention policies)
     */
    @Transactional
    void deleteByTimestampBefore(LocalDateTime cutoffDate);

    /**
     * Find who last modified a certificate and when
     */
    AuditEvent findFirstByCertificate_IdAndActionInOrderByTimestampDesc(
        Long certificateId,
        Collection<String> actions
    );
}

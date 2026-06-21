package com.example.demo.certificate.service;

import com.example.demo.certificate.entity.AuditAction;
import com.example.demo.certificate.entity.AuditEvent;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service interface for audit logging.
 * Records all certificate operations for compliance and debugging (T026).
 */
public interface AuditService {

    /**
     * Log an audit event.
     *
     * @param certificateId the certificate ID (can be null for non-certificate events)
     * @param action the action performed
     * @param actor the user/system performing the action
     * @param details additional details (JSON or text)
     */
    void logAuditEvent(Long certificateId, AuditAction action, String actor, String details);

    /**
     * Get audit trail for a certificate.
     *
     * @param certificateId the certificate ID
     * @return list of audit events for that certificate (newest first)
     */
    List<AuditEvent> getAuditTrail(Long certificateId);

    /**
     * Get audit events within a date range.
     *
     * @param startTime the start date/time
     * @param endTime the end date/time
     * @return list of audit events in that range
     */
    List<AuditEvent> getAuditEventsByDateRange(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * Get audit events by action type.
     *
     * @param action the action to filter by
     * @return list of audit events for that action
     */
    List<AuditEvent> getAuditEventsByAction(AuditAction action);

    /**
     * Get audit events by actor (user).
     *
     * @param actor the actor to filter by
     * @return list of audit events performed by that actor
     */
    List<AuditEvent> getAuditEventsByActor(String actor);

    /**
     * Get recent audit events (for dashboard/monitoring).
     *
     * @param limit maximum number of events to retrieve
     * @return list of most recent audit events
     */
    List<AuditEvent> getRecentAuditEvents(int limit);

    /**
     * Count audit events by action type (for analytics).
     *
     * @param action the action to count
     * @return count of events for that action
     */
    long countByAction(AuditAction action);

    /**
     * Get the last modification event for a certificate.
     *
     * @param certificateId the certificate ID
     * @return the last modification event or null
     */
    AuditEvent getLastModification(Long certificateId);

    /**
     * Archive old audit events (delete or move to archive).
     * Used for data retention policy compliance.
     *
     * @param beforeDate delete events older than this date
     * @return count of archived events
     */
    long archiveOldEvents(LocalDateTime beforeDate);
}

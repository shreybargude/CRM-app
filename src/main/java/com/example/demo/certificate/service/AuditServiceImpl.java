package com.example.demo.certificate.service;

import com.example.demo.certificate.entity.AuditEvent;
import com.example.demo.certificate.repository.AuditEventRepository;
import com.example.demo.certificate.repository.CertificateRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuditServiceImpl implements AuditService {

    public static final String SYSTEM_ACTOR = "system";

    private final AuditEventRepository auditEventRepository;
    private final CertificateRepository certificateRepository;

    public AuditServiceImpl(
        AuditEventRepository auditEventRepository,
        CertificateRepository certificateRepository
    ) {
        this.auditEventRepository = auditEventRepository;
        this.certificateRepository = certificateRepository;
    }

    @Override
    public void logAuditEvent(Long certificateId, String action, String actor, String details) {
        AuditEvent event = AuditEvent.builder()
            .certificate(certificateId == null ? null : certificateRepository.findById(certificateId).orElse(null))
            .action(action)
            .actor(actor == null || actor.isBlank() ? SYSTEM_ACTOR : actor)
            .details(details)
            .build();
        auditEventRepository.save(event);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEvent> getAuditTrail(Long certificateId) {
        return auditEventRepository.findByCertificate_IdOrderByTimestampDesc(certificateId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEvent> getAuditEventsByDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        return auditEventRepository.findByTimestampRange(startTime, endTime);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEvent> getAuditEventsByAction(String action) {
        return auditEventRepository.findByAction(action);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEvent> getAuditEventsByActor(String actor) {
        return auditEventRepository.findByActor(actor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEvent> getRecentAuditEvents(int limit) {
        int safeLimit = Math.max(limit, 1);
        return auditEventRepository.findAll(
                PageRequest.of(0, safeLimit, Sort.by(Sort.Order.desc("timestamp")))
            )
            .getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByAction(String action) {
        return auditEventRepository.countByAction(action);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditEvent getLastModification(Long certificateId) {
        return auditEventRepository.findFirstByCertificate_IdAndActionInOrderByTimestampDesc(
            certificateId,
            List.of("CREATE", "UPDATE", "ARCHIVE", "REVOKE")
        );
    }

    @Override
    public long archiveOldEvents(LocalDateTime beforeDate) {
        long count = auditEventRepository.findByTimestampRange(LocalDateTime.MIN, beforeDate).size();
        auditEventRepository.deleteByTimestampBefore(beforeDate);
        return count;
    }
}

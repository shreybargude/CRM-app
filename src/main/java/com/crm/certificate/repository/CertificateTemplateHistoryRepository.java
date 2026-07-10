package com.crm.certificate.repository;

import com.crm.certificate.entity.CertificateTemplateHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CertificateTemplateHistoryRepository extends JpaRepository<CertificateTemplateHistory, Long> {

    List<CertificateTemplateHistory> findByTemplate_IdOrderByCreatedAtDesc(Long templateId);
}

package com.crm.certificate.repository;

import com.crm.certificate.entity.CertificateTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateTemplateRepository extends JpaRepository<CertificateTemplate, Long>, JpaSpecificationExecutor<CertificateTemplate> {

    /**
     * Find template by unique code (HV1, HV5, HV10, etc.)
     */
    Optional<CertificateTemplate> findByTemplateCode(String templateCode);

    /**
     * Find template by name
     */
    Optional<CertificateTemplate> findByTemplateName(String templateName);

    /**
     * Find all active templates used in current certificates
     */
    @Query("SELECT ct FROM CertificateTemplate ct WHERE ct.active = true")
    List<CertificateTemplate> findActiveTemplates();

    /**
     * Find templates by code pattern (for filtering)
     */
    List<CertificateTemplate> findByTemplateCodeContainingIgnoreCase(String templateCodePattern);

    /**
     * Find templates by name pattern
     */
    List<CertificateTemplate> findByTemplateNameContainingIgnoreCase(String templateNamePattern);

    /**
     * Count certificates using this template
     */
    @Query("SELECT COUNT(c) FROM Certificate c WHERE c.certificateTemplate.id = :templateId")
    long countCertificatesUsingTemplate(@Param("templateId") Long templateId);

    /**
     * Find all templates (for list/dropdown views)
     */
    @Query("SELECT t FROM CertificateTemplate t ORDER BY t.templateCode ASC")
    List<CertificateTemplate> findAllOrderByTemplateCode();
}



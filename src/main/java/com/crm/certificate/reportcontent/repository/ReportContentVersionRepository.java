package com.crm.certificate.reportcontent.repository;

import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportContentVersionRepository extends JpaRepository<ReportContentVersionEntity, Long> {

    Optional<ReportContentVersionEntity> findByReportContentDefinition_IdAndVersionNumber(Long reportContentDefinitionId, Integer versionNumber);

    boolean existsByReportContentDefinition_IdAndVersionNumberAndIdNot(Long reportContentDefinitionId, Integer versionNumber, Long id);

    List<ReportContentVersionEntity> findByReportContentDefinition_IdOrderByVersionNumberDesc(Long reportContentDefinitionId);

    List<ReportContentVersionEntity> findByReportContentDefinition_IdAndStatusOrderByVersionNumberDesc(
        Long reportContentDefinitionId,
        ReportContentStatus status
    );

    @Query("""
        select v from ReportContentVersionEntity v
        where v.reportContentDefinition.id = :definitionId
          and v.status = com.crm.certificate.reportcontent.enums.ReportContentStatus.ACTIVE
          and (v.effectiveFrom is null or v.effectiveFrom <= :generationDate)
          and (v.effectiveTo is null or v.effectiveTo >= :generationDate)
        order by v.versionNumber desc, v.id desc
        """)
    List<ReportContentVersionEntity> findActiveVersionsByDefinitionAndGenerationDate(
        @Param("definitionId") Long definitionId,
        @Param("generationDate") LocalDate generationDate
    );

    @Query("""
        select v from ReportContentVersionEntity v
        where v.reportContentDefinition.id = :definitionId
          and v.status = com.crm.certificate.reportcontent.enums.ReportContentStatus.ACTIVE
        order by v.versionNumber desc, v.id desc
        """)
    List<ReportContentVersionEntity> findActiveVersionsByDefinitionId(@Param("definitionId") Long definitionId);
}

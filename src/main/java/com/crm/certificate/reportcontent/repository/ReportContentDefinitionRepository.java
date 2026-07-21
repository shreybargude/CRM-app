package com.crm.certificate.reportcontent.repository;

import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportContentDefinitionRepository extends JpaRepository<ReportContentDefinitionEntity, Long> {

    Optional<ReportContentDefinitionEntity> findByContentCodeIgnoreCase(String contentCode);

    boolean existsByContentCodeIgnoreCase(String contentCode);

    boolean existsByContentCodeIgnoreCaseAndIdNot(String contentCode, Long id);

    boolean existsByReportSection_IdAndContentScopeAndDisplayOrder(Long reportSectionId, ReportContentScope contentScope, Integer displayOrder);

    boolean existsByReportSection_IdAndContentScopeAndCertificateType_IdAndDisplayOrder(
        Long reportSectionId,
        ReportContentScope contentScope,
        Long certificateTypeId,
        Integer displayOrder
    );

    List<ReportContentDefinitionEntity> findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
        ReportContentScope contentScope,
        Long reportSectionId
    );

    List<ReportContentDefinitionEntity> findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
        ReportContentScope contentScope,
        Long certificateTypeId,
        Long reportSectionId
    );

    List<ReportContentDefinitionEntity> findByContentScopeAndReportSection_IdOrderByDisplayOrderAscIdAsc(
        ReportContentScope contentScope,
        Long reportSectionId
    );
}

package com.crm.certificate.admin.repository;

import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ReportSectionDefinitionRepository extends JpaRepository<ReportSectionDefinitionEntity, Long>, JpaSpecificationExecutor<ReportSectionDefinitionEntity> {
    Optional<ReportSectionDefinitionEntity> findBySectionCodeIgnoreCase(String sectionCode);

    boolean existsBySectionCodeIgnoreCaseAndIdNot(String sectionCode, Long id);

    boolean existsBySectionCodeAndIdNot(String sectionCode, Long id);

    boolean existsByDisplayOrderAndIdNot(Integer displayOrder, Long id);
}

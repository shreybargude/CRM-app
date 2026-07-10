package com.crm.certificate.admin.repository;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity; import org.springframework.data.jpa.repository.*;
public interface ReportSectionDefinitionRepository extends JpaRepository<ReportSectionDefinitionEntity, Long>, JpaSpecificationExecutor<ReportSectionDefinitionEntity> {
 boolean existsBySectionCodeIgnoreCaseAndIdNot(String sectionCode, Long id);
 boolean existsBySectionCodeAndIdNot(String sectionCode, Long id);
 boolean existsByDisplayOrderAndIdNot(Integer displayOrder, Long id);
}

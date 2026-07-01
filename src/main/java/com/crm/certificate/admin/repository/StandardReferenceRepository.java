package com.crm.certificate.admin.repository;
import com.crm.certificate.admin.entity.StandardReferenceEntity;
import org.springframework.data.jpa.repository.*;
public interface StandardReferenceRepository extends JpaRepository<StandardReferenceEntity, Long>, JpaSpecificationExecutor<StandardReferenceEntity> {
 boolean existsByStandardCodeAndRevisionAndIdNot(String standardCode, String revision, Long id);
 boolean existsByDisplayOrderAndIdNot(Integer displayOrder, Long id);
}

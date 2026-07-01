package com.crm.certificate.admin.repository;
import com.crm.certificate.admin.entity.AccreditationProfileEntity;
import org.springframework.data.jpa.repository.*;
public interface AccreditationProfileRepository extends JpaRepository<AccreditationProfileEntity, Long>, JpaSpecificationExecutor<AccreditationProfileEntity> {
 boolean existsByAccreditationNumberAndIdNot(String accreditationNumber, Long id);
}

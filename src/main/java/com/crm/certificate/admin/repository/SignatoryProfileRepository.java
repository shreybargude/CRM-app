package com.crm.certificate.admin.repository;
import com.crm.certificate.admin.entity.SignatoryProfileEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
public interface SignatoryProfileRepository extends JpaRepository<SignatoryProfileEntity, Long>, JpaSpecificationExecutor<SignatoryProfileEntity> {
 Optional<SignatoryProfileEntity> findFirstByNameIgnoreCaseAndActiveTrueOrderByUpdatedAtDesc(String name);
}

package com.crm.certificate.admin.repository;
import com.crm.certificate.admin.entity.WatermarkProfileEntity; import java.util.Optional; import org.springframework.data.jpa.repository.*;
public interface WatermarkProfileRepository extends JpaRepository<WatermarkProfileEntity, Long>, JpaSpecificationExecutor<WatermarkProfileEntity> {
 Optional<WatermarkProfileEntity> findFirstByWatermarkCodeIgnoreCaseAndActiveTrueOrderByUpdatedAtDesc(String code);
 boolean existsByWatermarkCodeAndIdNot(String watermarkCode, Long id);
}

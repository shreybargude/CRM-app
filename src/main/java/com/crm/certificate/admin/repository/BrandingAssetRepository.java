package com.crm.certificate.admin.repository;

import com.crm.certificate.admin.entity.BrandingAssetEntity;
import com.crm.certificate.admin.entity.BrandingAssetType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BrandingAssetRepository extends JpaRepository<BrandingAssetEntity, Long> {

    List<BrandingAssetEntity> findAllByOrderByAssetTypeAscDisplayOrderAscUpdatedAtDesc();

    List<BrandingAssetEntity> findByAssetTypeOrderByDisplayOrderAscUpdatedAtDesc(BrandingAssetType assetType);

    Optional<BrandingAssetEntity> findFirstByAssetTypeAndActiveTrueOrderByUpdatedAtDesc(BrandingAssetType assetType);

    List<BrandingAssetEntity> findByActiveTrueOrderByUpdatedAtDesc();
}

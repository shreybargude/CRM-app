package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.BrandingAssetForm;
import com.crm.certificate.admin.dto.BrandingAssetPreview;
import com.crm.certificate.admin.dto.BrandingAssetView;
import com.crm.certificate.admin.entity.BrandingAssetType;
import java.util.List;
import java.util.Optional;

public interface BrandingAssetService {

    List<BrandingAssetView> findAll();

    Optional<BrandingAssetView> findById(Long id);

    BrandingAssetView save(BrandingAssetForm form, String actor);

    BrandingAssetView activate(Long id, String actor);

    BrandingAssetView deactivate(Long id, String actor);

    BrandingAssetPreview preview(Long id, String actor);

    Optional<BrandingAssetView> findActiveByType(BrandingAssetType assetType);

    List<BrandingAssetView> findActiveAssets();
}

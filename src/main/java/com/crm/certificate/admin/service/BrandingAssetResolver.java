package com.crm.certificate.admin.service;

import com.crm.certificate.admin.entity.BrandingAssetType;
import java.util.Optional;

public interface BrandingAssetResolver {

    Optional<ResolvedBrandingAsset> resolve(BrandingAssetType assetType);

    record ResolvedBrandingAsset(byte[] content, String contentType, String source) {
    }
}

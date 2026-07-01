package com.crm.certificate.report.resolver;

import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.WatermarkProfile;
import com.crm.certificate.admin.service.BrandingAssetResolver;
import com.crm.certificate.admin.entity.BrandingAssetType;
import java.util.EnumMap;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class BrandingResolver {

    private final MasterDataResolver masterDataResolver;
    private final BrandingAssetResolver brandingAssetResolver;

    public BrandingResolver(MasterDataResolver masterDataResolver, BrandingAssetResolver brandingAssetResolver) {
        this.masterDataResolver = masterDataResolver;
        this.brandingAssetResolver = brandingAssetResolver;
    }

    public BrandingAsset resolveBranding() {
        ReportMasterDataSnapshot snapshot = masterDataResolver.resolve();
        return snapshot.brandingAsset();
    }

    public WatermarkProfile resolveWatermark() {
        return masterDataResolver.resolve().watermarkProfile();
    }

    public EnumMap<BrandingAssetType, BrandingAssetResolver.ResolvedBrandingAsset> resolveAssets() {
        EnumMap<BrandingAssetType, BrandingAssetResolver.ResolvedBrandingAsset> assets = new EnumMap<>(BrandingAssetType.class);
        for (BrandingAssetType type : BrandingAssetType.values()) {
            brandingAssetResolver.resolve(type).ifPresent(asset -> {
                if (StringUtils.hasText(asset.source())) {
                    assets.put(type, asset);
                }
            });
        }
        return assets;
    }
}

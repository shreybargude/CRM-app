package com.crm.certificate.report.resolver;

import com.crm.certificate.report.metadata.BrandingAsset;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.WatermarkProfile;
import org.springframework.stereotype.Component;

@Component
public class BrandingResolver {

    private final MasterDataResolver masterDataResolver;

    public BrandingResolver(MasterDataResolver masterDataResolver) {
        this.masterDataResolver = masterDataResolver;
    }

    public BrandingAsset resolveBranding() {
        ReportMasterDataSnapshot snapshot = masterDataResolver.resolve();
        return snapshot.brandingAsset();
    }

    public WatermarkProfile resolveWatermark() {
        return masterDataResolver.resolve().watermarkProfile();
    }
}

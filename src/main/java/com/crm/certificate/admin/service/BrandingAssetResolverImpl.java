package com.crm.certificate.admin.service;

import com.crm.certificate.admin.entity.BrandingAssetType;
import com.crm.certificate.admin.repository.BrandingAssetRepository;
import java.util.Optional;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class BrandingAssetResolverImpl implements BrandingAssetResolver {

    private final BrandingAssetRepository repository;

    public BrandingAssetResolverImpl(BrandingAssetRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ResolvedBrandingAsset> resolve(BrandingAssetType assetType) {
        return repository.findFirstByAssetTypeAndActiveTrueOrderByUpdatedAtDesc(assetType)
            .map(asset -> new ResolvedBrandingAsset(asset.getFileBlob(), asset.getContentType(), asset.getAssetPath()))
            .or(() -> resolveFallback(assetType));
    }

    private Optional<ResolvedBrandingAsset> resolveFallback(BrandingAssetType assetType) {
        String path = switch (assetType) {
            case LOGO -> "static/images/logo.png";
            case HEADER_IMAGE -> "static/images/header.png";
            case FOOTER_IMAGE -> "static/images/footer.png";
            case WATERMARK -> "static/images/watermark.png";
            case SIGNATURE -> "static/images/signature.png";
        };
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new ResolvedBrandingAsset(
                resource.getInputStream().readAllBytes(),
                guessContentType(path),
                "classpath:" + path
            ));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String guessContentType(String path) {
        return path.endsWith(".png") ? "image/png" : "application/octet-stream";
    }
}

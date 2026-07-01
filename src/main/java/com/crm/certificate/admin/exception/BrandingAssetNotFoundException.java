package com.crm.certificate.admin.exception;

public class BrandingAssetNotFoundException extends RuntimeException {

    public BrandingAssetNotFoundException(Long id) {
        super("Branding asset not found: " + id);
    }
}

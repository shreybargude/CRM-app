package com.crm.certificate.admin.dto;

import com.crm.certificate.admin.entity.BrandingAssetType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BrandingAssetForm {

    private Long id;

    @NotNull(message = "Asset type is required")
    private BrandingAssetType assetType;

    @NotNull(message = "File is required")
    private MultipartFile file;

    private Boolean active = true;

    private Integer displayOrder = 1;
}

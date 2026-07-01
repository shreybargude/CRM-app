package com.crm.certificate.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertificateTypeForm {

    private Long id;

    @NotBlank(message = "Type code is required")
    @Size(max = 100, message = "Type code must be 100 characters or fewer")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Type code may contain only letters, numbers, hyphen, and underscore")
    private String typeCode;

    @NotBlank(message = "Type name is required")
    @Size(max = 255, message = "Type name must be 255 characters or fewer")
    private String typeName;

    @Size(max = 1000, message = "Description must be 1000 characters or fewer")
    private String description;

    @Size(max = 100, message = "Layout key must be 100 characters or fewer")
    private String layoutKey;

    @Size(max = 100, message = "Default template code must be 100 characters or fewer")
    private String defaultTemplateCode;

    @Size(max = 50, message = "Default watermark state must be 50 characters or fewer")
    private String defaultWatermarkState;

    private Boolean active = true;

    @NotNull(message = "Display order is required")
    private Integer displayOrder;

    @Size(max = 1000, message = "Notes must be 1000 characters or fewer")
    private String notes;
}

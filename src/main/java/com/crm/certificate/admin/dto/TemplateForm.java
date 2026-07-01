package com.crm.certificate.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateForm {
    private Long id;

    @NotBlank(message = "Template code is required")
    @Size(max = 100, message = "Template code must be 100 characters or fewer")
    private String templateCode;

    @NotBlank(message = "Template name is required")
    @Size(max = 255, message = "Template name must be 255 characters or fewer")
    private String templateName;

    @NotBlank(message = "Certificate type is required")
    @Size(max = 100, message = "Certificate type must be 100 characters or fewer")
    private String certificateType;

    @NotBlank(message = "Version is required")
    @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Version may contain only letters, numbers, dot, underscore, and hyphen")
    private String version;

    @NotNull(message = "Effective date is required")
    private LocalDate effectiveDate;

    private Boolean published = false;
    private Boolean active = true;
    private Boolean previewAvailable = false;
    @Size(max = 1000, message = "Description must be 1000 characters or fewer")
    private String description;
    @Size(max = 1000, message = "Notes must be 1000 characters or fewer")
    private String notes;

    private MultipartFile jrxmlFile;
}

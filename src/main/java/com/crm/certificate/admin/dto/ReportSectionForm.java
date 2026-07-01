package com.crm.certificate.admin.dto;
import jakarta.validation.constraints.*; import lombok.*;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReportSectionForm {
 private Long id;
 @NotBlank(message="Section code is required") private String sectionCode;
 @NotBlank(message="Section name is required") private String sectionName;
 private String description;
 @NotNull(message="Display order is required") private Integer displayOrder;
 private Boolean enabled=true; private Boolean requiredFlag=false; private Boolean visible=true; private String certificateTypesSupported; private Boolean active=true;
}

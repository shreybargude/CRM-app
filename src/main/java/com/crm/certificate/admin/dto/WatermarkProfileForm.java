package com.crm.certificate.admin.dto;
import jakarta.validation.constraints.*; import lombok.*; import org.springframework.web.multipart.MultipartFile;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class WatermarkProfileForm {
 private Long id;
 @NotBlank(message="Watermark code is required") private String watermarkCode;
 @NotBlank(message="Display text is required") private String displayText;
 private String description;
 private Boolean active=true;
 @NotNull(message="Display order is required") private Integer displayOrder;
 private MultipartFile watermarkFile;
}

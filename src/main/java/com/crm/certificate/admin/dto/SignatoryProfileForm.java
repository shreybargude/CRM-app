package com.crm.certificate.admin.dto;
import jakarta.validation.constraints.*; import lombok.*; import org.springframework.web.multipart.MultipartFile;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SignatoryProfileForm {
  private Long id;
  @NotBlank(message="Name is required") private String name;
  @NotBlank(message="Title is required") private String title;
  @NotBlank(message="Qualification is required") private String qualification;
  private String approvalStatus;
  private Boolean active=true;
  @NotNull(message="Display order is required") private Integer displayOrder;
  private MultipartFile signatureFile;
}

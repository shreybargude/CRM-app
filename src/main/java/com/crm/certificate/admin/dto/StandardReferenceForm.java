package com.crm.certificate.admin.dto;
import java.time.LocalDate;
import lombok.*;
import jakarta.validation.constraints.*;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StandardReferenceForm {
  private Long id;
  @NotBlank(message="Standard code is required") private String standardCode;
  @NotBlank(message="Revision is required") private String revision;
  @NotBlank(message="Title is required") private String standardTitle;
  @NotBlank(message="Standard body is required") private String standardBody;
  private LocalDate effectiveDate;
  private String description;
  private Boolean active=true;
  @NotNull(message="Display order is required") private Integer displayOrder;
}

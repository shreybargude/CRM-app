package com.crm.certificate.admin.dto;
import java.time.LocalDate; import jakarta.validation.constraints.*; import lombok.*;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AccreditationProfileForm {
  private Long id;
  @NotBlank(message="Accreditation body is required") private String accreditationBody;
  @NotBlank(message="Accreditation number is required") private String accreditationNumber;
  @NotBlank(message="Scope is required") private String scope;
  private LocalDate effectiveDate;
  private LocalDate expiryDate;
  private Boolean active=true;
}

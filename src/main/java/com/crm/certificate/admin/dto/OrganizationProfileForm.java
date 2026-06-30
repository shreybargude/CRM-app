package com.crm.certificate.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationProfileForm {

    private Long id;

    @NotBlank(message = "Laboratory name is required")
    @Size(max = 255, message = "Laboratory name must be 255 characters or fewer")
    private String laboratoryName;

    @NotBlank(message = "Address line 1 is required")
    @Size(max = 255, message = "Address line 1 must be 255 characters or fewer")
    private String addressLine1;

    @Size(max = 255, message = "Address line 2 must be 255 characters or fewer")
    private String addressLine2;

    @NotBlank(message = "City is required")
    @Size(max = 100, message = "City must be 100 characters or fewer")
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100, message = "State must be 100 characters or fewer")
    private String state;

    @NotBlank(message = "Postal code is required")
    @Size(max = 20, message = "Postal code must be 20 characters or fewer")
    private String postalCode;

    @NotBlank(message = "Country is required")
    @Size(max = 100, message = "Country must be 100 characters or fewer")
    private String country;

    @NotBlank(message = "Phone number is required")
    @Size(max = 50, message = "Phone number must be 50 characters or fewer")
    private String phone;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must be 255 characters or fewer")
    private String email;

    @NotBlank(message = "Website is required")
    @Size(max = 255, message = "Website must be 255 characters or fewer")
    private String website;

    @Size(max = 500, message = "Accreditation summary must be 500 characters or fewer")
    private String accreditationSummary;

    private Boolean active = true;
}

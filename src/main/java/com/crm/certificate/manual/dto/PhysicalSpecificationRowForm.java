package com.crm.certificate.manual.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class PhysicalSpecificationRowForm {

    private String parameter;
    private String astmRequirement;
    private String isoIsRequirement;
    private String actualObservedValue;
    private Integer sequence;

    @Builder.Default
    private Boolean visible = Boolean.TRUE;
}

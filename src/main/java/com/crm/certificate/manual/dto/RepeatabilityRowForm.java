package com.crm.certificate.manual.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class RepeatabilityRowForm {

    private String location;
    private String reading;
    private Integer sequence;

    @Builder.Default
    private Boolean visible = Boolean.TRUE;
}

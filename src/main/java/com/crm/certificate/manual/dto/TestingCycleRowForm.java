package com.crm.certificate.manual.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class TestingCycleRowForm {

    private String testCycle;
    private String tolerance;
    private Integer sequence;

    @Builder.Default
    private Boolean visible = Boolean.TRUE;
}

package com.crm.certificate.reportcontent.dto;

import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportContentSearchForm {

    private String query;
    private String contentCode;
    private String contentName;
    private Long certificateTypeId;
    private Long reportSectionId;
    private ReportContentStatus status;
    private Integer versionNumber;
    private ReportContentScope contentScope;
}

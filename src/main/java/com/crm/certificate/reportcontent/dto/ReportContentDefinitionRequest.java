package com.crm.certificate.reportcontent.dto;

import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;

public record ReportContentDefinitionRequest(
    String contentCode,
    String contentName,
    ReportContentScope contentScope,
    Long certificateTypeId,
    Long reportSectionId,
    SectionRequirement sectionRequirement,
    ReportRenderType renderType,
    Boolean visible,
    Integer displayOrder,
    Boolean active
) {
}

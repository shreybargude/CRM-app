package com.crm.certificate.reportcontent.dto;

import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import java.time.LocalDate;

public record ReportContentVersionRequest(
    String title,
    String summary,
    String richTextContent,
    ReportContentFormat contentFormat,
    LocalDate effectiveFrom,
    LocalDate effectiveTo
) {
}

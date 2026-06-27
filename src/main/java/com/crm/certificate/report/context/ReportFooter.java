package com.crm.certificate.report.context;

import java.time.LocalDateTime;

public record ReportFooter(
    LocalDateTime generatedAt,
    String watermarkText,
    String pageLabel
) {
}

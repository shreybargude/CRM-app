package com.crm.certificate.manual.model;

import java.util.List;

public record ManualCertificateReviewResult(
    boolean complete,
    List<String> missingSections,
    List<ManualValidationMessage> messages,
    String summary
) {
}

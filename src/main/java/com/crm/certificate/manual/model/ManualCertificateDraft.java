package com.crm.certificate.manual.model;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import java.time.LocalDateTime;

public record ManualCertificateDraft(
    String draftId,
    ManualCertificateForm form,
    String createdBy,
    String updatedBy,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}

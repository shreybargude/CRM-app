package com.crm.certificate.manual.service;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificateReviewResult;

public interface ManualCertificateValidationService {

    ManualCertificateReviewResult validateForReview(ManualCertificateForm form);
}

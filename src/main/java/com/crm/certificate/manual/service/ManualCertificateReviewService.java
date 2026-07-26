package com.crm.certificate.manual.service;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificateReviewModel;

public interface ManualCertificateReviewService {

    ManualCertificateForm createDefaultForm();

    ManualCertificateReviewModel review(ManualCertificateForm form, String actor);
}

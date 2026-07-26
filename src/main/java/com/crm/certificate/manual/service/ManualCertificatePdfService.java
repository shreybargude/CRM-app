package com.crm.certificate.manual.service;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificatePdfArtifact;

public interface ManualCertificatePdfService {

    ManualCertificatePdfArtifact preview(ManualCertificateForm form, String actor);

    ManualCertificatePdfArtifact generate(ManualCertificateForm form, String actor);
}

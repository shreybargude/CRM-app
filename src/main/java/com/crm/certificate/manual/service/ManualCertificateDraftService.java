package com.crm.certificate.manual.service;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificateDraft;
import java.util.List;
import java.util.Optional;

public interface ManualCertificateDraftService {

    ManualCertificateDraft saveDraft(ManualCertificateForm form, String actor);

    Optional<ManualCertificateDraft> findDraft(String draftId);

    List<ManualCertificateDraft> listDrafts();

    ManualCertificateDraft updateDraft(String draftId, ManualCertificateForm form, String actor);

    void deleteDraft(String draftId, String actor);
}

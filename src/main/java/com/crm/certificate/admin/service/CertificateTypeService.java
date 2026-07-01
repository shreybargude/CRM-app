package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.CertificateTypeForm;
import com.crm.certificate.admin.dto.CertificateTypeSearchRequest;
import com.crm.certificate.admin.dto.CertificateTypeView;
import org.springframework.data.domain.Page;

public interface CertificateTypeService {
    Page<CertificateTypeView> searchCertificateTypes(CertificateTypeSearchRequest request);
    CertificateTypeView getCertificateType(Long id);
    CertificateTypeView saveCertificateType(CertificateTypeForm form, String actor);
    CertificateTypeView activateCertificateType(Long id, String actor);
    CertificateTypeView deactivateCertificateType(Long id, String actor);
}

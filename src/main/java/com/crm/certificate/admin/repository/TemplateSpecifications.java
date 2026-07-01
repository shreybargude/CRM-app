package com.crm.certificate.admin.repository;

import com.crm.certificate.entity.CertificateTemplate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class TemplateSpecifications {
    private TemplateSpecifications() {}

    public static Specification<CertificateTemplate> byCodeOrName(String code, String name) {
        Specification<CertificateTemplate> spec = Specification.where(null);
        if (StringUtils.hasText(code)) {
            spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("templateCode")), "%" + code.trim().toLowerCase() + "%"));
        }
        if (StringUtils.hasText(name)) {
            spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("templateName")), "%" + name.trim().toLowerCase() + "%"));
        }
        return spec;
    }
}

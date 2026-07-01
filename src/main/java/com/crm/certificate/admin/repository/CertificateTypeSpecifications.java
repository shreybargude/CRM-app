package com.crm.certificate.admin.repository;

import com.crm.certificate.admin.dto.CertificateTypeSearchRequest;
import com.crm.certificate.admin.entity.CertificateTypeEntity;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class CertificateTypeSpecifications {

    private CertificateTypeSpecifications() {
    }

    public static Specification<CertificateTypeEntity> bySearchRequest(CertificateTypeSearchRequest request) {
        CertificateTypeSearchRequest criteria = request == null ? new CertificateTypeSearchRequest() : request;
        Specification<CertificateTypeEntity> specification = Specification.where(null);
        specification = specification.and(typeCodeContains(criteria.getTypeCode()));
        specification = specification.and(typeNameContains(criteria.getTypeName()));
        return specification;
    }

    private static Specification<CertificateTypeEntity> typeCodeContains(String value) {
        return (root, query, cb) -> containsIgnoreCase(cb, root.get("typeCode"), value);
    }

    private static Specification<CertificateTypeEntity> typeNameContains(String value) {
        return (root, query, cb) -> containsIgnoreCase(cb, root.get("typeName"), value);
    }

    private static jakarta.persistence.criteria.Predicate containsIgnoreCase(
        jakarta.persistence.criteria.CriteriaBuilder cb,
        jakarta.persistence.criteria.Path<String> path,
        String value
    ) {
        if (!StringUtils.hasText(value)) {
            return cb.conjunction();
        }
        return cb.like(cb.lower(path), "%" + value.trim().toLowerCase(Locale.ROOT) + "%");
    }
}

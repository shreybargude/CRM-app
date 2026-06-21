package com.example.demo.certificate.repository;

import com.example.demo.certificate.dto.CertificateSearchRequest;
import com.example.demo.certificate.entity.Certificate;
import com.example.demo.certificate.entity.CertificateStatus;
import jakarta.persistence.criteria.JoinType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class CertificateSpecifications {

    private CertificateSpecifications() {
    }

    public static Specification<Certificate> bySearchRequest(CertificateSearchRequest request) {
        CertificateSearchRequest criteria = request == null ? new CertificateSearchRequest() : request;
        Specification<Certificate> specification = Specification.where(null);

        specification = specification.and(certificateNumberContains(criteria.getCertificateNumber()));
        specification = specification.and(serialNumberContains(criteria.getSerialNumber()));
        specification = specification.and(issueDateFilter(criteria));
        specification = specification.and(assignedValueFilter(criteria));
        specification = specification.and(statusFilter(criteria.getStatus()));
        specification = specification.and(authorizedSignatoryFilter(criteria));
        specification = specification.and(templateFilter(criteria));
        specification = specification.and(activeFilter(criteria.getIsActive()));
        return specification;
    }

    private static Specification<Certificate> certificateNumberContains(String certificateNumber) {
        return (root, query, cb) -> containsIgnoreCase(cb, root.get("certificateNumber"), certificateNumber);
    }

    private static Specification<Certificate> serialNumberContains(String serialNumber) {
        return (root, query, cb) -> containsIgnoreCase(cb, root.get("serialNumber"), serialNumber);
    }

    private static Specification<Certificate> issueDateFilter(CertificateSearchRequest request) {
        return (root, query, cb) -> {
            if (request.getIssueDate() != null) {
                return cb.equal(root.get("issueDate"), request.getIssueDate());
            }
            LocalDate from = request.getIssueDateFrom();
            LocalDate to = request.getIssueDateTo();
            if (from != null && to != null) {
                return cb.between(root.get("issueDate"), from, to);
            }
            if (from != null) {
                return cb.greaterThanOrEqualTo(root.get("issueDate"), from);
            }
            if (to != null) {
                return cb.lessThanOrEqualTo(root.get("issueDate"), to);
            }
            return cb.conjunction();
        };
    }

    private static Specification<Certificate> assignedValueFilter(CertificateSearchRequest request) {
        return (root, query, cb) -> {
            if (request.getAssignedValue() != null) {
                return cb.equal(root.get("assignedValue"), request.getAssignedValue());
            }
            BigDecimal min = request.getAssignedValueMin();
            BigDecimal max = request.getAssignedValueMax();
            if (min != null && max != null) {
                return cb.between(root.get("assignedValue"), min, max);
            }
            if (min != null) {
                return cb.greaterThanOrEqualTo(root.get("assignedValue"), min);
            }
            if (max != null) {
                return cb.lessThanOrEqualTo(root.get("assignedValue"), max);
            }
            return cb.conjunction();
        };
    }

    private static Specification<Certificate> statusFilter(String status) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(status)) {
                return cb.conjunction();
            }
            CertificateStatus resolved = CertificateStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
            return cb.equal(root.get("status"), resolved);
        };
    }

    private static Specification<Certificate> authorizedSignatoryFilter(CertificateSearchRequest request) {
        String signatory = StringUtils.hasText(request.getAuthorizedSignatoryName())
            ? request.getAuthorizedSignatoryName()
            : request.getAuthorizedSignatory();
        return (root, query, cb) -> containsIgnoreCase(cb, root.get("authorizedSignatoryName"), signatory);
    }

    private static Specification<Certificate> templateFilter(CertificateSearchRequest request) {
        return (root, query, cb) -> {
            if (request.getTemplateId() != null) {
                return cb.equal(root.join("certificateTemplate", JoinType.LEFT).get("id"), request.getTemplateId());
            }
            if (StringUtils.hasText(request.getTemplateCode())) {
                return containsIgnoreCase(cb, root.join("certificateTemplate", JoinType.LEFT).get("templateCode"), request.getTemplateCode());
            }
            return cb.conjunction();
        };
    }

    private static Specification<Certificate> activeFilter(Boolean isActive) {
        return (root, query, cb) -> {
            if (isActive == null) {
                return cb.conjunction();
            }
            return cb.equal(root.get("isActive"), isActive);
        };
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

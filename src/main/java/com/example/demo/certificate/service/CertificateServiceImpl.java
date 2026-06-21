package com.example.demo.certificate.service;

import com.example.demo.certificate.dto.CertificateCreateRequest;
import com.example.demo.certificate.dto.CertificateFileResponse;
import com.example.demo.certificate.dto.CertificateResponse;
import com.example.demo.certificate.dto.CertificateSearchRequest;
import com.example.demo.certificate.dto.CertificateUpdateRequest;
import com.example.demo.certificate.dto.RepeatabilityMeasurementRequest;
import com.example.demo.certificate.dto.RepeatabilityMeasurementResponse;
import com.example.demo.certificate.entity.Certificate;
import com.example.demo.certificate.entity.CertificateFile;
import com.example.demo.certificate.entity.CertificateStatus;
import com.example.demo.certificate.entity.CertificateTemplate;
import com.example.demo.certificate.entity.RepeatabilityMeasurement;
import com.example.demo.certificate.exception.CertificateNotFoundException;
import com.example.demo.certificate.exception.DuplicateCertificateException;
import com.example.demo.certificate.exception.InvalidCertificateException;
import com.example.demo.certificate.exception.TemplateNotFoundException;
import com.example.demo.certificate.repository.CertificateRepository;
import com.example.demo.certificate.repository.CertificateTemplateRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class CertificateServiceImpl implements CertificateService {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private final CertificateRepository certificateRepository;
    private final CertificateTemplateRepository certificateTemplateRepository;
    private final AuditService auditService;

    public CertificateServiceImpl(
        CertificateRepository certificateRepository,
        CertificateTemplateRepository certificateTemplateRepository,
        AuditService auditService
    ) {
        this.certificateRepository = certificateRepository;
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.auditService = auditService;
    }

    @Override
    public CertificateResponse createCertificate(CertificateCreateRequest request) {
        validateCreateRequest(request);

        if (certificateRepository.findByCertificateNumber(request.getCertificateNumber()).isPresent()) {
            throw new DuplicateCertificateException("certificate number", request.getCertificateNumber());
        }
        if (certificateRepository.findBySerialNumber(request.getSerialNumber()).isPresent()) {
            throw new DuplicateCertificateException("serial number", request.getSerialNumber());
        }

        CertificateTemplate template = resolveTemplate(request.getTemplateId());
        Certificate certificate = Certificate.builder()
            .certificateNumber(request.getCertificateNumber())
            .serialNumber(request.getSerialNumber())
            .issueDate(request.getIssueDate())
            .assignedValue(request.getAssignedValue())
            .uncertainty(request.getUncertainty())
            .diameter(request.getDiameter())
            .thickness(request.getThickness())
            .authorizedSignatoryName(request.getAuthorizedSignatoryName())
            .authorizedSignatoryTitle(request.getAuthorizedSignatoryTitle())
            .authorizedSignatorySignaturePath(request.getAuthorizedSignatorySignaturePath())
            .certificateTemplate(template)
            .status(CertificateStatus.DRAFT)
            .isActive(Boolean.TRUE.equals(request.getIsActive()))
            .build();

        if (request.getMeasurements() != null) {
            for (RepeatabilityMeasurementRequest measurementRequest : request.getMeasurements()) {
                certificate.addMeasurement(toMeasurementEntity(measurementRequest));
            }
        }

        Certificate saved = certificateRepository.save(certificate);
        auditService.logAuditEvent(
            saved.getId(),
            "CREATE",
            AuditServiceImpl.SYSTEM_ACTOR,
            "Created certificate " + saved.getCertificateNumber()
        );
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CertificateResponse> getCertificateById(Long id) {
        return certificateRepository.findById(id).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CertificateResponse> getCertificateByCertificateNumber(String certificateNumber) {
        return certificateRepository.findByCertificateNumber(certificateNumber).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CertificateResponse> getCertificateBySerialNumber(String serialNumber) {
        return certificateRepository.findBySerialNumber(serialNumber).map(this::toResponse);
    }

    @Override
    public CertificateResponse updateCertificate(Long id, CertificateUpdateRequest request) {
        if (request == null) {
            throw new InvalidCertificateException("Update request is required");
        }

        Certificate certificate = certificateRepository.findById(id)
            .orElseThrow(() -> new CertificateNotFoundException(id));

        validateUpdateRequest(request);

        if (request.getIssueDate() != null) {
            certificate.setIssueDate(request.getIssueDate());
        }
        if (request.getAssignedValue() != null) {
            certificate.setAssignedValue(request.getAssignedValue());
        }
        if (request.getUncertainty() != null) {
            certificate.setUncertainty(request.getUncertainty());
        }
        if (request.getDiameter() != null) {
            certificate.setDiameter(request.getDiameter());
        }
        if (request.getThickness() != null) {
            certificate.setThickness(request.getThickness());
        }
        if (StringUtils.hasText(request.getAuthorizedSignatoryName())) {
            certificate.setAuthorizedSignatoryName(request.getAuthorizedSignatoryName());
        }
        if (request.getAuthorizedSignatoryTitle() != null) {
            certificate.setAuthorizedSignatoryTitle(request.getAuthorizedSignatoryTitle());
        }
        if (request.getAuthorizedSignatorySignaturePath() != null) {
            certificate.setAuthorizedSignatorySignaturePath(request.getAuthorizedSignatorySignaturePath());
        }
        if (request.getStatus() != null) {
            CertificateStatus resolvedStatus = resolveStatus(request.getStatus());
            certificate.setStatus(resolvedStatus);
            if (resolvedStatus == CertificateStatus.ARCHIVED) {
                certificate.setIsActive(Boolean.FALSE);
            }
        }
        if (request.getIsActive() != null) {
            certificate.setIsActive(request.getIsActive());
        }
        if (request.getMeasurements() != null) {
            if (Boolean.TRUE.equals(request.getReplaceMeasurements())) {
                certificate.getRepeatabilityMeasurements().clear();
            }
            for (RepeatabilityMeasurementRequest measurementRequest : request.getMeasurements()) {
                certificate.addMeasurement(toMeasurementEntity(measurementRequest));
            }
        }

        Certificate saved = certificateRepository.save(certificate);
        auditService.logAuditEvent(
            saved.getId(),
            "UPDATE",
            AuditServiceImpl.SYSTEM_ACTOR,
            "Updated certificate " + saved.getCertificateNumber()
        );
        return toResponse(saved);
    }

    @Override
    public void deleteCertificate(Long id) {
        archiveInternal(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateResponse> listCertificates(int page, int pageSize) {
        int safePage = Math.max(page, 0);
        int safePageSize = pageSize > 0 ? pageSize : DEFAULT_PAGE_SIZE;

        return certificateRepository.findAll(
                PageRequest.of(
                    safePage,
                    safePageSize,
                    Sort.by(Sort.Order.desc("issueDate"), Sort.Order.asc("certificateNumber"))
                )
            )
            .getContent()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateResponse> searchCertificates(CertificateSearchRequest searchRequest) {
        CertificateSearchRequest request = searchRequest == null ? new CertificateSearchRequest() : searchRequest;
        List<Certificate> filtered = certificateRepository.searchCertificates(
                normalize(request.getCertificateNumber()),
                normalize(request.getSerialNumber()),
                resolveStatusFilter(request.getStatus()),
                request.getIssueDateFrom(),
                request.getIssueDateTo(),
                normalize(request.getAuthorizedSignatory())
            ).stream()
            .filter(certificate -> matchesSearchCriteria(certificate, request))
            .sorted(buildComparator(request))
            .collect(Collectors.toList());

        int page = request.getPage() == null || request.getPage() < 0 ? 0 : request.getPage();
        int pageSize = request.getPageSize() == null || request.getPageSize() < 1
            ? DEFAULT_PAGE_SIZE
            : request.getPageSize();
        int fromIndex = Math.min(page * pageSize, filtered.size());
        int toIndex = Math.min(fromIndex + pageSize, filtered.size());
        return filtered.subList(fromIndex, toIndex).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateResponse> getCertificatesByStatus(CertificateStatus status) {
        return certificateRepository.findByStatus(status).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    public CertificateResponse revokeCertificate(Long id) {
        return archiveInternal(id);
    }

    @Override
    public CertificateResponse archiveCertificate(Long id) {
        return archiveInternal(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Certificate> getCertificateEntity(Long id) {
        return certificateRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveCertificates() {
        return certificateRepository.findByIsActiveTrueAndStatusNot(CertificateStatus.ARCHIVED).size();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(CertificateStatus status) {
        return certificateRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verifyCertificate(String certificateNumber) {
        return certificateRepository.findByCertificateNumber(certificateNumber)
            .map(certificate -> Boolean.TRUE.equals(certificate.getIsActive())
                && certificate.getStatus() != CertificateStatus.DRAFT
                && certificate.getStatus() != CertificateStatus.ARCHIVED)
            .orElse(false);
    }

    private CertificateResponse archiveInternal(Long id) {
        Certificate certificate = certificateRepository.findById(id)
            .orElseThrow(() -> new CertificateNotFoundException(id));
        certificate.setStatus(CertificateStatus.ARCHIVED);
        certificate.setIsActive(Boolean.FALSE);
        Certificate saved = certificateRepository.save(certificate);
        auditService.logAuditEvent(
            saved.getId(),
            "ARCHIVE",
            AuditServiceImpl.SYSTEM_ACTOR,
            "Archived certificate " + saved.getCertificateNumber()
        );
        return toResponse(saved);
    }

    private CertificateTemplate resolveTemplate(Long templateId) {
        return certificateTemplateRepository.findById(templateId)
            .orElseThrow(() -> new TemplateNotFoundException(templateId));
    }

    private void validateCreateRequest(CertificateCreateRequest request) {
        if (request == null) {
            throw new InvalidCertificateException("Certificate request is required");
        }

        List<String> violations = new ArrayList<>();
        if (!StringUtils.hasText(request.getCertificateNumber())) {
            violations.add("certificateNumber: Certificate number is required");
        }
        if (!StringUtils.hasText(request.getSerialNumber())) {
            violations.add("serialNumber: Serial number is required");
        }
        if (request.getIssueDate() == null) {
            violations.add("issueDate: Issue date is required");
        }
        if (request.getAssignedValue() == null) {
            violations.add("assignedValue: Assigned value is required");
        }
        if (request.getUncertainty() == null) {
            violations.add("uncertainty: Uncertainty is required");
        }
        if (request.getDiameter() == null) {
            violations.add("diameter: Diameter is required");
        }
        if (request.getThickness() == null) {
            violations.add("thickness: Thickness is required");
        }
        if (!StringUtils.hasText(request.getAuthorizedSignatoryName())) {
            violations.add("authorizedSignatoryName: Authorized signatory name is required");
        }
        if (request.getTemplateId() == null) {
            violations.add("templateId: Template ID is required");
        }

        validateMeasurements(request.getMeasurements(), violations);

        if (!violations.isEmpty()) {
            throw new InvalidCertificateException("Certificate request is invalid", violations);
        }
    }

    private void validateUpdateRequest(CertificateUpdateRequest request) {
        List<String> violations = new ArrayList<>();
        if (request.getIssueDate() != null && request.getIssueDate().isAfter(LocalDate.now().plusDays(1))) {
            violations.add("issueDate: Issue date looks invalid");
        }
        if (request.getAssignedValue() != null && request.getAssignedValue().signum() < 0) {
            violations.add("assignedValue: Assigned value must be non-negative");
        }
        if (request.getUncertainty() != null && request.getUncertainty().signum() < 0) {
            violations.add("uncertainty: Uncertainty must be non-negative");
        }
        if (request.getDiameter() != null && request.getDiameter().signum() < 0) {
            violations.add("diameter: Diameter must be non-negative");
        }
        if (request.getThickness() != null && request.getThickness().signum() < 0) {
            violations.add("thickness: Thickness must be non-negative");
        }
        if (request.getMeasurements() != null) {
            validateMeasurements(request.getMeasurements(), violations);
        }
        if (!violations.isEmpty()) {
            throw new InvalidCertificateException("Certificate update is invalid", violations);
        }
    }

    private void validateMeasurements(List<RepeatabilityMeasurementRequest> measurements, List<String> violations) {
        if (measurements == null) {
            return;
        }
        for (int index = 0; index < measurements.size(); index++) {
            RepeatabilityMeasurementRequest measurement = measurements.get(index);
            String prefix = "measurements[" + index + "]";
            if (measurement == null) {
                violations.add(prefix + ": Measurement entry is required");
                continue;
            }
            if (!StringUtils.hasText(measurement.getLocation())) {
                violations.add(prefix + ".location: Location is required");
            }
            if (measurement.getDiagonalReading() == null) {
                violations.add(prefix + ".diagonalReading: Diagonal reading is required");
            }
            if (measurement.getHardnessValue() == null) {
                violations.add(prefix + ".hardnessValue: Hardness value is required");
            }
        }
    }

    private RepeatabilityMeasurement toMeasurementEntity(RepeatabilityMeasurementRequest request) {
        return RepeatabilityMeasurement.builder()
            .location(request.getLocation())
            .diagonalReading(request.getDiagonalReading())
            .hardnessValue(request.getHardnessValue())
            .build();
    }

    private boolean matchesSearchCriteria(Certificate certificate, CertificateSearchRequest request) {
        if (StringUtils.hasText(request.getCertificateNumber())
            && !containsIgnoreCase(certificate.getCertificateNumber(), request.getCertificateNumber())) {
            return false;
        }
        if (StringUtils.hasText(request.getSerialNumber())
            && !containsIgnoreCase(certificate.getSerialNumber(), request.getSerialNumber())) {
            return false;
        }
        if (request.getIssueDateFrom() != null && certificate.getIssueDate().isBefore(request.getIssueDateFrom())) {
            return false;
        }
        if (request.getIssueDateTo() != null && certificate.getIssueDate().isAfter(request.getIssueDateTo())) {
            return false;
        }
        if (request.getAssignedValueMin() != null
            && certificate.getAssignedValue().compareTo(request.getAssignedValueMin()) < 0) {
            return false;
        }
        if (request.getAssignedValueMax() != null
            && certificate.getAssignedValue().compareTo(request.getAssignedValueMax()) > 0) {
            return false;
        }
        if (StringUtils.hasText(request.getStatus())
            && !certificate.getStatus().name().equalsIgnoreCase(request.getStatus())) {
            return false;
        }
        if (StringUtils.hasText(request.getAuthorizedSignatory())
            && !containsIgnoreCase(certificate.getAuthorizedSignatoryName(), request.getAuthorizedSignatory())) {
            return false;
        }
        if (request.getTemplateId() != null
            && (certificate.getCertificateTemplate() == null
                || !request.getTemplateId().equals(certificate.getCertificateTemplate().getId()))) {
            return false;
        }
        if (StringUtils.hasText(request.getTemplateCode())
            && (certificate.getCertificateTemplate() == null
                || !containsIgnoreCase(certificate.getCertificateTemplate().getTemplateCode(), request.getTemplateCode()))) {
            return false;
        }
        if (request.getIsActive() != null && !request.getIsActive().equals(certificate.getIsActive())) {
            return false;
        }
        return true;
    }

    private Comparator<Certificate> buildComparator(CertificateSearchRequest request) {
        String sortBy = request.getSortBy() == null ? "" : request.getSortBy().trim().toLowerCase(Locale.ROOT);
        boolean ascending = !"desc".equalsIgnoreCase(request.getSortOrder());

        Comparator<Certificate> comparator;
        switch (sortBy) {
            case "certificatenumberasc":
            case "certificatenumberdesc":
            case "certificatenumber":
                comparator = Comparator.comparing(Certificate::getCertificateNumber, String.CASE_INSENSITIVE_ORDER);
                ascending = sortBy.endsWith("asc");
                break;
            case "serialnumberasc":
            case "serialnumberdesc":
                comparator = Comparator.comparing(Certificate::getSerialNumber, String.CASE_INSENSITIVE_ORDER);
                ascending = sortBy.endsWith("asc");
                break;
            case "assignedvalueasc":
            case "assignedvaluedesc":
                comparator = Comparator.comparing(Certificate::getAssignedValue);
                ascending = sortBy.endsWith("asc");
                break;
            case "updatedatasc":
            case "updatedatdesc":
                comparator = Comparator.comparing(Certificate::getUpdatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
                ascending = sortBy.endsWith("asc");
                break;
            case "createdatasc":
            case "createdatdesc":
                comparator = Comparator.comparing(Certificate::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
                ascending = sortBy.endsWith("asc");
                break;
            default:
                comparator = Comparator.comparing(Certificate::getIssueDate)
                    .thenComparing(Certificate::getCertificateNumber, String.CASE_INSENSITIVE_ORDER);
                ascending = false;
        }

        if (!ascending) {
            comparator = comparator.reversed();
        }
        return comparator;
    }

    private boolean containsIgnoreCase(String value, String fragment) {
        return value != null && fragment != null
            && value.toLowerCase(Locale.ROOT).contains(fragment.toLowerCase(Locale.ROOT));
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private CertificateStatus resolveStatusFilter(String statusValue) {
        if (!StringUtils.hasText(statusValue)) {
            return null;
        }
        return resolveStatus(statusValue);
    }

    private CertificateResponse toResponse(Certificate certificate) {
        List<RepeatabilityMeasurementResponse> measurements = certificate.getRepeatabilityMeasurements().stream()
            .map(this::toMeasurementResponse)
            .toList();

        List<CertificateFileResponse> files = certificate.getCertificateFiles().stream()
            .sorted(Comparator.comparing(CertificateFile::getFileVersion, Comparator.nullsLast(Comparator.reverseOrder())))
            .map(this::toFileResponse)
            .toList();

        return CertificateResponse.builder()
            .id(certificate.getId())
            .certificateNumber(certificate.getCertificateNumber())
            .serialNumber(certificate.getSerialNumber())
            .issueDate(certificate.getIssueDate())
            .assignedValue(certificate.getAssignedValue())
            .uncertainty(certificate.getUncertainty())
            .diameter(certificate.getDiameter())
            .thickness(certificate.getThickness())
            .authorizedSignatoryName(certificate.getAuthorizedSignatoryName())
            .authorizedSignatoryTitle(certificate.getAuthorizedSignatoryTitle())
            .authorizedSignatorySignaturePath(certificate.getAuthorizedSignatorySignaturePath())
            .certificateStatus(certificate.getStatus() == null ? null : certificate.getStatus().name())
            .templateCode(certificate.getCertificateTemplate() == null ? null : certificate.getCertificateTemplate().getTemplateCode())
            .templateId(certificate.getCertificateTemplate() == null ? null : certificate.getCertificateTemplate().getId())
            .isActive(certificate.getIsActive())
            .createdAt(certificate.getCreatedAt())
            .createdBy(certificate.getCreatedBy())
            .updatedAt(certificate.getUpdatedAt())
            .updatedBy(certificate.getUpdatedBy())
            .measurements(measurements)
            .files(files)
            .build();
    }

    private RepeatabilityMeasurementResponse toMeasurementResponse(RepeatabilityMeasurement measurement) {
        return RepeatabilityMeasurementResponse.builder()
            .id(measurement.getId())
            .location(measurement.getLocation())
            .diagonalReading(measurement.getDiagonalReading())
            .hardnessValue(measurement.getHardnessValue())
            .createdAt(measurement.getCreatedAt())
            .createdBy(measurement.getCreatedBy())
            .build();
    }

    private CertificateFileResponse toFileResponse(CertificateFile file) {
        return CertificateFileResponse.builder()
            .id(file.getId())
            .fileName(file.getFileName())
            .contentType(file.getContentType())
            .fileSize(file.getFileSize())
            .filePath(file.getFilePath())
            .fileVersion(file.getFileVersion())
            .generatedAt(file.getGeneratedAt())
            .certificateId(file.getCertificate() == null ? null : file.getCertificate().getId())
            .certificateNumber(file.getCertificate() == null ? null : file.getCertificate().getCertificateNumber())
            .createdAt(file.getCreatedAt())
            .createdBy(file.getCreatedBy())
            .downloadUrl(buildFileUrl(file, "download"))
            .previewUrl(buildFileUrl(file, "preview"))
            .printUrl(buildFileUrl(file, "print"))
            .build();
    }

    private String buildFileUrl(CertificateFile file, String mode) {
        if (file.getCertificate() == null || file.getCertificate().getId() == null || file.getFileVersion() == null) {
            return null;
        }
        return "/certificates/" + file.getCertificate().getId() + "/files/" + file.getFileVersion() + "/" + mode;
    }

    private CertificateStatus resolveStatus(String statusValue) {
        try {
            return CertificateStatus.valueOf(statusValue.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidCertificateException("Invalid certificate status: " + statusValue);
        }
    }
}

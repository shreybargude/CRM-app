package com.crm.certificate.reportcontent.service;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.exception.ReportContentConflictException;
import com.crm.certificate.reportcontent.exception.ReportContentNotFoundException;
import com.crm.certificate.reportcontent.exception.ReportContentValidationException;
import com.crm.certificate.reportcontent.repository.ReportContentDefinitionRepository;
import com.crm.certificate.reportcontent.repository.ReportContentVersionRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional(readOnly = true)
public class ReportContentResolutionServiceImpl implements ReportContentResolutionService {

    private final ReportContentDefinitionRepository definitionRepository;
    private final ReportContentVersionRepository versionRepository;
    private final CertificateTypeRepository certificateTypeRepository;
    private final ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    public ReportContentResolutionServiceImpl(
        ReportContentDefinitionRepository definitionRepository,
        ReportContentVersionRepository versionRepository,
        CertificateTypeRepository certificateTypeRepository,
        ReportSectionDefinitionRepository reportSectionDefinitionRepository
    ) {
        this.definitionRepository = definitionRepository;
        this.versionRepository = versionRepository;
        this.certificateTypeRepository = certificateTypeRepository;
        this.reportSectionDefinitionRepository = reportSectionDefinitionRepository;
    }

    @Override
    public List<ReportContentVersionEntity> resolveContent(String certificateTypeCode, String sectionCode, LocalDate generationDate) {
        String normalizedCertificateTypeCode = validateCode(certificateTypeCode, "Certificate type code is required.");
        String normalizedSectionCode = validateCode(sectionCode, "Report section code is required.");
        validateGenerationDate(generationDate);
        CertificateTypeEntity certificateType = resolveCertificateType(normalizedCertificateTypeCode);
        ReportSectionDefinitionEntity reportSection = resolveReportSection(normalizedSectionCode);

        List<ReportContentDefinitionEntity> specificDefinitions = sortedDefinitions(
            definitionRepository.findByContentScopeAndCertificateType_IdAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
                ReportContentScope.CERTIFICATE_TYPE,
                certificateType.getId(),
                reportSection.getId()
            )
        );
        List<ReportContentVersionEntity> resolvedSpecific = resolveDefinitions(specificDefinitions, generationDate);
        if (!resolvedSpecific.isEmpty()) {
            return List.copyOf(resolvedSpecific);
        }

        List<ReportContentDefinitionEntity> globalDefinitions = sortedDefinitions(
            definitionRepository.findByContentScopeAndReportSection_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(
                ReportContentScope.GLOBAL,
                reportSection.getId()
            )
        );
        return List.copyOf(resolveDefinitions(globalDefinitions, generationDate));
    }

    @Override
    public List<ReportContentVersionEntity> resolveActiveContent(String certificateTypeCode, String sectionCode) {
        return resolveContent(certificateTypeCode, sectionCode, LocalDate.now());
    }

    @Override
    public Optional<ReportContentVersionEntity> resolvePreviewContent(Long definitionId, Integer versionNumber) {
        if (definitionId == null || definitionId < 1) {
            throw new ReportContentValidationException("Definition id is required.");
        }
        if (versionNumber == null || versionNumber < 1) {
            throw new ReportContentValidationException("Version number is required.");
        }
        return versionRepository.findByReportContentDefinition_IdAndVersionNumber(definitionId, versionNumber);
    }

    private List<ReportContentVersionEntity> resolveDefinitions(List<ReportContentDefinitionEntity> definitions, LocalDate generationDate) {
        List<ReportContentVersionEntity> resolved = new ArrayList<>();
        for (ReportContentDefinitionEntity definition : definitions) {
            List<ReportContentVersionEntity> candidates = versionRepository.findActiveVersionsByDefinitionAndGenerationDate(
                definition.getId(),
                generationDate
            );
            if (candidates.size() > 1) {
                throw new ReportContentConflictException(
                    "Overlapping ACTIVE effective periods for definition " + definition.getContentCode() + " are not allowed."
                );
            }
            if (candidates.size() == 1) {
                resolved.add(candidates.get(0));
            }
        }
        return resolved;
    }

    private List<ReportContentDefinitionEntity> sortedDefinitions(List<ReportContentDefinitionEntity> definitions) {
        return definitions.stream()
            .sorted(
                Comparator.comparing(
                        ReportContentDefinitionEntity::getDisplayOrder,
                        Comparator.nullsLast(Integer::compareTo)
                    )
                    .thenComparing(
                        ReportContentDefinitionEntity::getId,
                        Comparator.nullsLast(Long::compareTo)
                    )
            )
            .toList();
    }

    private CertificateTypeEntity resolveCertificateType(String certificateTypeCode) {
        return certificateTypeRepository.findByTypeCodeIgnoreCase(certificateTypeCode)
            .orElseThrow(() -> new ReportContentNotFoundException("Certificate type not found: " + certificateTypeCode));
    }

    private ReportSectionDefinitionEntity resolveReportSection(String sectionCode) {
        return reportSectionDefinitionRepository.findBySectionCodeIgnoreCase(sectionCode)
            .orElseThrow(() -> new ReportContentNotFoundException("Report section not found: " + sectionCode));
    }

    private String validateCode(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new ReportContentValidationException(message);
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private void validateGenerationDate(LocalDate generationDate) {
        if (generationDate == null) {
            throw new ReportContentValidationException("Generation date is required.");
        }
    }
}

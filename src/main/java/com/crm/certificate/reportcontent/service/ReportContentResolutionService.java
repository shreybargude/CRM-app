package com.crm.certificate.reportcontent.service;

import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReportContentResolutionService {

    List<ReportContentVersionEntity> resolveContent(String certificateTypeCode, String sectionCode, LocalDate generationDate);

    List<ReportContentVersionEntity> resolveActiveContent(String certificateTypeCode, String sectionCode);

    Optional<ReportContentVersionEntity> resolvePreviewContent(Long definitionId, Integer versionNumber);
}

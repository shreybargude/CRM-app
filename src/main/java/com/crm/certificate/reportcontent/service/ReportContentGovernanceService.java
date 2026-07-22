package com.crm.certificate.reportcontent.service;

import com.crm.certificate.reportcontent.dto.ReportContentBlockRequest;
import com.crm.certificate.reportcontent.dto.ReportContentDefinitionRequest;
import com.crm.certificate.reportcontent.dto.ReportContentVersionRequest;
import com.crm.certificate.reportcontent.entity.ReportContentBlockEntity;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import java.time.LocalDate;
import java.util.List;

public interface ReportContentGovernanceService {

    ReportContentDefinitionEntity createDefinition(ReportContentDefinitionRequest request, String actor);

    ReportContentDefinitionEntity updateDefinition(Long definitionId, ReportContentDefinitionRequest request, String actor);

    ReportContentDefinitionEntity reorderDefinition(Long definitionId, Integer displayOrder, String actor);

    ReportContentVersionEntity createInitialVersion(
        Long definitionId,
        ReportContentVersionRequest request,
        List<ReportContentBlockRequest> blocks,
        String actor
    );

    ReportContentVersionEntity createVersion(
        Long definitionId,
        ReportContentVersionRequest request,
        List<ReportContentBlockRequest> blocks,
        String actor
    );

    ReportContentVersionEntity updateVersion(
        Long versionId,
        ReportContentVersionRequest request,
        List<ReportContentBlockRequest> blocks,
        String actor
    );

    List<ReportContentBlockEntity> replaceBlocks(Long versionId, List<ReportContentBlockRequest> blocks, String actor);

    ReportContentVersionEntity submitForReview(Long versionId, String actor);

    ReportContentVersionEntity approveVersion(Long versionId, String actor);

    ReportContentVersionEntity activateVersion(Long versionId, LocalDate effectiveFrom, LocalDate effectiveTo, String actor);

    ReportContentVersionEntity supersedeVersion(Long versionId, String actor);

    ReportContentVersionEntity archiveVersion(Long versionId, String actor);

    ReportContentDefinitionEntity getDefinition(Long id);

    ReportContentVersionEntity getVersion(Long id);

    List<ReportContentVersionEntity> listVersions(Long definitionId);

    ReportContentVersionEntity transitionVersionStatus(Long versionId, ReportContentStatus targetStatus, String actor);
}

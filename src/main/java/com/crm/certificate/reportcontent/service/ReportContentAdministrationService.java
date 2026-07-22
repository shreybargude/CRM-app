package com.crm.certificate.reportcontent.service;

import com.crm.certificate.reportcontent.dto.ReportContentForm;
import com.crm.certificate.reportcontent.dto.ReportContentSearchForm;
import com.crm.certificate.reportcontent.model.ReportContentHistoryView;
import com.crm.certificate.reportcontent.model.ReportContentListItem;
import com.crm.certificate.reportcontent.model.ReportContentPreviewView;
import com.crm.certificate.reportcontent.model.ReportContentView;
import java.util.List;

public interface ReportContentAdministrationService {

    List<ReportContentListItem> searchContent(ReportContentSearchForm searchForm);

    ReportContentForm prepareCreateForm();

    ReportContentForm prepareEditForm(Long definitionId, Integer versionNumber);

    ReportContentView getContentView(Long definitionId, Integer versionNumber);

    ReportContentHistoryView getHistory(Long definitionId);

    ReportContentPreviewView preview(Long definitionId, Integer versionNumber);

    ReportContentView create(ReportContentForm form, String actor);

    ReportContentView update(Long definitionId, ReportContentForm form, String actor);

    ReportContentView activate(Long definitionId, Integer versionNumber, String actor);

    ReportContentView deactivate(Long definitionId, Integer versionNumber, String actor);

    ReportContentView reorder(Long definitionId, Integer displayOrder, String actor);
}

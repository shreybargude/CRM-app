package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.TemplateForm;
import com.crm.certificate.admin.dto.TemplateHistoryView;
import com.crm.certificate.admin.dto.TemplateView;
import org.springframework.data.domain.Page;
import java.util.List;

public interface TemplateService {
    Page<TemplateView> searchTemplates(String code, String name, int page, int size, String sortBy, String sortOrder);
    TemplateView getTemplate(Long id);
    TemplateView saveTemplate(TemplateForm form, String actor);
    TemplateView uploadTemplate(Long id, TemplateForm form, String actor);
    TemplateView activate(Long id, String actor);
    TemplateView deactivate(Long id, String actor);
    TemplateView preview(Long id, String actor);
    List<TemplateHistoryView> getTemplateHistory(Long templateId);
    TemplateHistoryView getTemplateHistoryEntry(Long historyId);
}

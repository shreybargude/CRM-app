package com.crm.certificate.admin.service;
import com.crm.certificate.admin.dto.*; import org.springframework.data.domain.Page;
public interface ReportSectionDefinitionService { Page<ReportSectionForm> search(int page,int size); ReportSectionForm get(Long id); ReportSectionForm save(ReportSectionForm f,String actor); ReportSectionForm activate(Long id,String actor); ReportSectionForm deactivate(Long id,String actor); ReportSectionForm reorder(Long id,Integer order,String actor); }

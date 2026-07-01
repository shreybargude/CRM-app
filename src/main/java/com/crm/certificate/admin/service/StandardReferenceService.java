package com.crm.certificate.admin.service;
import com.crm.certificate.admin.dto.*; import org.springframework.data.domain.Page;
public interface StandardReferenceService {
Page<StandardReferenceForm> search(String code,String title,int page,int size,String sortBy,String sortOrder);
StandardReferenceForm get(Long id);
StandardReferenceForm save(StandardReferenceForm form,String actor);
StandardReferenceForm activate(Long id,String actor);
StandardReferenceForm deactivate(Long id,String actor);
}

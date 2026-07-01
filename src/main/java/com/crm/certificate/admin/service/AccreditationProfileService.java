package com.crm.certificate.admin.service;
import com.crm.certificate.admin.dto.*; import org.springframework.data.domain.Page;
public interface AccreditationProfileService {
Page<AccreditationProfileForm> search(String body,String number,int page,int size);
AccreditationProfileForm get(Long id);
AccreditationProfileForm save(AccreditationProfileForm form,String actor);
AccreditationProfileForm activate(Long id,String actor);
AccreditationProfileForm deactivate(Long id,String actor);
}

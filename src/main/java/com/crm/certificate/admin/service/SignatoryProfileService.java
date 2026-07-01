package com.crm.certificate.admin.service;
import com.crm.certificate.admin.dto.*; import org.springframework.data.domain.Page;
public interface SignatoryProfileService {
Page<SignatoryProfileForm> search(String name,int page,int size);
SignatoryProfileForm get(Long id);
SignatoryProfileForm save(SignatoryProfileForm form,String actor);
SignatoryProfileForm activate(Long id,String actor);
SignatoryProfileForm deactivate(Long id,String actor);
SignatoryProfileForm uploadSignature(Long id, SignatoryProfileForm form, String actor);
}

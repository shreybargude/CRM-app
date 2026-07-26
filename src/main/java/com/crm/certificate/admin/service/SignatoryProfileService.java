package com.crm.certificate.admin.service;
import com.crm.certificate.admin.dto.*; import org.springframework.data.domain.Page;
import java.util.Optional;
public interface SignatoryProfileService {
Page<SignatoryProfileForm> search(String name,int page,int size);
SignatoryProfileForm get(Long id);
Optional<SignatoryProfileForm> getActiveProfileView(String name);
SignatoryProfileForm save(SignatoryProfileForm form,String actor);
SignatoryProfileForm activate(Long id,String actor);
SignatoryProfileForm deactivate(Long id,String actor);
SignatoryProfileForm uploadSignature(Long id, SignatoryProfileForm form, String actor);
}

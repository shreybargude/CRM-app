package com.crm.certificate.admin.service;
import com.crm.certificate.admin.dto.*; import org.springframework.data.domain.Page;
public interface WatermarkProfileService { Page<WatermarkProfileForm> search(int page,int size); WatermarkProfileForm get(Long id); WatermarkProfileForm save(WatermarkProfileForm f,String actor); WatermarkProfileForm activate(Long id,String actor); WatermarkProfileForm deactivate(Long id,String actor); WatermarkProfileForm preview(Long id,String actor); }

package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.OrganizationProfileForm;
import com.crm.certificate.admin.dto.OrganizationProfileView;
import com.crm.certificate.report.metadata.OrganizationProfile;
import java.util.Optional;

public interface OrganizationProfileService {

    Optional<OrganizationProfileView> getCurrentProfileView();

    Optional<OrganizationProfileView> getActiveProfileView();

    OrganizationProfileView saveProfile(OrganizationProfileForm form, String actor);

    OrganizationProfileView deactivateProfile(Long id, String actor);

    OrganizationProfile toReportProfile();
}

package com.crm.certificate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.controller.AccreditationController;
import com.crm.certificate.admin.controller.AdminDashboardController;
import com.crm.certificate.admin.controller.BrandingAssetController;
import com.crm.certificate.admin.controller.CertificateTypeController;
import com.crm.certificate.admin.controller.OrganizationProfileController;
import com.crm.certificate.admin.controller.ReportSectionController;
import com.crm.certificate.admin.controller.SignatoryController;
import com.crm.certificate.admin.controller.StandardsController;
import com.crm.certificate.admin.controller.TemplateController;
import com.crm.certificate.admin.controller.WatermarkController;
import com.crm.certificate.admin.dto.AdminDashboardCard;
import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.admin.dto.AdminQuickAction;
import com.crm.certificate.admin.dto.AccreditationProfileForm;
import com.crm.certificate.admin.dto.BrandingAssetView;
import com.crm.certificate.admin.dto.CertificateTypeSearchRequest;
import com.crm.certificate.admin.dto.CertificateTypeView;
import com.crm.certificate.admin.dto.OrganizationProfileView;
import com.crm.certificate.admin.dto.ReportSectionForm;
import com.crm.certificate.admin.dto.SignatoryProfileForm;
import com.crm.certificate.admin.dto.StandardReferenceForm;
import com.crm.certificate.admin.dto.TemplateHistoryView;
import com.crm.certificate.admin.dto.TemplateView;
import com.crm.certificate.admin.dto.WatermarkProfileForm;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.admin.repository.WatermarkProfileRepository;
import com.crm.certificate.admin.service.AccreditationProfileService;
import com.crm.certificate.admin.service.AdminDashboardService;
import com.crm.certificate.admin.service.BrandingAssetService;
import com.crm.certificate.admin.service.CertificateTypeService;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.admin.service.ReportSectionDefinitionService;
import com.crm.certificate.admin.service.SignatoryProfileService;
import com.crm.certificate.admin.service.StandardReferenceService;
import com.crm.certificate.admin.service.TemplateService;
import com.crm.certificate.admin.service.WatermarkProfileService;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.service.AuditService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({
    AdminDashboardController.class,
    OrganizationProfileController.class,
    BrandingAssetController.class,
    CertificateTypeController.class,
    TemplateController.class,
    StandardsController.class,
    SignatoryController.class,
    AccreditationController.class,
    ReportSectionController.class,
    WatermarkController.class
})
@Import(SecurityConfig.class)
class AdminContractVerificationTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private AdminDashboardService adminDashboardService;
    @MockBean private OrganizationProfileService organizationProfileService;
    @MockBean private BrandingAssetService brandingAssetService;
    @MockBean private CertificateTypeService certificateTypeService;
    @MockBean private TemplateService templateService;
    @MockBean private StandardReferenceService standardReferenceService;
    @MockBean private SignatoryProfileService signatoryProfileService;
    @MockBean private AccreditationProfileService accreditationProfileService;
    @MockBean private ReportSectionDefinitionService reportSectionDefinitionService;
    @MockBean private WatermarkProfileService watermarkProfileService;
    @MockBean private AuditService auditService;
    @MockBean private ReportSectionDefinitionRepository reportSectionDefinitionRepository;
    @MockBean private WatermarkProfileRepository watermarkProfileRepository;

    @Test
    @WithMockUser(roles = "ADMIN")
    void requiredAdminEndpointsRenderExpectedViews() throws Exception {
        given(adminDashboardService.getDashboardOverview()).willReturn(sampleDashboard());
        given(organizationProfileService.getCurrentProfileView()).willReturn(Optional.of(sampleOrganization()));
        given(brandingAssetService.findAll()).willReturn(List.of());
        given(certificateTypeService.searchCertificateTypes(any())).willReturn(new PageImpl<>(List.of()));
        given(templateService.searchTemplates(any(), any(), any(Integer.class), any(Integer.class), any(), any())).willReturn(new PageImpl<>(List.of()));
        given(templateService.getTemplate(1L)).willReturn(sampleTemplate());
        given(templateService.getTemplateHistory(1L)).willReturn(List.of(sampleHistory()));
        given(standardReferenceService.search(any(), any(), any(Integer.class), any(Integer.class), any(), any())).willReturn(new PageImpl<>(List.of()));
        given(signatoryProfileService.search(any(), any(Integer.class), any(Integer.class))).willReturn(new PageImpl<>(List.of()));
        given(accreditationProfileService.search(any(), any(), any(Integer.class), any(Integer.class))).willReturn(new PageImpl<>(List.of()));
        given(reportSectionDefinitionService.search(any(), any(), any(Integer.class), any(Integer.class))).willReturn(new PageImpl<>(List.of()));
        given(watermarkProfileService.search(any(Integer.class), any(Integer.class))).willReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/admin"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-dashboard"));
        mockMvc.perform(get("/admin/organization-profile"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-organization-profile"));
        mockMvc.perform(get("/admin/branding-assets"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-branding-assets"));
        mockMvc.perform(get("/admin/certificate-types"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-certificate-types"));
        mockMvc.perform(get("/admin/templates"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-templates"));
        mockMvc.perform(get("/admin/templates/1/history"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-template-history"));
        mockMvc.perform(get("/admin/standards"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-standards"));
        mockMvc.perform(get("/admin/signatories"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-signatories"));
        mockMvc.perform(get("/admin/accreditation"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-accreditation"));
        mockMvc.perform(get("/admin/report-sections"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-sections"));
        mockMvc.perform(get("/admin/watermarks"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-watermarks"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminMutationsRemainCsrfProtected() throws Exception {
        mockMvc.perform(post("/admin/organization-profile").param("laboratoryName", "CRM Laboratory Services"))
            .andExpect(status().isForbidden());
    }

    private AdminDashboardViewModel sampleDashboard() {
        return new AdminDashboardViewModel(
            List.of(new AdminDashboardCard("Configuration completeness", "Complete", "Repository-backed administration health summary", "Ready", "text-bg-success")),
            List.of(sampleAudit()),
            List.of(new AdminQuickAction("Configuration Summary", "Jump to the master-data health overview", "#summary", "btn-outline-primary"))
        );
    }

    private AuditEvent sampleAudit() {
        return AuditEvent.builder().id(1L).action("VIEW").actor("admin").timestamp(LocalDateTime.now()).details("Viewed administration dashboard").build();
    }

    private OrganizationProfileView sampleOrganization() {
        return OrganizationProfileView.builder()
            .id(1L)
            .laboratoryName("CRM Laboratory Services")
            .addressLine1("Division")
            .city("Mumbai")
            .state("MH")
            .postalCode("400001")
            .country("India")
            .phone("123")
            .email("lab@example.com")
            .website("https://example.com")
            .formattedAddress("Division")
            .active(true)
            .build();
    }

    private TemplateHistoryView sampleHistory() {
        return TemplateHistoryView.builder()
            .id(10L)
            .templateId(1L)
            .templateCode("HV1")
            .templateName("HV1")
            .version("1.0")
            .effectiveDate(LocalDate.now())
            .published(true)
            .active(true)
            .previewAvailable(true)
            .snapshotAction("CREATE")
            .createdAt(LocalDateTime.now())
            .createdBy("admin")
            .build();
    }

    private TemplateView sampleTemplate() {
        return TemplateView.builder()
            .id(1L)
            .templateCode("HV1")
            .templateName("HV1 Template")
            .version("1.0")
            .published(true)
            .active(true)
            .previewAvailable(true)
            .createdAt(LocalDateTime.now())
            .createdBy("admin")
            .updatedAt(LocalDateTime.now())
            .updatedBy("admin")
            .inUse(false)
            .build();
    }
}

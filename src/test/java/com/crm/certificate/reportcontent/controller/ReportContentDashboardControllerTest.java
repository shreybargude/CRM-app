package com.crm.certificate.reportcontent.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.crm.certificate.admin.dto.AdminDashboardCard;
import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.admin.dto.AdminQuickAction;
import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.admin.repository.CertificateTypeRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.config.SecurityConfig;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.reportcontent.dto.ReportContentBlockForm;
import com.crm.certificate.reportcontent.dto.ReportContentForm;
import com.crm.certificate.reportcontent.dto.ReportContentSearchForm;
import com.crm.certificate.reportcontent.entity.ReportContentDefinitionEntity;
import com.crm.certificate.reportcontent.entity.ReportContentVersionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportBlock;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import com.crm.certificate.reportcontent.model.ReportContentBlockView;
import com.crm.certificate.reportcontent.model.ReportContentHistoryView;
import com.crm.certificate.reportcontent.model.ReportContentListItem;
import com.crm.certificate.reportcontent.model.ReportContentPreviewView;
import com.crm.certificate.reportcontent.model.ReportContentView;
import com.crm.certificate.reportcontent.model.ReportContentVersionTimelineItem;
import com.crm.certificate.reportcontent.service.ReportContentAdministrationService;
import com.crm.certificate.reportcontent.service.ReportContentDashboardService;
import com.crm.certificate.service.AuditService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReportContentDashboardController.class)
@Import(SecurityConfig.class)
class ReportContentDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportContentDashboardService reportContentDashboardService;

    @MockBean
    private ReportContentAdministrationService reportContentAdministrationService;

    @MockBean
    private CertificateTypeRepository certificateTypeRepository;

    @MockBean
    private ReportSectionDefinitionRepository reportSectionDefinitionRepository;

    @MockBean
    private AuditService auditService;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void dashboardRendersExpectedViewAndModel() throws Exception {
        given(reportContentDashboardService.getDashboardOverview()).willReturn(sampleDashboard());
        given(reportContentAdministrationService.searchContent(any(ReportContentSearchForm.class))).willReturn(List.of(sampleListItem()));
        given(certificateTypeRepository.findAllByOrderByDisplayOrderAscTypeCodeAsc()).willReturn(List.of(sampleCertificateType()));
        given(reportSectionDefinitionRepository.findAll(any(Sort.class))).willReturn(List.of(sampleSection()));

        mockMvc.perform(get("/admin/report-content"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-dashboard"))
            .andExpect(model().attributeExists("dashboard", "contentItems", "search", "certificateTypes", "reportSections"))
            .andExpect(content().string(containsString("Certificate Content")))
            .andExpect(content().string(containsString("Certificate Content Library")))
            .andExpect(content().string(containsString("Recent certificate content activity")))
            .andExpect(content().string(containsString("Quick actions")));

        verify(auditService).logAuditEvent(isNull(), eq("VIEW"), eq("admin"), anyString());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void createFormRendersExpectedView() throws Exception {
        given(reportContentAdministrationService.prepareCreateForm()).willReturn(sampleCreateForm());
        given(certificateTypeRepository.findAllByOrderByDisplayOrderAscTypeCodeAsc()).willReturn(List.of(sampleCertificateType()));
        given(reportSectionDefinitionRepository.findAll(any(Sort.class))).willReturn(List.of(sampleSection()));

        mockMvc.perform(get("/admin/report-content/create"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-form"))
            .andExpect(model().attributeExists("reportContentForm", "certificateTypes", "reportSections", "formAction"))
            .andExpect(content().string(containsString("Create report content")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void createValidationFailurePreservesSubmittedValuesAndBlockOrdering() throws Exception {
        given(certificateTypeRepository.findAllByOrderByDisplayOrderAscTypeCodeAsc()).willReturn(List.of(sampleCertificateType()));
        given(reportSectionDefinitionRepository.findAll(any(Sort.class))).willReturn(List.of(sampleSection()));

        mockMvc.perform(post("/admin/report-content").with(csrf())
                .param("contentCode", "")
                .param("contentName", "Purpose block")
                .param("contentScope", "GLOBAL")
                .param("reportSectionId", "20")
                .param("sectionRequirement", "OPTIONAL")
                .param("renderType", "PARAGRAPH")
                .param("displayOrder", "1")
                .param("contentFormat", "STRUCTURED")
                .param("status", "DRAFT")
                .param("title", "Purpose")
                .param("summary", "Purpose summary")
                .param("richTextContent", "<p>Customer facing content</p>")
                .param("blocks[0].blockType", "PARAGRAPH")
                .param("blocks[0].sequence", "2")
                .param("blocks[0].textContent", "Second block")
                .param("blocks[0].visible", "true")
                .param("blocks[1].blockType", "PARAGRAPH")
                .param("blocks[1].sequence", "1")
                .param("blocks[1].textContent", "First block")
                .param("blocks[1].visible", "true"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-form"))
            .andExpect(model().attributeHasFieldErrors("reportContentForm", "contentCode"))
            .andExpect(model().attribute("reportContentForm", hasProperty("contentName", is("Purpose block"))))
            .andExpect(model().attribute("reportContentForm", hasProperty("displayOrder", is(1))))
            .andExpect(model().attribute("reportContentForm", hasProperty("blocks", contains(
                allOf(
                    hasProperty("sequence", is(2)),
                    hasProperty("textContent", is("Second block"))
                ),
                allOf(
                    hasProperty("sequence", is(1)),
                    hasProperty("textContent", is("First block"))
                )
            ))));
        verify(reportContentAdministrationService, never()).create(any(ReportContentForm.class), anyString());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void updateValidationFailurePreservesSubmittedValuesAndBlockOrdering() throws Exception {
        given(certificateTypeRepository.findAllByOrderByDisplayOrderAscTypeCodeAsc()).willReturn(List.of(sampleCertificateType()));
        given(reportSectionDefinitionRepository.findAll(any(Sort.class))).willReturn(List.of(sampleSection()));

        mockMvc.perform(post("/admin/report-content/1").with(csrf())
                .param("contentCode", "")
                .param("contentName", "Purpose block")
                .param("contentScope", "GLOBAL")
                .param("reportSectionId", "20")
                .param("sectionRequirement", "OPTIONAL")
                .param("renderType", "PARAGRAPH")
                .param("displayOrder", "1")
                .param("contentFormat", "STRUCTURED")
                .param("status", "DRAFT")
                .param("versionNumber", "1")
                .param("title", "Purpose")
                .param("summary", "Purpose summary")
                .param("richTextContent", "<p>Customer facing content</p>")
                .param("blocks[0].blockType", "PARAGRAPH")
                .param("blocks[0].sequence", "2")
                .param("blocks[0].textContent", "Second block")
                .param("blocks[0].visible", "true")
                .param("blocks[1].blockType", "PARAGRAPH")
                .param("blocks[1].sequence", "1")
                .param("blocks[1].textContent", "First block")
                .param("blocks[1].visible", "true"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-form"))
            .andExpect(model().attributeHasFieldErrors("reportContentForm", "contentCode"))
            .andExpect(model().attribute("reportContentForm", hasProperty("versionNumber", is(1))))
            .andExpect(model().attribute("reportContentForm", hasProperty("blocks", contains(
                allOf(
                    hasProperty("sequence", is(2)),
                    hasProperty("textContent", is("Second block"))
                ),
                allOf(
                    hasProperty("sequence", is(1)),
                    hasProperty("textContent", is("First block"))
                )
            ))));
        verify(reportContentAdministrationService, never()).update(anyLong(), any(ReportContentForm.class), anyString());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void viewRendersExpectedView() throws Exception {
        given(reportContentAdministrationService.getContentView(1L, null)).willReturn(sampleView());
        given(reportContentAdministrationService.getHistory(1L)).willReturn(sampleHistory());

        mockMvc.perform(get("/admin/report-content/1"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-view"))
            .andExpect(model().attributeExists("reportContent", "history", "currentVersion"))
            .andExpect(content().string(containsString("Code")))
            .andExpect(content().string(containsString("Version timeline")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void editRendersExpectedForm() throws Exception {
        given(reportContentAdministrationService.prepareEditForm(1L, 1)).willReturn(sampleForm());
        given(certificateTypeRepository.findAllByOrderByDisplayOrderAscTypeCodeAsc()).willReturn(List.of(sampleCertificateType()));
        given(reportSectionDefinitionRepository.findAll(any(Sort.class))).willReturn(List.of(sampleSection()));

        mockMvc.perform(get("/admin/report-content/1/edit").param("versionNumber", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-form"))
            .andExpect(model().attributeExists("reportContentForm", "formAction"))
            .andExpect(content().string(containsString("Edit report content")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void previewRendersExpectedView() throws Exception {
        given(reportContentAdministrationService.preview(1L, 1)).willReturn(samplePreview());

        mockMvc.perform(get("/admin/report-content/1/preview").param("versionNumber", "1"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-preview"))
            .andExpect(model().attributeExists("preview", "reportContent"))
            .andExpect(content().string(containsString("Report Content Preview")))
            .andExpect(content().string(containsString("This preview is read-only")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void previewSubmitRedirectsBackToPreviewPage() throws Exception {
        mockMvc.perform(post("/admin/report-content/1/preview").with(csrf()).param("versionNumber", "1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/report-content/1/preview?versionNumber=1"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void historyRendersExpectedView() throws Exception {
        given(reportContentAdministrationService.getHistory(1L)).willReturn(sampleHistory());

        mockMvc.perform(get("/admin/report-content/1/versions"))
            .andExpect(status().isOk())
            .andExpect(view().name("admin-report-content-history"))
            .andExpect(model().attributeExists("history"))
            .andExpect(content().string(containsString("Report Content History")));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void saveRedirectsToDetailsPage() throws Exception {
        given(reportContentAdministrationService.create(any(ReportContentForm.class), eq("admin"))).willReturn(sampleView());

        mockMvc.perform(post("/admin/report-content").with(csrf())
                .param("contentCode", "purpose_block")
                .param("contentName", "Purpose block")
                .param("contentScope", "GLOBAL")
                .param("reportSectionId", "20")
                .param("sectionRequirement", "OPTIONAL")
                .param("renderType", "PARAGRAPH")
                .param("displayOrder", "1")
                .param("contentFormat", "STRUCTURED")
                .param("status", "DRAFT")
                .param("title", "Purpose")
                .param("summary", "Purpose summary")
                .param("richTextContent", "<p>Customer facing content</p>"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/report-content/1"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void updateRedirectsToDetailsPage() throws Exception {
        given(reportContentAdministrationService.update(eq(1L), any(ReportContentForm.class), eq("admin"))).willReturn(sampleView());

        mockMvc.perform(post("/admin/report-content/1").with(csrf())
                .param("contentCode", "purpose_block")
                .param("contentName", "Purpose block")
                .param("contentScope", "GLOBAL")
                .param("reportSectionId", "20")
                .param("sectionRequirement", "OPTIONAL")
                .param("renderType", "PARAGRAPH")
                .param("displayOrder", "1")
                .param("contentFormat", "STRUCTURED")
                .param("status", "DRAFT")
                .param("versionNumber", "1")
                .param("title", "Purpose")
                .param("summary", "Purpose summary")
                .param("richTextContent", "<p>Customer facing content</p>"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/report-content/1"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void activateRedirectsBackToDetailsPage() throws Exception {
        given(reportContentAdministrationService.activate(1L, 2, "admin")).willReturn(sampleView());

        mockMvc.perform(post("/admin/report-content/1/activate").with(csrf()).param("versionNumber", "2"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/report-content/1"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void deactivateRedirectsBackToDetailsPage() throws Exception {
        given(reportContentAdministrationService.deactivate(1L, 2, "admin")).willReturn(sampleView());

        mockMvc.perform(post("/admin/report-content/1/deactivate").with(csrf()).param("versionNumber", "2"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/report-content/1"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void reorderRedirectsBackToCatalogue() throws Exception {
        given(reportContentAdministrationService.reorder(1L, 3, "admin")).willReturn(sampleView());

        mockMvc.perform(post("/admin/report-content/reorder").with(csrf())
                .param("definitionId", "1")
                .param("displayOrder", "3"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin/report-content"))
            .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "operator", roles = {"OPERATOR"})
    void reportContentRoutesAreForbiddenForNonAdminUsers() throws Exception {
        mockMvc.perform(get("/admin/report-content"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/report-content/create"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/report-content/1"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/report-content/1/edit").param("versionNumber", "1"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/report-content/1/preview").param("versionNumber", "1"))
            .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/report-content/1/versions"))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/report-content").with(csrf())
                .param("contentCode", "purpose_block")
                .param("contentName", "Purpose block")
                .param("contentScope", "GLOBAL")
                .param("reportSectionId", "20")
                .param("sectionRequirement", "OPTIONAL")
                .param("renderType", "PARAGRAPH")
                .param("displayOrder", "1")
                .param("contentFormat", "STRUCTURED")
                .param("status", "DRAFT"))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/report-content/1/activate").with(csrf()).param("versionNumber", "2"))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/report-content/1/deactivate").with(csrf()).param("versionNumber", "2"))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/report-content/reorder").with(csrf())
                .param("definitionId", "1")
                .param("displayOrder", "3"))
            .andExpect(status().isForbidden());
    }

    @Test
    void dashboardFollowsExistingAnonymousAccessBehavior() throws Exception {
        mockMvc.perform(get("/admin/report-content"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousUsersFollowExistingLoginBehaviorForAdminMutations() throws Exception {
        mockMvc.perform(post("/admin/report-content").with(csrf()))
            .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @MethodSource("csrfProtectedMutatingRequests")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void mutatingEndpointsRejectRequestsWithoutCsrf(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request) throws Exception {
        mockMvc.perform(request)
            .andExpect(status().isForbidden());
    }

    private static Stream<org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder> csrfProtectedMutatingRequests() {
        return Stream.of(
            post("/admin/report-content"),
            post("/admin/report-content/1"),
            post("/admin/report-content/1/preview").param("versionNumber", "1"),
            post("/admin/report-content/1/activate").param("versionNumber", "2"),
            post("/admin/report-content/1/deactivate").param("versionNumber", "2"),
            post("/admin/report-content/reorder").param("definitionId", "1").param("displayOrder", "3")
        );
    }

    private AdminDashboardViewModel sampleDashboard() {
        return new AdminDashboardViewModel(
            List.of(
                new AdminDashboardCard("Phase 3 readiness", "Ready", "Dashboard, list, and workflow routes are available", "Scaffold", "text-bg-success"),
                new AdminDashboardCard("Recent audit activity", "1", "Loaded from the existing audit source", "Live", "text-bg-info")
            ),
            List.of(sampleAuditEvent()),
            List.of(
                new AdminQuickAction("Administration Dashboard", "Return to the master-data overview", "/admin", "btn-brand"),
                new AdminQuickAction("Report Content Workspace", "Open the Feature 005 dashboard and content list", "/admin/report-content", "btn-outline-primary")
            )
        );
    }

    private AuditEvent sampleAuditEvent() {
        return AuditEvent.builder()
            .id(1L)
            .action("VIEW")
            .actor("admin")
            .timestamp(LocalDateTime.of(2026, 6, 30, 10, 15))
            .details("Viewed report content dashboard")
            .build();
    }

    private CertificateTypeEntity sampleCertificateType() {
        return CertificateTypeEntity.builder()
            .id(10L)
            .typeCode("HV1")
            .typeName("Hardness HV1")
            .displayOrder(1)
            .active(true)
            .build();
    }

    private ReportSectionDefinitionEntity sampleSection() {
        return ReportSectionDefinitionEntity.builder()
            .id(20L)
            .sectionCode("PURPOSE")
            .sectionName("Purpose")
            .displayOrder(1)
            .enabled(true)
            .requiredFlag(false)
            .visible(true)
            .active(true)
            .build();
    }

    private ReportContentListItem sampleListItem() {
        ReportContentDefinitionEntity definition = ReportContentDefinitionEntity.builder()
            .id(100L)
            .contentCode("PURPOSE_BLOCK")
            .contentName("Purpose block")
            .contentScope(ReportContentScope.GLOBAL)
            .reportSection(sampleSection())
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .displayOrder(1)
            .visible(true)
            .active(true)
            .versions(List.of(sampleVersion()))
            .build();
        return ReportContentListItem.from(definition);
    }

    private ReportContentVersionEntity sampleVersion() {
        ReportContentDefinitionEntity definition = ReportContentDefinitionEntity.builder()
            .id(100L)
            .contentCode("PURPOSE_BLOCK")
            .contentName("Purpose block")
            .contentScope(ReportContentScope.GLOBAL)
            .reportSection(sampleSection())
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .displayOrder(1)
            .visible(true)
            .active(true)
            .build();
        return ReportContentVersionEntity.builder()
            .id(200L)
            .reportContentDefinition(definition)
            .versionNumber(1)
            .status(ReportContentStatus.DRAFT)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Purpose")
            .summary("Purpose summary")
            .richTextContent("<p>Customer facing content</p>")
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .blocks(new java.util.ArrayList<>())
            .build();
    }

    private ReportContentView sampleView() {
        return new ReportContentView(
            1L,
            "PURPOSE_BLOCK",
            "Purpose block",
            ReportContentScope.GLOBAL,
            10L,
            "HV1",
            "Hardness HV1",
            20L,
            "PURPOSE",
            "Purpose",
            SectionRequirement.OPTIONAL,
            ReportRenderType.PARAGRAPH,
            1,
            true,
            true,
            1,
            ReportContentStatus.DRAFT,
            ReportContentFormat.STRUCTURED,
            "Purpose",
            "Purpose summary",
            "<p>Customer facing content</p>",
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 12, 31),
            "admin",
            "admin",
            List.of(new ReportContentBlockView(
                300L,
                ReportContentBlockType.PARAGRAPH,
                1,
                "<p>Customer facing content</p>",
                null,
                true,
                null,
                null,
                null
            ))
        );
    }

    private ReportContentHistoryView sampleHistory() {
        ReportContentView view = sampleView();
        return new ReportContentHistoryView(
            view,
            List.of(
                new ReportContentVersionTimelineItem(
                    200L,
                    1,
                    ReportContentStatus.DRAFT,
                    LocalDate.of(2026, 1, 1),
                    LocalDate.of(2026, 12, 31),
                    LocalDateTime.of(2026, 1, 1, 9, 0),
                    LocalDateTime.of(2026, 1, 1, 9, 30),
                    null,
                    null,
                    "admin",
                    "admin",
                    null,
                    "text-bg-secondary",
                    true,
                    true,
                    false,
                    false,
                    true
                )
            )
        );
    }

    private ReportContentPreviewView samplePreview() {
        ReportContentView view = sampleView();
        ComposedReportSection composedSection = new ComposedReportSection(
            20L,
            "PURPOSE",
            "Purpose",
            SectionRequirement.OPTIONAL,
            ReportRenderType.PARAGRAPH,
            1,
            true,
            List.of(view),
            List.of(view.blocks().getFirst())
        );
        RenderedReportSection renderedSection = new RenderedReportSection(
            20L,
            "PURPOSE",
            "Purpose",
            SectionRequirement.OPTIONAL,
            ReportRenderType.PARAGRAPH,
            1,
            true,
            List.of(new RenderedReportBlock(
                300L,
                ReportContentBlockType.PARAGRAPH,
                1,
                "<p>Customer facing content</p>",
                null,
                true,
                null,
                null,
                null
            ))
        );
        return new ReportContentPreviewView(view, List.of(composedSection), List.of(renderedSection));
    }

    private ReportContentForm sampleForm() {
        return ReportContentForm.builder()
            .definitionId(100L)
            .versionId(200L)
            .versionNumber(1)
            .contentCode("PURPOSE_BLOCK")
            .contentName("Purpose block")
            .contentScope(ReportContentScope.GLOBAL)
            .reportSectionId(20L)
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .visible(true)
            .active(true)
            .displayOrder(1)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Purpose")
            .summary("Purpose summary")
            .richTextContent("<p>Customer facing content</p>")
            .status(ReportContentStatus.DRAFT)
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .blocks(List.of(ReportContentBlockForm.builder()
                .blockType(ReportContentBlockType.PARAGRAPH)
                .sequence(1)
                .textContent("<p>Customer facing content</p>")
                .visible(true)
                .build()))
            .build();
    }

    private ReportContentForm sampleCreateForm() {
        return ReportContentForm.builder()
            .contentCode("PURPOSE_BLOCK")
            .contentName("Purpose block")
            .contentScope(ReportContentScope.GLOBAL)
            .reportSectionId(20L)
            .sectionRequirement(SectionRequirement.OPTIONAL)
            .renderType(ReportRenderType.PARAGRAPH)
            .visible(true)
            .active(true)
            .displayOrder(1)
            .contentFormat(ReportContentFormat.STRUCTURED)
            .title("Purpose")
            .summary("Purpose summary")
            .richTextContent("<p>Customer facing content</p>")
            .status(ReportContentStatus.DRAFT)
            .effectiveFrom(LocalDate.of(2026, 1, 1))
            .effectiveTo(LocalDate.of(2026, 12, 31))
            .blocks(List.of(new ReportContentBlockForm(
                null,
                ReportContentBlockType.PARAGRAPH,
                1,
                "<p>Customer facing content</p>",
                null,
                true,
                null,
                null,
                null
            )))
            .build();
    }
}

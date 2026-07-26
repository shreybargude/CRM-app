package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.AdminDashboardCard;
import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.admin.dto.AdminQuickAction;
import com.crm.certificate.admin.repository.AccreditationProfileRepository;
import com.crm.certificate.admin.repository.BrandingAssetRepository;
import com.crm.certificate.admin.repository.ReportSectionDefinitionRepository;
import com.crm.certificate.admin.repository.SignatoryProfileRepository;
import com.crm.certificate.admin.repository.StandardReferenceRepository;
import com.crm.certificate.admin.repository.WatermarkProfileRepository;
import com.crm.certificate.admin.service.OrganizationProfileService;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.service.AuditService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final int RECENT_ACTIVITY_LIMIT = 8;
    private static final int RECENT_UPDATE_WINDOW_DAYS = 30;

    private final AuditService auditService;
    private final ReportMasterDataProperties reportMasterDataProperties;
    private final OrganizationProfileService organizationProfileService;
    private final BrandingAssetRepository brandingAssetRepository;
    private final StandardReferenceRepository standardReferenceRepository;
    private final SignatoryProfileRepository signatoryProfileRepository;
    private final AccreditationProfileRepository accreditationProfileRepository;
    private final ReportSectionDefinitionRepository reportSectionDefinitionRepository;
    private final WatermarkProfileRepository watermarkProfileRepository;

    public AdminDashboardServiceImpl(
        AuditService auditService,
        ReportMasterDataProperties reportMasterDataProperties,
        OrganizationProfileService organizationProfileService,
        BrandingAssetRepository brandingAssetRepository,
        StandardReferenceRepository standardReferenceRepository,
        SignatoryProfileRepository signatoryProfileRepository,
        AccreditationProfileRepository accreditationProfileRepository,
        ReportSectionDefinitionRepository reportSectionDefinitionRepository,
        WatermarkProfileRepository watermarkProfileRepository
    ) {
        this.auditService = auditService;
        this.reportMasterDataProperties = reportMasterDataProperties;
        this.organizationProfileService = organizationProfileService;
        this.brandingAssetRepository = brandingAssetRepository;
        this.standardReferenceRepository = standardReferenceRepository;
        this.signatoryProfileRepository = signatoryProfileRepository;
        this.accreditationProfileRepository = accreditationProfileRepository;
        this.reportSectionDefinitionRepository = reportSectionDefinitionRepository;
        this.watermarkProfileRepository = watermarkProfileRepository;
    }

    @Override
    public AdminDashboardViewModel getDashboardOverview() {
        return new AdminDashboardViewModel(buildSummaryCards(), buildRecentActivity(), buildQuickActions());
    }

    private List<AdminDashboardCard> buildSummaryCards() {
        List<AdminDashboardCard> cards = new ArrayList<>();
        long brandingAssets = brandingAssetRepository.count();
        long activeBrandingAssets = brandingAssetRepository.findByActiveTrueOrderByUpdatedAtDesc().size();
        long standards = standardReferenceRepository.count();
        long signatories = signatoryProfileRepository.count();
        long accreditations = accreditationProfileRepository.count();
        long sections = reportSectionDefinitionRepository.count();
        long watermarks = watermarkProfileRepository.count();
        long activeCount = countActiveRecords();
        long inactiveCount = countInactiveRecords();
        long recentUpdates = countRecentlyUpdatedRecords();
        long pendingGovernanceItems = countPendingGovernanceItems();
        boolean configurationComplete = pendingGovernanceItems == 0;

        cards.add(new AdminDashboardCard(
            "Configuration completeness",
            configurationComplete ? "Complete" : "Needs attention",
            "Repository-backed administration health summary",
            configurationComplete ? "Ready" : "Pending",
            configurationComplete ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(new AdminDashboardCard(
            "Active records",
            String.valueOf(activeCount),
            "Configured and active administration records",
            "Active",
            "text-bg-success"
        ));
        cards.add(new AdminDashboardCard(
            "Inactive records",
            String.valueOf(inactiveCount),
            "Paused or inactive administration records",
            inactiveCount == 0 ? "None" : "Review",
            inactiveCount == 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(new AdminDashboardCard(
            "Pending governance items",
            String.valueOf(pendingGovernanceItems),
            "Items that require configuration or activation",
            pendingGovernanceItems == 0 ? "Clear" : "Open",
            pendingGovernanceItems == 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(new AdminDashboardCard(
            "Recently updated records",
            String.valueOf(recentUpdates),
            "Updated within the last " + RECENT_UPDATE_WINDOW_DAYS + " days",
            recentUpdates == 0 ? "Quiet" : "Recent",
            recentUpdates == 0 ? "text-bg-secondary" : "text-bg-info"
        ));
        cards.add(buildConfiguredCard(
            "Organization Profile",
            organizationProfileService.getCurrentProfileView()
                .map(profile -> isConfigured(profile.laboratoryName()) && isConfigured(profile.formattedAddress()))
                .orElse(false),
            "Laboratory identity and contact details",
            "Configured",
            "Incomplete"
        ));
        cards.add(new AdminDashboardCard(
            "Branding Assets",
            activeBrandingAssets + " active",
            "Logos, headers, footers, signatures, watermarks",
            activeBrandingAssets > 0 ? "Ready" : "Needs attention",
            activeBrandingAssets > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(new AdminDashboardCard(
            "Certificate Types",
            String.valueOf(reportMasterDataProperties.getCertificateTypes().size()),
            "Supported certificate definitions",
            "Metadata-driven",
            "text-bg-info"
        ));
        cards.add(buildConfiguredCard(
            "Templates",
            isConfigured(reportMasterDataProperties.getTemplateCode()),
            "JRXML template governance",
            "1 active",
            "Missing"
        ));
        cards.add(new AdminDashboardCard(
            "Standards Library",
            String.valueOf(standards),
            "ISO, ASTM, BIS, and internal references",
            standards > 0 ? "Configured" : "Missing",
            standards > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(new AdminDashboardCard(
            "Signatories",
            String.valueOf(signatories),
            "Authorized signatory profiles",
            signatories > 0 ? "Configured" : "Missing",
            signatories > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(buildConfiguredCard(
            "Accreditation",
            accreditations > 0,
            "Accreditation body, number, and scope",
            accreditations > 0 ? "Configured" : "Incomplete",
            accreditations > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(new AdminDashboardCard(
            "Report Sections",
            String.valueOf(sections),
            "Enabled, visible, and ordered report sections",
            sections > 0 ? "Configured" : "Missing",
            sections > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(buildConfiguredCard(
            "Watermarks",
            watermarks > 0,
            "Document-state watermark presentation",
            "Configured",
            "Missing"
        ));
        return cards;
    }

    private AdminDashboardCard buildConfiguredCard(String title, boolean configured, String description, String configuredBadgeText, String missingBadgeText) {
        return new AdminDashboardCard(
            title,
            configured ? "Configured" : "Incomplete",
            description,
            configured ? configuredBadgeText : missingBadgeText,
            configured ? "text-bg-success" : "text-bg-warning"
        );
    }

    private List<AuditEvent> buildRecentActivity() {
        return auditService.getRecentAuditEvents(RECENT_ACTIVITY_LIMIT);
    }

    private List<AdminQuickAction> buildQuickActions() {
        return List.of(
            new AdminQuickAction("Configuration Summary", "Jump to the master-data health overview", "#summary", "btn-outline-primary"),
            new AdminQuickAction("Recent Activity", "Review the latest audit events", "#activity", "btn-outline-secondary"),
            new AdminQuickAction("Certificate Content", "Manage governed certificate wording and versions", "/admin/report-content", "btn-brand"),
            new AdminQuickAction("Organization Profile", "Manage laboratory identity and contact details", "/admin/organization-profile", "btn-brand"),
            new AdminQuickAction("Branding Assets", "Manage report-facing brand assets", "/admin/branding-assets", "btn-brand"),
            new AdminQuickAction("Certificate Types", "Manage certificate type governance", "/admin/certificate-types", "btn-brand"),
            new AdminQuickAction("Templates", "Manage template versions and previews", "/admin/templates", "btn-brand"),
            new AdminQuickAction("Standards", "Manage standards references", "/admin/standards", "btn-brand"),
            new AdminQuickAction("Signatories", "Manage signatory profiles", "/admin/signatories", "btn-brand"),
            new AdminQuickAction("Accreditation", "Manage accreditation profiles", "/admin/accreditation", "btn-brand"),
            new AdminQuickAction("Report Sections", "Manage section governance", "/admin/report-sections", "btn-brand"),
            new AdminQuickAction("Watermarks", "Manage watermark profiles", "/admin/watermarks", "btn-brand")
        );
    }

    private long countConfiguredAssets() {
        return List.of(
            reportMasterDataProperties.getLogoPath(),
            reportMasterDataProperties.getHeaderImagePath(),
            reportMasterDataProperties.getFooterImagePath(),
            reportMasterDataProperties.getSignaturePath(),
            reportMasterDataProperties.getWatermarkPath()
        ).stream().filter(this::isConfigured).count();
    }

    private long countActiveRecords() {
        return brandingAssetRepository.findByActiveTrueOrderByUpdatedAtDesc().size()
            + standardReferenceRepository.findAll().stream().filter(entity -> Boolean.TRUE.equals(entity.getActive())).count()
            + signatoryProfileRepository.findAll().stream().filter(entity -> Boolean.TRUE.equals(entity.getActive())).count()
            + accreditationProfileRepository.findAll().stream().filter(entity -> Boolean.TRUE.equals(entity.getActive())).count()
            + reportSectionDefinitionRepository.findAll().stream().filter(entity -> Boolean.TRUE.equals(entity.getActive())).count()
            + watermarkProfileRepository.findAll().stream().filter(entity -> Boolean.TRUE.equals(entity.getActive())).count();
    }

    private long countInactiveRecords() {
        return brandingAssetRepository.count() - brandingAssetRepository.findByActiveTrueOrderByUpdatedAtDesc().size()
            + standardReferenceRepository.findAll().stream().filter(entity -> !Boolean.TRUE.equals(entity.getActive())).count()
            + signatoryProfileRepository.findAll().stream().filter(entity -> !Boolean.TRUE.equals(entity.getActive())).count()
            + accreditationProfileRepository.findAll().stream().filter(entity -> !Boolean.TRUE.equals(entity.getActive())).count()
            + reportSectionDefinitionRepository.findAll().stream().filter(entity -> !Boolean.TRUE.equals(entity.getActive())).count()
            + watermarkProfileRepository.count() - watermarkProfileRepository.findAll().stream().filter(entity -> Boolean.TRUE.equals(entity.getActive())).count();
    }

    private long countRecentlyUpdatedRecords() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(RECENT_UPDATE_WINDOW_DAYS);
        return brandingAssetRepository.findAll().stream().filter(entity -> entity.getUpdatedAt() != null && entity.getUpdatedAt().isAfter(cutoff)).count()
            + standardReferenceRepository.findAll().stream().filter(entity -> entity.getUpdatedAt() != null && entity.getUpdatedAt().isAfter(cutoff)).count()
            + signatoryProfileRepository.findAll().stream().filter(entity -> entity.getUpdatedAt() != null && entity.getUpdatedAt().isAfter(cutoff)).count()
            + accreditationProfileRepository.findAll().stream().filter(entity -> entity.getUpdatedAt() != null && entity.getUpdatedAt().isAfter(cutoff)).count()
            + reportSectionDefinitionRepository.findAll().stream().filter(entity -> entity.getUpdatedAt() != null && entity.getUpdatedAt().isAfter(cutoff)).count()
            + watermarkProfileRepository.findAll().stream().filter(entity -> entity.getUpdatedAt() != null && entity.getUpdatedAt().isAfter(cutoff)).count();
    }

    private long countPendingGovernanceItems() {
        return List.of(
            organizationProfileService.getCurrentProfileView().isEmpty() ? 1L : 0L,
            countConfiguredAssets() == 0 ? 1L : 0L,
            reportMasterDataProperties.getTemplateCode() == null ? 1L : 0L,
            standardReferenceRepository.count() == 0 ? 1L : 0L,
            signatoryProfileRepository.count() == 0 ? 1L : 0L,
            accreditationProfileRepository.count() == 0 ? 1L : 0L,
            reportSectionDefinitionRepository.count() == 0 ? 1L : 0L,
            watermarkProfileRepository.count() == 0 ? 1L : 0L
        ).stream().mapToLong(Long::longValue).sum();
    }

    private boolean isConfigured(String value) {
        return StringUtils.hasText(value);
    }
}

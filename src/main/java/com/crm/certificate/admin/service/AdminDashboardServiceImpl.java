package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.AdminDashboardCard;
import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.admin.dto.AdminQuickAction;
import com.crm.certificate.admin.repository.*;
import com.crm.certificate.entity.AuditEvent;
import com.crm.certificate.report.metadata.ReportMasterDataProperties;
import com.crm.certificate.service.AuditService;
import com.crm.certificate.admin.service.OrganizationProfileService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminDashboardServiceImpl implements AdminDashboardService {

    private static final int RECENT_ACTIVITY_LIMIT = 8;

    private final AuditService auditService;
    private final ReportMasterDataProperties reportMasterDataProperties;
    private final OrganizationProfileService organizationProfileService;
    private final StandardReferenceRepository standardReferenceRepository;
    private final SignatoryProfileRepository signatoryProfileRepository;
    private final AccreditationProfileRepository accreditationProfileRepository;
    private final ReportSectionDefinitionRepository reportSectionDefinitionRepository;
    private final WatermarkProfileRepository watermarkProfileRepository;

    public AdminDashboardServiceImpl(
        AuditService auditService,
        ReportMasterDataProperties reportMasterDataProperties,
        OrganizationProfileService organizationProfileService,
        StandardReferenceRepository standardReferenceRepository,
        SignatoryProfileRepository signatoryProfileRepository,
        AccreditationProfileRepository accreditationProfileRepository,
        ReportSectionDefinitionRepository reportSectionDefinitionRepository,
        WatermarkProfileRepository watermarkProfileRepository
    ) {
        this.auditService = auditService;
        this.reportMasterDataProperties = reportMasterDataProperties;
        this.organizationProfileService = organizationProfileService;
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
            countConfiguredAssets() + " active",
            "Logos, headers, footers, signatures, watermarks",
            countConfiguredAssets() > 0 ? "Ready" : "Needs attention",
            countConfiguredAssets() > 0 ? "text-bg-success" : "text-bg-warning"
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
            String.valueOf(standardReferenceRepository.count()),
            "ISO, ASTM, BIS, and internal references",
            standardReferenceRepository.count() > 0 ? "Configured" : "Missing",
            standardReferenceRepository.count() > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(new AdminDashboardCard(
            "Signatories",
            String.valueOf(signatoryProfileRepository.count()),
            "Authorized signatory profiles",
            signatoryProfileRepository.count() > 0 ? "Configured" : "Missing",
            signatoryProfileRepository.count() > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(buildConfiguredCard(
            "Accreditation",
            accreditationProfileRepository.count() > 0,
            "Accreditation body, number, and scope",
            accreditationProfileRepository.count() > 0 ? "Configured" : "Incomplete",
            accreditationProfileRepository.count() > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(new AdminDashboardCard(
            "Report Sections",
            String.valueOf(reportSectionDefinitionRepository.count()),
            "Enabled, visible, and ordered report sections",
            reportSectionDefinitionRepository.count() > 0 ? "Configured" : "Missing",
            reportSectionDefinitionRepository.count() > 0 ? "text-bg-success" : "text-bg-warning"
        ));
        cards.add(buildConfiguredCard(
            "Watermarks",
            watermarkProfileRepository.count() > 0,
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

    private boolean isConfigured(String value) {
        return StringUtils.hasText(value);
    }
}

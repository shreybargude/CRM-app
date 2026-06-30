package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.AdminDashboardCard;
import com.crm.certificate.admin.dto.AdminDashboardViewModel;
import com.crm.certificate.admin.dto.AdminQuickAction;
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

    public AdminDashboardServiceImpl(
        AuditService auditService,
        ReportMasterDataProperties reportMasterDataProperties,
        OrganizationProfileService organizationProfileService
    ) {
        this.auditService = auditService;
        this.reportMasterDataProperties = reportMasterDataProperties;
        this.organizationProfileService = organizationProfileService;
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
            String.valueOf(reportMasterDataProperties.getStandardReferences().size()),
            "ISO, ASTM, BIS, and internal references",
            "Configured",
            "text-bg-info"
        ));
        cards.add(buildConfiguredCard(
            "Signatories",
            isConfigured(reportMasterDataProperties.getSignaturePath()),
            "Authorized signatory profiles",
            "1 active",
            "Missing"
        ));
        cards.add(buildConfiguredCard(
            "Accreditation",
            isConfigured(reportMasterDataProperties.getAccreditationBody())
                && isConfigured(reportMasterDataProperties.getAccreditationNumber()),
            "Accreditation body, number, and scope",
            "Configured",
            "Incomplete"
        ));
        cards.add(new AdminDashboardCard(
            "Report Sections",
            String.valueOf(reportMasterDataProperties.getSectionCodes().size()),
            "Enabled, visible, and ordered report sections",
            "Metadata-driven",
            "text-bg-info"
        ));
        cards.add(buildConfiguredCard(
            "Watermarks",
            isConfigured(reportMasterDataProperties.getWatermarkPath()),
            "Document-state watermark presentation",
            "1 active",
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
            new AdminQuickAction("Certificate Workspace", "Return to operational certificate management", "/certificates", "btn-brand")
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

package com.crm.certificate.report.resolver;

import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TemplateResolver {

    private final MasterDataResolver masterDataResolver;

    public TemplateResolver(MasterDataResolver masterDataResolver) {
        this.masterDataResolver = masterDataResolver;
    }

    public ReportTemplateVersion resolve(CertificateTemplate certificateTemplate) {
        ReportMasterDataSnapshot snapshot = masterDataResolver.resolve();
        ReportTemplateVersion templateVersion = snapshot.templateVersion();
        String templateCode = certificateTemplate != null && StringUtils.hasText(certificateTemplate.getTemplateCode())
            ? certificateTemplate.getTemplateCode()
            : templateVersion.templateCode();
        String templateName = certificateTemplate != null && StringUtils.hasText(certificateTemplate.getTemplateName())
            ? certificateTemplate.getTemplateName()
            : templateCode;
        String jrxmlPath = StringUtils.hasText(certificateTemplate == null ? null : certificateTemplate.getJrxml())
            ? certificateTemplate.getJrxml()
            : templateVersion.jrxmlPath();

        return new ReportTemplateVersion(
            templateCode,
            templateVersion.version(),
            templateVersion.status(),
            templateVersion.language(),
            templateVersion.orientation(),
            templateVersion.paperSize(),
            templateVersion.published(),
            templateVersion.approvalStatus(),
            jrxmlPath
        );
    }
}

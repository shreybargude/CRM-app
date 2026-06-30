package com.crm.certificate.report.resolver;

import com.crm.certificate.entity.CertificateTemplate;
import com.crm.certificate.report.metadata.ReportMasterDataSnapshot;
import com.crm.certificate.report.metadata.ReportTemplateVersion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        TemplateResolution selection = resolveTemplateResolution(
            certificateTemplate == null ? null : certificateTemplate.getJrxml(),
            templateVersion
        );

        return new ReportTemplateVersion(
            templateCode,
            selection.version(),
            selection.status(),
            selection.language(),
            selection.orientation(),
            selection.paperSize(),
            selection.published(),
            selection.approvalStatus(),
            selection.jrxmlPath()
        );
    }

    private TemplateResolution resolveTemplateResolution(String templateDefinition, ReportTemplateVersion fallback) {
        List<Map<String, String>> descriptors = parseDescriptors(templateDefinition);
        if (descriptors.isEmpty()) {
            return new TemplateResolution(
                fallback.version(),
                fallback.status(),
                fallback.language(),
                fallback.orientation(),
                fallback.paperSize(),
                fallback.published(),
                fallback.approvalStatus(),
                StringUtils.hasText(templateDefinition) ? templateDefinition.trim() : fallback.jrxmlPath()
            );
        }

        Map<String, String> selected = descriptors.stream()
            .filter(descriptor -> matchesDescriptor(descriptor, fallback))
            .findFirst()
            .orElse(descriptors.get(0));

        return new TemplateResolution(
            selected.getOrDefault("version", fallback.version()),
            selected.getOrDefault("status", fallback.status()),
            selected.getOrDefault("language", fallback.language()),
            selected.getOrDefault("orientation", fallback.orientation()),
            selected.getOrDefault("papersize", fallback.paperSize()),
            parseBoolean(selected.get("published"), fallback.published()),
            selected.getOrDefault("approvalstatus", fallback.approvalStatus()),
            selected.getOrDefault("path", selected.getOrDefault("jrxml", fallback.jrxmlPath()))
        );
    }

    private List<Map<String, String>> parseDescriptors(String templateDefinition) {
        if (!StringUtils.hasText(templateDefinition)) {
            return List.of();
        }

        String trimmed = templateDefinition.trim();
        if (!looksLikeDescriptorList(trimmed)) {
            return List.of();
        }

        List<Map<String, String>> descriptors = new ArrayList<>();
        for (String candidate : trimmed.split("[\\r\\n;]+")) {
            String candidateText = candidate.trim();
            if (!StringUtils.hasText(candidateText)) {
                continue;
            }
            descriptors.add(parseDescriptor(candidateText));
        }
        return descriptors;
    }

    private boolean looksLikeDescriptorList(String value) {
        return value.contains("=") || value.contains("|");
    }

    private Map<String, String> parseDescriptor(String candidate) {
        Map<String, String> descriptor = new HashMap<>();
        if (!candidate.contains("=") && !candidate.contains("|")) {
            descriptor.put("path", candidate);
            return descriptor;
        }

        for (String token : candidate.split("\\|")) {
            String trimmed = token.trim();
            if (!StringUtils.hasText(trimmed)) {
                continue;
            }
            int separatorIndex = trimmed.indexOf('=');
            if (separatorIndex > 0 && separatorIndex < trimmed.length() - 1) {
                String key = trimmed.substring(0, separatorIndex).trim().toLowerCase();
                String value = trimmed.substring(separatorIndex + 1).trim();
                descriptor.put(key, value);
            } else if (!descriptor.containsKey("path")) {
                descriptor.put("path", trimmed);
            }
        }
        return descriptor;
    }

    private boolean matchesDescriptor(Map<String, String> descriptor, ReportTemplateVersion fallback) {
        return matchesValue(descriptor, "version", fallback.version())
            && matchesValue(descriptor, "status", fallback.status())
            && matchesValue(descriptor, "language", fallback.language())
            && matchesValue(descriptor, "orientation", fallback.orientation())
            && matchesValue(descriptor, "papersize", fallback.paperSize())
            && matchesPublished(descriptor.get("published"), fallback.published())
            && matchesValue(descriptor, "approvalstatus", fallback.approvalStatus());
    }

    private boolean matchesValue(Map<String, String> descriptor, String key, String fallbackValue) {
        String candidate = descriptor.get(key);
        return !StringUtils.hasText(candidate) || fallbackValue == null || candidate.equalsIgnoreCase(fallbackValue);
    }

    private boolean matchesPublished(String candidate, boolean fallbackValue) {
        return !StringUtils.hasText(candidate) || Boolean.parseBoolean(candidate) == fallbackValue;
    }

    private boolean parseBoolean(String value, boolean fallback) {
        return !StringUtils.hasText(value) ? fallback : Boolean.parseBoolean(value);
    }

    private record TemplateResolution(
        String version,
        String status,
        String language,
        String orientation,
        String paperSize,
        boolean published,
        String approvalStatus,
        String jrxmlPath
    ) {
    }
}

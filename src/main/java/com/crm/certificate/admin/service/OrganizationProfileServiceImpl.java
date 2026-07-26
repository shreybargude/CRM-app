package com.crm.certificate.admin.service;

import com.crm.certificate.admin.dto.OrganizationProfileForm;
import com.crm.certificate.admin.dto.OrganizationProfileView;
import com.crm.certificate.admin.entity.OrganizationProfileEntity;
import com.crm.certificate.admin.repository.OrganizationProfileRepository;
import com.crm.certificate.report.metadata.OrganizationProfile;
import com.crm.certificate.service.AuditActions;
import com.crm.certificate.service.AuditService;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class OrganizationProfileServiceImpl implements OrganizationProfileService {

    private final OrganizationProfileRepository repository;
    private final AuditService auditService;

    public OrganizationProfileServiceImpl(OrganizationProfileRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrganizationProfileView> getCurrentProfileView() {
        return repository.findFirstByActiveTrueOrderByUpdatedAtDesc()
            .or(() -> repository.findFirstByOrderByUpdatedAtDesc())
            .map(this::toView);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrganizationProfileView> getActiveProfileView() {
        return repository.findFirstByActiveTrueOrderByUpdatedAtDesc()
            .map(this::toView);
    }

    @Override
    public OrganizationProfileView saveProfile(OrganizationProfileForm form, String actor) {
        OrganizationProfileEntity entity = form.getId() == null
            ? new OrganizationProfileEntity()
            : repository.findById(form.getId()).orElseGet(OrganizationProfileEntity::new);

        boolean creating = entity.getId() == null;
        entity.setLaboratoryName(form.getLaboratoryName());
        entity.setAddressLine1(form.getAddressLine1());
        entity.setAddressLine2(form.getAddressLine2());
        entity.setCity(form.getCity());
        entity.setState(form.getState());
        entity.setPostalCode(form.getPostalCode());
        entity.setCountry(form.getCountry());
        entity.setPhone(form.getPhone());
        entity.setEmail(form.getEmail());
        entity.setWebsite(form.getWebsite());
        entity.setAccreditationSummary(form.getAccreditationSummary());
        entity.setActive(Boolean.TRUE.equals(form.getActive()));
        entity.setCreatedBy(creating ? resolveActor(actor) : entity.getCreatedBy());
        entity.setUpdatedBy(resolveActor(actor));

        OrganizationProfileEntity saved = repository.save(entity);
        auditService.logAuditEvent(
            null,
            creating ? AuditActions.CREATE : AuditActions.UPDATE,
            resolveActor(actor),
            (creating ? "Created" : "Updated") + " organization profile " + saved.getLaboratoryName()
        );
        return toView(saved);
    }

    @Override
    public OrganizationProfileView deactivateProfile(Long id, String actor) {
        OrganizationProfileEntity entity = repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Organization profile not found: " + id));
        entity.setActive(Boolean.FALSE);
        entity.setUpdatedBy(resolveActor(actor));
        OrganizationProfileEntity saved = repository.save(entity);
        auditService.logAuditEvent(null, AuditActions.DEACTIVATE, resolveActor(actor), "Deactivated organization profile " + saved.getLaboratoryName());
        return toView(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizationProfile toReportProfile() {
        return repository.findFirstByActiveTrueOrderByUpdatedAtDesc()
            .or(() -> repository.findFirstByOrderByUpdatedAtDesc())
            .map(this::toReportProfile)
            .orElseGet(() -> new OrganizationProfile(
                "CRM Laboratory Services",
                "Quality Control Division",
                "https://example.org",
                "quality@example.org"
            ));
    }

    private OrganizationProfileView toView(OrganizationProfileEntity entity) {
        return OrganizationProfileView.builder()
            .id(entity.getId())
            .laboratoryName(entity.getLaboratoryName())
            .addressLine1(entity.getAddressLine1())
            .addressLine2(entity.getAddressLine2())
            .city(entity.getCity())
            .state(entity.getState())
            .postalCode(entity.getPostalCode())
            .country(entity.getCountry())
            .phone(entity.getPhone())
            .email(entity.getEmail())
            .website(entity.getWebsite())
            .accreditationSummary(entity.getAccreditationSummary())
            .active(Boolean.TRUE.equals(entity.getActive()))
            .createdAt(entity.getCreatedAt())
            .createdBy(entity.getCreatedBy())
            .updatedAt(entity.getUpdatedAt())
            .updatedBy(entity.getUpdatedBy())
            .formattedAddress(formatAddress(entity))
            .build();
    }

    private OrganizationProfile toReportProfile(OrganizationProfileEntity entity) {
        return new OrganizationProfile(
            entity.getLaboratoryName(),
            formatAddress(entity),
            entity.getWebsite(),
            entity.getEmail()
        );
    }

    private String formatAddress(OrganizationProfileEntity entity) {
        StringBuilder builder = new StringBuilder();
        appendLine(builder, entity.getAddressLine1());
        appendLine(builder, entity.getAddressLine2());
        appendLine(builder, entity.getCity() + ", " + entity.getState() + " " + entity.getPostalCode());
        appendLine(builder, entity.getCountry());
        return builder.toString().trim();
    }

    private void appendLine(StringBuilder builder, String value) {
        if (!StringUtils.hasText(value)) {
            return;
        }
        if (builder.length() > 0) {
            builder.append('\n');
        }
        builder.append(value.trim());
    }

    private String resolveActor(String actor) {
        return StringUtils.hasText(actor) ? actor : AuditActions.SYSTEM_ACTOR;
    }
}

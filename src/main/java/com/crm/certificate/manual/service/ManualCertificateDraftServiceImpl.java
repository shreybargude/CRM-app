package com.crm.certificate.manual.service;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.model.ManualCertificateDraft;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ManualCertificateDraftServiceImpl implements ManualCertificateDraftService {

    private final Map<String, ManualCertificateDraft> drafts = new ConcurrentHashMap<>();

    @Override
    public ManualCertificateDraft saveDraft(ManualCertificateForm form, String actor) {
        ManualCertificateForm draftForm = safeCopy(form);
        String draftId = hasText(draftForm.getDraftId()) ? draftForm.getDraftId() : generateDraftId();
        draftForm.setDraftId(draftId);
        LocalDateTime now = LocalDateTime.now();
        ManualCertificateDraft draft = new ManualCertificateDraft(
            draftId,
            draftForm,
            normalizeActor(actor),
            normalizeActor(actor),
            now,
            now
        );
        drafts.put(draftId, draft);
        return draft;
    }

    @Override
    public Optional<ManualCertificateDraft> findDraft(String draftId) {
        if (!hasText(draftId)) {
            return Optional.empty();
        }
        ManualCertificateDraft draft = drafts.get(draftId);
        return draft == null ? Optional.empty() : Optional.of(copyDraft(draft));
    }

    @Override
    public List<ManualCertificateDraft> listDrafts() {
        return drafts.values().stream()
            .map(this::copyDraft)
            .sorted(Comparator.comparing(ManualCertificateDraft::updatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(ManualCertificateDraft::draftId, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
            .toList();
    }

    @Override
    public ManualCertificateDraft updateDraft(String draftId, ManualCertificateForm form, String actor) {
        if (!hasText(draftId)) {
            throw new IllegalArgumentException("Draft id is required.");
        }
        ManualCertificateForm draftForm = safeCopy(form);
        draftForm.setDraftId(draftId);
        ManualCertificateDraft existing = drafts.get(draftId);
        LocalDateTime createdAt = existing == null ? LocalDateTime.now() : existing.createdAt();
        String createdBy = existing == null ? normalizeActor(actor) : existing.createdBy();
        ManualCertificateDraft updated = new ManualCertificateDraft(
            draftId,
            draftForm,
            createdBy,
            normalizeActor(actor),
            createdAt,
            LocalDateTime.now()
        );
        drafts.put(draftId, updated);
        return updated;
    }

    @Override
    public void deleteDraft(String draftId, String actor) {
        if (!hasText(draftId)) {
            return;
        }
        drafts.remove(draftId);
    }

    private ManualCertificateDraft copyDraft(ManualCertificateDraft draft) {
        return new ManualCertificateDraft(
            draft.draftId(),
            safeCopy(draft.form()),
            draft.createdBy(),
            draft.updatedBy(),
            draft.createdAt(),
            draft.updatedAt()
        );
    }

    private ManualCertificateForm safeCopy(ManualCertificateForm form) {
        if (form == null) {
            return ManualCertificateForm.builder().build();
        }
        ManualCertificateForm copy = form.copy();
        if (copy.getPhysicalSpecifications() == null) {
            copy.setPhysicalSpecifications(new ArrayList<>());
        }
        if (copy.getTestingCycles() == null) {
            copy.setTestingCycles(new ArrayList<>());
        }
        if (copy.getRepeatabilityRows() == null) {
            copy.setRepeatabilityRows(new ArrayList<>());
        }
        return copy;
    }

    private String generateDraftId() {
        return "DRAFT-" + UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
    }

    private boolean hasText(String value) {
        return StringUtils.hasText(value);
    }

    private String normalizeActor(String actor) {
        return hasText(actor) ? actor.trim() : "system";
    }
}

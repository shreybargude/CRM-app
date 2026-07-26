package com.crm.certificate.manual.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.dto.PhysicalSpecificationRowForm;
import com.crm.certificate.manual.dto.RepeatabilityRowForm;
import com.crm.certificate.manual.dto.TestingCycleRowForm;
import com.crm.certificate.manual.model.ManualCertificateDraft;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ManualCertificateDraftServiceImplTest {

    private final ManualCertificateDraftServiceImpl service = new ManualCertificateDraftServiceImpl();

    @Test
    void saveDraftAssignsIdentifierAndCopiesForm() {
        ManualCertificateForm form = sampleForm();

        ManualCertificateDraft draft = service.saveDraft(form, "operator");

        assertThat(draft.draftId()).startsWith("DRAFT-");
        assertThat(draft.createdBy()).isEqualTo("operator");
        assertThat(draft.updatedBy()).isEqualTo("operator");
        assertThat(draft.form().getDraftId()).isEqualTo(draft.draftId());
        assertThat(draft.form().getCertificateNumber()).isEqualTo("CRM-HRBW-001");
    }

    @Test
    void updateDraftKeepsDraftIdentifier() {
        ManualCertificateDraft saved = service.saveDraft(sampleForm(), "operator");
        ManualCertificateForm updatedForm = sampleForm();
        updatedForm.setCertificateNumber("CRM-HRBW-002");

        ManualCertificateDraft updated = service.updateDraft(saved.draftId(), updatedForm, "reviewer");

        assertThat(updated.draftId()).isEqualTo(saved.draftId());
        assertThat(updated.createdBy()).isEqualTo("operator");
        assertThat(updated.updatedBy()).isEqualTo("reviewer");
        assertThat(updated.form().getCertificateNumber()).isEqualTo("CRM-HRBW-002");
    }

    @Test
    void listDraftsReturnsSavedDrafts() {
        ManualCertificateDraft saved = service.saveDraft(sampleForm(), "operator");

        assertThat(service.listDrafts())
            .hasSize(1)
            .first()
            .extracting(ManualCertificateDraft::draftId)
            .isEqualTo(saved.draftId());
    }

    @Test
    void deleteDraftRemovesSavedDraft() {
        ManualCertificateDraft saved = service.saveDraft(sampleForm(), "operator");

        service.deleteDraft(saved.draftId(), "operator");

        assertThat(service.findDraft(saved.draftId())).isEmpty();
    }

    private ManualCertificateForm sampleForm() {
        return ManualCertificateForm.builder()
            .certificateNumber("CRM-HRBW-001")
            .serialNumber("HRBW-001")
            .issueDate(LocalDate.of(2026, 7, 1))
            .certificateTypeCode("HRBW")
            .scale("Rockwell HRBW")
            .validity("12 months")
            .materialDescription("Certified reference hardness block")
            .manufactureDate(LocalDate.of(2026, 1, 1))
            .blockDimensions("64 mm x 64 mm x 14.5 mm")
            .manufacturerDetails("Reference program manufacturer")
            .purposeText("Purpose text")
            .applicationsText("Applications text")
            .measurementMethodText("Measurement method text")
            .characterizationText("Characterization text")
            .uncertaintyValue(new BigDecimal("0.5"))
            .uncertaintyExplanation("Uncertainty text")
            .uncertaintyEquationText("U = k x uc")
            .traceabilityText("Traceability text")
            .manufacturingText("Manufacturing text")
            .instructionsText("Instructions text")
            .markingText("Marking text")
            .storageText("Storage text")
            .generalCommentsText("General comments")
            .organizationName("CRM Laboratory")
            .organizationAddress("123 Laboratory Road")
            .organizationWebsite("https://crm.example.test")
            .organizationEmail("info@example.test")
            .organizationContacts("Metrology desk")
            .accreditationBody("NABL")
            .accreditationNumber("12345")
            .signatoryName("Dr. Ada")
            .signatoryTitle("Laboratory Director")
            .signatoryQualification("PhD")
            .assignedValue(new BigDecimal("90.0"))
            .averageValue(new BigDecimal("90.0"))
            .rangeOrRepeatability("Range 0.2 HRBW")
            .uncertaintyDisplayText("Expanded uncertainty +/-0.5 HRBW")
            .physicalSpecifications(List.of(PhysicalSpecificationRowForm.builder()
                .parameter("Diameter")
                .astmRequirement("64.0 mm")
                .isoIsRequirement("64.0 mm")
                .actualObservedValue("64.0 mm")
                .sequence(1)
                .visible(true)
                .build()))
            .testingCycles(List.of(TestingCycleRowForm.builder()
                .testCycle("Cycle 1")
                .tolerance("+/-0.5 HRBW")
                .sequence(1)
                .visible(true)
                .build()))
            .repeatabilityRows(List.of(RepeatabilityRowForm.builder()
                .location("Centre")
                .reading("90.2")
                .sequence(1)
                .visible(true)
                .build()))
            .build();
    }
}

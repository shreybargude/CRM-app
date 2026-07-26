package com.crm.certificate.manual.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ManualCertificateForm {

    private String draftId;

    private String certificateNumber;
    private String serialNumber;
    private LocalDate issueDate;
    private String certificateTypeCode;
    private String scale;
    private String validity;

    private String materialDescription;
    private LocalDate manufactureDate;
    private String blockDimensions;
    private String manufacturerDetails;

    private String purposeText;
    private String applicationsText;
    private String measurementMethodText;
    private String characterizationText;
    private BigDecimal uncertaintyValue;
    private String uncertaintyExplanation;
    private String uncertaintyEquationText;

    private String traceabilityText;
    private String manufacturingText;
    private String instructionsText;
    private String markingText;
    private String storageText;
    private String generalCommentsText;

    private String organizationName;
    private String organizationAddress;
    private String organizationWebsite;
    private String organizationEmail;
    private String organizationContacts;
    private String accreditationBody;
    private String accreditationNumber;

    private String signatoryName;
    private String signatoryTitle;
    private String signatoryQualification;

    private BigDecimal assignedValue;
    private BigDecimal averageValue;
    private String rangeOrRepeatability;
    private String uncertaintyDisplayText;

    @Builder.Default
    private List<PhysicalSpecificationRowForm> physicalSpecifications = new ArrayList<>();

    @Builder.Default
    private List<TestingCycleRowForm> testingCycles = new ArrayList<>();

    @Builder.Default
    private List<RepeatabilityRowForm> repeatabilityRows = new ArrayList<>();

    public ManualCertificateForm copy() {
        return ManualCertificateForm.builder()
            .draftId(draftId)
            .certificateNumber(certificateNumber)
            .serialNumber(serialNumber)
            .issueDate(issueDate)
            .certificateTypeCode(certificateTypeCode)
            .scale(scale)
            .validity(validity)
            .materialDescription(materialDescription)
            .manufactureDate(manufactureDate)
            .blockDimensions(blockDimensions)
            .manufacturerDetails(manufacturerDetails)
            .purposeText(purposeText)
            .applicationsText(applicationsText)
            .measurementMethodText(measurementMethodText)
            .characterizationText(characterizationText)
            .uncertaintyValue(uncertaintyValue)
            .uncertaintyExplanation(uncertaintyExplanation)
            .uncertaintyEquationText(uncertaintyEquationText)
            .traceabilityText(traceabilityText)
            .manufacturingText(manufacturingText)
            .instructionsText(instructionsText)
            .markingText(markingText)
            .storageText(storageText)
            .generalCommentsText(generalCommentsText)
            .organizationName(organizationName)
            .organizationAddress(organizationAddress)
            .organizationWebsite(organizationWebsite)
            .organizationEmail(organizationEmail)
            .organizationContacts(organizationContacts)
            .accreditationBody(accreditationBody)
            .accreditationNumber(accreditationNumber)
            .signatoryName(signatoryName)
            .signatoryTitle(signatoryTitle)
            .signatoryQualification(signatoryQualification)
            .assignedValue(assignedValue)
            .averageValue(averageValue)
            .rangeOrRepeatability(rangeOrRepeatability)
            .uncertaintyDisplayText(uncertaintyDisplayText)
            .physicalSpecifications(copyPhysicalSpecifications())
            .testingCycles(copyTestingCycles())
            .repeatabilityRows(copyRepeatabilityRows())
            .build();
    }

    public boolean hasDraftIdentifier() {
        return StringUtils.hasText(draftId);
    }

    public boolean hasIdentityValues() {
        return StringUtils.hasText(certificateNumber)
            || StringUtils.hasText(serialNumber)
            || issueDate != null
            || StringUtils.hasText(certificateTypeCode);
    }

    private List<PhysicalSpecificationRowForm> copyPhysicalSpecifications() {
        return physicalSpecifications == null ? List.of() : List.copyOf(physicalSpecifications);
    }

    private List<TestingCycleRowForm> copyTestingCycles() {
        return testingCycles == null ? List.of() : List.copyOf(testingCycles);
    }

    private List<RepeatabilityRowForm> copyRepeatabilityRows() {
        return repeatabilityRows == null ? List.of() : List.copyOf(repeatabilityRows);
    }
}

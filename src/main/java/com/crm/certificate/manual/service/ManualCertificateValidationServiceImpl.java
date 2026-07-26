package com.crm.certificate.manual.service;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.manual.dto.PhysicalSpecificationRowForm;
import com.crm.certificate.manual.dto.RepeatabilityRowForm;
import com.crm.certificate.manual.dto.TestingCycleRowForm;
import com.crm.certificate.manual.model.ManualCertificateReviewResult;
import com.crm.certificate.manual.model.ManualValidationMessage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ManualCertificateValidationServiceImpl implements ManualCertificateValidationService {

    private static final List<String> TERMINOLOGY_BLOCKLIST = List.of(
        "VICKERS",
        "DIAGONAL",
        "HV",
        "ISO 6507",
        "ASTM E384"
    );

    @Override
    public ManualCertificateReviewResult validateForReview(ManualCertificateForm form) {
        if (form == null) {
            return new ManualCertificateReviewResult(
                false,
                List.of("Certificate identity", "Scientific narrative", "Technical tables", "Organization details", "Signatory"),
                List.of(new ManualValidationMessage("FORM", "manualCertificateForm", "Manual certificate form is required.", "ERROR")),
                "Manual certificate form is missing."
            );
        }

        List<ManualValidationMessage> messages = new ArrayList<>();
        List<String> missingSections = new ArrayList<>();

        validateText(form.getCertificateNumber(), "IDENTITY", "certificateNumber", "Certificate number", messages, missingSections, "Certificate identity");
        validateText(form.getSerialNumber(), "IDENTITY", "serialNumber", "Serial number", messages, missingSections, "Certificate identity");
        validateText(form.getScale(), "IDENTITY", "scale", "Scale", messages, missingSections, "Certificate identity");
        validateText(form.getValidity(), "IDENTITY", "validity", "Validity", messages, missingSections, "Certificate identity");
        validateText(form.getCertificateTypeCode(), "IDENTITY", "certificateTypeCode", "Certificate type code", messages, missingSections, "Certificate identity");
        validateDate(form.getIssueDate(), "IDENTITY", "issueDate", "Issue date", messages, missingSections, "Certificate identity");
        validateText(form.getMaterialDescription(), "IDENTITY", "materialDescription", "Material description", messages, missingSections, "Certificate identity");
        validateDate(form.getManufactureDate(), "IDENTITY", "manufactureDate", "Manufacture date", messages, missingSections, "Certificate identity");
        validateText(form.getBlockDimensions(), "IDENTITY", "blockDimensions", "Block dimensions", messages, missingSections, "Certificate identity");
        validateText(form.getManufacturerDetails(), "IDENTITY", "manufacturerDetails", "RMP/manufacturer details", messages, missingSections, "Certificate identity");

        validateText(form.getPurposeText(), "NARRATIVE", "purposeText", "Purpose", messages, missingSections, "Scientific narrative");
        validateText(form.getApplicationsText(), "NARRATIVE", "applicationsText", "Applications", messages, missingSections, "Scientific narrative");
        validateText(form.getMeasurementMethodText(), "NARRATIVE", "measurementMethodText", "Measurement method", messages, missingSections, "Scientific narrative");
        validateText(form.getCharacterizationText(), "NARRATIVE", "characterizationText", "Characterization", messages, missingSections, "Scientific narrative");
        validateText(form.getUncertaintyExplanation(), "NARRATIVE", "uncertaintyExplanation", "Uncertainty explanation", messages, missingSections, "Scientific narrative");
        validateText(form.getUncertaintyEquationText(), "NARRATIVE", "uncertaintyEquationText", "Uncertainty equation", messages, missingSections, "Scientific narrative");
        validateText(form.getTraceabilityText(), "NARRATIVE", "traceabilityText", "Metrological traceability", messages, missingSections, "Scientific narrative");
        validateText(form.getManufacturingText(), "NARRATIVE", "manufacturingText", "Manufacturing", messages, missingSections, "Scientific narrative");
        validateText(form.getInstructionsText(), "NARRATIVE", "instructionsText", "Instructions for use", messages, missingSections, "Scientific narrative");
        validateText(form.getMarkingText(), "NARRATIVE", "markingText", "Marking", messages, missingSections, "Scientific narrative");
        validateText(form.getStorageText(), "NARRATIVE", "storageText", "Storage", messages, missingSections, "Scientific narrative");

        validateText(form.getOrganizationName(), "MASTER_DATA", "organizationName", "Organization name", messages, missingSections, "Organization details");
        validateText(form.getOrganizationAddress(), "MASTER_DATA", "organizationAddress", "Organization address", messages, missingSections, "Organization details");
        validateText(form.getOrganizationWebsite(), "MASTER_DATA", "organizationWebsite", "Organization website", messages, missingSections, "Organization details");
        validateText(form.getOrganizationEmail(), "MASTER_DATA", "organizationEmail", "Organization email", messages, missingSections, "Organization details");
        validateText(form.getOrganizationContacts(), "MASTER_DATA", "organizationContacts", "Organization contacts", messages, missingSections, "Organization details");
        validateText(form.getAccreditationBody(), "MASTER_DATA", "accreditationBody", "Accreditation body", messages, missingSections, "Organization details");
        validateText(form.getAccreditationNumber(), "MASTER_DATA", "accreditationNumber", "Accreditation number", messages, missingSections, "Organization details");

        validateText(form.getSignatoryName(), "MASTER_DATA", "signatoryName", "Signatory name", messages, missingSections, "Signatory");
        validateText(form.getSignatoryTitle(), "MASTER_DATA", "signatoryTitle", "Signatory title", messages, missingSections, "Signatory");
        validateText(form.getSignatoryQualification(), "MASTER_DATA", "signatoryQualification", "Signatory qualification", messages, missingSections, "Signatory");

        validateBigDecimal(form.getAssignedValue(), "SUMMARY", "assignedValue", "Assigned value", messages, missingSections, "Summary values");
        validateBigDecimal(form.getAverageValue(), "SUMMARY", "averageValue", "Average value", messages, missingSections, "Summary values");
        validateText(form.getRangeOrRepeatability(), "SUMMARY", "rangeOrRepeatability", "Range or repeatability", messages, missingSections, "Summary values");
        validateText(form.getUncertaintyDisplayText(), "SUMMARY", "uncertaintyDisplayText", "Uncertainty display text", messages, missingSections, "Summary values");

        validateRows(form.getPhysicalSpecifications(), "TECHNICAL_TABLE", "physicalSpecifications", "Physical specifications", messages, missingSections, row -> {
            validateText(row.getParameter(), "TECHNICAL_TABLE", "parameter", "Parameter", messages, missingSections, "Physical specifications");
            validateText(row.getAstmRequirement(), "TECHNICAL_TABLE", "astmRequirement", "ASTM requirement", messages, missingSections, "Physical specifications");
            validateText(row.getIsoIsRequirement(), "TECHNICAL_TABLE", "isoIsRequirement", "ISO/IS requirement", messages, missingSections, "Physical specifications");
            validateText(row.getActualObservedValue(), "TECHNICAL_TABLE", "actualObservedValue", "Actual observed value", messages, missingSections, "Physical specifications");
        });
        validateRows(form.getTestingCycles(), "TECHNICAL_TABLE", "testingCycles", "Testing cycles", messages, missingSections, row -> {
            validateText(row.getTestCycle(), "TECHNICAL_TABLE", "testCycle", "Test cycle", messages, missingSections, "Testing cycles");
            validateText(row.getTolerance(), "TECHNICAL_TABLE", "tolerance", "Tolerance", messages, missingSections, "Testing cycles");
        });
        validateRows(form.getRepeatabilityRows(), "TECHNICAL_TABLE", "repeatabilityRows", "Repeatability measurements", messages, missingSections, row -> {
            validateText(row.getLocation(), "TECHNICAL_TABLE", "location", "Location", messages, missingSections, "Repeatability measurements");
            validateText(row.getReading(), "TECHNICAL_TABLE", "reading", "Rockwell HRBW reading", messages, missingSections, "Repeatability measurements");
        });

        validateTerminology(form, messages);

        boolean complete = messages.stream().noneMatch(message -> "ERROR".equalsIgnoreCase(message.severity()));
        String summary = complete
            ? "Manual HRBW certificate review is complete."
            : "Manual HRBW certificate review has " + messages.size() + " validation issue(s).";

        return new ManualCertificateReviewResult(
            complete,
            List.copyOf(missingSections.stream().distinct().toList()),
            List.copyOf(messages),
            summary
        );
    }

    private <T> void validateRows(
        List<T> rows,
        String step,
        String field,
        String sectionLabel,
        List<ManualValidationMessage> messages,
        List<String> missingSections,
        java.util.function.Consumer<T> rowValidator
    ) {
        if (rows == null || rows.stream().filter(Objects::nonNull).filter(this::isRowVisible).findAny().isEmpty()) {
            messages.add(new ManualValidationMessage(step, field, sectionLabel + " are required.", "ERROR"));
            missingSections.add(sectionLabel);
            return;
        }
        for (T row : rows) {
            if (row == null || !isRowVisible(row)) {
                continue;
            }
            rowValidator.accept(row);
        }
    }

    private boolean isRowVisible(Object row) {
        if (row instanceof PhysicalSpecificationRowForm physical) {
            return Boolean.TRUE.equals(physical.getVisible());
        }
        if (row instanceof TestingCycleRowForm testingCycle) {
            return Boolean.TRUE.equals(testingCycle.getVisible());
        }
        if (row instanceof RepeatabilityRowForm repeatability) {
            return Boolean.TRUE.equals(repeatability.getVisible());
        }
        return true;
    }

    private void validateText(
        String value,
        String step,
        String field,
        String label,
        List<ManualValidationMessage> messages,
        List<String> missingSections,
        String sectionLabel
    ) {
        if (!StringUtils.hasText(value)) {
            messages.add(new ManualValidationMessage(step, field, label + " is required.", "ERROR"));
            missingSections.add(sectionLabel);
        }
    }

    private void validateDate(
        Object value,
        String step,
        String field,
        String label,
        List<ManualValidationMessage> messages,
        List<String> missingSections,
        String sectionLabel
    ) {
        if (value == null) {
            messages.add(new ManualValidationMessage(step, field, label + " is required.", "ERROR"));
            missingSections.add(sectionLabel);
        }
    }

    private void validateBigDecimal(
        java.math.BigDecimal value,
        String step,
        String field,
        String label,
        List<ManualValidationMessage> messages,
        List<String> missingSections,
        String sectionLabel
    ) {
        if (value == null) {
            messages.add(new ManualValidationMessage(step, field, label + " is required.", "ERROR"));
            missingSections.add(sectionLabel);
        }
    }

    private void validateTerminology(ManualCertificateForm form, List<ManualValidationMessage> messages) {
        Stream.of(
                form.getScale(),
                form.getPurposeText(),
                form.getApplicationsText(),
                form.getMeasurementMethodText(),
                form.getCharacterizationText(),
                form.getUncertaintyExplanation(),
                form.getUncertaintyEquationText(),
                form.getTraceabilityText(),
                form.getManufacturingText(),
                form.getInstructionsText(),
                form.getMarkingText(),
                form.getStorageText(),
                form.getGeneralCommentsText(),
                form.getManufacturerDetails(),
                form.getOrganizationContacts()
            )
            .filter(StringUtils::hasText)
            .forEach(value -> {
                String upper = value.toUpperCase(Locale.ROOT);
                for (String forbidden : TERMINOLOGY_BLOCKLIST) {
                    if (upper.contains(forbidden)) {
                        messages.add(new ManualValidationMessage(
                            "TERMINOLOGY",
                            "manualCertificateForm",
                            "Incompatible HRBW terminology detected: " + forbidden + ".",
                            "ERROR"
                        ));
                    }
                }
            });

        if (StringUtils.hasText(form.getScale()) && !form.getScale().toUpperCase(Locale.ROOT).contains("HRBW")) {
            messages.add(new ManualValidationMessage(
                "TERMINOLOGY",
                "scale",
                "Scale must remain HRBW-compatible.",
                "ERROR"
            ));
        }
    }
}

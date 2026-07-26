package com.crm.certificate.manual.model;

public record ManualValidationMessage(
    String step,
    String field,
    String message,
    String severity
) {
}

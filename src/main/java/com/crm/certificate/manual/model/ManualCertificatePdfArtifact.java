package com.crm.certificate.manual.model;

public record ManualCertificatePdfArtifact(
    byte[] pdfBytes,
    String fileName,
    String contentType,
    Long certificateId,
    Integer fileVersion
) {
}

package com.crm.certificate.report.context;

public record VerificationInformation(
    String verificationUrl,
    String qrPayload,
    String certificateNumber,
    String templateCode
) {
}

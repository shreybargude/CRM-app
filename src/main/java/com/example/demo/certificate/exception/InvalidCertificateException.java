package com.example.demo.certificate.exception;

import java.util.List;

/**
 * Exception thrown when certificate data is invalid or violates business rules.
 * HTTP 400 - Bad Request
 */
public class InvalidCertificateException extends CertificateException {

    private static final long serialVersionUID = 1L;

    private List<String> violations;

    public InvalidCertificateException(String message) {
        super(message);
    }

    public InvalidCertificateException(String message, List<String> violations) {
        super(message);
        this.violations = violations;
    }

    public InvalidCertificateException(String message, Throwable cause) {
        super(message, cause);
    }

    public List<String> getViolations() {
        return violations;
    }

    public void setViolations(List<String> violations) {
        this.violations = violations;
    }
}

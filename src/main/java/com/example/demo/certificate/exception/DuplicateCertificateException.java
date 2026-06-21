package com.example.demo.certificate.exception;

/**
 * Exception thrown when duplicate certificate data violates unique constraints.
 * HTTP 409 - Conflict
 */
public class DuplicateCertificateException extends CertificateException {

    private static final long serialVersionUID = 1L;

    public DuplicateCertificateException(String field, String value) {
        super("Certificate with " + field + " '" + value + "' already exists");
    }

    public DuplicateCertificateException(String message) {
        super(message);
    }
}

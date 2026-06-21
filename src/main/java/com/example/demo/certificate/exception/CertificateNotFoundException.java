package com.example.demo.certificate.exception;

/**
 * Exception thrown when a certificate is not found.
 * HTTP 404 - Not Found
 */
public class CertificateNotFoundException extends CertificateException {

    private static final long serialVersionUID = 1L;

    public CertificateNotFoundException(Long id) {
        super("Certificate not found with ID: " + id);
    }

    public CertificateNotFoundException(String certificateNumber) {
        super("Certificate not found: " + certificateNumber);
    }

    public CertificateNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

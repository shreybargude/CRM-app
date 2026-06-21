package com.example.demo.certificate.exception;

/**
 * Exception thrown when a certificate template is not found.
 * HTTP 404 - Not Found
 */
public class TemplateNotFoundException extends CertificateException {

    private static final long serialVersionUID = 1L;

    public TemplateNotFoundException(Long id) {
        super("Certificate template not found with ID: " + id);
    }

    public TemplateNotFoundException(String code) {
        super("Certificate template not found with code: " + code);
    }
}

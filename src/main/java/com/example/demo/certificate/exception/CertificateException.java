package com.example.demo.certificate.exception;

/**
 * Base exception for certificate operations.
 * All certificate-related exceptions inherit from this.
 */
public class CertificateException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CertificateException(String message) {
        super(message);
    }

    public CertificateException(String message, Throwable cause) {
        super(message, cause);
    }

    public CertificateException(Throwable cause) {
        super(cause);
    }
}

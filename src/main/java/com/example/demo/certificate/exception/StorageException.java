package com.example.demo.certificate.exception;

/**
 * Exception thrown when file storage operations fail.
 * HTTP 507 - Insufficient Storage or 500 - Internal Server Error
 */
public class StorageException extends CertificateException {

    private static final long serialVersionUID = 1L;

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public StorageException(Throwable cause) {
        super(cause);
    }
}

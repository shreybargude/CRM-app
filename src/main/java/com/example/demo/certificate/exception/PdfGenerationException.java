package com.example.demo.certificate.exception;

/**
 * Exception thrown when PDF generation or report processing fails.
 * HTTP 500 - Internal Server Error
 */
public class PdfGenerationException extends CertificateException {

    private static final long serialVersionUID = 1L;

    public PdfGenerationException(Long certificateId, String message) {
        super("PDF generation failed for certificate " + certificateId + ": " + message);
    }

    public PdfGenerationException(String message) {
        super(message);
    }

    public PdfGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}

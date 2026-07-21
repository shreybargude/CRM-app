package com.crm.certificate.reportcontent.exception;

public abstract class ReportContentException extends RuntimeException {

    protected ReportContentException(String message) {
        super(message);
    }

    protected ReportContentException(String message, Throwable cause) {
        super(message, cause);
    }
}

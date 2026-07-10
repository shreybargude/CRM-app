package com.crm.certificate.service;

public final class AuditActions {

    public static final String SYSTEM_ACTOR = "system";
    public static final String CREATE = "CREATE";
    public static final String UPDATE = "UPDATE";
    public static final String VIEW = "VIEW";
    public static final String SEARCH = "SEARCH";
    public static final String ARCHIVE = "ARCHIVE";
    public static final String DEACTIVATE = "DEACTIVATE";
    public static final String ACTIVATE = "ACTIVATE";
    public static final String ENABLE = "ENABLE";
    public static final String DISABLE = "DISABLE";
    public static final String UPLOAD = "UPLOAD";
    public static final String UPLOAD_SIGNATURE = "UPLOAD_SIGNATURE";
    public static final String PREVIEW = "PREVIEW";
    public static final String REORDER = "REORDER";
    public static final String REVOKE = "REVOKE";
    public static final String VERIFY = "VERIFY";
    public static final String GENERATE_PDF = "GENERATE_PDF";
    public static final String DOWNLOAD_PDF = "DOWNLOAD_PDF";
    public static final String PRINT_PDF = "PRINT_PDF";

    /**
     * @deprecated Use {@link #GENERATE_PDF} instead.
     */
    @Deprecated(forRemoval = false)
    public static final String PDF_GENERATED = GENERATE_PDF;

    /**
     * @deprecated Use {@link #VIEW} for previewed PDF responses.
     */
    @Deprecated(forRemoval = false)
    public static final String PDF_PREVIEWED = VIEW;

    /**
     * @deprecated Use {@link #DOWNLOAD_PDF} instead.
     */
    @Deprecated(forRemoval = false)
    public static final String PDF_DOWNLOADED = DOWNLOAD_PDF;

    /**
     * @deprecated Use {@link #PRINT_PDF} instead.
     */
    @Deprecated(forRemoval = false)
    public static final String PDF_PRINTED = PRINT_PDF;

    private AuditActions() {
    }
}



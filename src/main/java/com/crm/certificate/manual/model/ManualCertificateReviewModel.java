package com.crm.certificate.manual.model;

import com.crm.certificate.manual.dto.ManualCertificateForm;
import com.crm.certificate.report.context.CertificateReportContext;
import com.crm.certificate.reportcontent.model.ComposedReportSection;
import com.crm.certificate.reportcontent.model.RenderedReportSection;
import java.util.List;

public record ManualCertificateReviewModel(
    ManualCertificateForm form,
    ManualCertificateReviewResult reviewResult,
    CertificateReportContext reportContext,
    List<ComposedReportSection> composedSections,
    List<RenderedReportSection> renderedSections
) {
}

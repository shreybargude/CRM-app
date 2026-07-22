package com.crm.certificate.reportcontent.dto;

import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ReportContentForm {

    private Long definitionId;
    private Long versionId;
    private Integer versionNumber;

    @NotBlank(message = "Content code is required")
    @Size(max = 100, message = "Content code must be 100 characters or fewer")
    private String contentCode;

    @NotBlank(message = "Content name is required")
    @Size(max = 255, message = "Content name must be 255 characters or fewer")
    private String contentName;

    @NotNull(message = "Content scope is required")
    private ReportContentScope contentScope;

    private Long certificateTypeId;

    @NotNull(message = "Report section is required")
    private Long reportSectionId;

    @NotNull(message = "Section requirement is required")
    private SectionRequirement sectionRequirement;

    @NotNull(message = "Render type is required")
    private ReportRenderType renderType;

    @Builder.Default
    private Boolean visible = true;

    @Builder.Default
    private Boolean active = true;

    @NotNull(message = "Display order is required")
    @Min(value = 1, message = "Display order must be a positive integer")
    private Integer displayOrder;

    @NotNull(message = "Content format is required")
    private ReportContentFormat contentFormat;

    @Size(max = 255, message = "Title must be 255 characters or fewer")
    private String title;

    @Size(max = 1000, message = "Summary must be 1000 characters or fewer")
    private String summary;

    @Size(max = 20000, message = "Rich text content must be 20000 characters or fewer")
    private String richTextContent;

    @NotNull(message = "Version status is required")
    private ReportContentStatus status;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate effectiveFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate effectiveTo;

    @Valid
    @Builder.Default
    private List<ReportContentBlockForm> blocks = new ArrayList<>();
}

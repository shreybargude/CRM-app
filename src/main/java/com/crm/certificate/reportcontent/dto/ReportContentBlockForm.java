package com.crm.certificate.reportcontent.dto;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportContentBlockForm {

    private Long id;

    private ReportContentBlockType blockType;

    @Min(value = 1, message = "Block sequence must be a positive integer")
    private Integer sequence;

    @Size(max = 8000, message = "Block text must be 8000 characters or fewer")
    private String textContent;

    @Min(value = 1, message = "Bullet level must be a positive integer")
    private Integer bulletLevel;

    @Builder.Default
    private Boolean visible = true;

    @Size(max = 500, message = "Image path must be 500 characters or fewer")
    private String imagePath;

    @Size(max = 100, message = "Content type must be 100 characters or fewer")
    private String contentType;

    @Size(max = 255, message = "Alt text must be 255 characters or fewer")
    private String altText;
}

package com.crm.certificate.reportcontent.entity;

import com.crm.certificate.reportcontent.enums.ReportContentFormat;
import com.crm.certificate.reportcontent.enums.ReportContentStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "report_content_versions",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_report_content_versions_definition_version",
            columnNames = {"report_content_definition_id", "version_number"}
        )
    },
    indexes = {
        @Index(name = "idx_report_content_versions_definition_status", columnList = "report_content_definition_id, status"),
        @Index(name = "idx_report_content_versions_effective_from", columnList = "effective_from"),
        @Index(name = "idx_report_content_versions_effective_to", columnList = "effective_to"),
        @Index(name = "idx_report_content_versions_status_effective", columnList = "status, effective_from, effective_to")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportContentVersionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_content_definition_id", nullable = false)
    private ReportContentDefinitionEntity reportContentDefinition;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ReportContentStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_format", nullable = false, length = 50)
    private ReportContentFormat contentFormat;

    @Column(name = "title", length = 255)
    private String title;

    @Column(name = "summary", length = 1000)
    private String summary;

    @Lob
    @Column(name = "rich_text_content", columnDefinition = "MEDIUMTEXT")
    private String richTextContent;

    @Column(name = "approved_by", length = 255)
    private String approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "effective_from")
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;

    @OneToMany(mappedBy = "reportContentVersion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sequence ASC, id ASC")
    @Builder.Default
    private List<ReportContentBlockEntity> blocks = new ArrayList<>();
}

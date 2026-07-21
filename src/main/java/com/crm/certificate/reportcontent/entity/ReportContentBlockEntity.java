package com.crm.certificate.reportcontent.entity;

import com.crm.certificate.reportcontent.enums.ReportContentBlockType;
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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(
    name = "report_content_blocks",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_report_content_blocks_version_sequence",
            columnNames = {"report_content_version_id", "sequence"}
        )
    },
    indexes = {
        @Index(name = "idx_report_content_blocks_version_sequence", columnList = "report_content_version_id, sequence"),
        @Index(name = "idx_report_content_blocks_block_type", columnList = "block_type")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportContentBlockEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_content_version_id", nullable = false)
    private ReportContentVersionEntity reportContentVersion;

    @Enumerated(EnumType.STRING)
    @Column(name = "block_type", nullable = false, length = 50)
    private ReportContentBlockType blockType;

    @Column(name = "sequence", nullable = false)
    private Integer sequence;

    @Lob
    @Column(name = "text_content", columnDefinition = "MEDIUMTEXT")
    private String textContent;

    @Column(name = "bullet_level")
    private Integer bulletLevel;

    @Builder.Default
    @Column(name = "visible", nullable = false)
    private Boolean visible = true;

    @Column(name = "image_path", length = 500)
    private String imagePath;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "alt_text", length = 255)
    private String altText;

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
}

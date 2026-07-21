package com.crm.certificate.reportcontent.entity;

import com.crm.certificate.admin.entity.CertificateTypeEntity;
import com.crm.certificate.admin.entity.ReportSectionDefinitionEntity;
import com.crm.certificate.reportcontent.enums.ReportContentScope;
import com.crm.certificate.reportcontent.enums.ReportRenderType;
import com.crm.certificate.reportcontent.enums.SectionRequirement;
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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
    name = "report_content_definitions",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_report_content_definitions_content_code", columnNames = "content_code")
    },
    indexes = {
        @Index(name = "idx_report_content_definitions_scope_section", columnList = "content_scope, report_section_id"),
        @Index(name = "idx_report_content_definitions_certificate_type", columnList = "certificate_type_id"),
        @Index(name = "idx_report_content_definitions_display_order", columnList = "display_order"),
        @Index(name = "idx_report_content_definitions_render_type", columnList = "render_type")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportContentDefinitionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content_code", nullable = false, length = 100)
    private String contentCode;

    @Column(name = "content_name", nullable = false, length = 255)
    private String contentName;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_scope", nullable = false, length = 50)
    private ReportContentScope contentScope;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certificate_type_id")
    private CertificateTypeEntity certificateType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_section_id", nullable = false)
    private ReportSectionDefinitionEntity reportSection;

    @Enumerated(EnumType.STRING)
    @Column(name = "section_requirement", nullable = false, length = 50)
    private SectionRequirement sectionRequirement;

    @Enumerated(EnumType.STRING)
    @Column(name = "render_type", nullable = false, length = 50)
    private ReportRenderType renderType;

    @Builder.Default
    @Column(name = "visible", nullable = false)
    private Boolean visible = true;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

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

    @OneToMany(mappedBy = "reportContentDefinition", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("versionNumber ASC, id ASC")
    @Builder.Default
    private List<ReportContentVersionEntity> versions = new ArrayList<>();
}

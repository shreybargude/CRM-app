package com.crm.certificate.admin.entity;
import jakarta.persistence.*; import java.time.LocalDateTime; import lombok.*; import org.hibernate.annotations.CreationTimestamp; import org.hibernate.annotations.UpdateTimestamp;
@Entity @Table(name="report_section_definitions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReportSectionDefinitionEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="section_code", nullable=false) private String sectionCode;
 @Column(name="section_name", nullable=false) private String sectionName;
 @Column(length=1000) private String description;
 @Column(name="display_order", nullable=false) private Integer displayOrder;
 @Column(nullable=false) @Builder.Default private Boolean enabled=true;
 @Column(name="required_flag", nullable=false) @Builder.Default private Boolean requiredFlag=false;
 @Column(nullable=false) @Builder.Default private Boolean visible=true;
 @Column(name="certificate_types_supported", length=1000) private String certificateTypesSupported;
 @Column(nullable=false) @Builder.Default private Boolean active=true;
 @CreationTimestamp @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
 @UpdateTimestamp @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;
 @Column(name="created_by") private String createdBy;
 @Column(name="updated_by") private String updatedBy;
}

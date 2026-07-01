package com.crm.certificate.admin.entity;
import jakarta.persistence.*; import java.time.LocalDateTime; import lombok.*; import org.hibernate.annotations.CreationTimestamp; import org.hibernate.annotations.UpdateTimestamp;
@Entity @Table(name="watermark_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WatermarkProfileEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="watermark_code", nullable=false) private String watermarkCode;
 @Column(name="display_text", nullable=false) private String displayText;
 @Column(length=1000) private String description;
 @Column(name="watermark_image_path") private String watermarkImagePath;
 @Column(name="watermark_content_type") private String watermarkContentType;
 @Column(nullable=false) @Builder.Default private Boolean active=true;
 @Column(name="display_order", nullable=false) private Integer displayOrder;
 @CreationTimestamp @Column(name="created_at", nullable=false, updatable=false) private LocalDateTime createdAt;
 @UpdateTimestamp @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;
 @Column(name="created_by") private String createdBy;
 @Column(name="updated_by") private String updatedBy;
}

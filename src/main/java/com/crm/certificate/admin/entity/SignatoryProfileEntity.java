package com.crm.certificate.admin.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity @Table(name = "signatory_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SignatoryProfileEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String title;
    @Column(nullable = false) private String qualification;
    @Column(name = "signature_asset_path") private String signatureAssetPath;
    @Column(name = "signature_content_type") private String signatureContentType;
    @Column(name = "approval_status") private String approvalStatus;
    @Column(nullable = false) @Builder.Default private Boolean active = true;
    @Column(name = "display_order", nullable = false) private Integer displayOrder;
    @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @UpdateTimestamp @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
    @Column(name = "created_by") private String createdBy;
    @Column(name = "updated_by") private String updatedBy;
}

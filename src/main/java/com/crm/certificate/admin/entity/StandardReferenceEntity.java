package com.crm.certificate.admin.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity @Table(name = "standards_references")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StandardReferenceEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "standard_code", nullable = false, length = 100) private String standardCode;
    @Column(name = "revision", nullable = false, length = 100) private String revision;
    @Column(name = "standard_title", nullable = false, length = 255) private String standardTitle;
    @Column(name = "standard_body", nullable = false, length = 255) private String standardBody;
    @Column(name = "effective_date") private LocalDate effectiveDate;
    @Column(name = "description", length = 1000) private String description;
    @Column(name = "active", nullable = false) @Builder.Default private Boolean active = true;
    @Column(name = "display_order", nullable = false) private Integer displayOrder;
    @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @UpdateTimestamp @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
    @Column(name = "created_by") private String createdBy;
    @Column(name = "updated_by") private String updatedBy;
}

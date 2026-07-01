package com.crm.certificate.admin.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity @Table(name = "accreditation_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccreditationProfileEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "accreditation_body", nullable = false) private String accreditationBody;
    @Column(name = "accreditation_number", nullable = false) private String accreditationNumber;
    @Column(nullable = false, length = 1000) private String scope;
    @Column(name = "effective_date") private LocalDate effectiveDate;
    @Column(name = "expiry_date") private LocalDate expiryDate;
    @Column(nullable = false) @Builder.Default private Boolean active = true;
    @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @UpdateTimestamp @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
    @Column(name = "created_by") private String createdBy;
    @Column(name = "updated_by") private String updatedBy;
}

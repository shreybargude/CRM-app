package com.example.demo.certificate.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "certificates",
       indexes = {
           @Index(name = "idx_cert_issue_date", columnList = "issue_date"),
           @Index(name = "idx_cert_assigned_value", columnList = "assigned_value"),
           @Index(name = "idx_cert_template_id", columnList = "template_id"),
           @Index(name = "idx_cert_status", columnList = "status"),
           @Index(name = "idx_signatory", columnList = "authorized_signatory_name")
       },
       uniqueConstraints = {
           @UniqueConstraint(name = "uq_certificate_number", columnNames = {"certificate_number"}),
           @UniqueConstraint(name = "uq_serial_number", columnNames = {"serial_number"})
       }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "certificate_number", nullable = false, length = 100)
    private String certificateNumber;

    @NotBlank
    @Column(name = "serial_number", nullable = false, length = 100)
    private String serialNumber;

    @NotNull
    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @NotNull
    @Column(name = "assigned_value", nullable = false, precision = 18, scale = 6)
    private BigDecimal assignedValue;

    @NotNull
    @Column(name = "uncertainty", nullable = false, precision = 18, scale = 6)
    private BigDecimal uncertainty;

    @NotNull
    @Column(name = "diameter", nullable = false, precision = 12, scale = 6)
    private BigDecimal diameter;

    @NotNull
    @Column(name = "thickness", nullable = false, precision = 12, scale = 6)
    private BigDecimal thickness;

    @NotBlank
    @Column(name = "authorized_signatory_name", nullable = false, length = 255)
    private String authorizedSignatoryName;

    @Column(name = "authorized_signatory_title", length = 255)
    private String authorizedSignatoryTitle;

    @Column(name = "authorized_signatory_signature_path", length = 1024)
    private String authorizedSignatorySignaturePath;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id", nullable = false)
    private CertificateTemplate certificateTemplate;

    @NotNull
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private CertificateStatus status = CertificateStatus.DRAFT;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "certificate", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RepeatabilityMeasurement> repeatabilityMeasurements = new ArrayList<>();

    @OneToMany(mappedBy = "certificate", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CertificateFile> certificateFiles = new ArrayList<>();

    public void addMeasurement(RepeatabilityMeasurement measurement) {
    if (measurement != null) {
        measurement.setCertificate(this);
        this.repeatabilityMeasurements.add(measurement);
    }
    }

    public void addFile(CertificateFile file) {
    file.setCertificate(this);
    this.certificateFiles.add(file);
    }

    public void removeMeasurement(RepeatabilityMeasurement measurement) {
    measurement.setCertificate(null);
    this.repeatabilityMeasurements.remove(measurement);
    }

    public void removeFile(CertificateFile file) {
    file.setCertificate(null);
    this.certificateFiles.remove(file);
    }
}

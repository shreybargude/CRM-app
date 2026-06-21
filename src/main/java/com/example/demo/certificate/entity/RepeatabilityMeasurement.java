package com.example.demo.certificate.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "repeatability_measurements", indexes = {@Index(name = "idx_repeat_cert_id", columnList = "certificate_id")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepeatabilityMeasurement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certificate_id", nullable = false)
    private Certificate certificate;

    @NotNull
    @Column(name = "location", nullable = false, length = 255)
    private String location;

    @NotNull
    @Column(name = "diagonal_reading", nullable = false, precision = 18, scale = 6)
    private BigDecimal diagonalReading;

    @NotNull
    @Column(name = "hardness_value", nullable = false, precision = 18, scale = 6)
    private BigDecimal hardnessValue;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;
}

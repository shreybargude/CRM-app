package com.example.demo.certificate.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(
    name = "certificate_files",
    indexes = {
        @Index(
            name = "idx_certfile_certificate_id",
            columnList = "certificate_id"
        )
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_certificate_version",
            columnNames = {"certificate_id", "file_version"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CertificateFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certificate_id", nullable = false)
    private Certificate certificate;

    @Column(name = "file_name", nullable = false, length = 1024)
    private String fileName;

    @Column(name = "content_type", nullable = false, length = 255)
    private String contentType;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "storage_path", length = 2048)
    private String storagePath;

    @Column(name = "file_version", nullable = false)
    private Integer fileVersion;

    @CreationTimestamp
    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "file_blob")
    private byte[] fileBlob;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "created_by")
    private String createdBy;
}
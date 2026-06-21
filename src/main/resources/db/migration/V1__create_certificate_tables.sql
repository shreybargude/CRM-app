-- Flyway migration: Create certificate-related tables
-- MySQL 8 compatible

CREATE TABLE IF NOT EXISTS certificate_templates (
  id BIGINT NOT NULL AUTO_INCREMENT,
  template_code VARCHAR(100) NOT NULL,
  template_name VARCHAR(255) NOT NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  jrxml MEDIUMTEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  updated_by VARCHAR(255),
  PRIMARY KEY (id),
  UNIQUE KEY uq_certificate_template_code (template_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS certificates (
  id BIGINT NOT NULL AUTO_INCREMENT,
  certificate_number VARCHAR(100) NOT NULL,
  serial_number VARCHAR(100) NOT NULL,
  issue_date DATE NOT NULL,
  assigned_value DECIMAL(18,6) NOT NULL,
  uncertainty DECIMAL(18,6) NOT NULL,
  diameter DECIMAL(12,6) NOT NULL,
  thickness DECIMAL(12,6) NOT NULL,
  status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
  authorized_signatory_name VARCHAR(255) NOT NULL,
  authorized_signatory_title VARCHAR(255),
  authorized_signatory_signature_path VARCHAR(1024),
  template_id BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  updated_by VARCHAR(255),
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (id),
  UNIQUE KEY uq_certificate_number (certificate_number),
  UNIQUE KEY uq_serial_number (serial_number),
  KEY idx_cert_issue_date (issue_date),
  KEY idx_cert_assigned_value (assigned_value),
  KEY idx_cert_template_id (template_id),
  KEY idx_cert_status (status),
  KEY idx_signatory (authorized_signatory_name),
  CONSTRAINT fk_cert_template FOREIGN KEY (template_id) REFERENCES certificate_templates(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS certificate_files (
  id BIGINT NOT NULL AUTO_INCREMENT,
  certificate_id BIGINT NOT NULL,
  file_name VARCHAR(1024) NOT NULL,
  content_type VARCHAR(255) NOT NULL,
  file_size BIGINT,
  file_path VARCHAR(2048),
  file_version INT NOT NULL DEFAULT 1,
  generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  file_blob LONGBLOB,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  PRIMARY KEY (id),
  UNIQUE KEY uq_certificate_version (certificate_id, file_version),
  KEY idx_certfile_certificate_id (certificate_id),
  CONSTRAINT fk_certfile_certificate FOREIGN KEY (certificate_id) REFERENCES certificates(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS repeatability_measurements (
  id BIGINT NOT NULL AUTO_INCREMENT,
  certificate_id BIGINT NOT NULL,
  location VARCHAR(255) NOT NULL,
  diagonal_reading DECIMAL(18,6) NOT NULL,
  hardness_value DECIMAL(18,6) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  PRIMARY KEY (id),
  KEY idx_repeat_cert_id (certificate_id),
  CONSTRAINT fk_repeat_cert FOREIGN KEY (certificate_id) REFERENCES certificates(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS audit_events (
  id BIGINT NOT NULL AUTO_INCREMENT,
  certificate_id BIGINT,
  action VARCHAR(50) NOT NULL,
  actor VARCHAR(255) NOT NULL,
  event_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  details TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_audit_cert_id (certificate_id),
  KEY idx_audit_action (action),
  CONSTRAINT fk_audit_cert FOREIGN KEY (certificate_id) REFERENCES certificates(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Optional: ensure general fulltext or other indexes can be added later

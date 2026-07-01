CREATE TABLE IF NOT EXISTS standards_references (
  id BIGINT NOT NULL AUTO_INCREMENT,
  standard_code VARCHAR(100) NOT NULL,
  revision VARCHAR(100) NOT NULL,
  standard_title VARCHAR(255) NOT NULL,
  standard_body VARCHAR(255) NOT NULL,
  effective_date DATE NULL,
  description VARCHAR(1000) NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  display_order INT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  updated_by VARCHAR(255),
  PRIMARY KEY (id),
  UNIQUE KEY uq_standard_code_revision (standard_code, revision),
  UNIQUE KEY uq_standard_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS signatory_profiles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  title VARCHAR(255) NOT NULL,
  qualification VARCHAR(255) NOT NULL,
  signature_asset_path VARCHAR(500) NULL,
  signature_content_type VARCHAR(100) NULL,
  approval_status VARCHAR(50) NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  display_order INT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  updated_by VARCHAR(255),
  PRIMARY KEY (id),
  UNIQUE KEY uq_signatory_name (name),
  UNIQUE KEY uq_signatory_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS accreditation_profiles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  accreditation_body VARCHAR(255) NOT NULL,
  accreditation_number VARCHAR(255) NOT NULL,
  scope VARCHAR(1000) NOT NULL,
  effective_date DATE NULL,
  expiry_date DATE NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  updated_by VARCHAR(255),
  PRIMARY KEY (id),
  UNIQUE KEY uq_accreditation_number (accreditation_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

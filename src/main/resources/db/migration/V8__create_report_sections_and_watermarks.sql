CREATE TABLE IF NOT EXISTS report_section_definitions (
  id BIGINT NOT NULL AUTO_INCREMENT,
  section_code VARCHAR(100) NOT NULL,
  section_name VARCHAR(255) NOT NULL,
  description VARCHAR(1000),
  display_order INT NOT NULL,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  required_flag TINYINT(1) NOT NULL DEFAULT 0,
  visible TINYINT(1) NOT NULL DEFAULT 1,
  certificate_types_supported VARCHAR(1000),
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  updated_by VARCHAR(255),
  PRIMARY KEY (id),
  UNIQUE KEY uq_report_section_code (section_code),
  UNIQUE KEY uq_report_section_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS watermark_profiles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  watermark_code VARCHAR(100) NOT NULL,
  display_text VARCHAR(255) NOT NULL,
  description VARCHAR(1000),
  watermark_image_path VARCHAR(500),
  watermark_content_type VARCHAR(100),
  active TINYINT(1) NOT NULL DEFAULT 1,
  display_order INT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  created_by VARCHAR(255),
  updated_by VARCHAR(255),
  PRIMARY KEY (id),
  UNIQUE KEY uq_watermark_code (watermark_code),
  UNIQUE KEY uq_watermark_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

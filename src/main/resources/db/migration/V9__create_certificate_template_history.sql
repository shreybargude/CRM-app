CREATE TABLE IF NOT EXISTS certificate_template_history (
  id BIGINT NOT NULL AUTO_INCREMENT,
  template_id BIGINT NOT NULL,
  template_code VARCHAR(100) NOT NULL,
  template_name VARCHAR(255) NOT NULL,
  version VARCHAR(50),
  jrxml MEDIUMTEXT,
  effective_date DATE,
  published TINYINT(1) NOT NULL DEFAULT 0,
  active TINYINT(1) NOT NULL DEFAULT 1,
  preview_available TINYINT(1) NOT NULL DEFAULT 0,
  notes VARCHAR(1000),
  snapshot_action VARCHAR(50) NOT NULL,
  created_by VARCHAR(255),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_template_history_template_id_created_at (template_id, created_at),
  CONSTRAINT fk_template_history_template FOREIGN KEY (template_id) REFERENCES certificate_templates(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

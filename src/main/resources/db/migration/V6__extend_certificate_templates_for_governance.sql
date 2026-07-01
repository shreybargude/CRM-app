ALTER TABLE certificate_templates ADD COLUMN version VARCHAR(50) NULL;
ALTER TABLE certificate_templates ADD COLUMN effective_date DATE NULL;
ALTER TABLE certificate_templates ADD COLUMN published TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE certificate_templates ADD COLUMN preview_available TINYINT(1) NOT NULL DEFAULT 0;
ALTER TABLE certificate_templates ADD COLUMN notes VARCHAR(1000) NULL;

CREATE INDEX idx_certificate_templates_code_active ON certificate_templates (template_code, active);
CREATE INDEX idx_certificate_templates_code_version ON certificate_templates (template_code, version);

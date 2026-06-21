-- Flyway Migration: Insert Default Certificate Templates

INSERT INTO certificate_templates
(
    template_code,
    template_name,
    active,
    created_by,
    updated_by
)
SELECT
    'HV1',
    'Vickers Hardness HV1',
    1,
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE template_code = 'HV1'
);

INSERT INTO certificate_templates
(
    template_code,
    template_name,
    active,
    created_by,
    updated_by
)
SELECT
    'HV5',
    'Vickers Hardness HV5',
    1,
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE template_code = 'HV5'
);

INSERT INTO certificate_templates
(
    template_code,
    template_name,
    active,
    created_by,
    updated_by
)
SELECT
    'HV10',
    'Vickers Hardness HV10',
    1,
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE template_code = 'HV10'
);

INSERT INTO certificate_templates
(
    template_code,
    template_name,
    active,
    created_by,
    updated_by
)
SELECT
    'HRC',
    'Rockwell Hardness HRC',
    1,
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE template_code = 'HRC'
);

INSERT INTO certificate_templates
(
    template_code,
    template_name,
    active,
    created_by,
    updated_by
)
SELECT
    'HRB',
    'Rockwell Hardness HRB',
    1,
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE template_code = 'HRB'
);

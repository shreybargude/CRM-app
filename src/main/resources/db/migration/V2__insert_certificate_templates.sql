-- Flyway Migration: Insert Default Certificate Templates

INSERT INTO certificate_templates
(
    code,
    name,
    created_by,
    updated_by
)
SELECT
    'HV1',
    'Vickers Hardness HV1',
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE code = 'HV1'
);

INSERT INTO certificate_templates
(
    code,
    name,
    created_by,
    updated_by
)
SELECT
    'HV5',
    'Vickers Hardness HV5',
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE code = 'HV5'
);

INSERT INTO certificate_templates
(
    code,
    name,
    created_by,
    updated_by
)
SELECT
    'HV10',
    'Vickers Hardness HV10',
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE code = 'HV10'
);

INSERT INTO certificate_templates
(
    code,
    name,
    created_by,
    updated_by
)
SELECT
    'HRC',
    'Rockwell Hardness HRC',
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE code = 'HRC'
);

INSERT INTO certificate_templates
(
    code,
    name,
    created_by,
    updated_by
)
SELECT
    'HRB',
    'Rockwell Hardness HRB',
    'SYSTEM',
    'SYSTEM'
WHERE NOT EXISTS (
    SELECT 1 FROM certificate_templates WHERE code = 'HRB'
);
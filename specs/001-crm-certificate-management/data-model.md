# Data Model: CRM Certificate Management System

## Entities

### Certificate

- `id` (Long, primary key)
- `certificateNumber` (String, required, unique)
- `serialNumber` (String, required, unique)
- `issueDate` (LocalDate, required)
- `assignedValue` (BigDecimal, required)
- `uncertainty` (BigDecimal, required)
- `diameter` (BigDecimal, required)
- `thickness` (BigDecimal, required)
- `status` (CertificateStatus, required)
- `certificateTemplate` (CertificateTemplate, required)
- `authorizedSignatoryName` (String, required)
- `authorizedSignatoryTitle` (String, optional)
- `authorizedSignatorySignaturePath` (String, optional)
- `createdAt` (OffsetDateTime, required)
- `updatedAt` (OffsetDateTime, required)
- `repeatabilityMeasurements` (List<RepeatabilityMeasurement>)

### RepeatabilityMeasurement

- `id` (Long, primary key)
- `certificate` (Certificate, many-to-one)
- `location` (String, required)
- `diagonalReading` (BigDecimal, required)
- `hardnessValue` (BigDecimal, required)

### AuditEvent

- `id` (Long, primary key)
- `certificate` (Certificate, optional; many-to-one)
- `action` (String, required) — e.g. `CREATE`, `UPDATE`, `GENERATE_PDF`, `DOWNLOAD_PDF`, `PRINT_PDF`
- `actor` (String, required) — user identifier or operator name
- `timestamp` (OffsetDateTime, required)
- `details` (String, optional) — optional text describing the event

### CertificateTemplate

- `id` (Long, primary key)
- `templateCode` (String, unique)
- `templateName` (String)
- `active` (Boolean)

Examples:
HV1
HV5
HV10
HRC
HRB

### CertificateFile

- `id` (Long, primary key)
- `certificate` (Certificate, many-to-one)
- `fileName` (String)
- `filePath` (String)
- `fileVersion` (Integer)
- `generatedAt` (OffsetDateTime)

### CertificateStatus

- DRAFT
- APPROVED
- PDF_GENERATED
- ARCHIVED

## Relationships

- Certificate has a one-to-many relationship to RepeatabilityMeasurement.
- AuditEvent optionally references Certificate to preserve event history without requiring the certificate to be present for unrelated events.
-Certificate -> ManyToOne -> CertificateTemplate
-Certificate -> OneToMany -> CertificateFile

## Reason

Generate PDF
↓
Store PDF
↓
Download later

## Validation Rules

- Certificate Number and Serial Number are mandatory and unique.
- Issue Date is mandatory and should represent the certificate issue date.
- Assigned Value, Uncertainty, Diameter, Thickness, Diagonal Reading, and Hardness Value are required numeric values.
- RepeatabilityMeasurement entries must include Location, Diagonal Reading, and Hardness Value.
- The certificate save operation must reject missing required fields and invalid numeric data.

## State Transitions

- `DRAFT -> APPROVED`
- `APPROVED -> PDF_GENERATED`
- `PDF_GENERATED -> ARCHIVED`
- PDF generation creates an audit event and transitions the certificate from APPROVED to PDF_GENERATED.

## Certificate Number Format

Example:
DMT/HV1/2026/001

Pattern:
LAB_CODE/TEMPLATE/YEAR/RUNNING_NUMBER

## Searchable Fields

- Certificate Number
- Serial Number
- Issue Date
- Assigned Value
- Authorized Signatory Name
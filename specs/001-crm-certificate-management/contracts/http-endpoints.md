# HTTP Endpoint Contract: CRM Certificate Management System

## Endpoints

### GET /certificates

- Description: Show the certificate list page.
- Response: HTML page rendered with a searchable certificate list.

### GET /certificates/search

- Description: Search certificates by query terms.
- Query Parameters:
  - certificateNumber
  - serialNumber
  - issueDate
  - status
- Response: HTML page with filtered certificate results.

### GET /certificates/new

- Description: Show the certificate creation form.
- Response: HTML form for creating a new certificate.

### POST /certificates

- Description: Submit a new certificate.
- Request Body: form-encoded fields:
  - `certificateNumber`
  - `serialNumber`
  - `issueDate`
  - `assignedValue`
  - `uncertainty`
  - `diameter`
  - `thickness`
  - `templateCode`                      
  - `authorizedSignatoryName`
  - `authorizedSignatoryTitle`
  - `authorizedSignatorySignaturePath`
  - `repeatabilityMeasurements[0].location`
  - `repeatabilityMeasurements[0].diagonalReading`
  - `repeatabilityMeasurements[0].hardnessValue`
  - `repeatabilityMeasurements[1].location` ...
- Response: redirect to `/certificates/{id}` on success or redisplay the form with validation errors.

### GET /certificates/{id}

- Description: Show certificate details.
- Response: HTML page with the full certificate record and action buttons for PDF generation, download, and print.

### GET /certificates/{id}/edit

- Description: Show the certificate edit form.
- Response: HTML form populated with existing certificate values.

### POST /certificates/{id}/edit

- Description: Submit updates to an existing certificate.
- Request Body: same form fields as certificate creation.
- Response: redirect to `/certificates/{id}` on success or redisplay the form with validation errors.

### GET /certificates/{id}/pdf

- Description: Generate an A4 PDF certificate preview or content stream.
- Response: PDF content with headers `Content-Type: application/pdf; charset=utf-8`.

### GET /certificates/{id}/pdf/download

- Description: Download the generated certificate PDF.
- Response: PDF attachment header and content.

### GET /certificates/{id}/files

- Description: List all generated PDF versions for a certificate.
Response: List all generated PDF versions
  - fileName
  - fileVersion
  - generatedAt
 

### GET /certificates/{id}/pdf/print

- Description: Open the print-ready PDF flow for browser printing.
- Response: PDF content or a page that triggers the browser print dialog with an A4-ready layout.

### GET /verify/{certificateNumber}

- Description: Verify authenticity of a certificate.
- Response:
  - certificateNumber
  - issueDate
  - status
  - templateCode
  - validityStatus

## Data Contract

- Certificate record includes the following fields:
  - `certificateNumber`
  - `serialNumber`
  - `issueDate`
  - `assignedValue`
  - `uncertainty`
  - `diameter`
  - `thickness`
  - `status`
  - `templateCode`
  - `authorizedSignatoryName`
  - `authorizedSignatoryTitle`
  - `authorizedSignatorySignaturePath`
  - `repeatabilityMeasurements[]` with `location` , `diagonalReading` and `hardnessValue`

## Audit Contract

- Every certificate create/edit/PDF action should produce an audit event with:
  - `action` (e.g. `CREATE`, `UPDATE`, `GENERATE_PDF`)
  - `actor` (user identifier)
  - `timestamp`
  - `details` (optional descriptive metadata)

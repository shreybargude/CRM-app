# Quickstart: CRM Certificate Management System

## Prerequisites

- Java 17 installed
- Maven installed
- Project configured to use Spring Boot 3
- A MySQL database instance available for production

## Setup

1. Use the default local preview profile with in-memory H2:

```properties
spring.profiles.default=dev
```

2. Build and validate the project:

```powershell
cd "d:\CRM app"
mvn test
```

3. Run the application locally with H2:

```powershell
mvn spring-boot:run
```

4. Run with MySQL production settings:

```powershell
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## Validation Scenarios

1. Open the browser at `http://localhost:8080/certificates`.
2. Create a new certificate with all required fields.
3. View the certificate detail page and verify all fields display correctly.
4. Search for the certificate by Certificate Number or Serial Number and verify it appears in results.
5. Generate the certificate PDF, then download and print it.
6. Verify the certificate with `GET http://localhost:8080/verify/{certificateNumber}`.

## Sample Data

Use the default seeded template `HV1` from the Flyway template migration. In the UI, create this demo certificate:

| Field | Value |
| --- | --- |
| Certificate Number | DMT-HV1-2026-001 |
| Serial Number | SN-001 |
| Issue Date | 2026-06-21 |
| Assigned Value | 12.500000 |
| Uncertainty | 0.010000 |
| Diameter | 10.000000 |
| Thickness | 2.000000 |
| Template | HV1 |
| Authorized Signatory | Dr. Ada |
| Signatory Title | Lab Head |

## Demo Script

1. Start the app with `mvn spring-boot:run`.
2. Open `http://localhost:8080/certificates/new`.
3. Enter the sample certificate data and submit the form.
4. Open the certificate detail page, then use Preview PDF, Download PDF, and Print PDF.
5. Open `http://localhost:8080/certificates/search?certificateNumber=DMT-HV1-2026-001`.
6. Open `http://localhost:8080/verify/DMT-HV1-2026-001` and confirm `validityStatus` in the JSON response.

## Expected Outcomes

- A certificate is created and visible in the certificate list.
- Search returns the correct certificate record.
- PDF generation completes in under 5 seconds and produces a document formatted for A4 printing.
- Download and print actions open the expected browser download and print flows.
- Local preview works without MySQL by using in-memory H2.
- Create, update, PDF generation, download, preview, and print actions are recorded in `audit_events`.

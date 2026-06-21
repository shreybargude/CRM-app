# Quickstart: CRM Certificate Management System

## Prerequisites

- Java 21 installed
- Maven installed
- A MySQL database instance available
- Project configured to use Spring Boot 3 and MySQL

## Setup

1. Configure the application datasource in `src/main/resources/application.properties` or `application.yml`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/crm
spring.datasource.username=youruser
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
```

2. Build and validate the project:

```powershell
cd "d:\CRM app"
mvn clean package
```

3. Run the application:

```powershell
mvn spring-boot:run
```

## Validation Scenarios

1. Open the browser at `http://localhost:8080/certificates`.
2. Create a new certificate with all required fields.
3. View the certificate detail page and verify all fields display correctly.
4. Search for the certificate by Certificate Number or Serial Number and verify it appears in results.
5. Generate the certificate PDF, then download and print it.

## Expected Outcomes

- A certificate is created and visible in the certificate list.
- Search returns the correct certificate record.
- PDF generation completes in under 5 seconds and produces a document formatted for A4 printing.
- Download and print actions open the expected browser download and print flows.

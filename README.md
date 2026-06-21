# CRM Certificate Management

Spring Boot CRM module for creating, searching, verifying, and generating PDF certificates for certified reference materials.

## Run

Use Maven to run locally with the default dev profile:

```bash
mvn spring-boot:run
```

Or build and run the jar:

```bash
mvn -DskipTests package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## Useful URLs

- Certificate list: `http://localhost:8080/certificates`
- New certificate: `http://localhost:8080/certificates/new`
- Certificate verification: `http://localhost:8080/verify/{certificateNumber}`
- H2 console in dev: `http://localhost:8080/h2-console`

## Smoke Test

```bash
mvn test
```

See `specs/001-crm-certificate-management/quickstart.md` for sample data and the demo script.

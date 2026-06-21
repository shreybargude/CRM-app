# CRM Certificate Management

Spring Boot CRM module for creating, searching, verifying, and generating PDF certificates for certified reference materials.

## Run

Launch the app from PowerShell with the cached test classpath:

```powershell
.\scripts\run-dev.ps1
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

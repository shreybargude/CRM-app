# CRM Certificate Management

Spring Boot CRM module for creating, searching, verifying, and generating PDF certificates for certified reference materials.

Runtime baseline: Java 21+, Spring Boot 3, MySQL in production, H2 for local preview.

## Run

Launch the app from PowerShell with the cached test classpath:

```powershell
.\scripts\run-dev.cmd
```

If `tools/jdk21` is present, the launcher will use that Java 21 runtime automatically.
For direct Maven or IDE runs, make sure `JAVA_HOME` also points to a Java 21 installation.
In VS Code, use the `Launch CRM Application` configuration from `.vscode/launch.json`.

## Useful URLs

- Certificate list: `http://localhost:8080/certificates`
- New certificate: `http://localhost:8080/certificates/create`
- Backward-compatible create route: `http://localhost:8080/certificates/new`
- Certificate verification: `http://localhost:8080/verify/{certificateNumber}`
- H2 console in dev: `http://localhost:8080/h2-console`

## Authentication

- Operator: `operator` / `operator123`
- Admin: `admin` / `admin123`
- Viewer: `viewer` / `viewer123`

Operator and admin accounts can create, edit, verify, and generate PDFs. Viewer can access read-only certificate pages.

## Smoke Test

```bash
mvn test
```

See `specs/001-crm-certificate-management/quickstart.md` for sample data and the demo script.

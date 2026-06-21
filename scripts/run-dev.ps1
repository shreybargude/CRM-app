param()

$repoRoot = Split-Path -Parent $PSScriptRoot
$reportsDir = Join-Path $repoRoot 'target\surefire-reports'

$latestReport = Get-ChildItem -Path $reportsDir -Filter 'TEST-*.xml' -ErrorAction SilentlyContinue |
    Sort-Object LastWriteTime -Descending |
    Select-Object -First 1

if (-not $latestReport) {
    throw "No surefire report found. Run `mvn test` once so the launcher can reuse the known-good runtime classpath."
}

[xml]$reportXml = Get-Content -LiteralPath $latestReport.FullName
$classpathProperty = $reportXml.testsuite.properties.property |
    Where-Object { $_.name -eq 'surefire.test.class.path' } |
    Select-Object -First 1

if (-not $classpathProperty) {
    throw "Could not read surefire.test.class.path from $($latestReport.Name)."
}

$javaExe = if ($env:JAVA_HOME) {
    Join-Path $env:JAVA_HOME 'bin\java.exe'
} else {
    'java'
}

& $javaExe `
    -cp $classpathProperty.value `
    com.example.demo.CertificateManagementApplication `
    --spring.profiles.active=dev

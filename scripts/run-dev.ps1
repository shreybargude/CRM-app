param()

$repoRoot = Split-Path -Parent $PSScriptRoot
$bundledJdk = Get-ChildItem -Path (Join-Path $repoRoot 'tools\jdk21') -Directory -ErrorAction SilentlyContinue |
    Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') } |
    Sort-Object Name -Descending |
    Select-Object -First 1

if ($bundledJdk) {
    $env:JAVA_HOME = $bundledJdk.FullName
}

if (-not $env:JAVA_HOME -or -not (Test-Path (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    throw "Java 21 was not found. Place a JDK under tools\jdk21 or set JAVA_HOME to a Java 21 installation."
}

$env:Path = "$(Join-Path $env:JAVA_HOME 'bin');$env:Path"

Push-Location $repoRoot
try {
    & mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
} finally {
    Pop-Location
}

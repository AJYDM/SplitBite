$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $root ".env"

if (Test-Path $envFile) {
  Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()
    if (!$line -or $line.StartsWith("#") -or !$line.Contains("=")) {
      return
    }
    $key, $value = $line.Split("=", 2)
    [Environment]::SetEnvironmentVariable($key.Trim(), $value.Trim(), "Process")
  }
}

[Environment]::SetEnvironmentVariable(
  "FRONTEND_DIST_DIR",
  (Join-Path $root "splitbite-frontend\dist"),
  "Process"
)

$mvn = Join-Path $root ".tools\apache-maven-3.9.11\bin\mvn.cmd"
if (!(Test-Path $mvn)) {
  throw "Maven not found at $mvn. Run the Maven setup step first or install Maven globally."
}

Push-Location (Join-Path $root "splitbite-backend")
try {
  & $mvn -DskipTests package
  Start-Process `
    -FilePath "java" `
    -ArgumentList @("-jar", (Join-Path $PWD "target\splitbite-backend-0.0.1-SNAPSHOT.jar")) `
    -WorkingDirectory $PWD `
    -RedirectStandardOutput (Join-Path $PWD "backend.out.log") `
    -RedirectStandardError (Join-Path $PWD "backend.err.log") `
    -WindowStyle Hidden
  Write-Host "Backend: http://localhost:8080"
} finally {
  Pop-Location
}

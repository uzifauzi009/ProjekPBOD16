# Cek koneksi dan isi database MySQL/MariaDB XAMPP FinSmart.
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "build.ps1")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Push-Location $root
try {
    & java -cp "build\classes;lib\*" app.test.DatabaseCheck
    exit $LASTEXITCODE
} finally {
    Pop-Location
}

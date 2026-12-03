# Uji round-trip MySQL/MariaDB pada database finsmart_test.
# Database asli finsmart tidak disentuh.
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "build.ps1")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Push-Location $root
try {
    $env:FINSMART_DB_URL = "jdbc:mariadb://localhost:3306/finsmart_test"
    $env:FINSMART_DB_USER = "finsmart"
    $env:FINSMART_DB_PASSWORD = "finsmart123"
    & java -cp "build\classes;lib\*" app.test.DatabaseRoundTripCheck
    exit $LASTEXITCODE
} finally {
    Remove-Item Env:FINSMART_DB_URL -ErrorAction SilentlyContinue
    Remove-Item Env:FINSMART_DB_USER -ErrorAction SilentlyContinue
    Remove-Item Env:FINSMART_DB_PASSWORD -ErrorAction SilentlyContinue
    Pop-Location
}

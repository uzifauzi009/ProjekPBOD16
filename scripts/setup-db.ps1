# Setup database MySQL/MariaDB untuk FinSmart melalui XAMPP.
# Script memakai mysql.exe bawaan XAMPP dan menjalankan database/setup.sql.
param(
    [string]$AdminUser = "root",
    [string]$AdminPassword = $null
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$sqlFile = Join-Path $root "database\setup.sql"

if (-not (Test-Path $sqlFile)) {
    Write-Error "File $sqlFile tidak ditemukan."
}

$mysql = Get-Command mysql -ErrorAction SilentlyContinue
if (-not $mysql) {
    $kandidat = @(
        "C:\xampp\mysql\bin\mysql.exe",
        "D:\xampp\mysql\bin\mysql.exe",
        "C:\XAMPP\mysql\bin\mysql.exe",
        "D:\XAMPP\mysql\bin\mysql.exe"
    )
    $mysqlPath = $kandidat | Where-Object { Test-Path $_ } | Select-Object -First 1
    if (-not $mysqlPath) {
        Write-Error "mysql.exe tidak ditemukan. Pastikan XAMPP terpasang."
    }
} else {
    $mysqlPath = $mysql.Source
}

$listener = Get-NetTCPConnection -LocalPort 3306 -State Listen -ErrorAction SilentlyContinue
if (-not $listener) {
    Write-Error "MySQL XAMPP belum berjalan. Buka XAMPP Control Panel lalu klik Start pada MySQL."
}

$adminUser = $AdminUser
$plainPassword = $AdminPassword
if ($null -eq $plainPassword) {
    $adminPassword = Read-Host "Password MySQL user $adminUser (kosongkan jika tidak ada)" -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($adminPassword)
    try {
        $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)
    }
}

$mysqlArgs = @(
    "-h", "127.0.0.1",
    "-P", "3306",
    "-u", $adminUser,
    "--default-character-set=utf8mb4"
)
if (-not [string]::IsNullOrEmpty($plainPassword)) {
    $mysqlArgs += "--password=$plainPassword"
}

Write-Host "Membuat database finsmart dan user aplikasi..."
Get-Content -Raw -Encoding UTF8 $sqlFile | & $mysqlPath @mysqlArgs
if ($LASTEXITCODE -ne 0) {
    throw "Setup database gagal (exit code $LASTEXITCODE)."
}

Write-Host ""
Write-Host "Selesai. Berikutnya jalankan:"
Write-Host "  powershell -ExecutionPolicy Bypass -File .\scripts\check-db.ps1"

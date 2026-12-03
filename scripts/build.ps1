# Build FinSmart tanpa Maven/Gradle/NetBeans.
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$src = Join-Path $root "src"
$out = Join-Path $root "build\classes"

if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
    Write-Error "javac tidak ditemukan. Install JDK 17 atau lebih baru, lalu pastikan folder bin JDK ada di PATH."
}

if (-not (Test-Path $src)) {
    Write-Error "Folder src tidak ditemukan di $root"
}

if (Test-Path $out) {
    Remove-Item -Recurse -Force $out
}
New-Item -ItemType Directory -Force -Path $out | Out-Null

$files = Get-ChildItem -Path $src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if (-not $files) {
    Write-Error "Tidak ada berkas .java di folder src."
}

$jdbcJar = Join-Path $root "lib\mariadb-java-client-3.4.1.jar"
if (-not (Test-Path $jdbcJar)) {
    Write-Warning "lib\mariadb-java-client-3.4.1.jar tidak ditemukan. Kompilasi tetap jalan, tetapi aplikasi tidak dapat terhubung ke MySQL XAMPP."
}

Write-Host "Mengompilasi $($files.Count) berkas Java..."
& javac --release 17 -encoding UTF-8 -d $out $files
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}
Write-Host "Build berhasil: $out"

param(
    [ValidateRange(1, 65535)][int]$PortWeb = 8081,
    [ValidateRange(1, 65535)][int]$PortMySql = 3306,
    [ValidatePattern('^[A-Za-z0-9_]+$')][string]$Database = 'campusfound',
    [string]$Jar,
    [string]$RepoMaven,
    [switch]$SimpanKoneksi,
    [switch]$BuatPetugas
)
$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
$settings = Join-Path $env:LOCALAPPDATA 'CampusFound'
$credentialFile = Join-Path $settings 'laragon.mysql.credential.xml'

# Pulihkan lingkungan pemanggil jika skrip dijalankan dari PowerShell yang sama.
$previous = @{}
foreach ($key in @('DB_PORT','DB_NAME','DB_USERNAME','DB_PASSWORD','PORT','ADMIN_EMAIL','ADMIN_PASSWORD')) {
    $previous[$key] = [Environment]::GetEnvironmentVariable($key, 'Process')
}
Push-Location -LiteralPath $project
try {
    $java = (Get-Command java -CommandType Application).Source
    if (!$Jar) {
        $maven = Join-Path $project 'apache-maven-3.9.6'
        $boot = (Get-ChildItem -LiteralPath (Join-Path $maven 'boot') -Filter 'plexus-classworlds-*.jar').FullName
        $build = @("-Dmaven.multiModuleProjectDirectory=$project", "-Dmaven.home=$maven",
            "-Dclassworlds.conf=$maven/bin/m2.conf", '-cp', $boot,
            'org.codehaus.plexus.classworlds.launcher.Launcher')
        if ($RepoMaven) { $build += "-Dmaven.repo.local=$RepoMaven" }
        & $java @build '-DskipTests' 'package'
        if ($LASTEXITCODE -ne 0) { throw 'Build gagal. Periksa pesan Maven di atas dan pastikan JDK 17 atau lebih baru tersedia.' }
        $Jar = Join-Path $project 'target/campus-0.0.1-SNAPSHOT.jar'
    }
    $jarFile = (Get-Item -LiteralPath $Jar -ErrorAction Stop).FullName
    if ($SimpanKoneksi -or !$env:DB_PASSWORD) {
        if (!$SimpanKoneksi -and (Test-Path -LiteralPath $credentialFile)) {
            $credential = Import-Clixml -LiteralPath $credentialFile
            if ($credential -isnot [PSCredential]) { throw 'Koneksi tersimpan tidak dapat dibaca. Jalankan ulang dengan -SimpanKoneksi.' }
        } else {
            $username = Read-Host 'Pengguna MySQL [campusfound_app]'
            if ([string]::IsNullOrWhiteSpace($username)) { $username = 'campusfound_app' }
            $secret = Read-Host 'Kata sandi pengguna MySQL tersebut' -AsSecureString
            if ($secret.Length -eq 0) { throw 'Isi kata sandi pengguna aplikasi yang dibuat di HeidiSQL.' }
            $credential = [PSCredential]::new($username.Trim(), $secret)
            if ($SimpanKoneksi) {
                [IO.Directory]::CreateDirectory($settings) | Out-Null
                $credential | Export-Clixml -LiteralPath $credentialFile
            }
        }
        $env:DB_USERNAME = $credential.UserName
        $env:DB_PASSWORD = $credential.GetNetworkCredential().Password
    }
    $env:DB_NAME = $Database
    $env:DB_PORT = $PortMySql
    $env:PORT = $PortWeb
    if ($BuatPetugas) {
        $env:ADMIN_EMAIL = (Read-Host 'Email petugas web').Trim()
        $password = Read-Host 'Kata sandi petugas web (minimal 12 karakter, memuat huruf dan angka)' -AsSecureString
        if (!$env:ADMIN_EMAIL -or $password.Length -eq 0) { throw 'Email dan kata sandi petugas wajib diisi.' }
        $env:ADMIN_PASSWORD = [Net.NetworkCredential]::new('', $password).Password
    }
    Write-Host "Database $Database di 127.0.0.1:$PortMySql. Setelah aplikasi siap, buka http://localhost:$PortWeb/ ."
    Write-Host 'Untuk berhenti, tekan Ctrl+C.'
    & $java -jar $jarFile '--spring.profiles.active=laragon'
    if ($LASTEXITCODE -ne 0) { throw 'CampusFound berhenti. Periksa penyebab pada pesan aplikasi di atas.' }
} finally {
    foreach ($key in $previous.Keys) {
        [Environment]::SetEnvironmentVariable($key, $previous[$key], 'Process')
    }
    Pop-Location
}

param([switch]$Petugas)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path $root 'target/praktikum'
New-Item -ItemType Directory -Force $outDir | Out-Null
$src = Join-Path $root 'src/main/java'
$mainFile = Join-Path $src 'com/lostfound/Main.java'
& javac --release 21 -encoding UTF-8 -sourcepath $src -d $outDir $mainFile
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Push-Location $root
try {
    $extra = @()
    if ($Petugas) { $extra += '--petugas' }
    & java -ea -cp $outDir com.lostfound.Main @extra
} finally { Pop-Location }

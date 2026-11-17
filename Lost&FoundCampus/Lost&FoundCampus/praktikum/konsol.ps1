param(
    [Parameter(ParameterSetName='Konsol')][switch]$Petugas,
    [Parameter(ParameterSetName='Swing')][switch]$Swing,
    [Parameter(ParameterSetName='Thread')][switch]$Thread
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path $root 'target/praktikum'
New-Item -ItemType Directory -Force $outDir | Out-Null
$src = Join-Path $root 'src/main/java'
$entry = 'com.lostfound.Main'
if ($Swing) {
    $entry = 'com.lostfound.praktikum.MasukPraktikum'
} elseif ($Thread) {
    $entry = 'com.lostfound.praktikum.DemoThread'
}
$mainFile = Join-Path $src ($entry.Replace('.', '/') + '.java')
& javac --release 21 -encoding UTF-8 -sourcepath $src -d $outDir $mainFile
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Push-Location $root
try {
    $extra = @()
    if ($Petugas) { $extra += '--petugas' }
    & java -ea -cp $outDir $entry @extra
    $hasil = $LASTEXITCODE
} finally { Pop-Location }
exit $hasil

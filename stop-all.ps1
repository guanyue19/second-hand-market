$ErrorActionPreference = 'SilentlyContinue'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$runDir = Join-Path $root '.run'

foreach ($f in @('backend.pid', 'frontend.pid')) {
    $pf = Join-Path $runDir $f
    if (Test-Path $pf) {
        foreach ($id in (Get-Content $pf)) {
            if ($id -match '^\d+$') { & taskkill /PID $id /T /F 2>$null | Out-Null }
        }
        Remove-Item $pf -Force
    }
}

Write-Host 'Stopped backend and frontend.'

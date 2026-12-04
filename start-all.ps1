$ErrorActionPreference = 'Continue'

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$runDir = Join-Path $root '.run'
New-Item -ItemType Directory -Force -Path $runDir | Out-Null

Write-Host '=============================================='
Write-Host ' Second-hand Market - One-click Startup'
Write-Host '=============================================='

# ---------- 1. MySQL ----------
Write-Host '[1/5] Starting MySQL...'
$mysql = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
if (-not (Test-Path $mysql)) {
    Write-Host '[ERROR] mysql.exe not found at C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe'
    exit 1
}

$svc = Get-Service -Name 'MySQL80' -ErrorAction SilentlyContinue
if ($svc -and $svc.Status -ne 'Running') {
    Start-Service 'MySQL80'
}

$dbReady = $false
for ($i = 0; $i -lt 30; $i++) {
    $r = Test-NetConnection -ComputerName 127.0.0.1 -Port 3306 -WarningAction SilentlyContinue
    if ($r.TcpTestSucceeded) { $dbReady = $true; break }
    Start-Sleep -Seconds 1
}
if (-not $dbReady) {
    Write-Host '[ERROR] MySQL is not listening on port 3306. Please start MySQL80 manually.'
    exit 1
}
Write-Host 'MySQL is running.'

# ---------- 2. Initialize database if needed ----------
Write-Host '[2/5] Checking database...'
$dbPassword = 'root'
$baseArgs = @('-uroot', "-p$dbPassword", '-h127.0.0.1', '--default-character-set=utf8mb4')

function Invoke-Sql([string]$sql) {
    $out = & $mysql @baseArgs -N -e $sql 2>$null
    if ($LASTEXITCODE -ne 0) { return $null }
    return ($out -join '').Trim()
}

$exists = Invoke-Sql "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='2024011358';"
if ($exists -ne '1') {
    Write-Host 'Database not found, importing schema.sql and data.sql...'
    Push-Location (Join-Path $root 'sql')
    & $mysql @baseArgs -e 'source schema.sql' 2>$null
    if ($LASTEXITCODE -ne 0) { Pop-Location; Write-Host '[ERROR] schema.sql import failed.'; exit 1 }
    & $mysql @baseArgs -e 'source data.sql' 2>$null
    if ($LASTEXITCODE -ne 0) { Pop-Location; Write-Host '[ERROR] data.sql import failed.'; exit 1 }
    & $mysql @baseArgs -e 'source more_data.sql' 2>$null
    if ($LASTEXITCODE -ne 0) { Pop-Location; Write-Host '[ERROR] more_data.sql import failed.'; exit 1 }
    Pop-Location
    Write-Host 'Database initialized.'
} else {
    Write-Host 'Database already exists, skip init.'
}

# ---------- 3. Build backend jar if needed ----------
Write-Host '[3/5] Checking backend jar...'
$backendDir = Join-Path $root 'backend'
$jar = Get-ChildItem (Join-Path $backendDir 'target') -Filter 'second-hand-market-1.0.0.jar' -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $jar) {
    $mvn = Get-Command mvn -ErrorAction SilentlyContinue
    if (-not $mvn) {
        $mvnFallback = Join-Path $root '..\.tools\apache-maven-3.9.9\bin\mvn.cmd'
        if (Test-Path $mvnFallback) { $mvn = $mvnFallback } else { $mvn = 'mvn.cmd' }
    }
    Write-Host 'Building backend jar (first time, may take a while)...'
    Push-Location $backendDir
    & $mvn -q -DskipTests package
    Pop-Location
    $jar = Get-ChildItem (Join-Path $backendDir 'target') -Filter 'second-hand-market-1.0.0.jar' | Select-Object -First 1
}
if (-not $jar) {
    Write-Host '[ERROR] backend jar not found. Please build it first: cd backend && mvn -DskipTests package'
    exit 1
}

# ---------- 4. Start backend + frontend ----------
Write-Host '[4/5] Starting backend and frontend...'

# stop any previously started processes
foreach ($f in @('backend.pid', 'frontend.pid')) {
    $pf = Join-Path $runDir $f
    if (Test-Path $pf) {
        foreach ($id in (Get-Content $pf)) {
            if ($id -match '^\d+$') { & taskkill /PID $id /T /F 2>$null | Out-Null }
        }
        Remove-Item $pf -Force
    }
}

$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\java.exe' } else { 'java' }
if (-not (Test-Path $java)) {
    Write-Host '[ERROR] JDK 17+ not found. Please set JAVA_HOME to a JDK 17 or newer.'
    exit 1
}

$p1 = Start-Process -FilePath $java -ArgumentList '-jar', $jar.FullName `
    -WorkingDirectory $backendDir -WindowStyle Hidden `
    -RedirectStandardOutput (Join-Path $runDir 'backend.log') `
    -RedirectStandardError (Join-Path $runDir 'backend.err.log') -PassThru
$p1.Id | Out-File (Join-Path $runDir 'backend.pid') -Encoding ascii

$feDir = Join-Path $root 'frontend'
if (-not (Test-Path (Join-Path $feDir 'node_modules'))) {
    Write-Host 'Installing frontend dependencies (first time)...'
    Push-Location $feDir
    npm install --no-audit --no-fund
    Pop-Location
}

$p2 = Start-Process -FilePath 'npm.cmd' -ArgumentList 'run', 'dev' `
    -WorkingDirectory $feDir -WindowStyle Hidden `
    -RedirectStandardOutput (Join-Path $runDir 'frontend.log') `
    -RedirectStandardError (Join-Path $runDir 'frontend.err.log') -PassThru
$p2.Id | Out-File (Join-Path $runDir 'frontend.pid') -Encoding ascii

# ---------- 5. Wait and open browser ----------
Write-Host '[5/5] Waiting for services...'
for ($i = 0; $i -lt 60; $i++) {
    try {
        $resp = Invoke-WebRequest -Uri 'http://localhost:8081/api/auth/captcha' -UseBasicParsing -TimeoutSec 2
        if ($resp.StatusCode -eq 200) { break }
    } catch { }
    Start-Sleep -Seconds 1
}
for ($i = 0; $i -lt 60; $i++) {
    try {
        $resp = Invoke-WebRequest -Uri 'http://localhost:5173' -UseBasicParsing -TimeoutSec 2
        if ($resp.StatusCode -eq 200) { break }
    } catch { }
    Start-Sleep -Seconds 1
}

Start-Process 'http://localhost:5173'

Write-Host ''
Write-Host 'Done! Open http://localhost:5173 in your browser.'
Write-Host 'Demo accounts:'
Write-Host '  admin    / admin123'
Write-Host '  merchant / 123456'
Write-Host '  student  / 123456'
Write-Host 'Logs are in: ' + $runDir
Write-Host 'To stop: double-click stop-all.bat'

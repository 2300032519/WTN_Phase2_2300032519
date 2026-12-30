# Usage: $env:DB_PASSWORD="your-mysql-password"; .\scripts\start.ps1
$ErrorActionPreference = "Stop"
Set-Location (Split-Path $PSScriptRoot)
if (-not $env:DB_PASSWORD) { throw 'Set $env:DB_PASSWORD to your MySQL password first.' }
if (-not (Test-Path .env.local)) { ([guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')) | Set-Content .env.local }
$env:JWT_SECRET = Get-Content .env.local
if (-not $env:ADMIN_PASSWORD) { $env:ADMIN_PASSWORD = "Admin@12345" }
if (Get-Command docker -ErrorAction SilentlyContinue) { docker compose -f infrastructure/docker-compose.yml up -d } else { $global:LASTEXITCODE = 1 }
if ($LASTEXITCODE) { Write-Warning "Kafka did not start. Events wait in the outbox; invoices and notifications are delayed until it runs." }
mvn -q package -DskipTests
if ($LASTEXITCODE) { throw "Maven build failed" }
New-Item -ItemType Directory -Force logs | Out-Null
$apps = "infrastructure/eureka-server","infrastructure/api-gateway"
$apps += "auth","patient","doctor","appointment","medical-record","billing","notification" | ForEach-Object { "backend/$_-service" }
$ids = foreach ($a in $apps) {
  $name = Split-Path $a -Leaf
  (Start-Process java -ArgumentList "-Xmx300m","-jar","$a/target/$name-1.0.0.jar" -RedirectStandardOutput "logs/$name.log" -RedirectStandardError "logs/$name.err" -WindowStyle Hidden -PassThru).Id
  if ($name -eq "eureka-server") { Start-Sleep 15 }
}
$ids | Set-Content logs/pids.txt
Write-Host "Backend starting. Wait about a minute, then check http://localhost:8761"
Set-Location frontend/aroviax-ui
npm install
npm run dev


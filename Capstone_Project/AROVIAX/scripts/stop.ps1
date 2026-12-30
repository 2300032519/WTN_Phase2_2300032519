Set-Location (Split-Path $PSScriptRoot)
Get-Content logs/pids.txt | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue }
if (Get-Command docker -ErrorAction SilentlyContinue) { docker compose -f infrastructure/docker-compose.yml down }

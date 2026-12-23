<#
  run-newman.ps1 - Ejecuta la colección Postman de Henvi Motos con Newman.
  Requisitos: Node.js + Newman instalados (npm install -g newman).
  Opcional: npm install -g newman-reporter-htmlextra para reporte HTML.
  Uso:
    .\postman\run-newman.ps1
    .\postman\run-newman.ps1 -BaseUrl http://localhost:8080
#>
param(
  [string]$BaseUrl = "http://localhost:8080",
  [string]$Collection = "$PSScriptRoot\henvi-motos.postman_collection.json",
  [string]$Environment = "$PSScriptRoot\henvi-motos.postman_environment.json",
  [string]$ReportDir = "$PSScriptRoot\reports"
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command newman -ErrorAction SilentlyContinue)) {
  Write-Error "Newman no está instalado. Instala con: npm install -g newman"
  exit 1
}

New-Item -ItemType Directory -Force -Path $ReportDir | Out-Null

$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$jsonReport = Join-Path $ReportDir "newman-report-$timestamp.json"
$htmlReport = Join-Path $ReportDir "newman-report-$timestamp.html"

$reporters = @("cli", "json")
$reporterArgs = @("--reporter-json-export", $jsonReport)

$htmlextra = & newman run --reporters htmlextra --version 2>$null
if ($LASTEXITCODE -eq 0 -or (newman run --help 2>&1 | Select-String "htmlextra")) {
  $reporters += "htmlextra"
  $reporterArgs += @("--reporter-htmlextra-export", $htmlReport)
} else {
  Write-Host "Nota: reporter 'htmlextra' no instalado; se generará CLI + JSON. (npm install -g newman-reporter-htmlextra)" -ForegroundColor Yellow
}

Write-Host "==> Ejecutando colección: $Collection" -ForegroundColor Cyan
Write-Host "==> Entorno: $Environment (baseUrl=$BaseUrl)" -ForegroundColor Cyan

& newman run $Collection `
  -e $Environment `
  --env-var "baseUrl=$BaseUrl" `
  --reporters ($reporters -join ",") `
  @reporterArgs `
  --timeout-request 5000 `
  --delay-request 100

$exit = $LASTEXITCODE
Write-Host ""
Write-Host "==> Reporte JSON: $jsonReport" -ForegroundColor Green
if ($reporters -contains "htmlextra") {
  Write-Host "==> Reporte HTML: $htmlReport" -ForegroundColor Green
}
exit $exit

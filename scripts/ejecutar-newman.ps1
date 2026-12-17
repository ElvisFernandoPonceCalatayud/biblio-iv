param(
    [string]$Coleccion = "postman/biblio-iv.postman_collection.json",
    [string]$Entorno = "postman/biblio-iv.postman_environment.json",
    [string]$CarpetaReportes = "newman/reportes"
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $repoRoot

if (-not (Get-Command newman -ErrorAction SilentlyContinue)) {
    throw "Newman no esta instalado. Ejecuta: npm install -g newman newman-reporter-htmlextra"
}

New-Item -ItemType Directory -Path $CarpetaReportes -Force | Out-Null

$reporteXml = Join-Path $CarpetaReportes "biblio-iv-junit.xml"
$reporteHtml = Join-Path $CarpetaReportes "biblio-iv-reporte.html"

Write-Host "Ejecutando coleccion Postman con Newman..."
newman run $Coleccion `
    -e $Entorno `
    --reporters cli,junit,htmlextra `
    --reporter-junit-export $reporteXml `
    --reporter-htmlextra-export $reporteHtml

$codigo = $LASTEXITCODE
if ($codigo -eq 0) {
    Write-Host "Newman finalizo correctamente. Reportes en $CarpetaReportes"
} else {
    Write-Warning "Newman detecto fallos (exit code $codigo). Revisa los reportes en $CarpetaReportes"
}
exit $codigo
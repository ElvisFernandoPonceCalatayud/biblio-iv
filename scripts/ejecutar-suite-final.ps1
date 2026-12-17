param(
    [switch]$EjecutarApi,
    [switch]$EjecutarWeb
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $repoRoot

$resultados = [ordered]@{}

Write-Host "============================================================"
Write-Host " biblio-iv - Suite final de pruebas automatizadas"
Write-Host "============================================================"

Write-Host ""
Write-Host "[1/4] Ejecutando pruebas JUnit y H2 con Maven..."
& .\mvnw.cmd test
$resultados["Maven test"] = if ($LASTEXITCODE -eq 0) { "OK" } else { "FALLO" }

if ($EjecutarApi) {
    Write-Host ""
    Write-Host "[2/4] Ejecutando pruebas de API con Newman..."
    if (Get-Command newman -ErrorAction SilentlyContinue) {
        & .\scripts\ejecutar-newman.ps1
        $resultados["Newman"] = if ($LASTEXITCODE -eq 0) { "OK" } else { "FALLO" }
    } else {
        Write-Warning "Newman no esta instalado; se omite la ejecucion de API."
        $resultados["Newman"] = "OMITIDO"
    }
} else {
    Write-Host ""
    Write-Host "[2/4] Pruebas de API omitidas (usar -EjecutarApi para incluirlas)."
    $resultados["Newman"] = "OMITIDO"
}

if ($EjecutarWeb) {
    Write-Host ""
    Write-Host "[3/4] Pruebas web: revisar y ejecutar los ejemplos de selenium/ y docs/sesiones/codigo/."
    $resultados["Selenium"] = "MANUAL/CONFIGURABLE"
} else {
    Write-Host ""
    Write-Host "[3/4] Pruebas web omitidas (usar -EjecutarWeb para revisar la configuracion)."
    $resultados["Selenium"] = "OMITIDO"
}

Write-Host ""
Write-Host "[4/4] Resumen de ejecucion:"
$resultados.GetEnumerator() | ForEach-Object {
    Write-Host ("  - {0}: {1}" -f $_.Key, $_.Value)
}

$fallos = @($resultados.Values | Where-Object { $_ -eq "FALLO" })
if ($fallos.Count -gt 0) {
    Write-Warning "La suite final termino con fallos."
    exit 1
}

Write-Host "Suite final finalizada correctamente."
exit 0
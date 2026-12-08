$ErrorActionPreference = 'Stop'

$archivoProcesos = Join-Path $PSScriptRoot '.runtime/procesos.json'
if (-not (Test-Path -LiteralPath $archivoProcesos)) {
    Write-Host 'No hay procesos registrados por iniciar-tienda.ps1.'
    exit 0
}

$procesos = @(Get-Content -LiteralPath $archivoProcesos -Raw | ConvertFrom-Json)
foreach ($elemento in $procesos) {
    $proceso = Get-Process -Id ([int]$elemento.Id) -ErrorAction SilentlyContinue
    if ($null -eq $proceso -or $proceso.ProcessName -ne 'java') {
        continue
    }

    $inicioEsperado = [DateTime]::Parse($elemento.Inicio).ToUniversalTime()
    if ([math]::Abs(($proceso.StartTime.ToUniversalTime() - $inicioEsperado).TotalSeconds) -gt 3) {
        Write-Warning "No detuve el PID $($elemento.Id) porque su hora de inicio no coincide."
        continue
    }

    Stop-Process -Id $proceso.Id -Force
    Write-Host "Detenido: $($elemento.Nombre) (puerto $($elemento.Puerto))."
}

Remove-Item -LiteralPath $archivoProcesos -Force -ErrorAction SilentlyContinue
Write-Host 'Servicios detenidos.' -ForegroundColor Green

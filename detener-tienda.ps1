$ErrorActionPreference = 'Stop'

$archivoProcesos = Join-Path $PSScriptRoot '.runtime/procesos.json'
if (-not (Test-Path -LiteralPath $archivoProcesos)) {
    Write-Host 'No hay procesos registrados por iniciar-tienda.ps1.'
    exit 0
}

$contenidoProcesos = Get-Content -LiteralPath $archivoProcesos -Raw
$procesos = @(ConvertFrom-Json -InputObject $contenidoProcesos)
$hayIdentificadoresInvalidos = $false

foreach ($elemento in $procesos) {
    foreach ($idGuardado in @($elemento.Id)) {
        $idProceso = 0
        if (-not [int]::TryParse([string]$idGuardado, [ref]$idProceso)) {
            Write-Warning "No pude interpretar el identificador guardado para $($elemento.Nombre)."
            $hayIdentificadoresInvalidos = $true
            continue
        }

        $proceso = Get-Process -Id $idProceso -ErrorAction SilentlyContinue
        if ($null -eq $proceso -or $proceso.ProcessName -ne 'java') {
            continue
        }

        $inicioEsperado = [DateTimeOffset]::Parse([string](@($elemento.Inicio)[0]),
            [Globalization.CultureInfo]::InvariantCulture,
            [Globalization.DateTimeStyles]::RoundtripKind).UtcDateTime
        if ([math]::Abs(($proceso.StartTime.ToUniversalTime() - $inicioEsperado).TotalSeconds) -gt 3) {
            Write-Warning "No detuve el PID $idProceso porque su hora de inicio no coincide."
            continue
        }

        Stop-Process -Id $proceso.Id -Force
        Write-Host "Detenido: $($elemento.Nombre) (puerto $($elemento.Puerto))."
    }
}

if ($hayIdentificadoresInvalidos) {
    throw 'Hay identificadores inválidos en .runtime/procesos.json. No borré el registro para que puedas revisarlo.'
}

Remove-Item -LiteralPath $archivoProcesos -Force -ErrorAction SilentlyContinue
Write-Host 'Servicios detenidos.' -ForegroundColor Green

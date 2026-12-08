$ErrorActionPreference = 'Stop'

$raiz = $PSScriptRoot
$directorioRuntime = Join-Path $raiz '.runtime'
$archivoProcesos = Join-Path $directorioRuntime 'procesos.json'
$directorioRegistros = Join-Path $directorioRuntime 'registros'

$servicios = @(
    @{ Nombre = 'usuarios-service'; Carpeta = 'microservices/usuarios-service'; Puerto = 8084 },
    @{ Nombre = 'catalogo-service'; Carpeta = 'microservices/catalogo-service'; Puerto = 8085 },
    @{ Nombre = 'inventario-service'; Carpeta = 'microservices/inventario-service'; Puerto = 8086 },
    @{ Nombre = 'compras-service'; Carpeta = 'microservices/compras-service'; Puerto = 8087 },
    @{ Nombre = 'ventas-service'; Carpeta = 'microservices/ventas-service'; Puerto = 8088 },
    @{ Nombre = 'returns-service'; Carpeta = 'microservices/returns-service'; Puerto = 8083 },
    @{ Nombre = 'reportes-service'; Carpeta = 'microservices/reportes-service'; Puerto = 8082 },
    @{ Nombre = 'gateway'; Carpeta = 'gateway'; Puerto = 8080 }
)

function Test-PuertoAbierto([int]$Puerto) {
    $cliente = [System.Net.Sockets.TcpClient]::new()
    try {
        $resultado = $cliente.BeginConnect('127.0.0.1', $Puerto, $null, $null)
        if (-not $resultado.AsyncWaitHandle.WaitOne(700)) { return $false }
        $cliente.EndConnect($resultado)
        return $true
    } catch {
        return $false
    } finally {
        $cliente.Dispose()
    }
}

function Esperar-Puerto([int]$Puerto, [string]$Nombre, [int]$Segundos = 150) {
    $limite = (Get-Date).AddSeconds($Segundos)
    while ((Get-Date) -lt $limite) {
        if (Test-PuertoAbierto $Puerto) {
            Write-Host "  Listo: $Nombre en http://localhost:$Puerto" -ForegroundColor Green
            return
        }
        Start-Sleep -Seconds 2
    }
    throw "No inició $Nombre en el puerto $Puerto. Revisa sus registros en $directorioRegistros."
}

function Obtener-Jar([string]$Carpeta, [string]$Nombre) {
    $directorio = Join-Path $raiz (Join-Path $Carpeta 'target')
    $jar = Get-ChildItem -LiteralPath $directorio -Filter '*.jar' -File -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notmatch '^(original-|.*-sources|.*-javadoc)' } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1

    if ($null -eq $jar) { return $null }

    $fuentes = Join-Path $raiz (Join-Path $Carpeta 'src/main')
    $pom = Join-Path $raiz (Join-Path $Carpeta 'pom.xml')
    $ultimaEdicion = (Get-Item -LiteralPath $pom).LastWriteTime
    if (Test-Path -LiteralPath $fuentes) {
        $ultimaFuente = Get-ChildItem -LiteralPath $fuentes -Recurse -File |
            Measure-Object -Property LastWriteTime -Maximum
        if ($ultimaFuente.Maximum -gt $ultimaEdicion) { $ultimaEdicion = $ultimaFuente.Maximum }
    }
    if ($ultimaEdicion -gt $jar.LastWriteTime) { return $null }
    return $jar.FullName
}

if (-not (Get-Command java.exe -ErrorAction SilentlyContinue)) {
    throw 'No encuentro Java. Instala Java 21 y asegúrate de que java esté disponible en PATH.'
}

New-Item -ItemType Directory -Path $directorioRuntime, $directorioRegistros -Force | Out-Null

if (Test-Path -LiteralPath $archivoProcesos) {
    $anteriores = @(Get-Content -LiteralPath $archivoProcesos -Raw | ConvertFrom-Json)
    $activos = @($anteriores | Where-Object {
        $proceso = Get-Process -Id ([int]$_.Id) -ErrorAction SilentlyContinue
        $null -ne $proceso -and $proceso.ProcessName -eq 'java'
    })
    if ($activos.Count -gt 0) {
        throw 'Este iniciador ya levantó servicios. Ejecuta .\detener-tienda.ps1 antes de volver a iniciarlos.'
    }
    Remove-Item -LiteralPath $archivoProcesos -Force
}

$javaVersion = (cmd.exe /d /c "java -version 2>&1" | Select-Object -First 1 | Out-String).Trim()
Write-Host "Java detectado: $javaVersion"
Write-Host 'Preparando los servicios y el Gateway...' -ForegroundColor Cyan

$artefactos = @{}
foreach ($servicio in $servicios) {
    $carpetaCompleta = Join-Path $raiz $servicio.Carpeta
    $jar = Obtener-Jar $servicio.Carpeta $servicio.Nombre

    if (-not $jar) {
        Write-Host "Compilando $($servicio.Nombre)..." -ForegroundColor Yellow
        Push-Location $carpetaCompleta
        try {
            & .\mvnw.cmd -DskipTests package
            if ($LASTEXITCODE -ne 0) { throw "Falló la compilación de $($servicio.Nombre)." }
        } finally {
            Pop-Location
        }
        $jar = Obtener-Jar $servicio.Carpeta $servicio.Nombre
        if (-not $jar) {
            $jar = Get-ChildItem -LiteralPath (Join-Path $carpetaCompleta 'target') -Filter '*.jar' -File |
                Where-Object { $_.Name -notmatch '^(original-|.*-sources|.*-javadoc)' } |
                Sort-Object LastWriteTime -Descending |
                Select-Object -First 1 -ExpandProperty FullName
        }
    }

    if (-not $jar) { throw "No encontré el ejecutable de $($servicio.Nombre)." }
    $artefactos[$servicio.Nombre] = $jar
}

$procesosIniciados = [System.Collections.Generic.List[object]]::new()
foreach ($servicio in $servicios | Where-Object { $_.Nombre -ne 'gateway' }) {
    if (Test-PuertoAbierto $servicio.Puerto) {
        Write-Host "  $($servicio.Nombre) ya está escuchando en el puerto $($servicio.Puerto); se reutiliza." -ForegroundColor DarkYellow
        continue
    }

    $registroSalida = Join-Path $directorioRegistros "$($servicio.Nombre).log"
    $registroError = Join-Path $directorioRegistros "$($servicio.Nombre)-error.log"
    $argumentos = "-jar `"$($artefactos[$servicio.Nombre])`""
    $proceso = Start-Process -FilePath 'java.exe' -ArgumentList $argumentos `
        -WorkingDirectory (Join-Path $raiz $servicio.Carpeta) `
        -RedirectStandardOutput $registroSalida -RedirectStandardError $registroError `
        -WindowStyle Hidden -PassThru
    $procesosIniciados.Add([pscustomobject]@{
        Nombre = $servicio.Nombre
        Id = $proceso.Id
        Inicio = $proceso.StartTime.ToUniversalTime().ToString('o')
        Puerto = $servicio.Puerto
    })
}

Set-Content -LiteralPath $archivoProcesos -Value ($procesosIniciados | ConvertTo-Json) -Encoding utf8

try {
    foreach ($servicio in $servicios | Where-Object { $_.Nombre -ne 'gateway' }) {
        Esperar-Puerto $servicio.Puerto $servicio.Nombre
    }

    $gateway = $servicios | Where-Object { $_.Nombre -eq 'gateway' }
    if (Test-PuertoAbierto $gateway.Puerto) {
        Write-Host "  Gateway ya está escuchando en el puerto $($gateway.Puerto); se reutiliza." -ForegroundColor DarkYellow
    } else {
        $registroSalida = Join-Path $directorioRegistros 'gateway.log'
        $registroError = Join-Path $directorioRegistros 'gateway-error.log'
        $proceso = Start-Process -FilePath 'java.exe' -ArgumentList "-jar `"$($artefactos.gateway)`"" `
            -WorkingDirectory (Join-Path $raiz 'gateway') `
            -RedirectStandardOutput $registroSalida -RedirectStandardError $registroError `
            -WindowStyle Hidden -PassThru
        $procesosIniciados.Add([pscustomobject]@{
            Nombre = 'gateway'
            Id = $proceso.Id
            Inicio = $proceso.StartTime.ToUniversalTime().ToString('o')
            Puerto = $gateway.Puerto
        })
        Set-Content -LiteralPath $archivoProcesos -Value ($procesosIniciados | ConvertTo-Json) -Encoding utf8
    }
    Esperar-Puerto $gateway.Puerto 'Gateway' 90
} catch {
    foreach ($procesoIniciado in $procesosIniciados) {
        Stop-Process -Id ([int]$procesoIniciado.Id) -Force -ErrorAction SilentlyContinue
    }
    Remove-Item -LiteralPath $archivoProcesos -Force -ErrorAction SilentlyContinue
    throw
}

Write-Host ''
Write-Host 'La tienda está lista. El Gateway es http://localhost:8080.' -ForegroundColor Green
Write-Host 'Swagger: http://localhost:8080/swagger-ui.html'
Write-Host 'Para detener los procesos iniciados aquí, ejecuta .\detener-tienda.ps1.'
Write-Host "Registros: $directorioRegistros"

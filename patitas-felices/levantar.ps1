<#
.SYNOPSIS
    Levanta todos los servicios de Patitas Felices en el orden correcto.

.DESCRIPTION
    Orden: Config Server -> Eureka -> ms-auth, ms-duenio, ms-mascota, ms-veterinario -> ms-turno -> ms-gateway.
    Antes de arrancar el siguiente paso espera a que el anterior este listo de verdad
    (Config Server respondiendo, Eureka arriba, cada micro registrado en Eureka).
    Si un servicio ya estaba corriendo (su puerto ocupado), lo saltea.

.PARAMETER SinCompilar
    No compila: usa los .jar que ya estan en cada target/. Mas rapido si no cambiaste codigo.

.PARAMETER EnSegundoPlano
    No abre una ventana por servicio: corren ocultos y los logs van a la carpeta logs/.

.PARAMETER SinAuth
    No levanta ms-auth (puerto 8085). Ojo: sin ms-auth no se puede iniciar sesion
    y el Gateway responde 401 a todo.

.PARAMETER Timeout
    Segundos maximos de espera por cada servicio (por defecto 180).

.EXAMPLE
    .\levantar.ps1
    .\levantar.ps1 -SinCompilar
    .\levantar.ps1 -EnSegundoPlano
#>
param(
    [switch]$SinCompilar,
    [switch]$EnSegundoPlano,
    [switch]$SinAuth,
    [switch]$ConAuth,   # ya no hace falta (ms-auth se levanta siempre); se acepta para no romper
    [int]$Timeout = 180
)

$ErrorActionPreference = 'Stop'
$Raiz = $PSScriptRoot
$Estado = Join-Path $Raiz '.patitas'
$Logs = Join-Path $Raiz 'logs'
$ArchivoPids = Join-Path $Estado 'pids.txt'
$esWindows = ($PSVersionTable.PSEdition -eq 'Desktop') -or $IsWindows

# ---------------------------------------------------------------- servicios
# Espera = como sabemos que el servicio esta listo:
#   config  -> el Config Server ya sirve la configuracion
#   eureka  -> Eureka responde
#   registro-> el servicio aparece registrado en Eureka
$Servicios = @(
    @{ Nombre = 'config-server';  Modulo = 'config-server';  Puerto = 8888; Espera = 'config';  Paso = 1 },
    @{ Nombre = 'eureka-server';  Modulo = 'eureka-server';  Puerto = 8761; Espera = 'eureka';  Paso = 2 },
    @{ Nombre = 'ms-duenio';      Modulo = 'ms-duenio';      Puerto = 8081; Espera = 'registro'; Paso = 3 },
    @{ Nombre = 'ms-mascota';     Modulo = 'ms-mascota';     Puerto = 8082; Espera = 'registro'; Paso = 3 },
    @{ Nombre = 'ms-veterinario'; Modulo = 'ms-veterinario'; Puerto = 8084; Espera = 'registro'; Paso = 3 },
    @{ Nombre = 'ms-auth';        Modulo = 'ms-auth';        Puerto = 8085; Espera = 'registro'; Paso = 3; Opcional = $true },
    @{ Nombre = 'ms-turno';       Modulo = 'ms-turno';       Puerto = 8083; Espera = 'registro'; Paso = 4 },
    @{ Nombre = 'ms-gateway';     Modulo = 'ms-gateway';     Puerto = 8080; Espera = 'registro'; Paso = 5 }
)
if ($SinAuth) { $Servicios = @($Servicios | Where-Object { -not $_.Opcional }) }

# ---------------------------------------------------------------- utilidades
function Escribir($texto, $color = 'Gray') { Write-Host $texto -ForegroundColor $color }
function Titulo($texto) { Write-Host ''; Write-Host "== $texto" -ForegroundColor Cyan }

function PuertoAbierto([int]$puerto) {
    $cliente = New-Object System.Net.Sockets.TcpClient
    try {
        $intento = $cliente.BeginConnect('127.0.0.1', $puerto, $null, $null)
        if (-not $intento.AsyncWaitHandle.WaitOne(500)) { return $false }
        $cliente.EndConnect($intento)
        return $true
    } catch { return $false } finally { $cliente.Close() }
}

function HttpOk([string]$url) {
    try {
        $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 3
        return ($r.StatusCode -ge 200 -and $r.StatusCode -lt 300)
    } catch { return $false }
}

function EstaListo($s) {
    switch ($s.Espera) {
        'config'   { return HttpOk 'http://localhost:8888/ms-duenio/default' }
        'eureka'   { return HttpOk 'http://localhost:8761/eureka/apps' }
        'registro' { return HttpOk ("http://localhost:8761/eureka/apps/" + $s.Nombre.ToUpper()) }
    }
}

function BuscarJava {
    # 1) JAVA_HOME  2) java del PATH  3) JDK descargado por IntelliJ en ~/.jdks
    $candidatos = @()
    if ($env:JAVA_HOME) { $candidatos += $env:JAVA_HOME }
    $enPath = Get-Command java -ErrorAction SilentlyContinue
    if ($enPath) { $candidatos += (Split-Path (Split-Path $enPath.Source -Parent) -Parent) }
    $jdks = Join-Path $HOME '.jdks'
    if (Test-Path $jdks) {
        $candidatos += Get-ChildItem $jdks -Directory | Sort-Object Name -Descending | ForEach-Object { $_.FullName }
    }
    foreach ($home_ in $candidatos) {
        $exe = Join-Path $home_ ('bin/java' + $(if ($esWindows) { '.exe' } else { '' }))
        if (-not (Test-Path $exe)) { continue }
        # java -version escribe en stderr: en Windows PowerShell 5.1 eso cortaria el script con
        # ErrorActionPreference=Stop, por eso se ejecuta con 'Continue' y se pasa todo a texto
        $version = & { $ErrorActionPreference = 'Continue'; & $exe -version 2>&1 } |
            ForEach-Object { "$_" } | Select-Object -First 1
        if ($version -match '"(\d+)') {
            $mayor = [int]$Matches[1]
            if ($mayor -ge 21) { return @{ Home = $home_; Exe = $exe; Version = $mayor } }
        }
    }
    return $null
}

function BuscarJar($modulo) {
    $target = Join-Path (Join-Path $Raiz $modulo) 'target'
    if (-not (Test-Path $target)) { return $null }
    $jar = Get-ChildItem $target -Filter '*.jar' |
        Where-Object { $_.Name -notlike '*-sources.jar' -and $_.Name -notlike '*-javadoc.jar' } |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if ($jar) { return $jar.FullName } else { return $null }
}

function UltimasLineas($s, $n = 25) {
    # Spring escribe en la salida normal (.log) y algunos errores en la de errores (.log.err)
    foreach ($archivo in @("$($s.Nombre).log", "$($s.Nombre).log.err")) {
        $ruta = Join-Path $Logs $archivo
        if ((Test-Path $ruta) -and (Get-Item $ruta).Length -gt 0) {
            Escribir "   --- ultimas lineas de $archivo ---" 'DarkGray'
            Get-Content $ruta -Tail $n | ForEach-Object { Escribir "    $_" 'DarkGray' }
        }
    }
    if (-not $EnSegundoPlano -and $esWindows) { Escribir "   (mira el error en la ventana de $($s.Nombre))" 'Yellow' }
}

function Arrancar($s) {
    $jar = BuscarJar $s.Modulo
    if (-not $jar) { throw "No encontre el .jar de $($s.Modulo). Corre el script sin -SinCompilar." }

    if ($EnSegundoPlano -or -not $esWindows) {
        $log = Join-Path $Logs "$($s.Nombre).log"
        $argumentos = @{
            FilePath               = $Java.Exe
            ArgumentList           = @('-jar', "`"$jar`"")
            WorkingDirectory       = (Join-Path $Raiz $s.Modulo)
            RedirectStandardOutput = $log
            RedirectStandardError  = "$log.err"
            PassThru               = $true
        }
        if ($esWindows) { $argumentos.WindowStyle = 'Hidden' }
        $proceso = Start-Process @argumentos
    } else {
        # Una ventana por servicio, con su nombre en el titulo (como en IntelliJ)
        $comando = "title $($s.Nombre) ($($s.Puerto)) && `"$($Java.Exe)`" -jar `"$jar`""
        $proceso = Start-Process -FilePath 'cmd.exe' -ArgumentList '/k', $comando `
            -WorkingDirectory (Join-Path $Raiz $s.Modulo) -PassThru
    }
    Add-Content -Path $ArchivoPids -Value "$($s.Nombre);$($proceso.Id)"
    return $proceso
}

function EsperarPaso($items) {
    $inicio = Get-Date
    $pendientes = @($items)
    while ($pendientes.Count -gt 0) {
        $siguen = @()
        foreach ($i in $pendientes) {
            if (EstaListo $i.Servicio) {
                $seg = [int]((Get-Date) - $inicio).TotalSeconds
                Escribir ("   [OK] {0,-15} listo en {1}s  -> http://localhost:{2}" -f $i.Servicio.Nombre, $seg, $i.Servicio.Puerto) 'Green'
            } elseif ($i.Proceso -and $i.Proceso.HasExited) {
                Escribir "   [X] $($i.Servicio.Nombre) se cerro al arrancar." 'Red'
                UltimasLineas $i.Servicio
                throw "Fallo $($i.Servicio.Nombre). Revisa su log o su ventana."
            } else {
                $siguen += $i
            }
        }
        $pendientes = $siguen
        if ($pendientes.Count -eq 0) { break }
        if (((Get-Date) - $inicio).TotalSeconds -gt $Timeout) {
            $nombres = ($pendientes | ForEach-Object { $_.Servicio.Nombre }) -join ', '
            foreach ($i in $pendientes) { UltimasLineas $i.Servicio }
            throw "Timeout de $Timeout s esperando: $nombres"
        }
        Start-Sleep -Seconds 2
    }
}

# ---------------------------------------------------------------- 0. chequeos
Titulo 'Chequeos previos'
New-Item -ItemType Directory -Force -Path $Estado, $Logs | Out-Null

$Java = BuscarJava
if (-not $Java) {
    Escribir '   No encontre un JDK 21 o superior.' 'Red'
    Escribir '   Configura la variable JAVA_HOME apuntando a tu JDK (el que usa IntelliJ:' 'Red'
    Escribir '   File > Project Structure > SDK muestra la ruta) y volve a correr el script.' 'Red'
    exit 1
}
$env:JAVA_HOME = $Java.Home
Escribir "   Java $($Java.Version): $($Java.Home)"

if (PuertoAbierto 3306) { Escribir '   MySQL: OK (puerto 3306)' 'Green' }
else { Escribir '   MySQL no responde en el puerto 3306. Los micros van a fallar al conectarse a la base.' 'Yellow' }

# Cada servicio tiene que existir como carpeta y estar declarado en <modules> del pom raiz;
# si no, Maven no lo compila y el script no encuentra su .jar (o arranca uno viejo)
$pomRaiz = Join-Path $Raiz 'pom.xml'
$textoPom = if (Test-Path $pomRaiz) { Get-Content $pomRaiz -Raw } else { '' }
$faltan = $false
foreach ($s in $Servicios) {
    if (-not (Test-Path (Join-Path $Raiz $s.Modulo))) {
        Escribir "   No existe la carpeta $($s.Modulo) en $Raiz" 'Red'; $faltan = $true
    } elseif ($textoPom -notmatch "<module>\s*$([regex]::Escape($s.Modulo))\s*</module>") {
        Escribir "   $($s.Modulo) no esta en <modules> del pom.xml raiz. Agregalo: <module>$($s.Modulo)</module>" 'Red'; $faltan = $true
    }
}
if ($faltan) { exit 1 }
Escribir "   Servicios a levantar: $(($Servicios | ForEach-Object { $_.Nombre }) -join ', ')"

# ---------------------------------------------------------------- 1. compilar
if (-not $SinCompilar) {
    Titulo 'Compilando todos los modulos (mvnw package -DskipTests)'
    $mvnw = Join-Path $Raiz $(if ($esWindows) { 'mvnw.cmd' } else { 'mvnw' })
    Push-Location $Raiz
    try {
        & $mvnw -q -DskipTests package
        if ($LASTEXITCODE -ne 0) { Escribir '   La compilacion fallo. Mira el error de Maven arriba.' 'Red'; exit 1 }
    } finally { Pop-Location }
    Escribir '   Compilacion OK' 'Green'
}

# ---------------------------------------------------------------- 2. levantar por pasos
try {
$pasos = $Servicios | Group-Object { $_.Paso } | Sort-Object { [int]$_.Name }
foreach ($paso in $pasos) {
    $nombres = ($paso.Group | ForEach-Object { $_.Nombre }) -join ', '
    Titulo "Paso $($paso.Name): $nombres"
    $aEsperar = @()
    foreach ($s in $paso.Group) {
        if (PuertoAbierto $s.Puerto) {
            Escribir "   [=] $($s.Nombre) ya estaba corriendo en el puerto $($s.Puerto), lo salteo." 'Yellow'
            $aEsperar += @{ Servicio = $s; Proceso = $null }
            continue
        }
        Escribir "   [>] Arrancando $($s.Nombre)..."
        $aEsperar += @{ Servicio = $s; Proceso = (Arrancar $s) }
    }
    EsperarPaso $aEsperar
}
} catch {
    Write-Host ''
    Escribir "ERROR: $($_.Exception.Message)" 'Red'
    Escribir '   Los servicios que ya arrancaron siguen corriendo. Para frenarlos: detener.bat' 'Yellow'
    exit 1
}

Titulo 'Todo levantado'
Escribir '   Aplicacion:  http://localhost:8080' 'Green'
Escribir '   Eureka:      http://localhost:8761' 'Green'
Escribir '   Swagger:     http://localhost:8081/swagger-ui.html (8082, 8083, 8084 para el resto)'
if (-not $SinAuth) { Escribir '   Login:       http://localhost:8080/login.html  (ms-auth en el 8085)' 'Green' }
if ($EnSegundoPlano) { Escribir "   Logs:        $Logs" }
Escribir '   Para frenar todo: .\detener.ps1 (o doble clic en detener.bat)'

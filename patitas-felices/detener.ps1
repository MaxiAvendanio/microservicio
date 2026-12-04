<#
.SYNOPSIS
    Frena los servicios que levanto levantar.ps1.

.PARAMETER PorPuerto
    Ademas, frena cualquier proceso escuchando en los puertos del proyecto
    (sirve si levantaste algo desde IntelliJ). Solo Windows.
#>
param([switch]$PorPuerto)

$Raiz = $PSScriptRoot
$ArchivoPids = Join-Path (Join-Path $Raiz '.patitas') 'pids.txt'
$esWindows = ($PSVersionTable.PSEdition -eq 'Desktop') -or $IsWindows
$Puertos = 8080, 8081, 8082, 8083, 8084, 8085, 8761, 8888

function Matar([int]$id, [string]$nombre) {
    $p = Get-Process -Id $id -ErrorAction SilentlyContinue
    if (-not $p) { return }
    if ($esWindows) {
        # /T cierra tambien el java que corre dentro de la ventana cmd
        taskkill /PID $id /T /F | Out-Null
    } else {
        Stop-Process -Id $id -Force -ErrorAction SilentlyContinue
    }
    Write-Host "   [x] $nombre (pid $id)" -ForegroundColor Yellow
}

Write-Host '== Deteniendo servicios' -ForegroundColor Cyan
if (Test-Path $ArchivoPids) {
    # En orden inverso: primero gateway y turno, al final Eureka y Config Server
    $lineas = @(Get-Content $ArchivoPids)
    [array]::Reverse($lineas)
    foreach ($l in $lineas) {
        $nombre, $id = $l.Split(';')
        Matar ([int]$id) $nombre
    }
    Remove-Item $ArchivoPids
} else {
    Write-Host '   No hay servicios registrados por levantar.ps1.'
}

if ($PorPuerto) {
    if (-not $esWindows) { Write-Host '   -PorPuerto solo funciona en Windows.'; return }
    foreach ($puerto in $Puertos) {
        Get-NetTCPConnection -LocalPort $puerto -State Listen -ErrorAction SilentlyContinue |
            ForEach-Object { Matar $_.OwningProcess "puerto $puerto" }
    }
}
Write-Host '   Listo.' -ForegroundColor Green

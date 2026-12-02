# Sube el repositorio a GitHub en dos fases (ejecutar desde la carpeta del repo).
#   Fase 1 (repo recién creado, SIN protección todavía):  .\scripts\subir_a_github.ps1 -Fase 1
#   Fase 2 (después de configurar la protección de main): .\scripts\subir_a_github.ps1 -Fase 2
param([Parameter(Mandatory = $true)][ValidateSet("1", "2")][string]$Fase,
      [string]$Usuario = "egho22",
      [string]$Repo = "hardening-punto-venta")

$ErrorActionPreference = "Stop"
$url = "https://github.com/$Usuario/$Repo.git"

if (-not ((git remote) -contains "origin")) { git remote add origin $url }

if ($Fase -eq "1") {
    # main con el código base vulnerable, el pipeline y el README
    git push -u origin main
    Write-Host "Listo. Ahora configura la protección de main (guía, paso 4) y corre la fase 2."
}
else {
    $ramas = @(
        "fix/V-01-password-en-url",
        "fix/V-02-logging-datos-sensibles",
        "fix/V-03-broken-access-control",
        "fix/V-04-sql-injection",
        "fix/V-05-stack-trace-expuesto",
        "test/ci-fail"
    )
    foreach ($r in $ramas) { git push -u origin $r }
    Write-Host "Ramas subidas. Abre un Pull Request por cada rama hacia main (guía, paso 7)."
}

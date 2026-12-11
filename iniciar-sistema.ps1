$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$nodeDir = 'C:\Program Files\nodejs'
$dockerDir = Join-Path $env:LOCALAPPDATA 'Programs\DockerDesktop\resources\bin'
$dockerDesktop = Join-Path $env:LOCALAPPDATA 'Programs\DockerDesktop\Docker Desktop.exe'

if (-not (Test-Path (Join-Path $nodeDir 'node.exe'))) {
    throw "No encuentro Node.js en $nodeDir."
}
if (-not (Test-Path (Join-Path $nodeDir 'npm.cmd'))) {
    throw "No encuentro npm.cmd en $nodeDir."
}
if (-not (Test-Path (Join-Path $dockerDir 'docker.exe'))) {
    throw "No encuentro Docker CLI en $dockerDir. Comprueba la instalación de Docker Desktop."
}

$env:Path = "$nodeDir;$dockerDir;$env:Path"
$nodeVersion = (& (Join-Path $nodeDir 'node.exe') --version).Trim()
if ([version]$nodeVersion.TrimStart('v') -lt [version]'26.14.0' -or
    [version]$nodeVersion.TrimStart('v') -ge [version]'27.0.0') {
    throw "Se requiere Node.js 26.14 o superior dentro de la versión 26; se encontró $nodeVersion."
}
Write-Host "Node.js: $nodeVersion"
Write-Host 'La API se compilará y ejecutará con JDK 25 dentro de Docker.'

if (-not (Get-Process -Name 'Docker Desktop' -ErrorAction SilentlyContinue)) {
    Start-Process -FilePath $dockerDesktop
    Write-Host 'Iniciando Docker Desktop...'
}

$dockerReady = $false
for ($i = 0; $i -lt 90; $i++) {
    & (Join-Path $dockerDir 'docker.exe') info *> $null
    if ($LASTEXITCODE -eq 0) {
        $dockerReady = $true
        break
    }
    Start-Sleep -Seconds 2
}
if (-not $dockerReady) {
    throw 'Docker Desktop no quedó listo. Ábrelo y revisa que WSL 2 esté habilitado; luego vuelve a ejecutar este archivo.'
}

Push-Location $root
try {
    & (Join-Path $dockerDir 'docker.exe') compose up -d --build
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo iniciar PostgreSQL y la API con Docker Compose.' }
} finally {
    Pop-Location
}

if (-not (Test-Path (Join-Path $root 'frontend\.env.local'))) {
    Copy-Item (Join-Path $root 'frontend\.env.example') (Join-Path $root 'frontend\.env.local')
}

$frontendDir = Join-Path $root 'frontend'
if (-not (Test-Path (Join-Path $frontendDir 'node_modules'))) {
    Write-Host 'Instalando dependencias del frontend...'
    Push-Location $frontendDir
    try {
        & (Join-Path $nodeDir 'npm.cmd') install
        if ($LASTEXITCODE -ne 0) { throw 'Falló npm install.' }
    } finally {
        Pop-Location
    }
}

Start-Process -FilePath 'powershell.exe' -WorkingDirectory $frontendDir -ArgumentList @('-NoExit', '-Command', "& '$nodeDir\npm.cmd' run dev")
Write-Host 'Frontend: http://localhost:3000'
Write-Host 'API en Docker: http://localhost:8080'

$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not (Test-Path ".\fabric-server-launch.jar") -or
    -not (Test-Path ".\server.jar")) {
    throw "Install the Fabric 26.3 server files first with .\install-server.ps1."
}

& java -Xms2G -Xmx4G -jar ".\fabric-server-launch.jar" nogui

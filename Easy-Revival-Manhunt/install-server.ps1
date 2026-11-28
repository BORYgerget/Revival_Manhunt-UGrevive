$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

function Find-Python {
    foreach ($candidate in @("py", "python", "python3")) {
        $command = Get-Command $candidate -ErrorAction SilentlyContinue
        if ($command) {
            if ($candidate -eq "py") {
                return @("py")
            }
            return @($candidate)
        }
    }
    throw "Python 3 is required. Install Python 3 and add it to PATH."
}

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "Java 25 is required. Install Java 25 and reopen PowerShell."
}

$javaVersionOutput = & java -XshowSettings:properties -version 2>&1 |
    Select-String "java\.specification\.version"
if (-not $javaVersionOutput) {
    throw "Unable to determine the Java version."
}

$javaVersion = ([regex]::Match(
    $javaVersionOutput.ToString(),
    "([0-9]+)"
)).Groups[1].Value
if ([int]$javaVersion -lt 25) {
    throw "Java 25 or newer is required; found Java $javaVersion."
}

$pythonCommand = Find-Python
$existingServerFiles = @(
    "fabric-server-launch.jar",
    "server.jar",
    "libraries",
    "versions"
)
foreach ($item in $existingServerFiles) {
    if (Test-Path (Join-Path $PSScriptRoot $item)) {
        throw "A server launcher or Minecraft server files already exist. Move them before rerunning this installer."
    }
}

$installer = Join-Path $env:TEMP "fabric-installer-1.1.2.jar"
try {
    Invoke-WebRequest `
        -Uri "https://maven.fabricmc.net/net/fabricmc/fabric-installer/1.1.2/fabric-installer-1.1.2.jar" `
        -OutFile $installer

    & java -jar $installer server `
        -dir $PSScriptRoot `
        -mcversion 26.3 `
        -loader 0.20.1 `
        -downloadMinecraft
    if ($LASTEXITCODE -ne 0) {
        throw "The Fabric installer failed."
    }

    & $pythonCommand[0] install-mods.py
    if ($LASTEXITCODE -ne 0) {
        throw "The UGrevive mod installer failed."
    }

    Write-Host "Fabric server and UGrevive setup are installed."
}
finally {
    Remove-Item $installer -Force -ErrorAction SilentlyContinue
}

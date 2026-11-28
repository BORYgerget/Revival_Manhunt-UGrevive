# Windows quick setup

This guide installs and starts the UGrevive Minecraft 26.3 server on Windows
with PowerShell.

## 1. Install Java 25

Install a Java 25 JDK or JRE and reopen PowerShell after installation.
Verify it with:

```powershell
java -version
```

The first line must report Java 25 or newer. If `java` is not recognized,
install Java 25 and add its `bin` directory to `PATH`.

## 2. Extract the setup

Extract `UGrevive-Server-Setup-26.3.zip`, then open PowerShell in the extracted
folder (the folder containing `install-server.ps1`). You can do this by
right-clicking in the folder and selecting **Open in Terminal**.

## 3. Install the server

Run:

```powershell
.\install-server.ps1
```

The installer:

- verifies Java 25 or newer;
- downloads the Fabric 26.3 server installer;
- downloads and verifies the pinned UGrevive and third-party mods;
- preserves existing server files and does not overwrite mismatched mods.

If Python is not recognized, install Python 3 and enable the
**Add python.exe to PATH** option. Reopen PowerShell, then retry the installer.

Optional mods:

```powershell
python install-mods.py --with-skinrestorer
python install-mods.py --with-piglin-bartering
```

Use `py install-mods.py` instead of `python` if that command works on your
system.

## 4. Start the server

Run:

```powershell
.\start.ps1
```

Stop the server with `stop` in the server console, or press `Ctrl+C` only if
the server does not respond to a normal stop command.

## PowerShell execution policy

If Windows blocks `install-server.ps1` or `start.ps1`, review the policy and
unblock the downloaded scripts:

```powershell
Get-ExecutionPolicy
Unblock-File .\install-server.ps1
Unblock-File .\start.ps1
```

If policies still block local scripts, run an unsigned script only after
reviewing it:

```powershell
powershell -ExecutionPolicy Bypass -File .\install-server.ps1
powershell -ExecutionPolicy Bypass -File .\start.ps1
```

Organization-managed devices may require approval for script execution.

## Troubleshooting

- **Java or Python is not found:** reopen PowerShell after installing it, then
  verify `java -version`, `python --version`, or `py --version`.
- **Existing server detected:** move the existing launcher, server jar,
  `libraries`, or `versions` directory before rerunning the installer.
- **Port already in use:** change `server-port` in `server.properties`.
- **Offline-mode warning:** keep the server on a private network or behind a
  correctly configured trusted proxy.
- **Firewall prompt:** allow only the Minecraft server port and network type
  you intend to use.

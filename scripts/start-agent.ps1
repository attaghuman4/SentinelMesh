# Starts monitoring in THIS visible terminal. Shows a notice and asks for YES first.
# Nothing is installed or auto-started. Stop with Ctrl+C.
$ErrorActionPreference = "Stop"
$agentDir = Join-Path (Split-Path -Parent $PSScriptRoot) "windows-agent"
Set-Location $agentDir
& (Join-Path $agentDir ".venv\Scripts\python.exe") -m agent run

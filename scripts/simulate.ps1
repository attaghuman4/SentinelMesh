# Sends clearly labelled SIMULATED events (source=simulation, is_test=true).
# Scenarios: process, startup, login-burst, benign-logins, correlation, demo
# Usage:  .\scripts\simulate.ps1 correlation
param([Parameter(Mandatory = $true)][string]$Scenario)
$ErrorActionPreference = "Stop"
$agentDir = Join-Path (Split-Path -Parent $PSScriptRoot) "windows-agent"
Set-Location $agentDir
& (Join-Path $agentDir ".venv\Scripts\python.exe") -m agent simulate $Scenario

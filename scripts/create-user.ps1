# Creates the administrator account (asks for the password; nothing is stored in plain text).
# Usage:  .\scripts\create-user.ps1 atta
param([Parameter(Mandatory = $true)][string]$Username)
$ErrorActionPreference = "Stop"
$backend = Join-Path (Split-Path -Parent $PSScriptRoot) "backend"
Set-Location $backend
Write-Host "Password rules: at least 10 characters, upper- and lower-case letters, and a digit."
& (Join-Path $backend ".venv\Scripts\python.exe") -m app.cli create-user $Username

param(
  [string]$ComposeFile = "",
  [string]$OutputPath = "",
  [switch]$IncludeMinio,
  [string]$DockerContext = ""
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$composePath = if ($ComposeFile) { $ComposeFile } else { Join-Path $projectRoot "docker-compose.yml" }
if (-not (Test-Path -LiteralPath $composePath)) {
  throw "docker-compose.yml not found at: $composePath"
}

if (-not $OutputPath) {
  $OutputPath = Join-Path $projectRoot "offline-images.tar"
}

function Run-Docker([string[]]$DockerArgs) {
  $prefix = @()
  if ($DockerContext) {
    $prefix = @("--context", $DockerContext)
  }
  Write-Host ("[CMD] docker " + (($prefix + $DockerArgs) -join " "))
  & docker @prefix @DockerArgs
  if ($LASTEXITCODE -ne 0) {
    throw "docker $($DockerArgs -join ' ') failed"
  }
}

Write-Host "============================================"
Write-Host " Export Offline Docker Images"
Write-Host "============================================"
Write-Host "[INFO] Compose: $composePath"
Write-Host "[INFO] Output:  $OutputPath"
if ($DockerContext) {
  Write-Host "[INFO] Docker context: $DockerContext"
}
Write-Host ""

# Ensure docker engine reachable
try {
  Run-Docker @("version")
  Run-Docker @("info") | Out-Null
} catch {
  $msg = $_.Exception.Message
  Write-Host ""
  Write-Host "[ERROR] Docker engine is not reachable." -ForegroundColor Red
  Write-Host "" 
  Write-Host "Common fixes (Windows + Docker Desktop):"
  Write-Host "1) Start Docker Desktop and wait until it shows 'Running'"
  Write-Host "2) In Docker Desktop Settings: enable WSL2 engine (or ensure Linux engine is running)"
  Write-Host "3) Check Docker context: run 'docker context ls' and ensure the active one matches your engine"
  Write-Host "   - If current context is 'desktop-linux', Docker Desktop Linux engine must be running"
  Write-Host "   - You can also pass -DockerContext <name> to this script"
  Write-Host ""
  throw $_
}

# 1) Pull public images (faster than building)
Run-Docker @("pull","mysql:8.0")
Run-Docker @("pull","redis:7-alpine")
Run-Docker @("pull","nginx:1.27-alpine")

if ($IncludeMinio) {
  Run-Docker @("pull","minio/minio:RELEASE.2024-12-18T02-00-00Z")
}

# 2) Build local images (backend/frontend/whisper)
Run-Docker @("compose","-f",$composePath,"build","backend","frontend","whisper")

# 3) Export images
$images = @(
  "mysql:8.0",
  "redis:7-alpine",
  "nginx:1.27-alpine",
  "child-english-platform-backend:local",
  "child-english-platform-frontend:local",
  "child-english-platform-whisper:local"
)
if ($IncludeMinio) {
  $images += "minio/minio:RELEASE.2024-12-18T02-00-00Z"
}

if (Test-Path -LiteralPath $OutputPath) {
  Remove-Item -LiteralPath $OutputPath -Force
}

Run-Docker (@("save","-o",$OutputPath) + $images)

$sizeMB = [Math]::Round(((Get-Item -LiteralPath $OutputPath).Length / 1MB), 2)
Write-Host ""
Write-Host "============================================"
Write-Host " Export completed!"
Write-Host "============================================"
Write-Host "[INFO] File: $OutputPath"
Write-Host "[INFO] Size: ${sizeMB} MB"
Write-Host ""
Write-Host "Send to classmates/teachers:"
Write-Host "- Put offline-images.tar next to docker-start.bat"
Write-Host "- Double-click docker-start.bat and choose 'y' to load offline images"

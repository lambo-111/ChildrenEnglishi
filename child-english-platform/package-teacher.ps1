$ErrorActionPreference = 'Stop'

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location -LiteralPath $scriptDir

Write-Host "============================================"
Write-Host " Child English Platform - Package for Teacher"
Write-Host "============================================"
Write-Host ""
Write-Host "[INFO] Script directory: $scriptDir"

$today = Get-Date -Format 'yyyyMMdd'
$timeTag = Get-Date -Format 'HHmmss'
$packageName = "child-english-platform-teacher-$today-$timeTag.zip"

function Get-PathSizeBytes([string]$path) {
  if (-not (Test-Path -LiteralPath $path)) { return 0 }
  $item = Get-Item -LiteralPath $path
  if ($item -is [System.IO.FileInfo]) { return $item.Length }
  return (Get-ChildItem -LiteralPath $path -Recurse -File -Force | Measure-Object -Property Length -Sum).Sum
}

$minOverheadBytes = 2GB
$scriptDriveName = ([System.IO.Path]::GetPathRoot($scriptDir)).Substring(0, 1)
$scriptDrive = Get-PSDrive -Name $scriptDriveName -ErrorAction SilentlyContinue
$bestDrive = Get-PSDrive -PSProvider FileSystem | Sort-Object Free -Descending | Select-Object -First 1

$frontendDistPath = Join-Path $scriptDir 'frontend\child-english-frontend\dist'
$offlineTar = Join-Path $scriptDir 'offline-images.tar'
$backendJarPath = Join-Path $scriptDir 'target'
$backendJar = Get-ChildItem -LiteralPath $backendJarPath -File -Filter '*.jar' -ErrorAction SilentlyContinue | Sort-Object Length -Descending | Select-Object -First 1

$estimatedBytes = (Get-PathSizeBytes $frontendDistPath) + (Get-PathSizeBytes $offlineTar)
if ($backendJar) { $estimatedBytes += $backendJar.Length }
$estimatedBytes += $minOverheadBytes

$packageOutDir = $scriptDir
if ($env:CHILD_ENGLISH_PACKAGE_OUT) { $packageOutDir = $env:CHILD_ENGLISH_PACKAGE_OUT }
if ($scriptDrive -and $bestDrive -and ($scriptDrive.Free -lt $estimatedBytes)) { $packageOutDir = (Join-Path $bestDrive.Root 'child-english-platform-pack-out') }
if (-not (Test-Path -LiteralPath $packageOutDir)) { New-Item -ItemType Directory -Path $packageOutDir | Out-Null }
$zipPath = Join-Path $packageOutDir $packageName

$tempBase = [System.IO.Path]::GetTempPath()
if ($env:CHILD_ENGLISH_PACKAGE_TEMP) { $tempBase = $env:CHILD_ENGLISH_PACKAGE_TEMP }
if ($scriptDrive -and $bestDrive -and ($scriptDrive.Free -lt $estimatedBytes)) { $tempBase = (Join-Path $bestDrive.Root 'child-english-platform-pack-temp') }
if (-not (Test-Path -LiteralPath $tempBase)) { New-Item -ItemType Directory -Path $tempBase | Out-Null }

$needGB = [Math]::Round(($estimatedBytes / 1GB), 2)
$freeGB = if ($scriptDrive) { [Math]::Round(($scriptDrive.Free / 1GB), 2) } else { 0 }
Write-Host "[INFO] Estimated required free space: ${needGB} GB"
Write-Host "[INFO] Script drive free space: ${freeGB} GB"
Write-Host "[INFO] Package output: $zipPath"
Write-Host "[INFO] Temp staging base: $tempBase"

$tempRoot = Join-Path $tempBase ("child-english-platform-teacher-" + ([Guid]::NewGuid().ToString('N')))
$tempDir = Join-Path $tempRoot 'temp-deploy'

$backendJar = $null

function Assert-Path([string]$path, [string]$message) {
  if (-not (Test-Path -LiteralPath $path)) {
    throw $message
  }
}

function Write-TextFile([string]$path, [string]$content) {
  $dir = Split-Path -Parent $path
  if ($dir -and -not (Test-Path -LiteralPath $dir)) {
    New-Item -ItemType Directory -Path $dir | Out-Null
  }
  Set-Content -LiteralPath $path -Value $content -Encoding UTF8
}

Write-Host "[INFO] Cleaning old files..."
if (Test-Path -LiteralPath $zipPath) { Remove-Item -LiteralPath $zipPath -Force }

try {
  if (Test-Path -LiteralPath $tempRoot) { Remove-Item -LiteralPath $tempRoot -Recurse -Force }
  New-Item -ItemType Directory -Path $tempDir | Out-Null

  Write-Host "[INFO] Checking required files..."
  Assert-Path (Join-Path $scriptDir 'docker-compose.yml') 'docker-compose.yml not found'
  Assert-Path (Join-Path $scriptDir 'docker-start-teacher.bat') 'docker-start-teacher.bat not found'
  Assert-Path (Join-Path $scriptDir 'docker-compose.external-mysql.yml') 'docker-compose.external-mysql.yml not found'
  Assert-Path (Join-Path $scriptDir 'requirements.txt') 'requirements.txt not found (required by Whisper service)'
  Assert-Path (Join-Path $scriptDir 'whisper-service.py') 'whisper-service.py not found (required by Whisper service)'
  Assert-Path $backendJarPath 'target folder not found (build backend first)'
  Assert-Path $frontendDistPath 'frontend dist not found (build frontend first)'
  Assert-Path (Join-Path $scriptDir 'frontend\child-english-frontend\nginx.conf') 'frontend\child-english-frontend\nginx.conf not found'
  Assert-Path (Join-Path $scriptDir 'docker\whisper\Dockerfile') 'docker\whisper\Dockerfile not found'
  Assert-Path (Join-Path $scriptDir 'docker\mysql-init\01-init.sql') 'docker\mysql-init\01-init.sql not found'
  Assert-Path (Join-Path $scriptDir 'src\main\resources\schema.sql') 'src\main\resources\schema.sql not found'
  Assert-Path (Join-Path $scriptDir 'uploads') 'uploads folder not found'
  Assert-Path (Join-Path $scriptDir 'scripts') 'scripts folder not found'

  $backendJar = Get-ChildItem -LiteralPath $backendJarPath -File -Filter '*.jar' | Sort-Object Length -Descending | Select-Object -First 1
  if (-not $backendJar) {
    throw 'No backend jar found under target/*.jar (build backend first)'
  }

  $docFile = Get-ChildItem -LiteralPath $scriptDir -File -Filter '*.md' | Sort-Object Name | Select-Object -First 1
  if (-not $docFile) {
    throw 'No .md documentation file found in project root'
  }

  Write-Host "[INFO] Copying files..."

  # docker-compose.yml: remove src/schema.sql bind-mount for B-mode package
  $composeSrc = Join-Path $scriptDir 'docker-compose.yml'
  $composeDst = Join-Path $tempDir 'docker-compose.yml'
  $composeLines = Get-Content -LiteralPath $composeSrc
  $composeLines = $composeLines | Where-Object { $_ -notmatch '\./src/main/resources/schema\.sql' }
  Write-TextFile $composeDst ($composeLines -join "`n")

  Copy-Item -LiteralPath (Join-Path $scriptDir 'docker-compose.external-mysql.yml') -Destination (Join-Path $tempDir 'docker-compose.external-mysql.yml') -Force

  $offlineTar = Join-Path $scriptDir 'offline-images.tar'
  if (Test-Path -LiteralPath $offlineTar) {
    Write-Host "[INFO] Found offline-images.tar, including in package..."
    Copy-Item -LiteralPath $offlineTar -Destination $tempDir -Force
  }

  Copy-Item -LiteralPath (Join-Path $scriptDir 'requirements.txt') -Destination $tempDir -Force
  Copy-Item -LiteralPath (Join-Path $scriptDir 'whisper-service.py') -Destination $tempDir -Force
  Copy-Item -LiteralPath $docFile.FullName -Destination $tempDir -Force

  # Teacher entry script inside zip
  Copy-Item -LiteralPath (Join-Path $scriptDir 'docker-start-teacher.bat') -Destination (Join-Path $tempDir 'docker-start.bat') -Force

  # Copy folders
  Copy-Item -LiteralPath (Join-Path $scriptDir 'docker') -Destination (Join-Path $tempDir 'docker') -Recurse -Force

  # Utility scripts (SQL / PowerShell helpers)
  Copy-Item -LiteralPath (Join-Path $scriptDir 'scripts') -Destination (Join-Path $tempDir 'scripts') -Recurse -Force

  Copy-Item -LiteralPath (Join-Path $scriptDir 'src\main\resources\schema.sql') -Destination (Join-Path $tempDir 'docker\mysql-init\02-schema.sql') -Force

  $uploadsDst = Join-Path $tempDir 'uploads'
  New-Item -ItemType Directory -Path $uploadsDst -Force | Out-Null
  $meta = Join-Path $scriptDir 'uploads\.file-metadata.json'
  if (Test-Path -LiteralPath $meta) { Copy-Item -LiteralPath $meta -Destination (Join-Path $uploadsDst '.file-metadata.json') -Force }
  Get-ChildItem -LiteralPath (Join-Path $scriptDir 'uploads') -File -Include *.jpg,*.jpeg,*.png,*.mp3 -ErrorAction SilentlyContinue | ForEach-Object {
    Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $uploadsDst $_.Name) -Force
  }

  # Backend artifact (B-mode)
  $targetDst = Join-Path $tempDir 'target'
  New-Item -ItemType Directory -Path $targetDst -Force | Out-Null
  Copy-Item -LiteralPath $backendJar.FullName -Destination (Join-Path $targetDst 'app.jar') -Force

  # Backend Dockerfile (runtime only, no maven)
  $backendDockerfile = @"
FROM eclipse-temurin:8-jre
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
COPY target/app.jar /app/app.jar
RUN mkdir -p /app/uploads /app/logs
EXPOSE 8080
ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/app/app.jar"]
"@
  Write-TextFile (Join-Path $tempDir 'Dockerfile') $backendDockerfile

  # Frontend artifact (B-mode)
  $frontendDst = Join-Path $tempDir 'frontend\child-english-frontend'
  New-Item -ItemType Directory -Path $frontendDst -Force | Out-Null

  Copy-Item -LiteralPath (Join-Path $scriptDir 'frontend\child-english-frontend\nginx.conf') -Destination (Join-Path $frontendDst 'nginx.conf') -Force
  Copy-Item -LiteralPath $frontendDistPath -Destination (Join-Path $frontendDst 'dist') -Recurse -Force

  # Frontend Dockerfile (runtime only, no node)
  $frontendDockerfile = @"
FROM nginx:1.27-alpine
COPY dist /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
"@
  Write-TextFile (Join-Path $frontendDst 'Dockerfile') $frontendDockerfile

  Write-Host "[INFO] Writing VERSION.txt..."
  @(
    '# Child English Platform - Deployment Package',
    '',
    ('Packaging time: ' + (Get-Date)),
    'Version: V1.0',
    '',
    'Contents:',
    '- Complete Docker configuration',
    '- B-mode: prebuilt backend jar and frontend dist included (faster startup)',
    '- Database init scripts and demo data',
    '- Whisper service files (requirements.txt / whisper-service.py)',
    '- One-click run script: docker-start.bat'
  ) | Set-Content -LiteralPath (Join-Path $tempDir 'VERSION.txt') -Encoding UTF8

  Write-Host "[INFO] Compressing files (this may take a few minutes)..."
  $maxRetries = 5
  for ($i = 1; $i -le $maxRetries; $i++) {
    try {
      Compress-Archive -Path (Join-Path $tempDir '*') -DestinationPath $zipPath -Force
      break
    } catch {
      if ($i -eq $maxRetries) { throw }
      Start-Sleep -Seconds (2 * $i)
    }
  }

  $sizeMB = [Math]::Round(((Get-Item -LiteralPath $zipPath).Length / 1MB), 2)
  Write-Host ""
  Write-Host "============================================"
  Write-Host " Package completed!"
  Write-Host "============================================"
  Write-Host "[INFO] File: $zipPath"
  Write-Host "[INFO] Size: ${sizeMB} MB"
  Write-Host ""
  Write-Host "Send to teacher:"
  Write-Host "- Extract zip"
  Write-Host "- Double-click docker-start.bat"
  Write-Host "- Visit http://localhost:8088"
}
finally {
  if (Test-Path -LiteralPath $tempRoot) {
    try { Remove-Item -LiteralPath $tempRoot -Recurse -Force } catch {}
  }
}

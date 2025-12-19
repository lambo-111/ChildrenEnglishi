param(
  [int]$TailLines = 300,
  [string]$ComposeFile = "",
  [string]$ReportPath = "",
  [switch]$SkipHttp,
  [switch]$SkipLogs
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

function New-Timestamp {
  return (Get-Date).ToString("yyyyMMdd-HHmmss")
}

$projectRoot = Split-Path -Parent $PSScriptRoot
$composePath = if ($ComposeFile) { $ComposeFile } else { Join-Path $projectRoot "docker-compose.yml" }
if (-not (Test-Path $composePath)) {
  throw "docker-compose.yml not found at: $composePath"
}

$logsDir = Join-Path $projectRoot "logs"
if (-not (Test-Path $logsDir)) {
  New-Item -ItemType Directory -Path $logsDir | Out-Null
}

if (-not $ReportPath) {
  $ReportPath = Join-Path $logsDir ("healthcheck-" + (New-Timestamp) + ".txt")
}

$report = New-Object System.Collections.Generic.List[string]
function Write-ReportLine([string]$line) {
  $report.Add($line)
  Write-Host $line
}

function Run-Docker([string[]]$DockerArgs) {
  $output = & docker @DockerArgs 2>&1
  if ($LASTEXITCODE -ne 0) {
    throw "docker $($DockerArgs -join ' ') failed: $output"
  }
  return $output
}

Write-ReportLine "=== Child English Platform Health Check ==="
Write-ReportLine "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-ReportLine "Compose: $composePath"
Write-ReportLine "Report: $ReportPath"
Write-ReportLine ""

# 1) Docker daemon reachable
try {
  $null = Run-Docker @("version")
  Write-ReportLine "[PASS] Docker engine reachable"
} catch {
  Write-ReportLine "[FAIL] Docker engine unreachable: $($_.Exception.Message)"
  $report | Set-Content -Encoding UTF8 -Path $ReportPath
  exit 1
}

# 2) Resolve services from compose
$servicesText = Run-Docker @("compose","-f",$composePath,"config","--services")
$services = @($servicesText | Where-Object { $_ -and $_.Trim() -ne "" } | ForEach-Object { $_.Trim() })
Write-ReportLine ("Services: " + ($services -join ", "))
Write-ReportLine ""

# 3) Container status + health
$psRows = $null
$psJsonOk = $true
try {
  $psRaw = Run-Docker @("compose","-f",$composePath,"ps","--format","json")
  $psRows = $psRaw | ConvertFrom-Json
} catch {
  $psJsonOk = $false
}

$failed = New-Object System.Collections.Generic.List[string]
$warned = New-Object System.Collections.Generic.List[string]

function Add-Fail([string]$msg) { $failed.Add($msg); Write-ReportLine ("[FAIL] " + $msg) }
function Add-Warn([string]$msg) { $warned.Add($msg); Write-ReportLine ("[WARN] " + $msg) }
function Add-Pass([string]$msg) { Write-ReportLine ("[PASS] " + $msg) }

Write-ReportLine "--- Docker Compose Status ---"
if ($psJsonOk -and $psRows) {
  foreach ($svc in $services) {
    $row = $psRows | Where-Object { $_.Service -eq $svc } | Select-Object -First 1
    if (-not $row) {
      Add-Fail "service '$svc' has no running container"
      continue
    }

    $state = "$($row.State)"
    $health = if ($row.PSObject.Properties.Name -contains "Health") { "$($row.Health)" } else { "" }

    $ok = $true
    if ($state -ne "running") { $ok = $false }
    if ($health -and $health -ne "healthy") { $ok = $false }

    if ($ok) {
      if ($health) {
        Add-Pass "$svc is $state ($health)"
      } else {
        Add-Pass "$svc is $state"
      }
    } else {
      Add-Fail "$svc not healthy: state=$state health=$health status=$($row.Status)"
    }
  }
} else {
  $psText = Run-Docker @("compose","-f",$composePath,"ps")
  Write-ReportLine "docker compose ps (raw):"
  Write-ReportLine $psText
  Add-Warn "compose ps JSON format not available; status check is less strict"
}
Write-ReportLine ""

# 4) HTTP endpoints
if (-not $SkipHttp) {
  Write-ReportLine "--- HTTP Checks ---"

  function Test-Http([string]$name, [string]$url) {
    try {
      $iwParams = @{
        Uri         = $url
        Method      = 'GET'
        TimeoutSec  = 10
        ErrorAction = 'Stop'
      }
      $iwrCmd = Get-Command Invoke-WebRequest
      if ($iwrCmd.Parameters.ContainsKey('UseBasicParsing')) {
        $iwParams.UseBasicParsing = $true
      }
      $resp = Invoke-WebRequest @iwParams
      Add-Pass "$name $url => HTTP $($resp.StatusCode)"
      return $true
    } catch {
      Add-Fail "$name $url => $($_.Exception.Message)"
      return $false
    }
  }

  Test-Http "Frontend" "http://localhost:8088/" | Out-Null
  Test-Http "Backend health" "http://localhost:8080/management/health" | Out-Null
  Test-Http "Whisper health" "http://localhost:5000/health" | Out-Null

  Write-ReportLine ""
} else {
  Add-Warn "HTTP checks skipped"
}

# 5) Log scanning
if (-not $SkipLogs) {
  Write-ReportLine "--- Log Scan (last $TailLines lines) ---"

  $failPatterns = @(
    "CannotGetJdbcConnectionException",
    "jdbcUrl is required",
    "Unsupported character encoding",
    "BindException",
    "OutOfMemoryError",
    "Killed process",
    "segmentation fault",
    "panic"
  )

  $warnPatterns = @(
    "\bERROR\b",
    "\bException\b",
    "\bFATAL\b"
  )

  foreach ($svc in @("backend","frontend","mysql","redis","whisper")) {
    if (-not ($services -contains $svc)) { continue }

    Write-ReportLine "[$svc]"
    $log = Run-Docker @("compose","-f",$composePath,"logs","--no-color","--tail",$TailLines,$svc)

    $failMatches = @($log | Select-String -Pattern $failPatterns -SimpleMatch)
    if ($failMatches.Count -gt 0) {
      $hitPatterns = @($failMatches | ForEach-Object { $_.Pattern } | Select-Object -Unique)
      Add-Fail "$svc logs contain fatal patterns: $($hitPatterns -join ', ')"
      Write-ReportLine ("fatal match count: " + $failMatches.Count)
      foreach ($m in ($failMatches | Select-Object -First 8)) {
        Write-ReportLine ("  " + $m.Line.TrimEnd())
      }
    } else {
      $warnMatches = @($log | Select-String -Pattern $warnPatterns)
      if ($warnMatches.Count -gt 0) {
        $hitPatterns = @($warnMatches | ForEach-Object { $_.Pattern } | Select-Object -Unique)
        Add-Warn "$svc logs contain warning patterns: $($hitPatterns -join ', ')"
        Write-ReportLine ("warn match count: " + $warnMatches.Count)
        foreach ($m in ($warnMatches | Select-Object -First 8)) {
          Write-ReportLine ("  " + $m.Line.TrimEnd())
        }
      } else {
        Add-Pass "$svc logs look clean"
      }
    }

    Write-ReportLine ""
  }
} else {
  Add-Warn "Log scan skipped"
}

Write-ReportLine "--- Summary ---"
Write-ReportLine "Fails: $($failed.Count)"
Write-ReportLine "Warns: $($warned.Count)"

$report | Set-Content -Encoding UTF8 -Path $ReportPath

if ($failed.Count -gt 0) {
  Write-ReportLine "RESULT: FAIL"
  exit 1
}

Write-ReportLine "RESULT: PASS"
exit 0

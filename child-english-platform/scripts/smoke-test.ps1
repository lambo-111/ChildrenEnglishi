param(
  [string]$BackendBaseUrl = "http://localhost:8080",
  [string]$Token = "",
  [long]$ReceiverId = 0,
  [string]$FileType = "chat",
  [string]$ReportPath = ""
)

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

try {
  Add-Type -AssemblyName System.Net.Http -ErrorAction Stop
} catch {
}

function Invoke-GetWeb([string]$url) {
  $req = [System.Net.HttpWebRequest]::Create($url)
  $req.Method = 'GET'
  $req.AllowAutoRedirect = $true
  if ($Token) {
    $req.Headers.Add('Authorization', "Bearer $Token")
  }
  $resp = $null
  try {
    $resp = [System.Net.HttpWebResponse]$req.GetResponse()
  } catch [System.Net.WebException] {
    if ($_.Exception.Response) {
      $resp = [System.Net.HttpWebResponse]$_.Exception.Response
    } else {
      throw
    }
  }
  try {
    $reader = New-Object System.IO.StreamReader($resp.GetResponseStream(), [System.Text.Encoding]::UTF8)
    $body = $reader.ReadToEnd()
    $reader.Close()
    return @{ Status = [int]$resp.StatusCode; Body = $body }
  } finally {
    if ($resp) { $resp.Close() }
  }
}

function Invoke-PostJsonWeb([string]$url, [string]$json) {
  $req = [System.Net.HttpWebRequest]::Create($url)
  $req.Method = 'POST'
  $req.AllowAutoRedirect = $true
  $req.ContentType = 'application/json; charset=utf-8'
  if ($Token) {
    $req.Headers.Add('Authorization', "Bearer $Token")
  }
  $bytes = [System.Text.Encoding]::UTF8.GetBytes($json)
  $req.ContentLength = $bytes.Length
  $stream = $req.GetRequestStream()
  $stream.Write($bytes, 0, $bytes.Length)
  $stream.Close()

  $resp = $null
  try {
    $resp = [System.Net.HttpWebResponse]$req.GetResponse()
  } catch [System.Net.WebException] {
    if ($_.Exception.Response) {
      $resp = [System.Net.HttpWebResponse]$_.Exception.Response
    } else {
      throw
    }
  }
  try {
    $reader = New-Object System.IO.StreamReader($resp.GetResponseStream(), [System.Text.Encoding]::UTF8)
    $body = $reader.ReadToEnd()
    $reader.Close()
    return @{ Status = [int]$resp.StatusCode; Body = $body }
  } finally {
    if ($resp) { $resp.Close() }
  }
}

function Invoke-UploadWeb([string]$url, [string]$fileName, [byte[]]$fileBytes, [string]$contentType, [string]$fileTypeValue) {
  $boundary = [Guid]::NewGuid().ToString('N')
  $nl = "`r`n"
  $req = [System.Net.HttpWebRequest]::Create($url)
  $req.Method = 'POST'
  $req.AllowAutoRedirect = $true
  $req.ContentType = "multipart/form-data; boundary=$boundary"
  if ($Token) {
    $req.Headers.Add('Authorization', "Bearer $Token")
  }

  $ms = New-Object System.IO.MemoryStream
  $writer = New-Object System.IO.StreamWriter($ms, [System.Text.Encoding]::UTF8)

  # file part
  $writer.Write("--$boundary$nl")
  $writer.Write('Content-Disposition: form-data; name="file"; filename="' + $fileName + '"' + $nl)
  $writer.Write('Content-Type: ' + $contentType + $nl + $nl)
  $writer.Flush()
  $ms.Write($fileBytes, 0, $fileBytes.Length)
  $writer.Write($nl)

  if ($fileTypeValue) {
    $writer.Write("--$boundary$nl")
    $writer.Write('Content-Disposition: form-data; name="fileType"' + $nl + $nl)
    $writer.Write("$fileTypeValue$nl")
  }

  $writer.Write("--$boundary--$nl")
  $writer.Flush()

  $req.ContentLength = $ms.Length
  $reqStream = $req.GetRequestStream()
  $ms.Position = 0
  $ms.CopyTo($reqStream)
  $reqStream.Close()
  $writer.Close()
  $ms.Close()

  $resp = $null
  try {
    $resp = [System.Net.HttpWebResponse]$req.GetResponse()
  } catch [System.Net.WebException] {
    if ($_.Exception.Response) {
      $resp = [System.Net.HttpWebResponse]$_.Exception.Response
    } else {
      throw
    }
  }
  try {
    $reader = New-Object System.IO.StreamReader($resp.GetResponseStream(), [System.Text.Encoding]::UTF8)
    $body = $reader.ReadToEnd()
    $reader.Close()
    return @{ Status = [int]$resp.StatusCode; Body = $body }
  } finally {
    if ($resp) { $resp.Close() }
  }
}

$useCurl = $false
$useWebRequest = $false
if (-not ([Type]::GetType('System.Net.Http.HttpClientHandler', $false))) {
  $useWebRequest = $true
}

if ($useCurl) {
  $curlCmd = Get-Command curl.exe -ErrorAction SilentlyContinue
  if (-not $curlCmd) {
    throw 'curl.exe not found. Please ensure curl.exe is available in PATH (Windows 10/11 usually includes it), or install PowerShell 7 and retry.'
  }
}

function New-TmpFile {
  $root = 'C:\temp'
  try {
    if (-not (Test-Path $root)) {
      New-Item -ItemType Directory -Path $root | Out-Null
    }
    $name = ([Guid]::NewGuid().ToString('N') + '.tmp')
    $path = Join-Path $root $name
    New-Item -ItemType File -Path $path -Force | Out-Null
    return $path
  } catch {
    return [System.IO.Path]::GetTempFileName()
  }
}

function New-Timestamp {
  return (Get-Date).ToString('yyyyMMdd-HHmmss')
}

$projectRoot = Split-Path -Parent $PSScriptRoot
$logsDir = Join-Path $projectRoot "logs"
if (-not (Test-Path $logsDir)) {
  New-Item -ItemType Directory -Path $logsDir | Out-Null
}
if (-not $ReportPath) {
  $ReportPath = Join-Path $logsDir ("smoke-test-" + (New-Timestamp) + ".txt")
}

$report = New-Object System.Collections.Generic.List[string]
function Out-Line([string]$line) {
  $report.Add($line)
  Write-Host $line
}

$failed = New-Object System.Collections.Generic.List[string]
function Fail([string]$msg) { $failed.Add($msg); Out-Line ('FAIL: ' + $msg) }
function Pass([string]$msg) { Out-Line ('PASS: ' + $msg) }
function Warn([string]$msg) { Out-Line ('WARN: ' + $msg) }

function Get-AppCode([string]$body) {
  if (-not $body) { return $null }
  try {
    $obj = $body | ConvertFrom-Json -ErrorAction Stop
    if ($null -ne $obj -and $null -ne $obj.code) {
      return [int]$obj.code
    }
  } catch {
    return $null
  }
  return $null
}

function Assert-HttpAndAppOk([string]$name, $resp) {
  if ($resp.Status -lt 200 -or $resp.Status -ge 300) {
    Fail ("$name => HTTP $($resp.Status)")
    if ($resp.Body) { Out-Line $resp.Body }
    return $false
  }
  $appCode = Get-AppCode $resp.Body
  if ($null -ne $appCode -and $appCode -ne 200) {
    Fail ("$name => APP code $appCode")
    if ($resp.Body) { Out-Line $resp.Body }
    return $false
  }
  Pass ("$name => HTTP $($resp.Status)" + ($(if ($null -ne $appCode) { ", APP $appCode" } else { "" })))
  if ($resp.Body) { Out-Line $resp.Body }
  return $true
}

function New-HttpClient {
  if ($useCurl -or $useWebRequest) {
    return $null
  }
  $handler = New-Object System.Net.Http.HttpClientHandler
  $handler.UseCookies = $true
  $handler.CookieContainer = New-Object System.Net.CookieContainer
  $client = New-Object System.Net.Http.HttpClient($handler)
  $client.Timeout = [TimeSpan]::FromSeconds(60)
  return $client
}

function Invoke-Curl([string[]]$args) {
  $output = & curl.exe @args 2>&1
  $exitCode = $LASTEXITCODE
  $text = $output
  if ($output -is [System.Array]) {
    $text = ($output -join "`n")
  }
  $argsText = ($args -join ' ')
  return @{ ExitCode = $exitCode; StdOut = $text; StdErr = ""; Args = $argsText }
}

function Invoke-GetCurl([string]$url) {
  $hdr = New-TmpFile
  $bodyFile = New-TmpFile
  try {
    $args = @('-s', '-S', '-L', '-D', $hdr, '-o', $bodyFile)
    if ($Token) { $args += @('-H', "Authorization: Bearer $Token") }
    $args += @($url)
    $r = Invoke-Curl $args
    if ($r.ExitCode -ne 0) { throw ("curl failed. args=$($r.Args)`n$r.StdOut") }
    $statusLine = (Get-Content -Path $hdr -ErrorAction SilentlyContinue | Select-Object -First 1)
    $m = [regex]::Match($statusLine, 'HTTP/\S+\s+(\d{3})')
    $status = if ($m.Success) { [int]$m.Groups[1].Value } else { 0 }
    $body = Get-Content -Raw -Path $bodyFile -ErrorAction SilentlyContinue
    return @{ Status = $status; Body = $body }
  } finally {
    Remove-Item -Force -ErrorAction SilentlyContinue $hdr
    Remove-Item -Force -ErrorAction SilentlyContinue $bodyFile
  }
}

function Invoke-PostJsonCurl([string]$url, [string]$json) {
  $hdr = New-TmpFile
  $bodyFile = New-TmpFile
  try {
    $args = @('-s', '-S', '-L', '-D', $hdr, '-o', $bodyFile, '-H', 'Content-Type: application/json', '-d', $json)
    if ($Token) { $args += @('-H', "Authorization: Bearer $Token") }
    $args += @($url)
    $r = Invoke-Curl $args
    if ($r.ExitCode -ne 0) { throw ("curl failed. args=$($r.Args)`n$r.StdOut") }
    $statusLine = (Get-Content -Path $hdr -ErrorAction SilentlyContinue | Select-Object -First 1)
    $m = [regex]::Match($statusLine, 'HTTP/\S+\s+(\d{3})')
    $status = if ($m.Success) { [int]$m.Groups[1].Value } else { 0 }
    $body = Get-Content -Raw -Path $bodyFile -ErrorAction SilentlyContinue
    return @{ Status = $status; Body = $body }
  } finally {
    Remove-Item -Force -ErrorAction SilentlyContinue $hdr
    Remove-Item -Force -ErrorAction SilentlyContinue $bodyFile
  }
}

function Invoke-UploadCurl([string]$url, [string]$fileName, [byte[]]$bytes, [string]$contentType, [string]$fileTypeValue) {
  $tmp = New-TmpFile
  $hdr = New-TmpFile
  $bodyFile = New-TmpFile
  try {
    [System.IO.File]::WriteAllBytes($tmp, $bytes)
    $fileArg = "file=@$tmp;filename=$fileName;type=$contentType"
    $args = @('-s', '-S', '-L', '-D', $hdr, '-o', $bodyFile, '-F', $fileArg)
    if ($fileTypeValue) { $args += @('-F', "fileType=$fileTypeValue") }
    if ($Token) { $args += @('-H', "Authorization: Bearer $Token") }
    $args += @($url)
    $r = Invoke-Curl $args
    if ($r.ExitCode -ne 0) { throw ("curl failed. args=$($r.Args)`n$r.StdOut") }
    $statusLine = (Get-Content -Path $hdr -ErrorAction SilentlyContinue | Select-Object -First 1)
    $m = [regex]::Match($statusLine, 'HTTP/\S+\s+(\d{3})')
    $status = if ($m.Success) { [int]$m.Groups[1].Value } else { 0 }
    $body = Get-Content -Raw -Path $bodyFile -ErrorAction SilentlyContinue
    return @{ Status = $status; Body = $body }
  } finally {
    Remove-Item -Force -ErrorAction SilentlyContinue $tmp
    Remove-Item -Force -ErrorAction SilentlyContinue $hdr
    Remove-Item -Force -ErrorAction SilentlyContinue $bodyFile
  }
}

function Add-AuthHeader([System.Net.Http.HttpRequestMessage]$req) {
  if ($Token) {
    $req.Headers.Authorization = New-Object System.Net.Http.Headers.AuthenticationHeaderValue("Bearer", $Token)
  }
}

function Invoke-Get([System.Net.Http.HttpClient]$client, [string]$url) {
  $req = New-Object System.Net.Http.HttpRequestMessage([System.Net.Http.HttpMethod]::Get, $url)
  Add-AuthHeader $req
  $resp = $client.SendAsync($req).GetAwaiter().GetResult()
  $text = $resp.Content.ReadAsStringAsync().GetAwaiter().GetResult()
  return @{ Status=[int]$resp.StatusCode; Body=$text }
}

function Invoke-PostJson([System.Net.Http.HttpClient]$client, [string]$url, [string]$json) {
  $req = New-Object System.Net.Http.HttpRequestMessage([System.Net.Http.HttpMethod]::Post, $url)
  Add-AuthHeader $req
  $req.Content = New-Object System.Net.Http.StringContent($json, [System.Text.Encoding]::UTF8, "application/json")
  $resp = $client.SendAsync($req).GetAwaiter().GetResult()
  $text = $resp.Content.ReadAsStringAsync().GetAwaiter().GetResult()
  return @{ Status=[int]$resp.StatusCode; Body=$text }
}

function Invoke-Upload([System.Net.Http.HttpClient]$client, [string]$url, [string]$fileName, [byte[]]$bytes, [string]$contentType, [string]$fileTypeValue) {
  $boundary = [System.Guid]::NewGuid().ToString("N")
  $content = New-Object System.Net.Http.MultipartFormDataContent($boundary)

  $fileContent = New-Object System.Net.Http.ByteArrayContent($bytes)
  $fileContent.Headers.ContentType = New-Object System.Net.Http.Headers.MediaTypeHeaderValue($contentType)
  $content.Add($fileContent, "file", $fileName)

  if ($fileTypeValue) {
    $content.Add((New-Object System.Net.Http.StringContent($fileTypeValue, [System.Text.Encoding]::UTF8)), "fileType")
  }

  $req = New-Object System.Net.Http.HttpRequestMessage([System.Net.Http.HttpMethod]::Post, $url)
  Add-AuthHeader $req
  $req.Content = $content

  $resp = $client.SendAsync($req).GetAwaiter().GetResult()
  $text = $resp.Content.ReadAsStringAsync().GetAwaiter().GetResult()
  return @{ Status=[int]$resp.StatusCode; Body=$text }
}

Out-Line "=== Child English Platform Smoke Test ==="
Out-Line "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Out-Line "Backend: $BackendBaseUrl"
Out-Line "Report: $ReportPath"
Out-Line ("Token: " + ($(if ($Token) { "provided" } else { "(none)" })))
Out-Line "ReceiverId: $ReceiverId"
Out-Line ""

$runId = New-Timestamp

$client = New-HttpClient

# Basic endpoints
try {
  if ($useWebRequest) {
    $health = Invoke-GetWeb ($BackendBaseUrl.TrimEnd('/') + "/management/health")
  } elseif ($useCurl) {
    $health = Invoke-GetCurl ($BackendBaseUrl.TrimEnd('/') + "/management/health")
  } else {
    $health = Invoke-Get $client ($BackendBaseUrl.TrimEnd('/') + "/management/health")
  }
  # Actuator health is usually not an R{code} response. If it *is* an R response with code!=200, warn.
  if ($health.Status -ge 200 -and $health.Status -lt 300) {
    $appCode = Get-AppCode $health.Body
    if ($null -ne $appCode -and $appCode -ne 200) {
      Warn ("backend /management/health => HTTP $($health.Status), APP $appCode")
      if ($health.Body) { Out-Line $health.Body }
    } else {
      Pass "backend /management/health => HTTP $($health.Status)"
    }
  } else {
    Fail "backend /management/health => HTTP $($health.Status)"
    if ($health.Body) { Out-Line $health.Body }
  }
} catch {
  Fail "backend /management/health request failed: $($_.Exception.ToString())"
}

try {
  if ($useWebRequest) {
    $fileHealth = Invoke-GetWeb ($BackendBaseUrl.TrimEnd('/') + "/file/health")
  } elseif ($useCurl) {
    $fileHealth = Invoke-GetCurl ($BackendBaseUrl.TrimEnd('/') + "/file/health")
  } else {
    $fileHealth = Invoke-Get $client ($BackendBaseUrl.TrimEnd('/') + "/file/health")
  }
  [void](Assert-HttpAndAppOk 'backend /file/health' $fileHealth)
} catch {
  Fail "backend /file/health request failed: $($_.Exception.ToString())"
}

try {
  if ($useWebRequest) {
    $classes = Invoke-GetWeb ($BackendBaseUrl.TrimEnd('/') + "/api/classes")
  } elseif ($useCurl) {
    $classes = Invoke-GetCurl ($BackendBaseUrl.TrimEnd('/') + "/api/classes")
  } else {
    $classes = Invoke-Get $client ($BackendBaseUrl.TrimEnd('/') + "/api/classes")
  }
  [void](Assert-HttpAndAppOk 'backend /api/classes' $classes)
} catch {
  Fail "backend /api/classes request failed: $($_.Exception.ToString())"
}

Out-Line ""

# Upload PNG (1x1)
try {
  $pngBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMB/6X9G5kAAAAASUVORK5CYII="
  $pngBytes = [Convert]::FromBase64String($pngBase64)
  $uploadUrl = $BackendBaseUrl.TrimEnd('/') + "/file/upload"
  if ($useWebRequest) {
    $r = Invoke-UploadWeb $uploadUrl ("smoke-test-" + $runId + ".png") $pngBytes "image/png" "image"
  } elseif ($useCurl) {
    $r = Invoke-UploadCurl $uploadUrl ("smoke-test-" + $runId + ".png") $pngBytes "image/png" "image"
  } else {
    $r = Invoke-Upload $client $uploadUrl ("smoke-test-" + $runId + ".png") $pngBytes "image/png" "image"
  }
  [void](Assert-HttpAndAppOk 'upload image' $r)
} catch {
  Fail "upload image failed: $($_.Exception.ToString())"
}

Out-Line ""

# Upload PDF (minimal)
try {
  $pdfText = "%PDF-1.4`n1 0 obj<<>>endobj`ntrailer<<>>`n%%EOF`n"
  $pdfBytes = [System.Text.Encoding]::ASCII.GetBytes($pdfText)
  $uploadUrl = $BackendBaseUrl.TrimEnd('/') + "/file/upload"
  if ($useWebRequest) {
    $r = Invoke-UploadWeb $uploadUrl ("smoke-test-" + $runId + ".pdf") $pdfBytes "application/pdf" $FileType
  } elseif ($useCurl) {
    $r = Invoke-UploadCurl $uploadUrl ("smoke-test-" + $runId + ".pdf") $pdfBytes "application/pdf" $FileType
  } else {
    $r = Invoke-Upload $client $uploadUrl ("smoke-test-" + $runId + ".pdf") $pdfBytes "application/pdf" $FileType
  }
  [void](Assert-HttpAndAppOk 'upload file' $r)
} catch {
  Fail "upload file failed: $($_.Exception.ToString())"
}

Out-Line ""

# Optional: send message with attachment
if ($Token -and $ReceiverId -gt 0) {
  try {
    $payload = @{
      receiverId  = $ReceiverId
      content     = "[attachment]"
      messageType = "file"
      attachments = "[]"
    } | ConvertTo-Json -Compress

    $msgUrl = $BackendBaseUrl.TrimEnd('/') + "/api/message/send"
    if ($useWebRequest) {
      $r = Invoke-PostJsonWeb $msgUrl $payload
    } elseif ($useCurl) {
      $r = Invoke-PostJsonCurl $msgUrl $payload
    } else {
      $r = Invoke-PostJson $client $msgUrl $payload
    }
    [void](Assert-HttpAndAppOk 'send message' $r)
  } catch {
    Fail "send message failed: $($_.Exception.ToString())"
  }
} else {
  Warn "skip message test (need -Token and -ReceiverId)"
}

Out-Line ""
Out-Line "--- Summary ---"
Out-Line "Fails: $($failed.Count)"

$report | Set-Content -Encoding UTF8 -Path $ReportPath

if ($failed.Count -gt 0) {
  Out-Line "RESULT: FAIL"
  exit 1
}

Out-Line "RESULT: PASS"
exit 0

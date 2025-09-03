param(
  [string]$AuditId,   # e.g. "A2"; daca lipseste, citim din LAST.json
  [string]$Module,    # e.g. "P2"; optional (mapam P2->A2 daca AuditId lipseste)
  [string]$ConfigPath = "scripts\tests.env.json"
)

# ---------------- helpers ----------------

function Read-JsonFile {
  param([string]$Path)
  if (-not (Test-Path $Path)) { return $null }
  return (Get-Content $Path -Raw | ConvertFrom-Json)
}

function Get-Config {
  param([string]$ConfigPath)
  $cfg = Read-JsonFile $ConfigPath
  if (-not $cfg) {
    $base = $env:CAMIN_BASE_URL
    $admU = $env:CAMIN_ADMIN_USER
    $admP = $env:CAMIN_ADMIN_PASS
    $stuU = $env:CAMIN_STUDENT_USER
    $stuP = $env:CAMIN_STUDENT_PASS
    $cfg = [pscustomobject]@{
      baseUrl = $base
      admin   = @{ email = $admU; password = $admP }
      student = @{ email = $stuU; password = $stuP }
    }
  }
  if (-not $cfg -or -not $cfg.baseUrl) { throw "Missing baseUrl in $ConfigPath or CAMIN_BASE_URL." }
  return $cfg
}

function Resolve-AuditId {
  param([string]$AuditId,[string]$Module)
  if ($AuditId) { return $AuditId }
  if ($Module) {
    $map = @{
      'P2'='A2';'P3'='A3';'P3a'='A3a';'P3b'='A3b';'P4'='A4';'P5'='A5';
      'P6'='A6';'P7'='A7';'P8'='A8';'P9'='A9';'P10'='A10';'P11'='A11';
      'P12'='A12';'P13'='A13';'P14'='A14';'P15'='A15'
    }
    if ($map.ContainsKey($Module)) { return $map[$Module] }
  }
  $last = Read-JsonFile "docs\handoff\LAST.json"
  if ($last -and $last.last_audit) { return $last.last_audit }
  throw "Cannot resolve AuditId. Pass -AuditId A2 or ensure docs\handoff\LAST.json exists."
}

function Get-Token {
  param([string]$BaseUrl,[string]$Email,[string]$Password)
  if (-not $Email -or -not $Password) { return $null }
  $loginUrl = "$BaseUrl/api/v1/auth/login"
  try {
    $body = @{ email = $Email; password = $Password } | ConvertTo-Json
    $resp = Invoke-RestMethod -Method POST -Uri $loginUrl -Body $body -ContentType "application/json"
    if ($resp -and $resp.PSObject.Properties.Name -contains "accessToken") { return $resp.accessToken }
    if ($resp -and $resp.PSObject.Properties.Name -contains "token")       { return $resp.token }
    if ($resp -and $resp.PSObject.Properties.Name -contains "jwt")         { return $resp.jwt }
    throw "Login response did not contain a token field."
  } catch {
    throw "Login failed for $Email : $($_.Exception.Message)"
  }
}

function Convert-TestSpec {
  param($Spec)
  # Accept two forms:
  # 1) string: "GET /api/v1/announcements AS STUDENT EXPECT 200"
  # 2) object: { method, path/url, role, expect, body, headers }
  if ($Spec -is [string]) {
    $pat = '^(?<m>\w+)\s+(?<p>\S+)(?:\s+AS\s+(?<r>ADMIN|STUDENT))?(?:\s+EXPECT\s+(?<e>\d{3}))?$'
    $m = [regex]::Match($Spec, $pat, 'IgnoreCase')
    if (-not $m.Success) {
      return [pscustomobject]@{ method="GET"; path=$Spec; role="NONE"; expect=200 }
    }
    $role = "NONE"; if ($m.Groups['r'].Success -and $m.Groups['r'].Value) { $role = $m.Groups['r'].Value.ToUpper() }
    $exp  = 200;    if ($m.Groups['e'].Success -and $m.Groups['e'].Value) { $exp  = [int]$m.Groups['e'].Value }
    return [pscustomobject]@{
      method = $m.Groups['m'].Value.ToUpper()
      path   = $m.Groups['p'].Value
      role   = $role
      expect = $exp
    }
  } else {
    $method = "GET"
    if ($Spec.PSObject.Properties.Name -contains "method" -and $Spec.method) { $method = "$($Spec.method)".ToUpper() }

    $path = $null
    if ($Spec.PSObject.Properties.Name -contains "path") { $path = $Spec.path }

    $url = $null
    if ($Spec.PSObject.Properties.Name -contains "url") { $url = $Spec.url }

    $role = "NONE"
    if ($Spec.PSObject.Properties.Name -contains "role" -and $Spec.role) { $role = "$($Spec.role)".ToUpper() }

    $expect = 200
    if ($Spec.PSObject.Properties.Name -contains "expect" -and $Spec.expect) { $expect = [int]$Spec.expect }

    $body = $null
    if ($Spec.PSObject.Properties.Name -contains "body") { $body = $Spec.body }

    $headers = $null
    if ($Spec.PSObject.Properties.Name -contains "headers") { $headers = $Spec.headers }

    return [pscustomobject]@{
      method=$method; path=$path; url=$url; role=$role; expect=$expect; body=$body; headers=$headers
    }
  }
}

function Expand-Tokens {
  param([string]$Text, [hashtable]$Tokens)
  if (-not $Text) { return $null }
  $result = $Text
  foreach ($k in $Tokens.Keys) {
    $needle = "{{$k}}"
    $result = $result.Replace($needle, [string]$Tokens[$k])
  }
  return $result
}

function Invoke-ApiTest {
  param(
    [string]$BaseUrl,
    [pscustomobject]$T,
    [string]$AdminToken,
    [string]$StudentToken,
    [int]$Index
  )

  $method = $T.method
  $fullUrl = $null
  if ($T.url) { $fullUrl = $T.url } else { $fullUrl = "$BaseUrl$($T.path)" }

  $headers = @{}
  $role = $T.role
  if ($role -eq "NONE" -and $T.path -and ($T.path -like "*/admin/*" -or $T.path -like "/api/*/admin/*" -or $T.path -like "*/admin/*")) {
    $role = "ADMIN"
  }
  if ($role -eq "ADMIN" -and $AdminToken) { $headers["Authorization"] = "Bearer $AdminToken" }
  if ($role -eq "STUDENT" -and $StudentToken) { $headers["Authorization"] = "Bearer $StudentToken" }

  # merge custom headers if provided
  if ($T.headers) {
    foreach ($prop in $T.headers.PSObject.Properties) {
      $headers[$prop.Name] = $prop.Value
    }
  }

  $body = $null
  $contentType = $null
  if ($T.body) {
    if ($T.body -is [string]) {
      $tokens = @{ "BASE_URL"=$BaseUrl; "ADMIN_TOKEN"=$AdminToken; "STUDENT_TOKEN"=$StudentToken }
      $body = Expand-Tokens -Text $T.body -Tokens $tokens
      $contentType = "application/json"
    } else {
      $body = ($T.body | ConvertTo-Json -Depth 10)
      $contentType = "application/json"
    }
  }

  $sw = [System.Diagnostics.Stopwatch]::StartNew()
  $status = $null
  $ok = $false
  $err = $null
  try {
    if ($contentType) {
      $resp = Invoke-RestMethod -Method $method -Uri $fullUrl -Headers $headers -Body $body -ContentType $contentType
    } else {
      $resp = Invoke-RestMethod -Method $method -Uri $fullUrl -Headers $headers
    }
    # Invoke-RestMethod throws on non-2xx by default; if we are here, assume 200 OK
    $status = 200
    $ok = ($status -eq $T.expect)
  } catch {
    $resp = $_.Exception.Response
    if ($resp -and $resp.StatusCode) {
      $status = [int]$resp.StatusCode.value__
      $ok = ($status -eq $T.expect)
      if (-not $ok) { $err = $_.Exception.Message }
    } else {
      $status = -1
      $err = $_.Exception.Message
    }
  } finally {
    $sw.Stop()
  }

  $name = "TEST #$Index"
  if ($T.path) { $name = "$($T.method) $($T.path)" }
  if ($T.url)  { $name = "$($T.method) $($T.url)" }

  return [pscustomobject]@{
    Index  = $Index
    Name   = $name
    Role   = $role
    Expect = $T.expect
    Status = $status
    Ms     = $sw.ElapsedMilliseconds
    OK     = $ok
    Error  = $err
  }
}

# ---------------- main ----------------

# repo root
$repoRoot = (git rev-parse --show-toplevel) 2>$null
if (-not $repoRoot) { Write-Error "Not in a git repo."; exit 1 }
Set-Location $repoRoot

$cfg = Get-Config -ConfigPath $ConfigPath
$baseUrl = $cfg.baseUrl

$aId = Resolve-AuditId -AuditId $AuditId -Module $Module
$afile = "docs\handoff\$aId.json"
$aud = Read-JsonFile $afile
if (-not $aud) { throw "Audit file not found: $afile" }
if (-not $aud.tests) { throw "No 'tests' array in $afile" }

# parse tests and detect roles
$adminNeeded = $false
$studentNeeded = $false
$testsParsed = @()
$idx = 0
foreach ($t in $aud.tests) {
  $pt = Convert-TestSpec -Spec $t
  $testsParsed += $pt
  if ($pt.role -eq "ADMIN" -or ($pt.path -and $pt.path -like "*/admin/*")) { $adminNeeded = $true }
  if ($pt.role -eq "STUDENT") { $studentNeeded = $true }
}

# get tokens if needed
$adminToken = $null
$studentToken = $null
if ($adminNeeded)   { $adminToken   = Get-Token -BaseUrl $baseUrl -Email $cfg.admin.email   -Password $cfg.admin.password }
if ($studentNeeded) { $studentToken = Get-Token -BaseUrl $baseUrl -Email $cfg.student.email -Password $cfg.student.password }

# run tests
$results = @()
$idx = 1
foreach ($pt in $testsParsed) {
  $res = Invoke-ApiTest -BaseUrl $baseUrl -T $pt -AdminToken $adminToken -StudentToken $studentToken -Index $idx
  $results += $res
  $idx++
}

# summary
$fail = $results | Where-Object { -not $_.OK }
$pass = $results | Where-Object { $_.OK }
$tot  = $results.Count

Write-Host ""
Write-Host "=== RESULTS ($aId) ==="
$results | Format-Table Index,Name,Role,Status,Expect,Ms,OK -AutoSize

Write-Host ""
Write-Host ("PASS: {0}/{1}" -f $pass.Count, $tot)
if ($fail.Count -gt 0) {
  Write-Host "FAILED:"
  foreach ($f in $fail) {
    Write-Host ("  #{0} {1} -> {2} (expect {3}) {4}" -f $f.Index, $f.Name, $f.Status, $f.Expect, $f.Error)
  }
  exit 1
} else {
  Write-Host "All good."
  exit 0
}

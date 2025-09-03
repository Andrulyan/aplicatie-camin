param(
  [string]$Module,   # P2, P3, ...
  [switch]$Inline
)

# go to repo root
$repoRoot = (git rev-parse --show-toplevel) 2>$null
if (-not $repoRoot) { Write-Error "Not in a git repo."; exit 1 }
Set-Location $repoRoot

# resolve module from LAST.json if missing
if (-not $Module) {
  $lastFile = Join-Path $repoRoot "docs\handoff\LAST.json"
  if (Test-Path $lastFile) {
    $last = Get-Content $lastFile -Raw | ConvertFrom-Json
    if ($last -and $last.next -and $last.next.id) { $Module = $last.next.id }
  }
  if (-not $Module) { Write-Error "Cannot resolve module. Pass -Module P2 or ensure docs\\handoff\\LAST.json exists."; exit 1 }
}

# ----- APPLY -----
Write-Host "== APPLY $Module ==" -ForegroundColor Cyan
$logDir   = Join-Path $env:TEMP "camin-logs"
New-Item -ItemType Directory -Path $logDir -Force | Out-Null
$applyOut = Join-Path $logDir "apply-$Module.out.log"
$applyErr = Join-Path $logDir "apply-$Module.err.log"

$applyCode = 0
if ($Inline) {
  try {
    & .\scripts\apply-patch.ps1 -Module $Module
    $applyCode = 0
  } catch {
    $applyCode = 1
    # încercăm să afișăm un mesaj util
    Write-Host "ERROR (inline): $($_.Exception.Message)" -ForegroundColor Red
  }
} else {
  $apply = Start-Process -FilePath "powershell" `
    -ArgumentList "-NoProfile","-ExecutionPolicy","Bypass","-File",".\scripts\apply-patch.ps1","-Module",$Module `
    -RedirectStandardOutput $applyOut -RedirectStandardError $applyErr `
    -NoNewWindow -PassThru -Wait

  $applyCode = $apply.ExitCode

  Write-Host "--- apply stdout ---" -ForegroundColor DarkCyan
  if (Test-Path $applyOut) { Get-Content $applyOut }
  Write-Host "--- apply stderr ---" -ForegroundColor DarkCyan
  if (Test-Path $applyErr) { Get-Content $applyErr }
}

if ($applyCode -ne 0) { Write-Error "apply-patch failed with code $applyCode"; exit $applyCode }

# ----- TESTS -----
Write-Host "== TEST $Module ==" -ForegroundColor Cyan
$testsOut = Join-Path $logDir "tests-$Module.out.log"
$testsErr = Join-Path $logDir "tests-$Module.err.log"

$tests = Start-Process -FilePath "powershell" `
  -ArgumentList "-NoProfile","-ExecutionPolicy","Bypass","-File",".\scripts\run-tests.ps1","-Module",$Module `
  -RedirectStandardOutput $testsOut -RedirectStandardError $testsErr `
  -NoNewWindow -PassThru -Wait

Write-Host "--- tests stdout ---" -ForegroundColor DarkCyan
if (Test-Path $testsOut){ Get-Content $testsOut }
Write-Host "--- tests stderr ---" -ForegroundColor DarkCyan
if (Test-Path $testsErr){ Get-Content $testsErr }

if ($tests.ExitCode -ne 0) { Write-Error "Tests FAILED (module $Module). See log above."; exit $tests.ExitCode }

Write-Host "✅ DONE: $Module applied and tests passed." -ForegroundColor Green
exit 0

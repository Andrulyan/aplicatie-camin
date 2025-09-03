param(
  [string]$Module  # optional: P2, P3, P3a, ...; daca lipseste, se ia din docs\handoff\LAST.json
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

Write-Host "== APPLY $Module ==" -ForegroundColor Cyan
# run apply in a separate PowerShell so 'exit' codes are captured
$apply = Start-Process -FilePath "powershell" -ArgumentList "-NoProfile","-ExecutionPolicy","Bypass","-File",".\scripts\apply-patch.ps1","-Module",$Module -PassThru -Wait
if ($apply.ExitCode -ne 0) { Write-Error "apply-patch failed with code $($apply.ExitCode)"; exit $apply.ExitCode }

Write-Host "== TEST $Module ==" -ForegroundColor Cyan
$tests = Start-Process -FilePath "powershell" -ArgumentList "-NoProfile","-ExecutionPolicy","Bypass","-File",".\scripts\run-tests.ps1","-Module",$Module -PassThru -Wait
if ($tests.ExitCode -ne 0) { Write-Error "Tests FAILED (module $Module). See log above."; exit $tests.ExitCode }

Write-Host "✅ DONE: $Module applied and tests passed." -ForegroundColor Green
exit 0

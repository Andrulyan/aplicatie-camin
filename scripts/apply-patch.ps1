param(
  [string]$Module # optional (P2, P3...). daca lipseste, citeste din docs\handoff\LAST.json
)

# repo root
$repoRoot = (git rev-parse --show-toplevel) 2>$null
if (-not $repoRoot) { Write-Error "Not in a git repo."; exit 1 }
Set-Location $repoRoot

# detect module from LAST.json
if (-not $Module) {
  $lastPath = Join-Path $repoRoot "docs\handoff\LAST.json"
  if (-not (Test-Path $lastPath)) { Write-Error "Missing docs\handoff\LAST.json and no -Module given."; exit 1 }
  $last = Get-Content $lastPath -Raw | ConvertFrom-Json
  $Module = $last.next.id
  if (-not $Module) { Write-Error "LAST.json missing next.id"; exit 1 }
}

# map module -> branch
$branchMap = @{
  'P2'  = 'feat/auth-hybrid'
  'P3'  = 'feat/student-core'
  'P3a' = 'feat/student-preferences-request'
  'P3b' = 'feat/directory'
  'P4'  = 'feat/events-toggles'
  'P5'  = 'feat/forum-compose'
  'P6'  = 'feat/ai-recommendations'
  'P7'  = 'feat/admin-dashboard'
  'P8'  = 'feat/admin-rooms-dorms'
  'P9'  = 'feat/tickets'
  'P10' = 'feat/import-csv'
  'P11' = 'feat/push-deeplink'
  'P12' = 'feat/m3-daynight'
  'P13' = 'feat/observability'
  'P14' = 'feat/security-rbac'
  'P15' = 'release/mod16_android_polish_done'
}
$branch = $branchMap[$Module]; if (-not $branch) { $branch = "feat/$Module" }
Write-Host "-> Module: $Module  Branch: $branch"

# clean worktree
git diff --quiet --ignore-submodules HEAD
if ($LASTEXITCODE -ne 0) { Write-Error "Working tree not clean. Commit or stash first."; exit 1 }

# checkout/create branch
git rev-parse --verify --quiet $branch >$null
if ($LASTEXITCODE -ne 0) { git checkout -b $branch } else { git checkout $branch }

# get patch from clipboard
$patch = Join-Path $env:TEMP "patch.diff"
$clip = Get-Clipboard -Raw
if (-not $clip) { Write-Error "Clipboard empty. Copy the git diff first."; exit 1 }
Set-Content -Path $patch -Value $clip -Encoding ascii

# dry-run and apply
git apply --check $patch
if ($LASTEXITCODE -ne 0) {
  Write-Warning "Dry-run failed; trying --3way..."
  git apply --check --3way $patch
  if ($LASTEXITCODE -ne 0) { Write-Error "Patch cannot be applied cleanly."; exit 1 }
}
git apply --index $patch
if ($LASTEXITCODE -ne 0) {
  Write-Warning "Applying with --3way..."
  git apply --3way $patch
  if ($LASTEXITCODE -ne 0) { Write-Error "git apply failed."; exit 1 }
}

# build backend + android
mvn -q -DskipTests package
if ($LASTEXITCODE -ne 0) { Write-Error "Maven build failed."; exit 1 }
& .\gradlew assembleDebug
if ($LASTEXITCODE -ne 0) { Write-Error "Gradle build failed."; exit 1 }

# commit & push
git add -A
git commit -m "feat($Module): apply patch from AI"
git push -u origin $branch

Write-Host "OK: $branch pushed."

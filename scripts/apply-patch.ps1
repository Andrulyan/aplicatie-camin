param(
  [string]$Module,            # optional (P2, P3...). daca lipseste, citeste din docs\handoff\LAST.json
  [string]$PatchPath,         # optional: path catre .patch/.diff; daca lipseste -> clipboard sau fallback in docs\handoff\patches\
  [switch]$UseClipboard = $true,
  [switch]$AutoStash
)

# -------------- helpers --------------
function Write-Info([string]$msg){ Write-Host $msg -ForegroundColor Gray }
function Write-Ok([string]$msg)  { Write-Host "OK: $msg" -ForegroundColor Green }
function Write-Fail([string]$msg){ Write-Host "ERR: $msg" -ForegroundColor Red }

function Read-JsonFile([string]$Path){
  if (-not (Test-Path $Path)) { return $null }
  return (Get-Content $Path -Raw | ConvertFrom-Json)
}

function Strip-CodeFences([string]$txt){
  if (-not $txt) { return $txt }
  # Remove surrounding triple-backtick blocks, keep inner content
  $pat = '^\s*```(?:diff|patch|text|.*?)?\s*(.*?)\s*```\s*$'
  $m = [regex]::Match($txt, $pat, 'Singleline,IgnoreCase')
  if ($m.Success) { return $m.Groups[1].Value }
  return $txt
}

function Normalize-LineEndings([string]$txt){
  if (-not $txt) { return $txt }
  # Normalize to LF to avoid CRLF/BOM issues
  $txt = $txt -replace "`r`n", "`n"
  $txt = $txt -replace "`r", "`n"
  return $txt
}

function LooksLikePatch([string]$txt){
  if (-not $txt) { return $false }
  $txt = $txt.TrimStart()
  # Accept unified diffs (diff --git / Index:) or mbox (format-patch: From <sha> ...)
  if ($txt -match '^(diff --git |Index: )' -or $txt -match '^From [0-9a-f]{7,40} ') { return $true }
  return $false
}

function Write-UTF8-NoBOM([string]$Path,[string]$Content){
  $utf8NoBom = New-Object System.Text.UTF8Encoding($false)
  [System.IO.File]::WriteAllText($Path, $Content, $utf8NoBom)
}

function Ensure-CleanGit([switch]$AutoStash){
  $dirty = git status --porcelain
  if ($LASTEXITCODE -ne 0) { throw "git status failed. Is this a git repo?" }
  if ($dirty) {
    if ($AutoStash) {
      Write-Info "Working tree dirty -> auto-stash..."
      git stash push -u -m "auto-stash: $(Get-Date -Format s)"
      if ($LASTEXITCODE -ne 0) { throw "auto-stash failed." }
      return $true
    } else {
      throw "Working tree not clean. Commit or stash first."
    }
  }
  return $false
}

# -------------- main --------------

# repo root
$repoRoot = (git rev-parse --show-toplevel) 2>$null
if (-not $repoRoot) { Write-Error "Not in a git repo."; exit 1 }
Set-Location $repoRoot

# resolve module from LAST.json if missing
if (-not $Module) {
  $lastPath = Join-Path $repoRoot "docs\handoff\LAST.json"
  $last = Read-JsonFile $lastPath
  if (-not $last -or -not $last.next -or -not $last.next.id) {
    Write-Error "Missing docs\handoff\LAST.json and no -Module given."; exit 1
  }
  $Module = $last.next.id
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

# ensure clean (optional autostash via -AutoStash)
$stashed = $false
try {
  $stashed = Ensure-CleanGit -AutoStash:$AutoStash
} catch {
  Write-Error $_.Exception.Message
  exit 1
}

# checkout/create branch
git rev-parse --verify --quiet $branch >$null
if ($LASTEXITCODE -ne 0) { git checkout -b $branch } else { git checkout $branch }
if ($LASTEXITCODE -ne 0) { Write-Error "Cannot checkout $branch"; exit 1 }

# locate patch text
$patchText = $null

if ($PatchPath) {
  if (-not (Test-Path $PatchPath)) { Write-Error "PatchPath not found: $PatchPath"; exit 1 }
  $patchText = Get-Content $PatchPath -Raw
} else {
  # fallback order: docs\handoff\patches\$Module.(patch|diff) -> docs\handoff\$Module.(patch|diff) -> clipboard (if enabled)
  $candidates = @(
    "docs\handoff\patches\$Module.patch",
    "docs\handoff\patches\$Module.diff",
    "docs\handoff\$Module.patch",
    "docs\handoff\$Module.diff"
  ) | ForEach-Object { Join-Path $repoRoot $_ }

  foreach ($cand in $candidates) {
    if (Test-Path $cand) {
      $patchText = Get-Content $cand -Raw
      Write-Info "Using patch file: $cand"
      break
    }
  }

  if (-not $patchText -and $UseClipboard) {
    try {
      $clip = Get-Clipboard -Raw
      if ($clip) {
        $patchText = $clip
        Write-Info "Using patch from clipboard."
      }
    } catch {
      # Clipboard may fail in some terminals; ignore
    }
  }
}

if (-not $patchText) {
  Write-Error "No patch content found. Provide -PatchPath, place a file in docs\handoff\patches\, or copy a raw git diff/format-patch to clipboard."
  exit 1
}

# sanitize + validate
$patchText = Strip-CodeFences $patchText
$patchText = Normalize-LineEndings $patchText

if (-not (LooksLikePatch $patchText)) {
  Write-Fail "Input does not look like a valid patch."
  Write-Info  "First lines:"
  ($patchText -split "`n" | Select-Object -First 10) | ForEach-Object { Write-Host "  $_" }
  Write-Error "No valid patches in input."
  exit 1
}

# write temp file as UTF-8 NO BOM to avoid 'ï»¿' prefix breaking 'diff --git'
$patchFile = Join-Path $env:TEMP "patch-$Module.diff"
Write-UTF8-NoBOM -Path $patchFile -Content $patchText

# decide apply strategy
$useGitAm = $false
if ($patchText.TrimStart() -match '^From [0-9a-f]{7,40} ') { $useGitAm = $true }

if ($useGitAm) {
  Write-Info "Detected format-patch (mbox). Using: git am --3way"
  git am --abort 2>$null | Out-Null
  git am --3way --keep-cr "$patchFile"
  if ($LASTEXITCODE -ne 0) {
    Write-Error "git am failed."
    exit 1
  }
} else {
  Write-Info "Detected unified diff. Using: git apply"
  git apply --check "$patchFile"
  if ($LASTEXITCODE -ne 0) {
    Write-Info "Dry-run failed; trying --3way check..."
    git apply --check --3way "$patchFile"
    if ($LASTEXITCODE -ne 0) {
      Write-Error "Patch cannot be applied cleanly."
      exit 1
    }
    Write-Info "Three-way merge available."
    git apply --3way "$patchFile"
    if ($LASTEXITCODE -ne 0) { Write-Error "git apply --3way failed."; exit 1 }
  } else {
    git apply --index "$patchFile"
    if ($LASTEXITCODE -ne 0) { Write-Error "git apply failed."; exit 1 }
  }
}

# build backend + android
mvn -q -DskipTests package
if ($LASTEXITCODE -ne 0) { Write-Error "Maven build failed."; exit 1 }
& .\gradlew assembleDebug
if ($LASTEXITCODE -ne 0) { Write-Error "Gradle build failed."; exit 1 }

# commit & push
git add -A
git commit -m "feat($Module): apply patch"
if ($LASTEXITCODE -ne 0) {
  Write-Info "Nothing to commit (maybe patch was already applied)."
} else {
  git push -u origin $branch
}

Write-Ok "$branch ready."
if ($stashed) { Write-Info "Note: you have an auto-stash. Run 'git stash list' / 'git stash pop' as needed." }
exit 0

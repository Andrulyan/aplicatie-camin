#!/usr/bin/env bash
set -euo pipefail

# =========================
# Config (override via env)
# =========================
BASE_URL="${BASE_URL:-http://localhost:8080}"
ADMIN_EMAIL="${ADMIN_EMAIL:-admin@upb.ro}"
ADMIN_PASS="${ADMIN_PASS:-admin}"
TOKEN="${TOKEN:-}"
# If your backend supports it, you can enable dry-run (validation only, no writes)
DRY_RUN="${DRY_RUN:-false}"           # "true" or "false"
MODE="${MODE:-UPSERT}"                # expected: UPSERT or INSERT_ONLY
RESET_PASSWORDS="${RESET_PASSWORDS:-false}"  # for students import

# =========================
# Files (adjust paths if needed)
# =========================
SEED_DIR="${SEED_DIR:-./src/main/resources/seed}"

STUDENTS="${STUDENTS:-${SEED_DIR}/students_ext_2500.csv}"
PREFERENCES="${PREFERENCES:-${SEED_DIR}/preferences_2500.csv}"
REQUESTS_PRIORITY="${REQUESTS_PRIORITY:-${SEED_DIR}/requests_2500_priority.csv}"
REQUESTS="${REQUESTS:-${SEED_DIR}/requests_2500.csv}"
PRICING="${PRICING:-${SEED_DIR}/pricing.csv}"
ROOMS="${ROOMS:-${SEED_DIR}/rooms.csv}"

# =========================
# Helpers
# =========================
log() { printf "\n==> %s\n" "$*"; }
die() { printf "ERROR: %s\n" "$*" >&2; exit 1; }

check_file() {
  local f="$1"
  [[ -f "$f" ]] || die "Missing file: $f"
}

# Try to obtain token if not provided
get_token() {
  log "Obtaining access token from ${BASE_URL} for ${ADMIN_EMAIL} ..."
  # Try jq first
  if command -v jq >/dev/null 2>&1; then
    TOKEN="$(curl -sS -X POST "${BASE_URL}/api/v1/auth/login" \
      -H 'Content-Type: application/json' \
      -d "{\"email\":\"${ADMIN_EMAIL}\",\"password\":\"${ADMIN_PASS}\"}")"
    TOKEN="$(printf "%s" "$TOKEN" | jq -r '.accessToken // .access_token // empty')"
  else
    # Fallback to python (if available)
    if command -v python3 >/dev/null 2>&1; then
      TOKEN="$(python3 - <<'PY'
import json,sys,urllib.request
import os
base=os.environ.get("BASE_URL","http://localhost:8080")
email=os.environ.get("ADMIN_EMAIL","admin@upb.ro")
pw=os.environ.get("ADMIN_PASS","admin")
req=urllib.request.Request(base+"/api/v1/auth/login",
    data=json.dumps({"email":email,"password":pw}).encode("utf-8"),
    headers={"Content-Type":"application/json"})
try:
    with urllib.request.urlopen(req) as r:
        data=json.loads(r.read().decode())
        print(data.get("accessToken") or data.get("access_token") or "")
except Exception as e:
    print("", end="")
PY
)"
    else
      die "No TOKEN provided and neither jq nor python3 is available to parse login response. Export TOKEN and re-run."
    fi
  fi

  [[ -n "${TOKEN}" ]] || die "Failed to obtain access token. Check BASE_URL/credentials."
  log "Access token acquired."
}

curl_auth() {
  curl -sS -H "Authorization: Bearer ${TOKEN}" "$@"
}

# Build query string for optional flags (best-effort; backend may ignore unknown params)
qs_common() {
  local params=()
  [[ -n "${MODE}" ]] && params+=("mode=${MODE}")
  [[ -n "${DRY_RUN}" ]] && params+=("dryRun=${DRY_RUN}")
  local q=""
  for p in "${params[@]}"; do
    if [[ -z "$q" ]]; then q="?$p"; else q="${q}&${p}"; fi
  done
  printf "%s" "$q"
}

# =========================
# Start
# =========================
log "Seed dir: ${SEED_DIR}"
check_file "${STUDENTS}"
check_file "${PREFERENCES}"
check_file "${PRICING}"
check_file "${ROOMS}"

# For requests, prefer the *_priority.csv if present
if [[ -f "${REQUESTS_PRIORITY}" ]]; then
  REQ_FILE="${REQUESTS_PRIORITY}"
else
  check_file "${REQUESTS}"
  REQ_FILE="${REQUESTS}"
fi
log "Requests file: ${REQ_FILE}"

# Get token if not provided
[[ -n "${TOKEN:-}" ]] || get_token

# =========================
# Imports
# =========================

# Students (do NOT reset passwords unless explicitly requested)
log "Import: students (${STUDENTS})"
curl_auth -X POST "${BASE_URL}/api/v1/admin/import/students$(qs_common)&resetPasswords=${RESET_PASSWORDS}" \
  -F "file=@${STUDENTS}" | sed -e 's/^/  /'

# Preferences
log "Import: preferences (${PREFERENCES})"
curl_auth -X POST "${BASE_URL}/api/v1/admin/import/preferences$(qs_common)" \
  -F "file=@${PREFERENCES}" | sed -e 's/^/  /'

# Requests (priority or classic)
log "Import: requests (${REQ_FILE})"
curl_auth -X POST "${BASE_URL}/api/v1/admin/import/requests$(qs_common)" \
  -F "file=@${REQ_FILE}" | sed -e 's/^/  /'

# Pricing
log "Import: pricing (${PRICING})"
curl_auth -X POST "${BASE_URL}/api/v1/admin/import/pricing$(qs_common)" \
  -F "file=@${PRICING}" | sed -e 's/^/  /'

# Rooms
log "Import: rooms (${ROOMS})"
curl_auth -X POST "${BASE_URL}/api/v1/admin/import/rooms$(qs_common)" \
  -F "file=@${ROOMS}" | sed -e 's/^/  /'

log "All imports attempted."

# =========================
# Quick smoke (best-effort)
# =========================
log "Smoke: GET /api/v1/rooms/paged?size=1"
curl_auth "${BASE_URL}/api/v1/rooms/paged?size=1" | head -c 300; echo

log "Smoke: GET /api/v1/admin/users/students?size=1"
curl_auth "${BASE_URL}/api/v1/admin/users/students?size=1" | head -c 300; echo

log "Smoke: GET /api/v1/housing-requests?status=SUBMITTED&size=1"
curl_auth "${BASE_URL}/api/v1/housing-requests?status=SUBMITTED&size=1" | head -c 300; echo

log "Done."

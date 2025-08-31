#!/usr/bin/env bash
set -euo pipefail
trap 'echo "ERR on line $LINENO: $BASH_COMMAND" >&2' ERR

# =========================
# Config (override via env)
# =========================
BASE_URL="${BASE_URL:-http://localhost:8080}"
ADMIN_EMAIL="${ADMIN_EMAIL:-iulian.din@stud.acs.upb.ro}"
ADMIN_PASS="${ADMIN_PASS:-Admin1234!}"
TOKEN="${TOKEN:-}"                        # if non-empty we skip login

# Optional flags toggled by server (best effort)
DRY_RUN="${DRY_RUN:-false}"               # "true" or "false"
MODE="${MODE:-UPSERT}"                    # "UPSERT" or "INSERT_ONLY"
RESET_PASSWORDS="${RESET_PASSWORDS:-false}"

# Optional login/path overrides
LOGIN_PATH="${LOGIN_PATH:-}"              # e.g. /api/v1/auth/authenticate
CURL_EXTRA="${CURL_EXTRA:-}"              # e.g. -k for self-signed https

# =========================
# Files (adjust paths if needed)
# =========================
SEED_DIR="${SEED_DIR:-K:/AN4/LICENTA/PROIECT/aplicatie-camin/camin-backend/src/main/resources/seed}"

STUDENTS="${STUDENTS:-K:/AN4/LICENTA/PROIECT/aplicatie-camin/camin-backend/src/main/resources/seed/students_schema.csv}"
PREFERENCES="${PREFERENCES:-K:/AN4/LICENTA/PROIECT/aplicatie-camin/camin-backend/src/main/resources/seed/preferences_schema.csv}"
REQUESTS="${REQUESTS:-K:/AN4/LICENTA/PROIECT/aplicatie-camin/camin-backend/src/main/resources/seed/requests_schema.csv}"
PRICING="${PRICING:-K:/AN4/LICENTA/PROIECT/aplicatie-camin/camin-backend/src/main/resources/seed/pricing_schema.csv}"
ROOMS="${ROOMS:-K:/AN4/LICENTA/PROIECT/aplicatie-camin/camin-backend/src/main/resources/seed/rooms_schema_fix.csv}"

# Optional explicit override for priority requests file
REQUESTS_PRIORITY="${REQUESTS_PRIORITY:-}"

# =========================
# Helpers
# =========================
log() { printf "\n==> %s\n" "$*"; }
die() { printf "ERROR: %s\n" "$*" >&2; exit 1; }

check_file() {
  local f="$1"
  [[ -f "$f" ]] || die "Missing file: $f"
  [[ -s "$f" ]] || die "Empty file: $f"
}

curl_auth() {
  curl -sS ${CURL_EXTRA} -H "Authorization: Bearer ${TOKEN}" "$@"
}

qs_common() {
  local params=()
  [[ -n "${MODE:-}" ]] && params+=("mode=${MODE}")
  [[ -n "${DRY_RUN:-}" ]] && params+=("dryRun=${DRY_RUN}")
  if ((${#params[@]}==0)); then
    printf ""
  else
    local IFS='&'
    printf "?%s" "${params[*]}"
  fi
}

qs_join() {
  local extra="$1"
  local base
  base="$(qs_common)"
  if [[ -z "$base" ]]; then
    printf "?%s" "$extra"
  else
    printf "%s&%s" "$base" "$extra"
  fi
}

pick_requests_csv() {
  local explicit="${REQUESTS_PRIORITY:-}"
  if [[ -n "$explicit" ]]; then
    [[ -f "$explicit" ]] || die "REQUESTS_PRIORITY set but file not found: $explicit"
    echo "$explicit"; return 0
  fi
  local candidates=(
    "${SEED_DIR}/requests_priority_schema.csv"
    "${SEED_DIR}/requests_priority.csv"
    "${SEED_DIR}/requests_priorities.csv"
    "${SEED_DIR}/requests_schema.csv"
    "${SEED_DIR}/requests.csv"
  )
  local c
  for c in "${candidates[@]}"; do
    if [[ -f "$c" ]]; then
      echo "$c"; return 0
    fi
  done
  local legacy="${REQUESTS:-}"
  if [[ -n "$legacy" && -f "$legacy" ]]; then
    echo "$legacy"; return 0
  fi
  die "No requests CSV found. Put one in ${SEED_DIR} or set REQUESTS_PRIORITY."
}

_extract_token_with_jq() {
  # stdin: json body
  jq -r '
    .accessToken // .access_token // .token // .jwt // .id_token //
    (.data // {} | .accessToken // .token) //
    (.result // {} | .accessToken // .token) //
    empty
  ' 2>/dev/null || true
}

_extract_token_with_python() {
  python3 - <<'PY' || true
import sys,json
try:
    data=json.load(sys.stdin)
except Exception:
    print("", end=""); sys.exit(0)
def pick(d, keys):
    for k in keys:
        if k in d and isinstance(d[k],(str,bytes)) and d[k]:
            return d[k]
    return ""
tok = pick(data, ["accessToken","access_token","token","jwt","id_token"])
if not tok and isinstance(data.get("data"), dict):
    tok = pick(data["data"], ["accessToken","token"])
if not tok and isinstance(data.get("result"), dict):
    tok = pick(data["result"], ["accessToken","token"])
print(tok or "", end="")
PY
}

_try_login_once() {
  # $1 path, $2 key ("email" or "username")
  local path="$1"
  local key="$2"
  local body_file; body_file="$(mktemp)"
  local payload
  payload=$(printf '{"%s":"%s","password":"%s"}' "$key" "$ADMIN_EMAIL" "$ADMIN_PASS")

  local code
  code=$(curl -sS ${CURL_EXTRA} -o "$body_file" -w '%{http_code}' \
         -X POST "${BASE_URL}${path}" \
         -H 'Content-Type: application/json' \
         -d "$payload" || true)

  # Try to extract token with jq or python3
  local tok=""
  if command -v jq >/dev/null 2>&1; then
    tok="$(jq -r '
      .accessToken // .access_token // .token // .jwt // .id_token //
      (.data // {} | .accessToken // .token) //
      (.result // {} | .accessToken // .token) //
      empty
    ' < "$body_file" 2>/dev/null || true)"
  elif command -v python3 >/dev/null 2>&1; then
    tok="$(python3 - <<'PY' < "$body_file" || true
import sys,json
try:
    data=json.load(sys.stdin)
except Exception:
    print("", end=""); sys.exit(0)
def pick(d, keys):
    for k in keys:
        if k in d and isinstance(d[k],(str,bytes)) and d[k]:
            return d[k]
    return ""
tok = pick(data, ["accessToken","access_token","token","jwt","id_token"])
if not tok and isinstance(data.get("data"), dict):
    tok = pick(data["data"], ["accessToken","token"])
if not tok and isinstance(data.get("result"), dict):
    tok = pick(data["result"], ["accessToken","token"])
print(tok or "", end="")
PY
)"
  fi

  # Fallback pure bash (sed) — works in Git Bash
  if [[ -z "$tok" ]]; then
    tok="$(tr -d '\r\n' < "$body_file" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')"
  fi

  if [[ -n "$tok" ]]; then
    echo "$tok"
    rm -f "$body_file"
    return 0
  fi

  # No token; print a short diagnostic snippet
  local snippet
  snippet="$(head -c 400 "$body_file" | tr '\n' ' ')"
  rm -f "$body_file"
  echo "HTTP ${code} at ${path} with ${key}. Body: ${snippet}" >&2
  return 1
}

get_token() {
  [[ -n "${TOKEN}" ]] && { log "TOKEN provided via env; skipping login."; return 0; }

  # Quick reachability probe
  local ping_code
  ping_code=$(curl -sS ${CURL_EXTRA} -o /dev/null -w '%{http_code}' "${BASE_URL}/" || true)
  if [[ "$ping_code" == "000" ]]; then
    die "Cannot reach ${BASE_URL}. Is the backend running? Check port/profile."
  fi

  # Candidate paths (most common Spring patterns)
  local paths=()
  if [[ -n "${LOGIN_PATH}" ]]; then
    paths+=("${LOGIN_PATH}")
  else
    paths+=(
      "/api/v1/auth/login"
      "/api/v1/auth/authenticate"
      "/api/auth/login"
      "/api/auth/authenticate"
      "/auth/login"
      "/login"
      "/api/v1/login"
    )
  fi

  log "Obtaining access token from ${BASE_URL} for ${ADMIN_EMAIL} ..."
  local p k token_attempt
  for p in "${paths[@]}"; do
    for k in "email" "username"; do
      if token_attempt="$(_try_login_once "$p" "$k")"; then
        TOKEN="$token_attempt"
        log "Access token acquired via ${p} using key=${k}."
        return 0
      fi
    done
  done

  die "Failed to obtain access token. Try setting LOGIN_PATH (e.g. /api/v1/auth/authenticate) or export TOKEN manually."
}

# =========================
# Start
# =========================
log "Seed dir: ${SEED_DIR}"

check_file "${STUDENTS}"
check_file "${PREFERENCES}"
check_file "${PRICING}"
check_file "${ROOMS}"

REQ_FILE="$(pick_requests_csv)"
log "Requests file: ${REQ_FILE}"
check_file "${REQ_FILE}"

# Get token if not provided
[[ -n "${TOKEN:-}" ]] || get_token

# =========================
# Imports
# =========================
if [[ "${SKIP_USERS}" != "true" ]]; then
  log "Import: users (${STUDENTS})"
  curl_auth -X POST "${BASE_URL}/api/v1/admin/import/users$(qs_join "resetPasswords=${RESET_PASSWORDS}")" \
    -F "file=@${STUDENTS}" | sed -e 's/^/  /'
else
  log "Skip: users import (SKIP_USERS=true)"
fi

log "Import: preferences (${PREFERENCES})"
curl_auth -X POST "${BASE_URL}/api/v1/admin/import/preferences$(qs_common)" \
  -F "file=@${PREFERENCES}" | sed -e 's/^/  /'

log "Import: requests (${REQ_FILE})"
curl_auth -X POST "${BASE_URL}/api/v1/admin/import/requests$(qs_common)" \
  -F "file=@${REQ_FILE}" | sed -e 's/^/  /'

log "Import: pricing (${PRICING})"
curl_auth -X POST "${BASE_URL}/api/v1/admin/import/pricing$(qs_common)" \
  -F "file=@${PRICING}" | sed -e 's/^/  /'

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

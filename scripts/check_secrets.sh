#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root"
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  files="$(git ls-files)"
else
  files="$(find . -path ./.git -prune -o -path ./target -prune -o -type f -print | sed 's|^\./||' | sort)"
fi
findings=0
if printf '%s\n' "$files" | grep -Eq '(^|/)\.env$'; then
  echo "secrets violation: tracked .env file"
  findings=$((findings + 1))
fi
scan="$(printf '%s\n' "$files" | grep -v '^scripts/check_secrets.sh$' || true)"
if [ -n "$scan" ]; then
  while IFS= read -r match; do
    [ -z "$match" ] && continue
    echo "secrets violation: $match"
    findings=$((findings + 1))
  done < <(printf '%s\n' "$scan" | xargs grep -nEI -- '-----BEGIN [A-Z ]*PRIVATE KEY-----|AKIA[0-9A-Z]{16}|ghp_[A-Za-z0-9]{36}|xox[baprs]-[A-Za-z0-9-]{10,}' 2>/dev/null || true)
fi
if [ "$findings" -ne 0 ]; then
  echo "secrets findings: $findings"
  exit 1
fi
echo "secrets findings: 0"

#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
violations=0
check_imports() {
  local layer="$1" allowed="$2"
  while IFS= read -r file; do
    while IFS= read -r line; do
      if ! grep -Eq "$allowed" <<<"$line"; then
        echo "arch violation: ${file#"$root"/}: $line"
        violations=$((violations + 1))
      fi
    done < <(grep -E '^import ' "$file" || true)
  done < <(find "$root/src/main/java/com/mavasbel/template/$layer" -name '*.java' -type f | sort)
}
check_imports core "^import (java\.|static java\.|com\.mavasbel\.template\.core\.|com\.mavasbel\.template\.ports\.)"
check_imports ports "^import (java\.|static java\.|com\.mavasbel\.template\.ports\.)"
check_imports adapters "^import (java\.|static java\.|com\.mavasbel\.template\.adapters\.|com\.mavasbel\.template\.ports\.|com\.mavasbel\.template\.core\.|jakarta\.|org\.springframework\.|jakarta\.validation\.)"
if grep -rn 'org.springframework' "$root/src/main/java/com/mavasbel/template/core" >/dev/null 2>&1; then
  echo "arch violation: core imports Spring"
  violations=$((violations + 1))
fi
if [ "$violations" -ne 0 ]; then
  echo "arch violations: $violations"
  exit 1
fi
echo "arch violations: 0"

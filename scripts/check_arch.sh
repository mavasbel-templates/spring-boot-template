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
  done < <(find "$root/src/main/java/com/mavasbel/template/$layer" -name '*.java' -type f 2>/dev/null | sort)
}
check_imports domain "^import (java\.|static java\.|com\.mavasbel\.template\.domain\.)"
check_imports ports "^import (java\.|static java\.|com\.mavasbel\.template\.ports\.|com\.mavasbel\.template\.domain\.)"
check_imports services "^import (java\.|static java\.|com\.mavasbel\.template\.services\.|com\.mavasbel\.template\.ports\.|com\.mavasbel\.template\.domain\.)"
check_imports adapters "^import (java\.|static java\.|com\.mavasbel\.template\.adapters\.|com\.mavasbel\.template\.ports\.|com\.mavasbel\.template\.domain\.)"
check_imports persistence "^import (java\.|static java\.|com\.mavasbel\.template\.persistence\.|com\.mavasbel\.template\.ports\.|com\.mavasbel\.template\.domain\.|jakarta\.|org\.springframework\.)"
check_imports controllers "^import (java\.|static java\.|com\.mavasbel\.template\.controllers\.|com\.mavasbel\.template\.ports\.|com\.mavasbel\.template\.domain\.|jakarta\.validation\.|org\.springframework\.)"
if [ "$violations" -ne 0 ]; then
  echo "arch violations: $violations"
  exit 1
fi
echo "arch violations: 0"

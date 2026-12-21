#!/usr/bin/env bash
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
base="$root/src/test/java/com/mavasbel/template"
missing=0
expect() {
  local tier="$1" uc="$2"
  local dir="$base/$tier"
  if [ ! -d "$dir" ]; then
    echo "missing tier: $tier"
    missing=$((missing + 1))
    return
  fi
  if ! grep -rq "@Tag(\"$uc\")" "$dir" 2>/dev/null; then
    echo "missing scenario: $tier $uc"
    missing=$((missing + 1))
  fi
}
for tier in unit component live e2e; do
  expect "$tier" UC-GRET
  if ! grep -rq "@Tag(\"$tier\")" "$base/$tier" 2>/dev/null; then
    echo "missing tier tag: $tier"
    missing=$((missing + 1))
  fi
  if ! grep -rq 'void negativeCase' "$base/$tier" 2>/dev/null; then
    echo "missing negative case: $tier"
    missing=$((missing + 1))
  fi
done
for uc in UC-ALG UC-DS UC-THREAD; do
  expect unit "$uc"
  expect e2e "$uc"
done
expect unit UC-ERR
echo "missing: $missing"
[ "$missing" -eq 0 ]

violations=0
if [ ! -f "$root/pom.xml" ] || [ ! -x "$root/mvnw" ]; then
  echo "missing maven wrapper or pom.xml"
  violations=$((violations + 1))
fi
if find "$root" -type f \( -name 'build.gradle*' -o -name 'settings.gradle*' \) | grep -q .; then
  echo "gradle files present"
  violations=$((violations + 1))
fi
relative="$(grep -rEn "(from|import)[[:space:]]+['\"]\.{1,2}/|^[[:space:]]*import[[:space:]]+\." "$root/src" --include='*.java' --include='*.ts' --include='*.tsx' --include='*.js' --include='*.mjs' --include='*.py' 2>/dev/null || true)"
if [ -n "$relative" ]; then
  echo "relative imports found:"
  echo "$relative"
  violations=$((violations + 1))
fi
echo "violations: $violations"
[ "$violations" -eq 0 ]

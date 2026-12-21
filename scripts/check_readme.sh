#!/usr/bin/env bash
set -euo pipefail
root="${1:-$(cd "$(dirname "$0")/.." && pwd)}"
readme="$root/README.md"
fail=0

need_file() {
  if [ ! -f "$root/$1" ]; then
    echo "missing file: $1"
    fail=$((fail + 1))
  fi
}

check_hash() {
  local path="$1" expected="$2" actual
  actual="$(shasum -a 256 "$root/$path" | awk '{print $1}')"
  if [ "$actual" != "$expected" ]; then
    echo "hash mismatch: $path"
    fail=$((fail + 1))
  fi
}

need_file README.md
need_file docs/images/java_springboot_eclipse.png
need_file docs/images/java_springboot_vscode.png
check_hash docs/images/java_springboot_eclipse.png 38c970c789a6f859b4eb2da2db432ea71097f4fbfb8ba279b66a8f255c44dcbe
check_hash docs/images/java_springboot_vscode.png 21292ada239dae004fbdbc40f9a1e274915ceed41925eac2ddfcdca18ba74fde

for name in architecture sequence-greet data-model test-gates run-flow; do
  need_file "docs/diagrams/$name.drawio"
  need_file "docs/diagrams/$name.drawio.svg"
  if [ -f "$root/docs/diagrams/$name.drawio.svg" ]; then
    python3 -c 'import sys, xml.etree.ElementTree as ET; ET.parse(sys.argv[1])' "$root/docs/diagrams/$name.drawio.svg" || fail=$((fail + 1))
  fi
done

if [ -f "$readme" ]; then
  while IFS= read -r link; do
    case "$link" in
      http://*|https://*) continue ;;
    esac
    if [ ! -e "$root/$link" ]; then
      echo "broken README link: $link"
      fail=$((fail + 1))
    fi
  done < <(grep -oE '!\[[^]]*\]\([^)]+\)' "$readme" | sed -E 's/.*\(([^)]+)\)/\1/' | sort -u)

  for section in '## Screenshots' '## Architecture' '## Quick start' '## IDE import and run' '## Configuration' '## Error contract' '## Persistence contract and data model' '## Greeting flow' '## Test tiers' '## Quality gates' '## Build and run flow' '## Adding a feature' '## Use recommendations' '## Troubleshooting' '## CI' '## License'; do
    if ! grep -Fq "$section" "$readme"; then
      echo "missing section: $section"
      fail=$((fail + 1))
    fi
  done

  for text in 'docs/images/java_springboot_eclipse.png' 'docs/images/java_springboot_vscode.png' './mvnw -B -q spring-boot:run' 'SECRETS_ALLOWED_PATHS' 'GreetingEntity' 'JpaPersistenceAdapter' 'InMemoryPersistenceAdapter' 'scripts/check_granularity.sh' 'ubuntu-26.04'; do
    if ! grep -Fq "$text" "$readme"; then
      echo "missing README content: $text"
      fail=$((fail + 1))
    fi
  done

  while IFS='|' read -r file labels; do
    [ -z "$file" ] && continue
    for label in $labels; do
      if ! grep -Fq "$label" "$root/docs/diagrams/$file"; then
        echo "missing diagram label: $file -> $label"
        fail=$((fail + 1))
      fi
    done
  done <<'LABELS'
architecture.drawio.svg GreetUseCase LocalePort PersistencePort JpaPersistenceAdapter SpringBootTemplateApplication
sequence-greet.drawio.svg GreetingCli GreetUseCase PersistencePort MissingError BadInputError
data-model.drawio.svg PersistencePort GreetingRecord JpaPersistenceAdapter GreetingEntity InMemoryPersistenceAdapter
test-gates.drawio.svg Spotless SpotBugs ArchUnit check_secrets.sh check_granularity.sh
run-flow.drawio.svg SECRETS_ALLOWED_PATHS GREETING_WORD ./mvnw ubuntu-26.04 Eclipse
LABELS
fi

echo "readme findings: $fail"
[ "$fail" -eq 0 ]

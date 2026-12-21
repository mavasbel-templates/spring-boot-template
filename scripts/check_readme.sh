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

  for source in "$root"/docs/design/*.drawio; do
    [ -e "$source" ] || continue
    export="$source.svg"
    if [ ! -f "$export" ]; then
      echo "missing diagram export: ${export#"$root"/}"
      fail=$((fail + 1))
      continue
    fi
    if [ ! "$export" -nt "$source" ]; then
      echo "stale diagram export: ${export#"$root"/}"
      fail=$((fail + 1))
    fi
    if [ "$(grep -c '<svg[^<>]*content=' "$export")" -ne 1 ]; then
      echo "diagram export lacks embedded source: ${export#"$root"/}"
      fail=$((fail + 1))
    fi
  done

fi

echo "readme findings: $fail"
[ "$fail" -eq 0 ]

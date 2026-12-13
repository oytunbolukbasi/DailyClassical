#!/bin/zsh
# Runs hook batches sequentially through headless Claude + Higgsfield MCP.
cd /Users/oytunbolukbasi/DailyClassical/design/quiz-seruven
for n in "$@"; do
  echo "=== batch $n $(date +%H:%M)"
  sed "s/__N__/$n/g" tools/hooks-generate.md > /tmp/hooks-brief-$n.md
  timeout 2400 claude -p "$(cat /tmp/hooks-brief-$n.md)" --allowedTools "mcp__higgsfield" "Read" "Write" "Bash(curl:*)" "Bash(mkdir:*)" "Bash(ls:*)" 2>&1 | tail -8
done
echo "=== done $(date +%H:%M)"; ls assets/higgsfield/hooks | wc -l

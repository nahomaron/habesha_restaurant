#!/bin/sh
# Links every folder in skills/ to where Claude Code and Codex look for skills.
set -eu
cd "$(dirname "$0")/.."
for target in .claude/skills .agents/skills; do
  mkdir -p "$target"
  for skill in skills/*/; do
    name=$(basename "$skill")
    ln -sfn "../../skills/$name" "$target/$name"
  done
done

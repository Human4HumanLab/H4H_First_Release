#!/usr/bin/env python3
"""Controlla che i registri in docs/registri/ siano coerenti con il repository."""
import glob, os, re, sys

root = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
rd = lambda p: open(os.path.join(root, p), encoding="utf-8").read()
errors = []

prompt_reg, skill_reg, tool_reg = (rd(f"docs/registri/{n}.md") for n in ("registro-prompt", "registro-skill", "registro-tool"))

# 1. ID usati nei workflow presenti nel registro dei prompt
for wf in glob.glob(os.path.join(root, ".github", "workflows", "*.yml")):
    for pid in re.findall(r"prompt-id:\s*(PRM-\d+)", open(wf, encoding="utf-8").read()):
        if f"| {pid} |" not in prompt_reg:
            errors.append(f"{os.path.basename(wf)}: {pid} manca in registro-prompt.md")

# 2. Ogni skill interna e' nel registro skill
for d in glob.glob(os.path.join(root, ".claude", "skills", "*")):
    if f".claude/skills/{os.path.basename(d)}/" not in skill_reg:
        errors.append(f"skill {os.path.basename(d)} manca in registro-skill.md")

# 3. I percorsi tra apici inversi nei registri esistono (solo percorsi senza segnaposto)
for name, txt in (("prompt", prompt_reg), ("skill", skill_reg), ("tool", tool_reg)):
    for p in set(re.findall(r"`((?:\.github|\.claude|docs|scripts|e2e|src)/[^`\s*<>]+|AGENTS\.md|CLAUDE\.md|pom\.xml)`", txt)):
        if "(" in p or p.endswith("/**"):
            continue
        if not os.path.exists(os.path.join(root, p)):
            errors.append(f"registro-{name}: percorso inesistente {p}")

if errors:
    print("\n".join(errors)); sys.exit(1)
print("registri coerenti")

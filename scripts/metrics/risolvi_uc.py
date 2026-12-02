#!/usr/bin/env python3
"""Ricava issue, PR e caso d'uso di una run, per attribuire il costo a ogni UC.

Fonti, in ordine: task_ref scritto dallo step Metriche in metrics.json (issue#N, pr#N, N), poi il numero di PR
dell'evento workflow_run. Una PR rimanda alla issue chiusa (Closes #N); la issue indica il caso d'uso nel campo
«Caso d'uso» del modulo (corpo) oppure nel prefisso del titolo (UC-03: ...). Non fallisce mai: se un dato manca
restituisce stringhe vuote. Uso in CI con GH_TOKEN; le chiamate a `gh` sono isolate in fetch_issue/fetch_pr.
"""
import argparse, glob, json, os, re, subprocess

UC_RE = re.compile(r"\bUC[-_ ]?[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*", re.I)
CLOSE_RE = re.compile(r"\b(?:close[sd]?|fix(?:e[sd])?|resolve[sd]?)\s+#(\d+)", re.I)
PLACEHOLDER = {"UC_XX", "UC-XX"}


def parse_task_ref(ref):
    """'issue#12' -> ('issue', 12); 'pr#15' -> ('pr', 15); '15' -> (None, 15)."""
    m = re.fullmatch(r"\s*(?:(issue|pr)\s*#?\s*)?(\d+)\s*", ref or "", re.I)
    return (m.group(1).lower() if m and m.group(1) else None, int(m.group(2))) if m else (None, None)


def uc_from_text(title, body):
    """Caso d'uso dal campo «Caso d'uso» del modulo; in mancanza, dal prefisso del titolo."""
    m = re.search(r"###\s*Caso d['’]uso\s*\n+\s*([^\n]+)", body or "", re.I)
    for text in ((m.group(1) if m else ""), title or ""):
        u = UC_RE.search(text)
        if u:
            uc = re.sub(r"[ _]", "-", u.group(0).strip()).upper()
            if uc.replace("_", "-") not in PLACEHOLDER:
                return uc
    return ""


def issue_from_pr(pr):
    refs = (pr or {}).get("closingIssuesReferences") or []
    if refs and refs[0].get("number"):
        return int(refs[0]["number"])
    m = CLOSE_RE.search((pr or {}).get("body") or "")
    return int(m.group(1)) if m else None


def _gh(args):
    out = subprocess.run(["gh"] + args, capture_output=True, text=True, timeout=60)
    return json.loads(out.stdout) if out.returncode == 0 and out.stdout.strip() else {}


def fetch_issue(n):
    return _gh(["issue", "view", str(n), "--json", "title,body"])


def fetch_pr(n):
    return _gh(["pr", "view", str(n), "--json", "body,closingIssuesReferences"])


def resolve(task_ref="", pr_event="", fetch_issue=fetch_issue, fetch_pr=fetch_pr):
    kind, n = parse_task_ref(task_ref)
    issue = pr = None
    if kind == "issue":
        issue = n
    elif kind == "pr":
        pr = n
    elif n is not None:           # numero nudo (agente su richiesta): issue o PR, si prova prima come PR
        pr = n
    if pr is None and str(pr_event).strip().isdigit():
        pr = int(pr_event)
    try:
        if pr is not None and issue is None:
            data = fetch_pr(pr)
            if not data and kind is None:        # il numero nudo era una issue
                issue, pr = n, None
            else:
                issue = issue_from_pr(data)
        uc = ""
        if issue is not None:
            d = fetch_issue(issue) or {}
            uc = uc_from_text(d.get("title"), d.get("body"))
    except Exception:
        uc = ""
    return {"task_ref": task_ref or "", "issue": issue or "", "pr": pr or "", "uc": uc}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--metrics-glob", default="")
    ap.add_argument("--task-ref", default="")
    ap.add_argument("--pr-event", default="")
    a = ap.parse_args()
    ref = a.task_ref
    for p in sorted(glob.glob(a.metrics_glob)) if a.metrics_glob else []:
        try:
            ref = ref or (json.load(open(p, encoding="utf-8")).get("task_ref") or "")
        except Exception:
            pass
    r = resolve(ref, a.pr_event)
    line = "".join(f"{k}={v}\n" for k, v in r.items())
    if os.environ.get("GITHUB_OUTPUT"):
        with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as f:
            f.write(line)
    print(json.dumps(r, ensure_ascii=False))


if __name__ == "__main__":
    main()

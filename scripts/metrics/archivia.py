#!/usr/bin/env python3
"""Archivia nel ramo metrics-data i dati di una run: indice delle run (con chi l'ha avviata),
storico copertura JaCoCo, storico misure Sonar. Idempotente: una run gia' archiviata viene saltata."""
import argparse, csv, json, os, sys

def append(path, cols, row, key):
    new = not os.path.exists(path)
    if not new:
        with open(path, newline="", encoding="utf-8") as f:
            rd = csv.DictReader(f)
            old_cols, rows = rd.fieldnames or [], list(rd)
        if any(r.get(key) == str(row[key]) for r in rows):
            return False
        if old_cols != cols:                      # il file ha una intestazione precedente: si riscrive con le colonne nuove
            with open(path, "w", newline="", encoding="utf-8") as f:
                w = csv.DictWriter(f, cols, extrasaction="ignore")
                w.writeheader()
                w.writerows(rows)
    with open(path, "a", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, cols)
        if new:
            w.writeheader()
        w.writerow(row)
    return True

def jacoco_ratio(csv_path):
    rows = list(csv.DictReader(open(csv_path, newline="", encoding="utf-8")))
    cov = sum(int(r["LINE_COVERED"]) for r in rows)
    mis = sum(int(r["LINE_MISSED"]) for r in rows)
    return cov, cov + mis

def main():
    p = argparse.ArgumentParser()
    for a in ("data", "run-id", "attempt", "workflow", "event", "actor", "branch", "sha", "conclusion", "url", "created", "task-ref", "issue", "pr", "uc"):
        p.add_argument("--" + a, default="")
    p.add_argument("--jacoco-csv", default="")
    p.add_argument("--sonar-json", default="")
    a = p.parse_args()
    os.makedirs(a.data, exist_ok=True)
    key = f"{a.run_id}-{a.attempt}"
    cols = ["key", "run_id", "attempt", "created", "workflow", "event", "actor", "branch", "sha", "conclusion", "url", "task_ref", "issue", "pr", "uc"]
    row = {"key": key, "run_id": a.run_id, "attempt": a.attempt, "created": a.created, "workflow": a.workflow,
           "event": a.event, "actor": a.actor, "branch": a.branch, "sha": a.sha, "conclusion": a.conclusion, "url": a.url,
           "task_ref": a.task_ref, "issue": a.issue, "pr": a.pr, "uc": a.uc}
    append(os.path.join(a.data, "runs-index.csv"), cols, row, "key")
    if a.jacoco_csv and os.path.exists(a.jacoco_csv):
        cov, tot = jacoco_ratio(a.jacoco_csv)
        append(os.path.join(a.data, "jacoco-history.csv"),
               ["key", "created", "branch", "sha", "lines_covered", "lines_total", "line_coverage_pct"],
               {"key": key, "created": a.created, "branch": a.branch, "sha": a.sha, "lines_covered": cov,
                "lines_total": tot, "line_coverage_pct": f"{100*cov/tot:.1f}" if tot else ""}, "key")
    if a.sonar_json and os.path.exists(a.sonar_json):
        try:
            d = json.load(open(a.sonar_json, encoding="utf-8"))
            m = {x["metric"]: x.get("value", "") for x in d["component"]["measures"]}
        except Exception as e:
            print(f"::warning::risposta Sonar non leggibile: {e}")
            m = {}
        names = ["alert_status", "coverage", "bugs", "vulnerabilities", "code_smells", "security_hotspots", "duplicated_lines_density", "ncloc"]
        if m:
            row2 = {"key": key, "created": a.created, "branch": a.branch, "sha": a.sha}
            row2.update({n: m.get(n, "") for n in names})
            append(os.path.join(a.data, "sonar-history.csv"), ["key", "created", "branch", "sha"] + names, row2, "key")

if __name__ == "__main__":
    main()

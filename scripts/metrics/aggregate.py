#!/usr/bin/env python3
"""Aggrega i file metrics-*.json (artifact scaricati) in CSV e tabella Markdown.

Uso:  gh run download --pattern 'metrics-*' -D metrics/raw   (per ogni run, o in blocco)
      python3 scripts/metrics/aggregate.py metrics/raw --csv metrics/registro-consumi.csv [--base A --cmp B]
Con --base/--cmp calcola R = (M_A - M_B)/M_A * 100 per ruolo (AIMP v0.3, sez. 8.6): R > 0 = consumo diminuito.
"""
import argparse, csv, glob, json, os, statistics as st

COLS = ["ts", "run_id", "workflow", "role", "prompt_id", "variant", "task_ref", "model_configured", "model_seen", "outcome",
        "result_subtype", "turns", "duration_ms", "input_tokens", "output_tokens", "cache_read_tokens", "cache_write_tokens",
        "input_total_tokens", "cache_hit_ratio", "first_turn_input_tokens", "tool_result_share_of_final_context",
        "tools_available", "mcp_tools", "cost_usd_estimated"]


def num(v):
    return v if isinstance(v, (int, float)) else None


def per_uc(recs, index_csv, out_dir):
    """Somma consumi e costo stimato per caso d'uso (e per ruolo), unendo metrics.json e runs-index per run_id+tentativo."""
    idx = {}
    if os.path.exists(index_csv):
        with open(index_csv, newline="", encoding="utf-8") as f:
            for r in csv.DictReader(f):
                idx[(str(r.get("run_id")), str(r.get("attempt")))] = r
    acc = {}
    for r in recs:
        i = idx.get((str(r.get("run_id")), str(r.get("run_attempt") or 1)), {})
        uc = i.get("uc") or "(senza UC)"
        a = acc.setdefault((uc, r.get("role") or ""), {"runs": 0, "turns": 0, "in": 0, "out": 0, "cost": 0.0, "issues": set()})
        a["runs"] += 1
        a["turns"] += num(r.get("turns")) or 0
        a["in"] += num(r.get("input_total_tokens")) or 0
        a["out"] += num(r.get("output_tokens")) or 0
        a["cost"] += num(r.get("cost_usd_estimated")) or 0
        if i.get("issue"):
            a["issues"].add(i["issue"])
    cols = ["uc", "role", "runs", "issues", "turns", "input_total_tokens", "output_tokens", "cost_usd_estimated"]
    rows = [{"uc": k[0], "role": k[1], "runs": v["runs"], "issues": " ".join(sorted(v["issues"], key=int)), "turns": v["turns"],
             "input_total_tokens": v["in"], "output_tokens": v["out"], "cost_usd_estimated": round(v["cost"], 4)}
            for k, v in sorted(acc.items())]
    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, "costo-per-uc.csv"), "w", newline="", encoding="utf-8") as f:
        w = csv.DictWriter(f, cols)
        w.writeheader()
        w.writerows(rows)
    with open(os.path.join(out_dir, "costo-per-uc.md"), "w", encoding="utf-8") as f:
        f.write("| UC | Ruolo | Run | Issue | Turni | Token input | Token output | Costo stimato USD |\n|---|---|---|---|---|---|---|---|\n")
        for r in rows:
            f.write("| " + " | ".join(str(r[c]) for c in cols) + " |\n")
        f.write("\nCosto stimato dal client; il costo reale e' nella pagina Activity di OpenRouter.\n")
    return rows


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("dir")
    ap.add_argument("--csv", default="")
    ap.add_argument("--base", default="")
    ap.add_argument("--cmp", default="")
    ap.add_argument("--per-uc", default="", help="runs-index.csv: scrive costo-per-uc.csv/.md in --out-dir")
    ap.add_argument("--out-dir", default=".")
    a = ap.parse_args()
    recs = []
    for p in sorted(glob.glob(os.path.join(a.dir, "**", "*.json"), recursive=True)):
        try:
            d = json.load(open(p, encoding="utf-8"))
            if isinstance(d, dict) and d.get("schema"):
                recs.append(d)
        except Exception:
            pass
    if a.per_uc:
        per_uc(recs, a.per_uc, a.out_dir)
        return
    if a.csv:
        os.makedirs(os.path.dirname(os.path.abspath(a.csv)), exist_ok=True)
        with open(a.csv, "w", newline="", encoding="utf-8") as f:
            w = csv.DictWriter(f, COLS, extrasaction="ignore")
            w.writeheader()
            w.writerows(recs)
    groups = {}
    for r in recs:
        groups.setdefault((r.get("role"), r.get("variant")), []).append(r)
    print("| Ruolo | Var. | N | Token tot. input (media) | Output (media) | Turni (media) | Costo stimato USD (somma) |\n|---|---|---|---|---|---|---|")
    for (role, var), rs in sorted(groups.items(), key=lambda x: (str(x[0][0]), str(x[0][1]))):
        m = lambda k: [num(r.get(k)) for r in rs if num(r.get(k)) is not None]
        mean = lambda k: round(st.mean(m(k))) if m(k) else "n/d"
        cost = round(sum(m("cost_usd_estimated")), 4) if m("cost_usd_estimated") else "n/d"
        print(f"| {role} | {var} | {len(rs)} | {mean('input_total_tokens')} | {mean('output_tokens')} | {mean('turns')} | {cost} |")
    if a.base and a.cmp:
        print(f"\n**R = (M_{a.base} - M_{a.cmp}) / M_{a.base} x 100** (token input totali; positivo = consumo diminuito)\n")
        for role in sorted({r for r, _ in groups if r}):
            ma = [num(r.get("input_total_tokens")) for r in groups.get((role, a.base), [])]
            mb = [num(r.get("input_total_tokens")) for r in groups.get((role, a.cmp), [])]
            ma, mb = [x for x in ma if x], [x for x in mb if x]
            if ma and mb:
                print(f"- {role}: R = {round((st.mean(ma) - st.mean(mb)) / st.mean(ma) * 100, 1)}% (N={len(ma)} vs {len(mb)})")
            else:
                print(f"- {role}: dati insufficienti")
        print("\nUn risultato e' positivo solo se test, difetti, aderenza ai modelli e interventi umani non peggiorano.")


if __name__ == "__main__":
    main()

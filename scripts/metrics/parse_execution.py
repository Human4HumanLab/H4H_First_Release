#!/usr/bin/env python3
"""Estrae metriche di consumo dal file di esecuzione di claude-code-action.

Il file e' un array JSON di eventi (type: system/assistant/user/result), oppure JSONL.
Tutti i campi mancanti diventano null: il parser non inventa mai valori.
Il costo (total_cost_usd) e' una STIMA lato client, non la fattura del provider.
"""
import argparse, json, os, sys, time


def load_events(path):
    with open(path, encoding="utf-8") as f:
        text = f.read().strip()
    if not text:
        return []
    try:
        data = json.loads(text)
        return data if isinstance(data, list) else [data]
    except json.JSONDecodeError:
        out = []
        for line in text.splitlines():
            line = line.strip()
            if line:
                try:
                    out.append(json.loads(line))
                except json.JSONDecodeError:
                    pass
        return out


def usage_total(u):
    if not u:
        return None
    return (u.get("input_tokens") or 0) + (u.get("cache_creation_input_tokens") or 0) + (u.get("cache_read_input_tokens") or 0)


def block_chars(content):
    if isinstance(content, str):
        return len(content)
    if isinstance(content, list):
        return sum(block_chars(c.get("text") if isinstance(c, dict) and "text" in c else (c.get("content") if isinstance(c, dict) else c)) if not isinstance(c, str) else len(c) for c in content)
    return 0


def parse(events):
    r = {"events": len(events)}
    init = next((e for e in events if e.get("type") == "system" and e.get("subtype") == "init"), {})
    result = next((e for e in reversed(events) if e.get("type") == "result"), {})
    tools = init.get("tools") or []
    mcp = init.get("mcp_servers") or []
    r["model_seen"] = init.get("model") or (list((result.get("modelUsage") or {}).keys()) or [None])[0]
    r["tools_available"] = len(tools) if tools else None
    r["mcp_servers"] = [m.get("name") if isinstance(m, dict) else m for m in mcp]
    r["mcp_tools"] = sum(1 for t in tools if str(t).startswith("mcp__")) if tools else None

    # Per-turno: uso dei token per message id (i blocchi dello stesso messaggio condividono l'id)
    per_msg = {}
    calls = {}
    result_chars = 0
    for e in events:
        if e.get("type") == "assistant":
            m = e.get("message") or {}
            if m.get("id") and m.get("usage"):
                per_msg[m["id"]] = m["usage"]
            for b in m.get("content") or []:
                if isinstance(b, dict) and b.get("type") == "tool_use":
                    calls[b.get("name")] = calls.get(b.get("name"), 0) + 1
        elif e.get("type") == "user":
            for b in (e.get("message") or {}).get("content") or []:
                if isinstance(b, dict) and b.get("type") == "tool_result":
                    result_chars += block_chars(b.get("content"))
    turns = list(per_msg.values())
    r["tool_calls"] = calls
    r["tool_calls_total"] = sum(calls.values())

    ru = result.get("usage")
    if ru:
        r["input_tokens"] = ru.get("input_tokens")
        r["output_tokens"] = ru.get("output_tokens")
        r["cache_write_tokens"] = ru.get("cache_creation_input_tokens")
        r["cache_read_tokens"] = ru.get("cache_read_input_tokens")
        r["tokens_source"] = "result.usage"
    elif turns:
        s = lambda k: sum((u.get(k) or 0) for u in turns)
        r["input_tokens"], r["output_tokens"] = s("input_tokens"), s("output_tokens")
        r["cache_write_tokens"], r["cache_read_tokens"] = s("cache_creation_input_tokens"), s("cache_read_input_tokens")
        r["tokens_source"] = "sum(assistant.usage)"
    else:
        for k in ("input_tokens", "output_tokens", "cache_write_tokens", "cache_read_tokens"):
            r[k] = None
        r["tokens_source"] = None
    if r["input_tokens"] is not None:
        tot_in = (r["input_tokens"] or 0) + (r["cache_write_tokens"] or 0) + (r["cache_read_tokens"] or 0)
        r["input_total_tokens"] = tot_in
        r["cache_hit_ratio"] = round((r["cache_read_tokens"] or 0) / tot_in, 3) if tot_in else None
    else:
        r["input_total_tokens"] = r["cache_hit_ratio"] = None

    # Proxy dell'overhead di contesto fisso (prompt di sistema + tool + AGENTS.md + prompt): input del primo turno
    r["first_turn_input_tokens"] = usage_total(turns[0]) if turns else None
    r["last_turn_context_tokens"] = usage_total(turns[-1]) if turns else None
    r["tool_result_tokens_est"] = round(result_chars / 4)  # ~4 caratteri/token, stima grossolana
    last = r["last_turn_context_tokens"]
    r["tool_result_share_of_final_context"] = round(r["tool_result_tokens_est"] / last, 3) if last else None

    r["turns"] = result.get("num_turns")
    r["duration_ms"] = result.get("duration_ms")
    r["duration_api_ms"] = result.get("duration_api_ms")
    r["cost_usd_estimated"] = result.get("total_cost_usd")
    r["result_subtype"] = result.get("subtype")
    r["is_error"] = result.get("is_error")
    r["hit_max_turns"] = result.get("subtype") == "error_max_turns" if result else None
    return r


def summary_md(rec):
    def f(v, suffix=""):
        return "n/d" if v is None else f"{v}{suffix}"
    rows = [
        ("Ruolo / workflow", f"{rec['role']} / {rec['workflow']}"),
        ("Prompt", rec.get("prompt_id")), ("Variante", rec.get("variant")),
        ("Modello (configurato / visto)", f"{f(rec.get('model_configured'))} / {f(rec.get('model_seen'))}"),
        ("Esito", f"{rec.get('outcome')} ({f(rec.get('result_subtype'))})"),
        ("Turni", f(rec.get("turns"))), ("Durata", f(rec.get("duration_ms") and round(rec["duration_ms"]/1000), " s")),
        ("Token input / output", f"{f(rec.get('input_tokens'))} / {f(rec.get('output_tokens'))}"),
        ("Cache lettura / scrittura", f"{f(rec.get('cache_read_tokens'))} / {f(rec.get('cache_write_tokens'))}"),
        ("Hit ratio cache", f(rec.get("cache_hit_ratio"))),
        ("Input primo turno (overhead fisso)", f(rec.get("first_turn_input_tokens"))),
        ("Peso risultati tool sul contesto finale (stima)", f(rec.get("tool_result_share_of_final_context"))),
        ("Tool disponibili / MCP", f"{f(rec.get('tools_available'))} / {len(rec.get('mcp_servers') or [])}"),
        ("Chiamate tool", ", ".join(f"{k}={v}" for k, v in sorted((rec.get("tool_calls") or {}).items())) or "n/d"),
        ("Costo stimato (client, NON fattura)", f(rec.get("cost_usd_estimated"), " USD")),
    ]
    out = ["### Metriche agente", "", "| Metrica | Valore |", "|---|---|"]
    out += [f"| {k} | {v} |" for k, v in rows]
    if rec.get("note"):
        out += ["", f"> {rec['note']}"]
    return "\n".join(out) + "\n"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--file", default="")
    ap.add_argument("--out", required=True)
    for k in ("role", "workflow", "prompt-id", "model", "outcome", "variant", "task-ref"):
        ap.add_argument(f"--{k}", default="")
    a = ap.parse_args()
    env = os.environ
    rec = {
        "schema": 1, "ts": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
        "repo": env.get("GITHUB_REPOSITORY"), "run_id": env.get("GITHUB_RUN_ID"), "run_attempt": env.get("GITHUB_RUN_ATTEMPT"),
        "workflow": a.workflow, "role": a.role, "prompt_id": a.prompt_id, "model_configured": a.model or None,
        "outcome": a.outcome or None, "variant": a.variant or "A", "task_ref": a.task_ref or None,
    }
    path = a.file
    if not path or not os.path.isfile(path):
        alt = os.path.join(env.get("RUNNER_TEMP", ""), "claude-execution-output.json")
        path = alt if os.path.isfile(alt) else ""
    if path:
        try:
            rec.update(parse(load_events(path)))
        except Exception as exc:  # il monitoraggio non deve mai far fallire il workflow
            rec["note"] = f"parser: {type(exc).__name__}: {exc}"
    else:
        rec["note"] = "File di esecuzione non trovato: metriche non disponibili per questa run."
    os.makedirs(os.path.dirname(os.path.abspath(a.out)), exist_ok=True)
    with open(a.out, "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=2)
    md = summary_md(rec)
    if env.get("GITHUB_STEP_SUMMARY"):
        with open(env["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as f:
            f.write(md)
    else:
        print(md)
    if env.get("GITHUB_OUTPUT"):
        with open(env["GITHUB_OUTPUT"], "a", encoding="utf-8") as f:
            for k in ("input_tokens", "output_tokens", "cache_read_tokens", "cache_write_tokens"):
                f.write(f"{k}={rec.get(k) if rec.get(k) is not None else 0}\n")
            f.write(f"model_seen={rec.get('model_seen') or ''}\n")


if __name__ == "__main__":
    sys.exit(main())

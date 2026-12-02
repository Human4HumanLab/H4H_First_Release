#!/usr/bin/env python3
"""Deterministic H4H model-to-code traceability overlay for Graphify graphs."""
from __future__ import annotations
import argparse, json, re
from pathlib import Path
from typing import Any

MODEL_ROOTS = ("docs/rad", "docs/modelli", "docs/sdd", "docs/requirements")
MODEL_SUFFIXES = {".md", ".puml", ".plantuml"}
MODEL_ID_RE = re.compile(r"\b(?:UC|SD|CD|REQ)-[A-Z0-9]+(?:-[A-Z0-9]+)*\b", re.I)
TRACE_TAG_RE = re.compile(r"@h4h-trace\s+([^\r\n*]+)")
CLASS_DOC_RE = re.compile(r"/\*\*(?P<doc>.*?)\*/\s*(?:(?:@[A-Za-z_$][\w$.]*(?:\s*\([^)]*\))?\s*)|(?:(?:public|protected|private|abstract|final|static|strictfp)\s+))*(?:class|record|enum|interface)\s+(?P<name>[A-Za-z_$][\w$]*)", re.S)

def read_text(path: Path) -> str:
    return path.read_text(encoding="utf-8", errors="replace")

def model_documents(root: Path) -> list[dict[str, Any]]:
    docs = []
    for rel_root in MODEL_ROOTS:
        folder = root / rel_root
        if not folder.is_dir(): continue
        for path in sorted(folder.rglob("*")):
            if not path.is_file() or path.suffix.lower() not in MODEL_SUFFIXES or path.name.lower() == "readme" or "category-partition" in path.stem.lower(): continue
            rel = path.relative_to(root).as_posix()
            ids = sorted(set(MODEL_ID_RE.findall((path.name + "\n" + read_text(path)).upper())))
            if ids:
                docs.append({"id": f"h4h:model:{rel}", "label": f"Model: {path.name} ({', '.join(ids)})", "source_file": rel, "source_location": "L1", "file_type": "h4h_model_document", "h4h_model_ids": ids})
    return docs

def java_implementations(root: Path) -> list[dict[str, Any]]:
    implementations = []
    src = root / "src/main"
    if not src.is_dir(): return implementations
    for path in sorted(src.rglob("*.java")):
        rel, content = path.relative_to(root).as_posix(), read_text(path)
        for match in CLASS_DOC_RE.finditer(content):
            refs = set()
            for tag in TRACE_TAG_RE.findall(match.group("doc")): refs.update(MODEL_ID_RE.findall(tag.upper()))
            if refs:
                line = content.count("\n", 0, match.start()) + 1
                name = match.group("name")
                implementations.append({"id": f"h4h:code:{rel}#{name}", "label": f"Implementation: {name}", "source_file": rel, "source_location": f"L{line}", "file_type": "h4h_implementation", "h4h_trace_ids": sorted(refs)})
    return implementations

def graph_edges_key(graph: dict[str, Any]) -> str:
    if isinstance(graph.get("links"), list): return "links"
    if isinstance(graph.get("edges"), list): return "edges"
    graph["links"] = []
    return "links"

def augment_graph(root: Path, graph_path: Path) -> dict[str, Any]:
    graph = json.loads(graph_path.read_text(encoding="utf-8"))
    if not isinstance(graph, dict) or not isinstance(graph.get("nodes"), list): raise ValueError(f"Formato Graphify non riconosciuto: {graph_path}")
    docs, implementations = model_documents(root), java_implementations(root)
    id_to_docs: dict[str, list[str]] = {}
    for doc in docs:
        rel = doc["source_file"]
        for model_id in doc["h4h_model_ids"]:
            prefix = model_id.split("-", 1)[0]
            # Document IDs resolve only in their semantic repository area:
            # UC -> RAD, REQ -> requirements, SD/CD -> design models.
            if prefix == "UC" and not rel.startswith("docs/rad/"): continue
            if prefix == "REQ" and not rel.startswith("docs/requirements/"): continue
            if prefix == "SD" and not rel.startswith(("docs/modelli/", "docs/sdd/")): continue
            if prefix == "CD" and not rel.startswith("docs/modelli/"): continue
            id_to_docs.setdefault(model_id, []).append(doc["id"])
    nodes = graph["nodes"]
    known_nodes = {node.get("id") for node in nodes if isinstance(node, dict)}
    for node in docs + implementations:
        if node["id"] not in known_nodes: nodes.append(node); known_nodes.add(node["id"])
    edge_key = graph_edges_key(graph)
    edges = graph[edge_key]
    known_edges = {(e.get("source"), e.get("target"), e.get("relation")) for e in edges if isinstance(e, dict)}
    unresolved, trace_count = [], 0
    for impl in implementations:
        for ref in impl["h4h_trace_ids"]:
            targets = id_to_docs.get(ref, [])
            if len(targets) != 1:
                reason = "ID non trovato" if not targets else "ID ambiguo: presente in più documenti"
                unresolved.append({"implementation": impl["id"], "reference": ref, "reason": reason})
                continue
            for target in targets:
                key = (impl["id"], target, "traces_to")
                if key not in known_edges:
                    edges.append({"source": impl["id"], "target": target, "_src": impl["id"], "_tgt": target, "relation": "traces_to", "confidence": "EXTRACTED", "source_file": impl["source_file"], "source_location": impl["source_location"], "h4h_trace": True})
                    known_edges.add(key)
                trace_count += 1
    graph.setdefault("graph", {})["h4h_unresolved_trace"] = unresolved
    graph_path.write_text(json.dumps(graph, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return {"model_documents": len(docs), "implementation_classes": len(implementations), "trace_links": trace_count, "unresolved": unresolved, "graph_path": str(graph_path)}

def trace_snapshot(graph_path: Path):
    graph = json.loads(graph_path.read_text(encoding="utf-8"))
    nodes = {n["id"]: n.get("label", n["id"]) for n in graph.get("nodes", []) if isinstance(n, dict) and isinstance(n.get("id"), str) and n["id"].startswith(("h4h:model:", "h4h:code:"))}
    edge_key = "links" if isinstance(graph.get("links"), list) else "edges"
    edges = {(e.get("source"), e.get("target"), e.get("relation", "")) for e in graph.get(edge_key, []) if isinstance(e, dict) and e.get("h4h_trace") is True}
    return nodes, edges

def graph_snapshot(graph_path: Path):
    graph = json.loads(graph_path.read_text(encoding="utf-8"))
    nodes = {
        node["id"]: node.get("label", node["id"])
        for node in graph.get("nodes", [])
        if isinstance(node, dict) and isinstance(node.get("id"), str)
        and not node["id"].startswith(("h4h:model:", "h4h:code:"))
    }
    edge_key = "links" if isinstance(graph.get("links"), list) else "edges"
    edges = {
        (edge.get("source"), edge.get("target"), edge.get("relation", ""))
        for edge in graph.get(edge_key, [])
        if isinstance(edge, dict) and edge.get("h4h_trace") is not True
    }
    return nodes, edges

def compare_graphs(baseline: Path, candidate: Path, output: Path) -> str:
    base_nodes, base_edges = trace_snapshot(baseline); cand_nodes, cand_edges = trace_snapshot(candidate)
    added_nodes, removed_nodes = sorted(set(cand_nodes)-set(base_nodes)), sorted(set(base_nodes)-set(cand_nodes))
    added_edges, removed_edges = sorted(cand_edges-base_edges), sorted(base_edges-cand_edges)
    base_ast_nodes, base_ast_edges = graph_snapshot(baseline)
    cand_ast_nodes, cand_ast_edges = graph_snapshot(candidate)
    ast_added_nodes = sorted(set(cand_ast_nodes)-set(base_ast_nodes))
    ast_removed_nodes = sorted(set(base_ast_nodes)-set(cand_ast_nodes))
    ast_added_edges = sorted(cand_ast_edges-base_ast_edges)
    ast_removed_edges = sorted(base_ast_edges-cand_ast_edges)
    cand_graph = json.loads(candidate.read_text(encoding="utf-8")); unresolved = cand_graph.get("graph", {}).get("h4h_unresolved_trace", [])
    lines = [
        "# Diff Graphify e tracciabilità H4H — baseline main vs candidato PR", "",
        "> Confronto deterministico locale. Il delta strutturale Graphify e i collegamenti `@h4h-trace` sono supporti alla revisione, non una valutazione AI né una prova di conformità funzionale.", "",
        "## Riepilogo", f"- Nodi/relazioni Graphify aggiunti: **{len(ast_added_nodes)} / {len(ast_added_edges)}**",
        f"- Nodi/relazioni Graphify rimossi: **{len(ast_removed_nodes)} / {len(ast_removed_edges)}**",
        f"- Nodi modello/codice H4H aggiunti: **{len(added_nodes)}**",
        f"- Nodi modello/codice H4H rimossi: **{len(removed_nodes)}**",
        f"- Collegamenti modello-codice aggiunti/rimossi: **{len(added_edges)} / {len(removed_edges)}**",
        f"- Collegamenti modello-codice totali nel candidato: **{len(cand_edges)}**",
        f"- Documenti modello nel candidato: **{sum(1 for k in cand_nodes if k.startswith('h4h:model:'))}**",
        f"- Classi con @h4h-trace nel candidato: **{sum(1 for k in cand_nodes if k.startswith('h4h:code:'))}**", ""
    ]
    for title, items, labels in (("Nodi di tracciabilità aggiunti", added_nodes, cand_nodes), ("Nodi di tracciabilità rimossi", removed_nodes, base_nodes)):
        lines.append(f"## {title}")
        lines.extend([f"- `{i}` — {labels[i]}" for i in items[:8]] or ["- Nessuno."])
        if len(items)>8: lines.append(f"- … altri {len(items)-8} nodi non mostrati.")
        lines.append("")
    for title, items in (("Collegamenti modello-codice aggiunti", added_edges), ("Collegamenti modello-codice rimossi", removed_edges)):
        lines.append(f"## {title}")
        lines.extend([f"- `{a}` —{rel}→ `{b}`" for a,b,rel in items[:10]] or ["- Nessuno."])
        if len(items)>10: lines.append(f"- … altri {len(items)-10} collegamenti non mostrati.")
        lines.append("")
    lines += ["## Riferimenti @h4h-trace non risolti", ""]
    if not any(k.startswith("h4h:code:") for k in cand_nodes):
        lines.append("- ATTENZIONE: nessuna classe Java candidata dichiara `@h4h-trace`; la tracciabilità non risulta verificabile.")
    lines.extend([f"- `{x.get('implementation','?')}` → `{x.get('reference','?')}` — {x.get('reason', 'non risolto')}" for x in unresolved[:10]] or ["- Nessuno."])
    lines.append("")
    report = "\n".join(lines); output.parent.mkdir(parents=True, exist_ok=True); output.write_text(report, encoding="utf-8"); return report

def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__); sub = parser.add_subparsers(dest="command", required=True)
    aug = sub.add_parser("augment"); aug.add_argument("--root", type=Path, required=True); aug.add_argument("--graph", type=Path, required=True)
    cmp = sub.add_parser("compare"); cmp.add_argument("--baseline", type=Path, required=True); cmp.add_argument("--candidate", type=Path, required=True); cmp.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    if args.command == "augment": print(json.dumps(augment_graph(args.root.resolve(), args.graph.resolve()), ensure_ascii=False, indent=2)); return 0
    print(compare_graphs(args.baseline, args.candidate, args.output)); return 0

if __name__ == "__main__": raise SystemExit(main())

#!/usr/bin/env python3
"""Small standard-library tests for the H4H Graphify traceability overlay."""
import json
import tempfile
import unittest
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from traceability import augment_graph, compare_graphs


class TraceabilityTests(unittest.TestCase):
    def test_document_level_trace_and_diff(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "docs/modelli").mkdir(parents=True)
            (root / "docs/rad").mkdir(parents=True)
            (root / "docs/sdd").mkdir(parents=True)
            (root / "src/main/java/example").mkdir(parents=True)
            (root / "docs/modelli/sequence.puml").write_text(
                "@startuml\n' SD-01\n@enduml\n", encoding="utf-8"
            )
            (root / "docs/sdd/UC-01-category-partition.md").write_text("# UC-01 test frames\n", encoding="utf-8")
            (root / "docs/rad/UC-01.md").write_text(
                "# UC-01\nSpecifica di esempio\n", encoding="utf-8"
            )
            (root / "src/main/java/example/Example.java").write_text(
                "/**\n * Implementa il caso d'uso.\n * @h4h-trace UC-01 SD-01\n */\n"
                "@Service\npublic class Example {}\n", encoding="utf-8"
            )
            baseline = root / "baseline.json"
            candidate = root / "candidate.json"
            baseline.write_text(json.dumps({"nodes": [], "links": []}), encoding="utf-8")
            candidate.write_text(json.dumps({"nodes": [{"id": "ast:Example", "label": "Example"}], "links": []}), encoding="utf-8")
            result = augment_graph(root, candidate)
            self.assertEqual(result["model_documents"], 2)
            self.assertEqual(result["implementation_classes"], 1)
            self.assertEqual(result["trace_links"], 2)
            report = root / "diff.md"
            text = compare_graphs(baseline, candidate, report)
            self.assertIn("Collegamenti modello-codice aggiunti/rimossi: **2 / 0**", text)
            self.assertIn("Nodi/relazioni Graphify aggiunti: **1 / 0**", text)
            self.assertTrue(report.exists())

    def test_unresolved_reference_is_not_silently_discarded(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "src/main/java/example").mkdir(parents=True)
            (root / "src/main/java/example/Example.java").write_text(
                "/**\n * @h4h-trace UC-99\n */\npublic class Example {}\n", encoding="utf-8"
            )
            graph = root / "graph.json"
            graph.write_text(json.dumps({"nodes": [], "edges": []}), encoding="utf-8")
            result = augment_graph(root, graph)
            self.assertEqual(result["unresolved"], [{"implementation": "h4h:code:src/main/java/example/Example.java#Example", "reference": "UC-99", "reason": "ID non trovato"}])

    def test_ambiguous_document_id_is_reported_not_linked(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            (root / "docs/rad").mkdir(parents=True)
            (root / "src/main/java/example").mkdir(parents=True)
            (root / "docs/rad/UC-01.md").write_text("# UC-01\n", encoding="utf-8")
            (root / "docs/rad/UC-01-copy.md").write_text("# UC-01\n", encoding="utf-8")
            (root / "src/main/java/example/Example.java").write_text(
                "/**\n * @h4h-trace UC-01\n */\npublic class Example {}\n", encoding="utf-8"
            )
            graph = root / "graph.json"
            graph.write_text(json.dumps({"nodes": [], "links": []}), encoding="utf-8")
            result = augment_graph(root, graph)
            self.assertEqual(result["trace_links"], 0)
            self.assertEqual(result["unresolved"][0]["reason"], "ID ambiguo: presente in più documenti")


if __name__ == "__main__":
    unittest.main(verbosity=2)

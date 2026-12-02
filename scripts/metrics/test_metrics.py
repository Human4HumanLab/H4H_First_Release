import json, os, subprocess, sys, tempfile, unittest
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import parse_execution as p

class T(unittest.TestCase):
    def test_parse_fixture(self):
        r = p.parse(p.load_events(os.path.join(HERE, "fixtures", "execution_sample.json")))
        self.assertEqual(r["turns"], 3)
        self.assertEqual(r["input_total_tokens"], 60 + 4300 + 4000)
        self.assertEqual(r["first_turn_input_tokens"], 4050)
        self.assertEqual(r["last_turn_context_tokens"], 4310)  # dedup per message id
        self.assertEqual(r["tool_calls"], {"Read": 1, "Bash": 1})
        self.assertEqual(r["mcp_tools"], 0)
        self.assertEqual(r["tokens_source"], "result.usage")
        self.assertAlmostEqual(r["cost_usd_estimated"], 0.0312)
    def test_fallback_sum_without_result_usage(self):
        ev = [e for e in p.load_events(os.path.join(HERE, "fixtures", "execution_sample.json")) if e["type"] != "result"]
        r = p.parse(ev)
        self.assertEqual(r["tokens_source"], "sum(assistant.usage)")
        self.assertEqual(r["output_tokens"], 320)
        self.assertIsNone(r["turns"])
    def test_cli_missing_file_does_not_fail(self):
        with tempfile.TemporaryDirectory() as d:
            out = os.path.join(d, "m.json")
            env = dict(os.environ); env.pop("GITHUB_STEP_SUMMARY", None); env.pop("GITHUB_OUTPUT", None); env["RUNNER_TEMP"] = d
            subprocess.run([sys.executable, os.path.join(HERE, "parse_execution.py"), "--file", "/nope", "--out", out, "--role", "planner"], check=True, env=env, capture_output=True)
            rec = json.load(open(out))
            self.assertIn("non trovato", rec["note"])
            self.assertEqual(rec["variant"], "A")

class CostoPerUc(unittest.TestCase):
    def test_resolve_and_per_uc(self):
        import risolvi_uc as r, aggregate as ag, archivia, csv
        self.assertEqual(r.parse_task_ref("issue#12"), ("issue", 12))
        self.assertEqual(r.parse_task_ref("15"), (None, 15))
        self.assertEqual(r.uc_from_text("t", "### Caso d'uso\n\nUC-03 Prenota\n"), "UC-03")
        self.assertEqual(r.uc_from_text("UC_07: titolo", ""), "UC-07")
        self.assertEqual(r.uc_from_text("x", "### Caso d'uso\nUC_XX"), "")
        fi = lambda n: {"title": "t", "body": "### Caso d'uso\nUC-03"}
        fp = lambda n: {"closingIssuesReferences": [{"number": 12}]}
        out = r.resolve("pr#15", "", fi, fp)
        self.assertEqual((out["issue"], out["pr"], out["uc"]), (12, 15, "UC-03"))
        self.assertEqual(r.resolve("", "", fi, fp)["uc"], "")
        with tempfile.TemporaryDirectory() as d:
            idx = os.path.join(d, "runs-index.csv")
            with open(idx, "w", newline="") as f:      # vecchia intestazione: deve essere migrata
                f.write("key,run_id,attempt,created,workflow,event,actor,branch,sha,conclusion,url\n1-1,1,1,,w,e,a,b,s,success,u\n")
            cols = ["key", "run_id", "attempt", "created", "workflow", "event", "actor", "branch", "sha", "conclusion", "url", "task_ref", "issue", "pr", "uc"]
            archivia.append(idx, cols, {"key": "2-1", "run_id": "2", "attempt": "1", "uc": "UC-03", "issue": "12"}, "key")
            rows = list(csv.DictReader(open(idx)))
            self.assertEqual(len(rows), 2); self.assertIn("uc", rows[0])
            recs = [{"run_id": "2", "run_attempt": 1, "role": "planner", "cost_usd_estimated": 0.5, "output_tokens": 10, "input_total_tokens": 100, "turns": 2},
                    {"run_id": "2", "run_attempt": 1, "role": "planner", "cost_usd_estimated": 0.25}]
            res = ag.per_uc(recs, idx, d)
            self.assertEqual(res[0]["uc"], "UC-03"); self.assertEqual(res[0]["cost_usd_estimated"], 0.75)
            self.assertTrue(os.path.exists(os.path.join(d, "costo-per-uc.md")))

if __name__ == "__main__":
    unittest.main()

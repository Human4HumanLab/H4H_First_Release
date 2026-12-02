# 0001 — Monitoraggio e ottimizzazione del contesto senza gh-aw

- Data: 26 novembre 2026 · Stato: Proposta (approvazione PM)
- Contesto: l'AIMP v0.2 §8 assumeva GitHub Agentic Workflows (`max-ai-credits`, `gh aw logs`). Il repository usa invece `anthropics/claude-code-action` via OpenRouter.
- Opzioni: (a) migrare a gh-aw; (b) monitorare e limitare con le funzioni di `claude-code-action`; (c) niente monitoraggio.
- Decisione: (b). Metriche estratte dal file di esecuzione, limiti con `--max-turns`, `timeout-minutes`, `--max-budget-usd` opzionale, tool negati con `--disallowedTools`. Ogni strumento aggiuntivo (skill, Graphify, Ponytail, AgentMeter) è spento di default e si attiva con una variabile di repository, per poter fare il confronto A/B/C.
- Conseguenze: nessun tetto giornaliero di spesa nativo (si usa il limite di credito della chiave OpenRouter); il costo mostrato è una stima; il parser dipende dal formato del file di esecuzione ed è da confermare alla prima run.
- Revisione: dopo la baseline (Fase 0).

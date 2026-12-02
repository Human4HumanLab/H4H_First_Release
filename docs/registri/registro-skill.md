# Registro delle skill

Versione 1.0 · 26 novembre 2026. Sostituisce il `registro_skill.xlsx` citato nell'AIMP v0.2, che non era presente nel repository.
Regola di adozione (AIMP sez. 10.3): leggere `SKILL.md` per intero, controllare licenza e permessi, fissare tag o SHA, registrare versione e data,
provare su un branch, confrontare con e senza skill sugli stessi task. L'ingresso nel registro **non** equivale ad approvazione.

## 1. Skill interne (scritte dal team, nel repository)

Cartella `.claude/skills/<nome>/SKILL.md`. Sono `disable-model-invocation: true`: la loro descrizione non occupa contesto e il corpo si carica
solo quando il workflow le invoca esplicitamente, cioè con la variabile di repository `USE_SKILLS=true`. Senza variabile non vengono mai caricate
(e i comandi/skill sono disabilitati con `--disable-slash-commands`).

| ID | Skill | Ruolo | Sostituisce / integra | Stato | Prompt |
|---|---|---|---|---|---|
| SK-01 | `.claude/skills/h4h-piano/` | Pianificatore | schema del commento di piano (prima solo nel prompt) | Implementata, spenta | PRM-01 |
| SK-02 | `.claude/skills/h4h-implementazione/` | Implementatore | regole di branch, build, PR | Implementata, spenta | PRM-02 |
| SK-03 | `.claude/skills/h4h-test/` | Tester | naming `tfNN_`, uso di Mockito, Cypress condizionato | Implementata, spenta | PRM-03 |
| SK-04 | `.claude/skills/h4h-revisione/` | Revisore | checklist di confronto con i modelli | Implementata, spenta | PRM-04 |
| SK-05 | `.claude/skills/ponytail-review/` | Senior (Ponytail) | copia vendorizzata di EXT-02 (vedi sez. 3), invocata solo da `ponytail-review.yml` | Implementata, spenta | PRM-06 |

Effetto sui token: **non misurato**. Il contenuto delle skill è in gran parte già nei prompt e in `AGENTS.md`; il risparmio atteso è nullo se si aggiungono
senza spostare testo. Il beneficio atteso è di struttura (procedura per ruolo), da verificare con il confronto A/B (variabile `EXPERIMENT_VARIANT`).
Dal punto di vista tecnico la sintassi `/skill-name` come primo token del prompt è documentata, ma la riuscita nel workflow con OpenRouter va verificata alla prima esecuzione.

## 2. Procedure del workshop didattico

Il workshop non ha prodotto file `SKILL.md`: le procedure dei quattro ruoli vivono nei prompt dei workflow e nei file di ruolo.

| Ruolo | Dove vive oggi | Registro prompt |
|---|---|---|
| Pianificatore | blocco `prompt:` di `piano.yml` | PRM-01 |
| Implementatore | blocco `prompt:` di `implementa.yml` | PRM-02 |
| Tester | `.claude/agents/tester.md` + `test.yml` | SYS-02, PRM-03 |
| Revisore | `.claude/agents/revisore.md` + `revisione.yml` | SYS-03, PRM-04 |

## 3. Strumenti di terzi con interfaccia skill/plugin

| ID | Nome | Fonte | Licenza | Installazione nel progetto | Stato | Cautele |
|---|---|---|---|---|---|---|
| EXT-01 | Graphify (CLI `graphifyy`; nessuna skill `/graphify` installata) | PyPI `graphifyy`; repo Graphify-Labs/graphify | Apache-2.0 / MIT (dichiarata) | CLI fissata a `0.9.120` (`.github/actions/graph-build`); nessuna integrazione MCP | Condizionale (`USE_GRAPH=true`): grafo candidato nel job Revisore e HTML persistente su `main` | `graphify extract --code-only`: AST locale, nessun LLM. Uno script H4H legge solo gli ID documentali da Markdown/PlantUML e i tag JavaDoc `@h4h-trace`; non esegue estrazione semantica dei modelli. Il vecchio test 232/31 nodi è storico e riferito a un corpus precedente |
| EXT-02 | Ponytail | repo DietrichGebert/ponytail | MIT (dichiarata) | solo `skills/ponytail-review/SKILL.md`, copiato in `.claude/skills/ponytail-review/` da commit `ebd8654c2c627f721eb8f9c0d1bd4090a29f9e10`; unica modifica: `disable-model-invocation: true`. Nessun plugin, nessun hook | Spento | SKILL.md letto il 30 nov 2026: sola lettura, nessuna chiamata di rete. La skill copre anche bug/rischi/scalabilita', non solo codice superfluo; il prompt di PRM-06 ne restringe l'output. Output della skill in inglese semplice: il prompt impone l'italiano. Benchmark dell'autore (−53% codice, −26% costo) non verificato. Per aggiornare: rileggere il diff upstream e cambiare SHA |
| EXT-03 | AgentMeter Action | repo AgentMeter/agentmeter-action | non verificata | step opzionale in `.github/actions/agent-metrics`, tag `@v1` da sostituire con SHA | Spento (senza secret `AGENTMETER_API_KEY`) | Invia a un servizio esterno token, costo, durata, stato, issue/PR, modello; piano gratuito per 1 repository (da fonte di terzi) |

## 4. Skill pubbliche candidate (non installate)

Elenco ereditato dall'AIMP v0.2 §10.2. **Non riverificate in questa revisione**: nessuna è installata e non ho letto i loro `SKILL.md`.

| Skill | Ruolo | Sovrapposizione col progetto | Decisione |
|---|---|---|---|
| `create-implementation-plan` | Pianificatore | si sovrappone a SK-01 | Non installata: scegliere un solo formato di piano |
| `java-springboot` | Implementatore | complementare | Candidata, dopo che il `pom.xml` dichiara Spring |
| `test-driven-development` | Implementatore | in tensione col tester separato | Non installata |
| `java-junit` | Tester | dettaglia tecniche JUnit/Mockito | Candidata; non deve cambiare il perimetro informativo del tester |
| `code-review`, `security-review` | Revisore | ampliano la revisione | Candidate; non sostituiscono modelli e checklist |
| Book-to-Skill | — | manuale di scrittura | Rimandata (Fase 3); solo copie di cui il team ha i diritti |
| `breakdown-test` | — | — | Esclusa (nessun artefatto primario verificabile, AIMP v0.2) |

Azione aperta: per ogni skill adottata registrare versione/SHA e data di lettura di `SKILL.md`.

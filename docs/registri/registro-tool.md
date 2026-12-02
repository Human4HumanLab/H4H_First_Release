# Registro dei tool, MCP e variabili di sperimentazione

Versione 1.1 · 29 novembre 2026.

## 1. Tool per ruolo (come configurati nei workflow)

| Ruolo | Consentiti (`--allowedTools`) | Negati (aggiunti da questa versione) |
|---|---|---|
| Pianificatore | Read, Glob, Grep, `gh issue view/comment/list`, `gh pr list`; riceve riepilogo Graphify + Repomix se `USE_GRAPH=true` | WebFetch, WebSearch |
| Implementatore | Read, Edit, Write, Glob, Grep, `mvn`, `git`, `gh issue view/comment`, `gh pr create`; riceve contesto compresso Repomix se `USE_GRAPH=true` | WebFetch, WebSearch |
| Tester | Read, Write, Glob, Grep, `mvn`, `git add/commit/push`, `gh pr view/comment`, `gh issue view` | WebFetch, WebSearch; con `TESTER_ISOLATION=strict` anche `Read(./src/main/**)` |
| Revisore | Read, Glob, Grep, `gh pr diff/view/comment`; riceve il report di tracciabilità se `USE_GRAPH=true` | WebFetch, WebSearch, query Graphify |
| Agente su richiesta | default dell'azione | nessuno (invariato) |

Con `--disallowedTools` un nome di tool «senza argomenti» lo toglie dal contesto del modello: oltre alla sicurezza (nessun canale di uscita verso il web per un agente che legge testo di issue), si risparmiano le definizioni di quei tool a ogni giro.

## 2. MCP e Code Mode

- Server MCP configurati dal team: **nessuno** (`.mcp.json` assente, nessun `--mcp-config`). Le definizioni di tool sono solo quelle integrate.
- Code Mode (l'agente scrive codice che chiama i tool invece di chiamarli uno a uno; fonte: articolo Anthropic «Code execution with MCP») **non è adottato**: richiede un sandbox di esecuzione e conviene solo con molti tool MCP o risultati intermedi voluminosi.
- Criterio di rivalutazione (AIMP v0.3 §8.6): lo step Metriche registra `mcp_tools`, `tools_available`, `first_turn_input_tokens` e `tool_result_share_of_final_context` (quota stimata dei risultati dei tool nel contesto finale, ~4 caratteri/token). Si riconsidera solo se `mcp_tools` è alto o la quota supera circa un quarto in modo ripetuto.
- Se in futuro Graphify fosse esposto come server MCP (`graphify-mcp`), andrebbe registrato qui, con `--strict-mcp-config` e `--allowedTools` espliciti.

## 3. Strumenti di qualità

| Strumento | Dove | Stato | Note |
|---|---|---|---|
| JUnit 5.10.2 | `pom.xml` | Attivo | invariato |
| Mockito 5.12.0 (`mockito-junit-jupiter`) | `pom.xml`, scope test | Dipendenza aggiunta, **da approvare dal PM**; nessun test la usa ancora | nessun collaboratore da simulare finché non esistono classi Control |
| JaCoCo 0.8.12 | `pom.xml`; report nella CI come artifact `jacoco-report` | Attivo come report; soglia `jacoco.minimum.line=0.00` (nessun blocco) | alzare la soglia è una decisione del PM dopo la baseline |
| SonarQube / SonarQube Cloud | `ci.yml` | Spento finché non esistono secret `SONAR_TOKEN` e variabili `SONAR_PROJECT_KEY`, `SONAR_ORGANIZATION` (`SONAR_HOST_URL` per un server proprio) | informativo; bloccante solo con `SONAR_BLOCKING=true` |
| Cypress 13.17.0 | `e2e/`, job `e2e` di `ci.yml` | Spento (`E2E_ENABLED`); solo uno smoke test di infrastruttura | manca un'applicazione web nel repository |
| dorny/paths-filter v3 | `ci.yml` | Attivo | filtra i job CI, non riduce i token dell'agente |
| Cache Maven | `setup-java` con `cache: maven` | Attivo (già presente) | `actions/cache` non aggiunto per non duplicarla |

## 4. Variabili di repository (Settings > Secrets and variables > Actions > Variables)

Tutte opzionali. Con tutte assenti il comportamento dei workflow è quello della baseline.

| Variabile | Valori | Effetto |
|---|---|---|
| `EXPERIMENT_VARIANT` | `A`, `B`, `C` | etichetta nel registro dei consumi (A baseline, B contesto selettivo, C strumento aggiuntivo) |
| `USE_SKILLS` | `true` | invoca la skill di ruolo SK-01…04 |
| `USE_GRAPH` | `true` | abilita il Repository Intelligence Layer (Graphify + Repomix): riepilogo strutturale e contesto compresso per Planner e Implementer (analisi riuso/dipendenze) e confronto deterministico baseline/candidato per il Revisore; il Tester resta escluso |
| `TESTER_ISOLATION` | `strict` | nega al tester la lettura di `src/main/**` |
| `MAX_BUDGET_USD` | numero | `--max-budget-usd` per run; stima lato client, può divergere dalla fattura (con modelli OpenRouter la stima può mancare) |
| `SONAR_PROJECT_KEY`, `SONAR_ORGANIZATION`, `SONAR_HOST_URL`, `SONAR_BLOCKING` | testo | vedi sopra |
| `E2E_ENABLED`, `E2E_START_CMD`, `E2E_BASE_URL` | testo | vedi sopra |

Secret opzionale: `AGENTMETER_API_KEY`. Secret esistente: `OPENROUTER_API_KEY`.


## 5. Tracciabilità deterministica modello-codice con Graphify

Con `USE_GRAPH=true`, Graphify e Repomix operano come Repository Intelligence Layer condiviso (con il Tester sempre escluso). La sequenza è:

1. Planner: riceve l'estratto strutturale Graphify e il contesto compresso Repomix per eseguire la *Repository Analysis & Reuse* (`REUSE`/`EXTEND`/`REFACTOR`/`CREATE`), produrre la mappa file (`read`/`modify`/`create`) e verificare dipendenze/conflitti tra issue/PR aperte.
2. Implementer: legge il piano approvato e i documenti indicati nella sezione Specifica dell’issue, conferma sul branch corrente (con contesto mirato Repomix) l'assenza di duplicazioni prima di creare nuovi file, implementa e apre la PR compilando anche la sezione *Repository Analysis & Reuse*. Nel JavaDoc di classe aggiunge `@h4h-trace` con gli ID documentali esatti applicabili.
3. Revisore, quando la PR è pronta: costruisce il grafo candidato dal codice della PR; ricostruisce in parallelo la baseline dal branch `main`; confronta in modo deterministico il delta strutturale Graphify, l'assenza di duplicazioni e i nodi/collegamenti di tracciabilità H4H.
4. Il Revisore riceve il report sintetico, oltre alla normale diff e ai modelli indicati nella PR. Il grafo completo non viene inserito nel prompt.
5. Dopo il merge, il workflow su `main` rigenera `graphify-out/graph.html`. In `main` viene conservato l’HTML; `graph.json` resta un file temporaneo di lavoro e non viene committato.

Lo script `scripts/graphify/traceability.py` legge i documenti `.md`, `.puml` e `.plantuml` sotto `docs/rad/`, `docs/modelli/`, `docs/sdd/` e `docs/requirements/`. Riconosce gli identificativi `UC-…`, `SD-…`, `CD-…` e `REQ-…`; crea nodi a livello di documento e li collega alle classi Java che dichiarano gli stessi ID nel tag `@h4h-trace`. Il collegamento è documentale: non viene creato un arco per ogni messaggio del sequence diagram. La risoluzione è per area documentale (UC in `docs/rad/`, REQ in `docs/requirements/`, SD in `docs/modelli/` o `docs/sdd/`, CD in `docs/modelli/`); un ID assente o presente in più documenti compatibili viene segnalato come non risolto/ambiguo, non collegato arbitrariamente. I file `*-category-partition.md` non sono target di collegamenti al codice.

La generazione usa `graphify extract . --code-only` con `GRAPHIFY_BACKEND=none`: AST del codice, nessun backend semantico, nessuna chiamata LLM. Anche overlay e confronto sono script Python deterministici. Il report contiene un delta strutturale sintetico e le differenze di tracciabilità; non dimostra da solo la conformità funzionale, che resta responsabilità della revisione umana sui modelli e sul codice.

Lo script non inventa identificativi `CD-…` o `SD-…` e non crea collegamenti CD/SD finché i documenti non li dichiarano. Il workflow che aggiorna l’HTML in `main` richiede che le regole del branch consentano il push del `GITHUB_TOKEN` (oppure un aggiornamento umano dell’HTML).

Per le PR provenienti da fork, i passaggi che eseguono gli script Graphify dal branch candidato sono saltati; la revisione ordinaria resta attiva.

Il Tester non riceve né costruisce il grafo. Graphify non è esposto come tool o server MCP agli agenti in questo flusso; non vengono imposte query Graphify e non si raccoglie più il relativo query log. La precedente audit query resta documentazione storica, superata da questa procedura.

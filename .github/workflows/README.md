# Human 4 Human — workflow con OpenRouter

Questa cartella riproduce il flusso descritto nel PDF del corso:
- `piano.yml`: issue `fase:piano`, solo commento con il piano;
- `implementa.yml`: issue `fase:implementazione`, implementazione e PR draft;
- `test.yml`: PR `fase:test`, solo test e commit/push sul branch;
- `revisione.yml`: PR `ready_for_review`, revisione read-only e commento; con `USE_GRAPH=true` genera il grafo candidato e il delta rispetto a `main`;
- `graph-baseline.yml`: dopo i push su `main`, aggiorna `graphify-out/graph.html` (solo HTML persistente; `graph.json` non viene committato);
- `agente.yml`: commenti `@claude` da OWNER/MEMBER/COLLABORATOR;
- `ci.yml`: build, test, copertura JaCoCo, SonarQube (se configurato), Cypress (spento), filtro `paths-filter`; senza agente.
- `ponytail-review.yml`: revisione opzionale con label `fase:ponytail` (spenta finché il PM non approva il plugin).

## Unica separazione funzionale aggiunta: scelta dei modelli

I modelli sono centralizzati in `.claude/models.json`. Ogni workflow legge la chiave del proprio ruolo e passa il valore a Claude Code con `--model`. Modificare quel JSON cambia il modello senza modificare il workflow.

Chiavi: `planner`, `implementer`, `tester`, `reviewer`, `general`.

Sostituire i valori segnaposto con gli ID modello esatti pubblicati su OpenRouter. Per Claude Code, OpenRouter dichiara compatibilità garantita con provider Anthropic first-party; selezionarlo come provider prioritario. Vedi https://openrouter.ai/docs/guides/coding-agents/claude-code-integration.

## OpenRouter

Creare il secret GitHub `OPENROUTER_API_KEY`. Nei job Claude:
- `anthropic_api_key` riceve il secret per superare il controllo di avvio dell'action;
- `ANTHROPIC_BASE_URL` punta a `https://openrouter.ai/api`;
- `ANTHROPIC_AUTH_TOKEN` usa la stessa chiave come Bearer token.

La CI non usa chiavi di modello né agenti (usa al più `SONAR_TOKEN`).

## Configurazione iniziale GitHub

Creare le label:
```bash
gh label create task-agente --color 0E8A16 --description "Task svolto con agenti"
gh label create fase:piano --color FBCA04 --description "Avvia l'agente pianificatore"
gh label create fase:implementazione --color 1D76DB --description "Piano approvato: avvia l'implementazione"
gh label create fase:test --color 5319E7 --description "Avvia l'agente tester sulla PR"
```

Impostare il secret:
```bash
gh secret set OPENROUTER_API_KEY
```

In Settings > Actions > General:
- Workflow permissions: Read and write permissions, necessari al workflow `graph-baseline.yml` per aggiornare il solo `graphify-out/graph.html` su `main`; in alternativa, disattivare il push automatico e aggiornare l’HTML manualmente;
- abilitare Allow GitHub Actions to create and approve pull requests.

## Stack H4H e Java

`AGENTS.md` registra lo stack dichiarato per H4H (Java, Spring Boot, Thymeleaf, Spring Data JPA, Maven). I workflow mantengono Java 17 come nel materiale del professore; se la versione approvata nel `pom.xml` sarà diversa, allineare `setup-java` e CI in un'unica modifica esplicita.

## Differenze tecniche indispensabili rispetto al PDF

1. Il secret si chiama `OPENROUTER_API_KEY` al posto di `ANTHROPIC_API_KEY`.
2. I job Claude impostano l'endpoint OpenRouter e il token Bearer come richiesto dalla guida OpenRouter per GitHub Action.
3. Ogni workflow Claude ha un piccolo step `jq` che legge il modello dal file `.claude/models.json`; trigger, prompt, permessi, timeout, limiti, strumenti e azioni restano quelli del tutorial.
4. Non è stata aggiunta integrazione YouTrack.

Il PDF usa l'app GitHub Claude per l'identità `claude[bot]`; la chiave OpenRouter sostituisce solo la credenziale di accesso al modello e non installa automaticamente la GitHub App. Seguire il passo di installazione della GitHub App se si vuole mantenere quell'identità e il relativo flusso di autenticazione. Non confondere la chiave API con il token GitHub `github.token`.

## Da completare prima dell'attivazione

- Sostituire gli username di esempio in `CODEOWNERS`.
- Inserire gli ID modello reali in `.claude/models.json`.
- Allineare Java 17 alla versione effettiva del progetto.
- Popolare RAD, SDD, modelli e test frame H4H.
- Configurare ruleset `main` con required approval e status check `build`.

## Tracciabilità Graphify

- `USE_GRAPH=true` abilita la generazione del grafo solo nel job Revisore e l’aggiornamento dell’HTML su `main`; Planner, Implementer e Tester non interrogano Graphify.
- La costruzione è `graphify extract . --code-only` e non usa token LLM. `scripts/graphify/traceability.py` aggiunge i nodi dei documenti e i collegamenti dichiarati nel JavaDoc con `@h4h-trace`.
- Il report del Revisore confronta baseline `main` e candidato PR; il merge resta umano. Per PR da fork i passaggi che eseguono script dal branch candidato sono saltati.

## Monitoraggio e ottimizzazione (v0.3)

- Ogni workflow agente chiude con lo step `Metriche` (`.github/actions/agent-metrics`): token, cache, turni, durata, tool usati e costo *stimato* vanno nel riepilogo del job e nell'artifact `metrics-<ruolo>-<run>`. Il costo è una stima del client, non la fattura: riconciliare con la pagina Activity di OpenRouter.
- `scripts/metrics/aggregate.py` riunisce gli artifact in un CSV e calcola R = (M_A − M_B)/M_A × 100 tra varianti.
- Il parser legge `steps.<id>.outputs.execution_file`; se la prima run mostra «metriche non disponibili», verificare il nome dell'output e il formato del file.
- Interruttori (variabili di repository, tutti opzionali): vedi `docs/registri/registro-tool.md`. Senza variabili il comportamento è quello della baseline.
- Label aggiuntiva: `gh label create fase:ponytail --color BFD4F2 --description "Revisione Ponytail (opzionale)"`.
- Registri: `docs/registri/`. Controllo di coerenza in CI: `scripts/registri/verifica.py`.
- `show_full_output: true` in `piano.yml` e `revisione.yml` stampa l'intero JSON della sessione nel log, pubblico su un repository pubblico: tenerlo solo durante il collaudo.

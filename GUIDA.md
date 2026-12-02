# Guida per il team: come lavoriamo con gli agenti

Questa repository usa agenti AI (Claude, tramite OpenRouter) che svolgono **un ruolo alla volta**, sempre dentro regole fissate dal progetto. L'agente non decide: propone, e una persona approva.

## 1. Architettura in breve
```
Issue (task-agente) ──fase:piano──► PIANIFICATORE   → commento con il piano
        │ (voi approvate)
        └─fase:implementazione─► IMPLEMENTATORE → PR in bozza (Closes #N)
PR ──fase:test──► TESTER        → test + commit sul ramo della PR
PR ──Ready for review──► REVISORE → commento di revisione (nessuna modifica)
Commento "@claude ..." ──► AGENTE SU RICHIESTA
CI (ad ogni push/PR): build + test + JaCoCo + SonarQube; non usa agenti
Registro metriche: dopo ogni run salva i dati nel ramo metrics-data
```
- Istruzioni comuni a tutti gli agenti: `AGENTS.md` (leggetelo: vale anche per voi).
- Modelli per ruolo: `.claude/models.json`. Workflow: `.github/workflows/`.
- Procedure dei ruoli (skill): `.claude/skills/`. Registri di prompt, skill e tool: `docs/registri/`.
- Specifiche e modelli (la fonte di verità): `docs/` (RAD, SDD, class e sequence model).

## 2. Cosa fa ogni cosa
| Elemento | Scopo | Quando parte |
|---|---|---|
| Pianificatore | piano ordinato con rischi e verifiche, senza toccare file | label `fase:piano` su issue |
| Implementatore | codice nello scope, `mvn verify`, PR in bozza | label `fase:implementazione` su issue |
| Tester | un test per ogni test frame, commit e push | label `fase:test` su PR |
| Revisore | differenze rispetto ai modelli, in un commento | PR da bozza a "Ready for review" |
| Agente su richiesta | risposta a una richiesta puntuale | commento `@claude ...` (solo membri) |
| CI | build, test, copertura JaCoCo, analisi Sonar | push e PR |
| Ponytail (opzionale) | seconda revisione non bloccante | label `fase:ponytail` su PR |
| Registro metriche | archivia consumi, JaCoCo, Sonar | in automatico |

Strumenti di qualità: **JaCoCo** misura la copertura (non prova la correttezza), **Mockito** isola le classi Control dai repository nei test di unità, **SonarQube** segnala difetti (informativo), **Cypress** in `e2e/` serve per i test dell'interfaccia quando esisterà.

## 3. Cosa dovete fare voi
1. **Noi apriamo una issue** con il modulo *Task per agente*:
   - *Caso d'uso*: es. `UC-03 PrenotaPosto`.
   - *Specifica (file da leggere)*: solo i percorsi dei documenti in `docs/` che servono, uno per riga.
   - *Ambito*: classi e metodi da toccare.
   - *Test frame da coprire*: es. `TF01-TF07`.
2. Applicate `fase:piano`. **Leggete il piano**: se è sbagliato, correggete nei commenti e rilanciate (togliete e rimettete la label).
3. Se il piano è corretto, applicate `fase:implementazione`.
4. Controllate la PR in bozza: diff, CI verde, scope rispettato.
5. Applicate `fase:test` alla PR. Se qualche test frame fallisce, l'agente lo **commenta** e non cambia il codice: decidete voi chi ha torto, il test o il codice.
6. Premete **Ready for review** per il revisore, leggete il commento e correggete.
7. Il **merge lo fa una persona**, mai l'agente, dopo la revisione umana.

## 4. Regole
- Mai inserire password, chiavi o dati personali in issue, commenti, codice o log: i log delle run sono leggibili da chi ha accesso alla repo.
- L'agente non inventa requisiti: se la specifica è incompleta o contraddittoria deve chiedere. Se lo fa, rispondete o correggete la specifica, non forzate.
- Non modificate documenti di specifica per far passare un test senza approvazione.
- Non aggiungere dipendenze senza approvazione del PM (Mockito, JaCoCo e Sonar sono già approvati).
- Un test per ogni test frame, con l'esito atteso preso dal caso d'uso: mai dal codice scritto dall'agente.
- Ogni run costa. Non rilanciate a vuoto una label: leggete prima l'errore.

## 5. Dove vedere i risultati
- **Run e riepilogo**: Actions → run → *Summary* (tabella "Metriche agente").
- **Copertura JaCoCo**: Actions → CI → job `build` → artifact `jacoco-report` → `index.html`.
- **Sonar**: sonarcloud.io → progetto.
- **Storico**: ramo `metrics-data` (`registro-consumi.csv`, `runs-index.csv`, `jacoco-history.csv`, `sonar-history.csv`).
- **Spesa reale**: OpenRouter → Activity (il costo nelle tabelle è una stima).

## 6. Se qualcosa non va
| Problema | Cosa fare |
|---|---|
| Label applicata e non succede nulla | controllate Actions; la label deve avere il nome esatto; i workflow partono solo da `main` |
| Errore sul modello | l'ID in `.claude/models.json` non esiste su OpenRouter: avvisate il responsabile |
| Il piano o l'implementazione è fuori tema | la sezione *Specifica* era vuota o troppo generica: correggetela e rilanciate |
| CI rossa | aprite il passo rosso nel log; se è un test, leggete il messaggio prima di toccare il codice |
| Dubbi su un risultato | scrivetelo nella issue o nella PR e coinvolgete il responsabile |

---

# Extra: portare configurazione e contenuti sulla repository principale
Fate questa operazione **una volta sola**, con il responsabile (serve essere owner dell'organizzazione per alcune impostazioni).

## A. Cosa copiare
Copiate dalla repo di collaudo a un nuovo ramo `chore/workflow-agentico` della principale:
- `.github/` (workflows, actions, ISSUE_TEMPLATE, CODEOWNERS)
- `.claude/` (`models.json` con gli ID modello verificati, `skills/`)
- `scripts/`
- `.graphifyignore`
- `docs/registri/`, `docs/decisions/0001-*`, `docs/GUIDA-STUDENTI.md`, `docs/guida-attivazione.md`
- `e2e/` solo se serve Cypress

## B. Cosa NON copiare e cosa unire a mano
- **Non sovrascrivete** `AGENTS.md` e `pom.xml` della principale: unite soltanto le parti nuove.
  - `AGENTS.md`: la sezione *Qualità e strumenti*.
  - `pom.xml`: proprietà e dipendenza Mockito, plugin JaCoCo, `pluginManagement` di Sonar. Tenete le versioni già approvate. Se il progetto usa Spring Boot, verificate che le versioni non confliggano con il BOM.
- Mantenete le specifiche reali in `docs/`: gli agenti leggono quelle.

## C. Impostazioni da rifare nella repo principale
Secrets e variables **non si copiano**:
1. **Secret** `OPENROUTER_API_KEY` (idealmente a livello di organizzazione, con limite di credito). Poi, se serve, `SONAR_TOKEN` e `AGENTMETER_API_KEY`.
2. **Variables**: `USE_SKILLS`, `USE_GRAPH`, `EXPERIMENT_VARIANT`, `TESTER_ISOLATION`, `MAX_BUDGET_USD`, `SONAR_PROJECT_KEY`, `SONAR_ORGANIZATION`.
3. **Label**: `task-agente`, `fase:piano`, `fase:implementazione`, `fase:test`, `fase:revisione` (se usata), `fase:ponytail`.
4. **CODEOWNERS**: sostituite `@OWNER_GITHUB` con gli utenti o team reali.
5. **Actions** (organizzazione): consentire le action di terze parti usate e la creazione di PR da parte delle Actions.
6. **Regole del ramo `main`**: PR obbligatoria, CI come controllo richiesto, approvazione umana, revisione dei code owner su `.github/`, `.claude/`, `AGENTS.md`.
7. **Sonar**: nuovo progetto per la repo principale e disattivazione dell'analisi automatica.
8. Verificate che il tipo di repo (privata o pubblica) sia coerente con i log: i workflow usano `show_full_output`, che stampa tutto.

## D. Messa in servizio
1. Aprite la PR del ramo, lasciate che la **CI** passi e fate approvare la PR.
2. Dopo il merge, aprite **una** issue di prova con un caso d'uso piccolo e percorrete il flusso del punto 3.
3. Controllate il ramo `metrics-data` (si crea da solo alla prima run) e la tabella "Metriche agente".
4. Solo allora comunicate al team che si può lavorare.

Importante: i workflow basati su label partono **dal ramo predefinito**, quindi non funzioneranno finché non sono in `main`.

## E. Tornare indietro
Per spegnere un singolo strumento basta eliminare la sua variabile o secret. Per tornare a prima, `git revert` del commit di merge.

# Registro dei prompt

Versione 1.0 · 26 novembre 2026 · fonte di verità: questo file (revisione tramite PR, CODEOWNERS).
Ogni prompt che governa un agente ha un ID. Gli ID `PRM-xx` sono quelli passati allo step «Metriche» dei workflow
(`prompt-id`), così ogni riga del registro dei consumi si lega al prompt che l'ha prodotta.
Il controllo `scripts/registri/verifica.py` (eseguito in CI) segnala ID usati nei workflow e assenti da qui, e percorsi inesistenti.

## 1. Prompt dei workflow

| ID | Ruolo | File | Trigger (chi lo avvia) | Modello (`.claude/models.json`) | Limiti | Tool consentiti |
|---|---|---|---|---|---|---|
| PRM-01 | Pianificatore | `.github/workflows/piano.yml` | label `fase:piano` (solo chi può etichettare) | `planner` | 20 turni · 20 min | Read, Glob, Grep, `gh issue view`, `gh issue comment`, `gh issue list`, `gh pr list` |
| PRM-02 | Implementatore | `.github/workflows/implementa.yml` | label `fase:implementazione` | `implementer` | 40 turni · 30 min · 1 sessione per issue | Read, Edit, Write, Glob, Grep, `mvn`, `git`, `gh issue view`, `gh issue comment`, `gh pr create` |
| PRM-03 | Tester | `.github/workflows/test.yml` | label `fase:test` su PR | `tester` | 30 turni · 30 min | Read, Write, Glob, Grep, `mvn`, `git add/commit/push`, `gh pr view/comment`, `gh issue view` |
| PRM-04 | Revisore finale | `.github/workflows/revisione.yml` | PR segnata pronta | `reviewer` | 20 turni · 15 min · output max 4096 token | Read, Glob, Grep, `gh pr diff/view/comment` |
| PRM-05 | Agente su richiesta | `.github/workflows/agente.yml` | commento con `@claude` di OWNER/MEMBER/COLLABORATOR | `general` | 20 turni · 20 min | default dell'azione (nessun elenco esplicito) |
| PRM-06 | Revisione senior (Ponytail, suggerimenti) | `.github/workflows/ponytail-review.yml` | label `fase:ponytail` su PR | `senior` (altrimenti `reviewer`) | 15 turni · 15 min | Read, Glob, Grep, `mcp__github_inline_comment__create_inline_comment`, `gh pr comment` |

Dettaglio (testo normativo = il blocco `prompt:` del workflow):

| ID | Input ricevuti | Output atteso | Cosa non deve vedere/fare | Stato |
|---|---|---|---|---|
| PRM-01 | `AGENTS.md`, issue, (Graphify + Repomix se `USE_GRAPH`) | un commento con il piano: requisiti, Repository Analysis & Reuse (`REUSE`/`EXTEND`/`REFACTOR`/`CREATE`), mappa file, Dependency & Conflict Analysis, rischi, verifiche | non modifica file, non implementa | Implementato, da collaudare |
| PRM-02 | piano approvato nell'issue, modelli, `AGENTS.md`, (contesto Repomix se `USE_GRAPH`) | verifica riuso pre-codifica, branch `ucNN-nome`, `mvn -q verify`, PR in bozza con `Closes #N` (oppure commento sull'issue con motivo del mancato avvio) | non fa push su `main`, non cambia CI, non duplica componenti | Implementato, da collaudare |
| PRM-03 | `.claude/agents/tester.md`, caso d'uso e test frame dell'issue collegata | un test per frame in src/test, commit e push; frame falliti in un commento | non legge i corpi dei metodi (**solo istruzione**, blocco tecnico con `TESTER_ISOLATION=strict`); non corregge il codice; con l'etichetta `test:procedi` (dev con permessi di scrittura) non si ferma su ambiguità e marca i test `@deroga` | Implementato, da collaudare |
| PRM-04 | `.claude/agents/revisore.md`, diff della PR, `docs/modelli/` | commento con le differenze rispetto ai modelli | sola lettura; non vede la conversazione dell'implementatore | Implementato, da collaudare |
| PRM-05 | il commento dell'utente è il prompt | risposta/azione richiesta | — | Implementato (invariato dalla guida) |
| PRM-06 | `.ponytail/` (diff, file modificati, vincoli: modelli e regole fisse); testo normativo in `env.PROMPT_SENIOR` | commenti in linea con `suggestion` (max 8, `[sicuro]`/`[da valutare]`) + riepilogo con «Valutato e lasciato com'è» | non vede piano né descrizione della PR; non scrive sul branch (`contents: read`); non propone di omettere classi del class diagram, test frame, validazioni, `@h4h-trace` | Implementato, **spento** (richiede approvazione PM della skill) |

Modifiche ai prompt introdotte in questa versione (tutte neutre finché le variabili di repository non sono impostate):
`prompt_prefix` (invocazione della skill di ruolo, `USE_SKILLS=true`) e `prompt_suffix` (istruzione sul grafo, `USE_GRAPH=true`, mai per il tester).
Con le variabili assenti il testo dei prompt è identico a quello della guida.

## 2. Istruzioni di sistema e file di ruolo

| ID | File | Usato da | Contenuto | Stato |
|---|---|---|---|---|
| SYS-01 | `AGENTS.md` (importato da `CLAUDE.md` con `@AGENTS.md`) | tutti i ruoli, a ogni run | contesto, stack, comandi, regole sempre/chiedi/mai, criteri di fine task, qualità e strumenti | Attivo. Letto a ogni run: va tenuto breve |
| SYS-02 | `.claude/agents/tester.md` | PRM-03 (letto come istruzione, non come subagent) | procedura del tester | Attivo |
| SYS-03 | `.claude/agents/revisore.md` | PRM-04 (idem) | procedura del revisore | Attivo |

## 3. Template di input

| ID | File | Scopo |
|---|---|---|
| TPL-01 | `.github/ISSUE_TEMPLATE/task-agente.yml` | caso d'uso, specifica (file da leggere), ambito, test frame |
| TPL-02 | `.github/pull_request_template.md` | caso d'uso, artefatti usati, agenti e modalità, tentativi falliti, modifiche ai modelli, dichiarazione |

## 4. Registro delle esecuzioni

Le esecuzioni reali non si trascrivono a mano: ogni run di un workflow agente produce l'artifact `metrics-<ruolo>-<run>` (JSON) e un riepilogo nel job.
`python3 scripts/metrics/aggregate.py <cartella artifact> --csv metrics/registro-consumi.csv` li riunisce in un CSV con `prompt_id`, modello, token, turni, durata, variante A/B/C e costo stimato.

**Al 26 novembre 2026 non risulta dal repository nessuna esecuzione registrata**: il registro è vuoto e nessun valore di consumo è stato misurato.

## 5. Storico

| Data | Modifica |
|---|---|
| 30 nov 2026 | PRM-06 riscritto: suggerimenti in linea, contesto isolato, skill vendorizzata. |
| 26 nov 2026 | Primo registro. Aggiunti `prompt_prefix`/`prompt_suffix`, step Metriche, `--disallowedTools WebFetch WebSearch`, PRM-06. |

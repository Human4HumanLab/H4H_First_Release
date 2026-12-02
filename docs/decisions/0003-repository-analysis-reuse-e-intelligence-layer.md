# Decisione 0003 — Repository Analysis & Reuse e Repository Intelligence Layer (Graphify + Repomix)

Stato: approvata per il repository di test H4H v2.0.

## Obiettivo

Prevenire la duplicazione architetturale (creazione di servizi, DTO, repository, utility o configurazioni già esistenti) e migliorare la gestione delle dipendenze e dei conflitti concorrenti tra issue/PR, integrando **Graphify** (mappa strutturale e tracciabilità) e **Repomix** (pacchetto contesto compresso per gli LLM) nel flusso agentico H4H.

## Ruolo degli strumenti

- **Graphify (`graphify extract . --code-only`, `GRAPHIFY_BACKEND=none`)**: costruisce la mappa strutturale del repository e i collegamenti `@h4h-trace` senza chiamate LLM. Fornisce al Planner la vista dei componenti esistenti e al Revisore il diff strutturale baseline vs candidato.
- **Repomix (`npx repomix --compress`)**: genera un pacchetto di contesto mirato e compresso tramite Tree-sitter sui file rilevanti del branch corrente, evitando di rileggere l'intero repository a ogni turno.
- **Git / GitHub CLI (`gh issue list`, `gh pr list`)**: verifica le modifiche effettive sul branch e individua sovrapposizioni con altre issue/PR aperte.

## Flusso operativo

1. **Planner (`piano.yml` / `h4h-piano`)**:
   - Esegue obbligatoriamente la **Repository Analysis & Reuse** su classi/servizi, interfacce, DTO/modelli, repository, utility, configurazioni e test.
   - Classifica ogni componente coinvolto in **`REUSE`**, **`EXTEND`**, **`REFACTOR`** o **`CREATE`** con motivazione esplicita.
   - Dichiara la mappa operativa dei file (`read`, `modify`, `create`) e verifica eventuali conflitti con issue/PR concorrenti (`SERIALIZE` vs parallelo).
2. **Implementer (`implementa.yml` / `h4h-implementazione`)**:
   - Prima di scrivere codice o creare nuovi file, riconferma la classificazione di riuso sul branch corrente (usando anche il contesto compresso Repomix) per garantire che non siano emerse componenti equivalenti nel frattempo.
   - Riporta l'esito della verifica nella sezione *Repository Analysis & Reuse* del template PR.
3. **Tester (`test.yml` / `h4h-test`)**:
   - Resta rigorosamente escluso da Graphify e Repomix per preservare la separazione dei contesti rispetto alla specifica.
4. **Revisore (`revisione.yml` / `h4h-revisione`)**:
   - Verifica oltre alla conformità ai modelli (`CD`, `SD`, `UC`, `REQ`) e al report `TRACEABILITY_DIFF.md` anche l'assenza di duplicazioni architetturali non giustificate.

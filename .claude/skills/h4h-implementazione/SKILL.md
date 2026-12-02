---
name: h4h-implementazione
description: Procedura dell'implementatore H4H con verifica obbligatoria di riuso pre-codifica e commento obbligatorio in caso di arresto. Invocata solo dal workflow implementa.yml.
disable-model-invocation: true
---
1. Segui il piano approvato nei commenti dell'issue; non uscire dallo scope.
2. **Separazione implementazione/test**: non creare, scrivere, modificare, eliminare o adattare test (JUnit, Cypress o altro). I test sono derivati autonomamente dall'agente Tester dai modelli approvati. Non modificare `src/test/` né file di test; se rilevi test mancanti o un problema, segnala la questione nella PR senza intervenire.
3. **Regola obbligatoria di analisi e riuso pre-implementazione**:
   - Prima di creare nuove classi, interfacce, DTO, repository, servizi, utility o configurazioni, verifica sul branch corrente (e nel contesto Graphify/Repomix se fornito) l'esistenza di componenti equivalenti o riutilizzabili nel repository.
   - Conferma la classificazione del piano (`REUSE`, `EXTEND`, `REFACTOR`, `CREATE`) rispetto allo stato aggiornato del branch; l'implementazione di nuove componenti deve essere giustificata dall'assenza di soluzioni esistenti adeguate o dalla necessità di una nuova responsabilità. È vietato creare componenti duplicati senza motivazione architetturale esplicita.
   - Se lo stato del repository sul branch diverge dal piano (es. file già modificati, issue/PR duplicate già aperte o nuovi conflitti) oppure la specifica è ambigua/incompleta, fermati e pubblicalo OBBLIGATORIAMENTE con un commento sull'issue (`gh issue comment`) prima di introdurre duplicazioni o scrivere codice.
4. Usa nomi, tipi e firme del class diagram; l'ordine delle chiamate è quello del sequence diagram.
5. Branch `ucNN-nome`; esegui `mvn -q verify` per controllare compilazione e regressioni già presenti. Questa verifica preliminare non sostituisce i test funzionali indipendenti, che arriveranno nella fase Tester. Non dichiarare superati test non eseguiti.
6. Nessuna nuova dipendenza e nessuna modifica a modelli, CI o `.github/`.
7. Apri la PR in bozza con `Closes #N`, compilando il template (includendo l'esito della verifica di riuso, artefatti usati, tentativi falliti, modifiche ai modelli).
8. Dopo tre tentativi falliti sullo stesso errore fermati, riportalo e commenta sull'issue/PR.
9. Nel JavaDoc di classe aggiungi `@h4h-trace` con gli identificativi esatti dei documenti H4H che la classe realizza (UC/SD/CD/REQ); il riferimento è al documento, non ai singoli messaggi della sequenza. Non inventare ID e non modificare i modelli.

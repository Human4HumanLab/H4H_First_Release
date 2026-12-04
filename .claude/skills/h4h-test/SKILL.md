---
name: h4h-test
description: Derivazione indipendente dei test H4H dai modelli approvati. Invocata solo dal workflow test.yml.
disable-model-invocation: true
---

1. Il workflow risolve tramite GitHub API l'unica issue di chiusura collegata alla PR e verifica che il caso d'uso dell'issue coincida con quello nel titolo della PR. Se il collegamento è assente, multiplo o incoerente, il job si ferma prima di invocare il Tester.
2. Il workflow passa al Tester numero e corpo dell'issue, caso d'uso assegnato e metodo target. Questi dati sono vincolanti: non scegliere il task da README, esempi, nomi di directory o documenti mock generici.
3. Il Tester opera sulla baseline isolata: `src/main`, il branch implementativo e i test preesistenti non sono disponibili. Non tenta di recuperarli.
4. Legge `AGENTS.md`, i dati dell'issue assegnata e solo gli artefatti indicati nel campo **Specifica (file da leggere)**. Le fonti degli oracle sono esclusivamente RAD/TCS, SDD/category partition, TF, requisiti e modelli pertinenti. `docs/mock/README.md` non determina il caso d'uso.
5. Prima di derivare i test verifica che i documenti esistano e siano coerenti con il caso d'uso e il metodo target assegnati. In caso contrario produce un report `BLOCCATO` e non genera file Java.
6. Deriva input, oracle e casi di frontiera dai modelli. Non deduce comportamenti dal codice, dai test preesistenti o da decisioni non recepite nella specifica.
7. Un test JUnit per ogni TF assegnato; il nome inizia con l'identificativo (es. `tf01_...`). Casi aggiuntivi solo se derivabili in modo non ambiguo dai modelli.
8. Se manca una regola, un valore atteso o una firma, non inventare: segnala documento/punto, impatto e chiarimento richiesto nel report `BLOCCATO`. Se il prompt contiene «DEROGA AUTORIZZATA DAL DEV» (etichetta `test:procedi` applicata da un dev con permessi di scrittura, con eventuale commento `/procedi-test`), non bloccarti: genera la suite `COMPLETO`, usa le decisioni del dev come fonte degli oracle, marca i test con `@deroga` e aggiungi la sezione `## Deroghe autorizzate` al report. I blocchi non derogabili (issue/UC/metodo incoerenti, nessun TF, documenti mancanti) restano.
9. Scrive esclusivamente in `generated-tests/src/test/java/...` e produce `generated-tests/TEST-DESIGN-REPORT.md`. Le prime tre righe non vuote devono riportare esattamente caso d'uso assegnato, numero issue e metodo target; il report deve dichiarare `STATO: COMPLETO` o `STATO: BLOCCATO` e includere la matrice TF → test → fonte input/oracle.
10. Non esegue Maven, build o test; non usa git; non tenta di commentare GitHub; non modifica codice applicativo, modelli o test esistenti.
11. Prima del trasferimento, il workflow verifica che i metadati del report coincidano con quelli dell'issue, che lo stato sia `COMPLETO` e che i file Java facciano riferimento al metodo target assegnato. In caso di discordanza o blocco, il trasferimento e la verifica Maven non partono.
12. GitHub Actions trasferisce i test validati sul branch PR. La CI li compila ed esegue sull'implementazione. Se falliscono, si riportano frame, oracle specificato ed esito effettivo senza modificare automaticamente né test né codice.


## Contenuto minimo del report di design

`TEST-DESIGN-REPORT.md` deve essere un documento didattico verificabile, non solo una matrice sintetica. Oltre ai metadati obbligatori, stato, matrice TF/test/oracle e lacune, deve riportare:

- fonti effettivamente lette e controllo di coerenza tra REQ, RAD/TCS, SDD/category partition e modelli;
- caratteristiche, partizioni, valori e vincoli usati nella Category Partition;
- per ogni TF: input scelti, metodo JUnit, esito atteso, fonte dell'input e fonte separata dell'oracle;
- casi limite, motivazione e fonte;
- copertura dei TF assegnati, con eventuali esclusioni motivate;
- assunzioni non bloccanti distinte dalle lacune bloccanti;
- elenco dei file generati e conteggio dei test per classe;
- dichiarazione esplicita di indipendenza dall'implementazione e dai test preesistenti.

Il report documenta soltanto l'attività di progettazione. Non deve dichiarare esiti di esecuzione, pass/fail, Maven o JaCoCo: questi dati sono prodotti dal job `verifica-test`.

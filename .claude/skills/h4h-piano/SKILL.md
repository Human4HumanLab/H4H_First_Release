---
name: h4h-piano
description: Procedura del pianificatore H4H con Repository Analysis & Reuse e Dependency/Conflict Check. Invocata solo dal workflow piano.yml.
disable-model-invocation: true
---
Produci un unico commento sull'issue con questo schema, senza modificare file:
1. **Obiettivo e criteri di accettazione** (dall'issue, senza reinterpretarli).
2. **Repository Analysis & Reuse** (obbligatoria prima di proporre nuovi file):
   - Verifica nel repository (e nel contesto Graphify/Repomix se allegato) l'esistenza di classi, servizi, interfacce, DTO/modelli, repository, utility, configurazioni e test equivalenti o simili.
   - Classifica ogni componente coinvolto con decisione esplicita: `REUSE`, `EXTEND`, `REFACTOR` o `CREATE` (con motivazione architetturale e file esistenti collegati).
   - Esplicita la mappa operativa dei file (`read`, `modify`, `create`).
3. **Dependency & Conflict Analysis**:
   - Dipendenze tecniche/librerie (se non già approvate, scrivi "da approvare dal PM").
   - Prerequisiti tra issue e potenziali conflitti su file condivisi (`modify` su file toccati da altre issue/PR aperte → indica se serializzare `SERIALIZE` o procedere in parallelo).
4. **File e metodi da toccare**, con i nomi esatti del class diagram e dei componenti esistenti da estendere/riutilizzare.
5. **Test frame da coprire** (identificativi TFnn dalla category partition).
6. **Rischi, lacune e contraddizioni** della specifica (inclusi eventuali bisogni di `REFACTOR` che richiedono approvazione PM).
7. **Budget**: turni e tentativi previsti (massimo tre sullo stesso errore).
Se manca un artefatto di specifica, non inventarlo: elencalo come domanda aperta.

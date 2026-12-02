# Decisione 0002 — Tracciabilità documentale modello-codice

Stato: approvata per il repository di test H4H v2.0.

## Obiettivo

Rendere verificabile il collegamento tra documenti di modello H4H e classi Java implementate, senza usare Graphify come supporto alla generazione del codice e senza introdurre chiamate LLM aggiuntive.

## Sequenza

- Planner: usa i documenti indicati nell'issue e pubblica il piano; nessuna costruzione o query Graphify.
- Implementer: segue il piano approvato e i modelli indicati nella sezione Specifica dell'issue. Nel JavaDoc della classe implementata inserisce `@h4h-trace` con gli ID documentali effettivamente applicabili.
- Revisore: dopo che la PR è pronta, costruisce il grafo del codice candidato e ricostruisce il grafo della baseline `main`. Un programma Python aggiunge nodi modello e collegamenti documentali e confronta deterministicamente sia la struttura Graphify sia gli elementi di tracciabilità H4H.
- Merge umano: dopo il merge, un workflow aggiorna `graphify-out/graph.html` su `main`.
- Tester: escluso dal grafo.

## Convenzione JavaDoc

```java
/**
 * @h4h-trace UC-01 SD-01 CD-01
 */
public class ReservationPolicy { ... }
```

Gli ID sono quelli già presenti nei documenti. Il collegamento è al documento (UC, SD, CD, REQ), non a ogni singolo messaggio o evento del sequence diagram. La risoluzione usa l’area documentale prevista per il prefisso: UC in `docs/rad/`, REQ in `docs/requirements/`, SD in `docs/modelli/` o `docs/sdd/`, CD in `docs/modelli/`. Gli ID mancanti o ambigui sono segnalati, non associati arbitrariamente. I file `*-category-partition.md` sono esclusi dai target del codice.

## Dati e costi

- Graphify viene eseguito in modalità code-only (`graphify extract . --code-only`) con backend `none`.
- L'overlay di nodi/archi e il confronto baseline-candidato sono deterministici e locali.
- `graph.json` è temporaneo e non viene committato.
- `graphify-out/graph.html` è la rappresentazione visuale persistente in `main`.
- Il Revisore riceve un report sintetico, non i grafi JSON completi.
- Non vengono imposte query Graphify e non è configurato un server MCP Graphify.

## Limiti

La presenza di un arco `traces_to` attesta solo che il codice dichiara un riferimento a un documento. Non prova che il codice rispetti davvero il modello. La verifica di nomi, firme, flussi, vincoli e dipendenze resta nella revisione umana. I documenti senza identificativi espliciti non vengono collegati automaticamente. Non si inventano ID `CD-…` o `SD-…` per documenti che non li dichiarano. L’aggiornamento automatico dell’HTML in `main` richiede che le regole del branch consentano il push del `GITHUB_TOKEN`; in caso contrario il file va aggiornato e committato da un umano.

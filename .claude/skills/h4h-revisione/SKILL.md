---
name: h4h-revisione
description: Procedura del revisore finale H4H. Invocata solo dal workflow revisione.yml.
disable-model-invocation: true
---
Sola lettura. Confronta la diff con i modelli e con l'architettura esistente del repository, non con la conversazione dell'implementatore:
- class diagram: nomi, tipi, firme; sequence diagram: chi chiama chi e in che ordine; component diagram: dipendenze ammesse.
- verifiche di riuso e non-duplicazione: controlla che non siano stati introdotti servizi, DTO, utility o repository duplicati rispetto a componenti già esistenti nel grafo/repository.
Per ogni differenza scrivi: file, riga, cosa dice il modello (o il componente esistente), cosa fa il codice. Nessun giudizio di stile.
Segnala come allarmi: duplicazioni architetturali non giustificate, test modificati per farli passare, `@Disabled`, dipendenze non previste, file fuori scope, stessa correzione ripetuta.
Se non ci sono differenze, scrivilo. Pubblica un solo commento sulla PR.
Se il workflow fornisce `TRACEABILITY_DIFF.md`, usalo per controllare i collegamenti dichiarati, gli ID non risolti e l'impatto strutturale; verifica comunque direttamente codice e modelli. Un arco presente non prova la conformità.

# Category partition e test frame — UC-BEN-01

Fonte degli esiti attesi: `UC-BEN-01` (inclusi scenari `SC-BEN-01.1`–`SC-BEN-01.4`), `REQ-F-BEN-01`, `REQ-NF-USA-03` (non il codice implementato; eventuale tracciabilità verso `REQ-F-BEN-02` come dipendenza a valle)[cite: 1, 3].
Test a livello unit sulla classe Control `GestoreUtilizzo` (package *Benessere digitale*). Mockito per i collaboratori.

## Unità sotto test
- Classe: `GestoreUtilizzo` *(Control del package Benessere digitale; nota: nel sequence diagram `SD_BEN_01` compare `LimiteGiornalieroController`, mentre component e strategy diagram usano `GestoreUtilizzo`)*[cite: 1].
- Modello di dominio coinvolto: `Utente`, `ImpostazioniUtente` (attributo `limiteGiornaliero`), `UtilizzoGiornaliero` (attributi `tempoDiUtilizzo`, `data`).
- Metodi e tipi di errore: firme esatte dei metodi, tipi di ritorno e rappresentazione dell'errore non presenti nei diagrammi forniti e non richiesti in questa specifica; il test si basa sulle regole di comportamento, sullo stato risultante e sulle interazioni con i mock definiti qui[cite: 1].

## Collaboratori simulati
- `UtenteRepository` *(gestisce l'aggregato `Utente`, `ImpostazioniUtente` e `UtilizzoGiornaliero`)*:
  - lettura dello stato iniziale di `limiteGiornaliero` per `utente_test@h4h.it`: configurato per restituire `null` oppure `60`[cite: 1, 3];
  - scrittura / aggiornamento / rimozione di `limiteGiornaliero`: configurato per completare senza errori quando la persistenza è attiva oppure per lanciare un'eccezione/errore quando viene simulato il fallimento su storage[cite: 1, 3].
- `GestoreSessione` *(dipendenza `..>` di `GestoreUtilizzo` nel Singleton pattern)*: simulato con Mockito per restituire l'utente di test `utente_test@h4h.it` senza dipendere da `Accesso` o sessione reale[cite: 1, 3].
- `ServizioNotifiche` *(dipendenza `..>` di `GestoreUtilizzo` nello Strategy pattern)*: simulato con Mockito; non deve essere invocato per la sola impostazione, modifica, rimozione o annullamento del limite[cite: 1].

## Regole di validazione
- Intervallo valido della durata: da `5` minuti (`5`) a `20` ore (`1200` minuti) inclusi, a passi di `5` minuti (`UC-BEN-01`, `REQ-F-BEN-01`)[cite: 1, 3].
- Valori ai limiti ammessi: `5` (limite inferiore) e `1200` (limite superiore = 20 ore)[cite: 1, 3].
- Valori non validi (`C3.4`): valori minori di `5` (es. `0`, valori negativi), maggiori di `1200` (es. `1500`) oppure non multipli di `5` (es. `7`)[cite: 1, 3].
- Rimozione e annullamento: la rimozione (`C2.2`) imposta `limiteGiornaliero` a `null`; l'annullamento (`C2.3`) scarta la modifica, non invoca la scrittura su `UtenteRepository` e mantiene il valore precedente (`REQ-NF-USA-03`)[cite: 1, 3].
- Integrità in caso di errore (`C4.2`): se `UtenteRepository` solleva errore durante la scrittura o la rimozione, lo stato precedente non viene sovrascritto e la modifica non viene confermata[cite: 1, 3].

## Dati di riferimento
- Utente di test: `utente_test@h4h.it`[cite: 1, 3]
- Stato iniziale limite: nessun limite attivo (`null`)[cite: 1, 3]
- Azione: impostazione / modifica con conferma[cite: 1, 3]
- Durata: `45` minuti[cite: 1, 3]
- Stato persistenza: operativa (nessun errore da `UtenteRepository`)[cite: 1, 3]

## Esiti ricorrenti
- **ES-OK-IMPOSTA(<N>)**: nessuna eccezione; `UtenteRepository` viene invocato per salvare/aggiornare `limiteGiornaliero` a `<N>` minuti, lo stato/valore risultante ha `limiteGiornaliero == <N>` e `ServizioNotifiche` non viene invocato[cite: 1, 3].
- **ES-OK-RIMUOVI**: nessuna eccezione; `UtenteRepository` viene invocato per rimuovere/azzerare `limiteGiornaliero`, lo stato/valore risultante ha `limiteGiornaliero == null` e `ServizioNotifiche` non viene invocato[cite: 1, 3].
- **ES-OK-ANNULLA(<PRE>)**: nessuna eccezione; il metodo di scrittura/aggiornamento/rimozione su `UtenteRepository` non viene invocato, `ServizioNotifiche` non viene invocato e il valore resta `<PRE>` (`null` o `60`)[cite: 1, 3].
- **ES-ERR-PERSISTENZA(<PRE>)**: `UtenteRepository` lancia un errore/eccezione durante l'operazione; la condizione di errore viene propagata/restituita, l'aggiornamento non viene confermato, `ServizioNotifiche` non viene invocato e il valore resta `<PRE>` (`null` o `60`)[cite: 1, 3].
- **ES-ERR-VALIDAZIONE(<PRE>)**: viene rilevata la violazione del dominio di durata (`< 5`, `> 1200` o non multiplo di `5`); la condizione di errore di validazione viene sollevata/restituita, il metodo di scrittura su `UtenteRepository` non viene invocato, `ServizioNotifiche` non viene invocato e il valore resta `<PRE>` (`null` o `60`)[cite: 1, 3].

## Category partition
| Parametro / Ambiente | Categoria | Scelta | Codice | Vincolo |
|---|---|---|---|---|
| Stato iniziale limite utente | Presenza limite già configurato | Nessun limite attivo (default, `null`) | `C1.1` | |
| | | Limite preesistente attivo (`60` min) | `C1.2` | |
| Azione utente | Operazione richiesta sul controllo | Selezione durata e conferma (impostazione / modifica) | `C2.1` | |
| | | Selezione rimozione del limite e conferma | `C2.2` | `[property Rimozione]` |
| | | Annullamento esplicito o chiusura senza conferma | `C2.3` | `[single]` |
| Durata selezionata | Validità e valore in `[5, 1200]` a passi di `5` min | Valore valido interno e multiplo di `5` (`45` min) | `C3.1` | |
| | | Valore valido al limite inferiore (`5` min) | `C3.2` | |
| | | Valore valido al limite superiore (`20` ore = `1200` min) | `C3.3` | |
| | | Valore non valido (`< 5`, `> 1200` o non multiplo di `5`) | `C3.4` | `[error]` |
| | | Non applicabile (azione di rimozione o annullamento) | `C3.5` | `[if Rimozione]` |
| Stato persistenza | Disponibilità `UtenteRepository` | Operativo (nessun errore) | `C4.1` | |
| | | Errore in scrittura/rimozione su `UtenteRepository` | `C4.2` | `[error]`[cite: 1, 3]

## Test frame
| Frame | Scelte | Utente | Limite iniziale | Azione | Durata | Persistenza (mock) | Esito atteso |
|---|---|---|---|---|---|---|---|
| `TF-BEN-01-01` | `C1.1 C2.1 C3.1 C4.1` | `utente_test@h4h.it` | `null` | Imposta/conferma | `45` | Operativa | `ES-OK-IMPOSTA(45)` |
| `TF-BEN-01-02` | `C1.1 C2.1 C3.2 C4.1` | `utente_test@h4h.it` | `null` | Imposta/conferma | `5` | Operativa | `ES-OK-IMPOSTA(5)` |
| `TF-BEN-01-03` | `C1.2 C2.1 C3.3 C4.1` | `utente_test@h4h.it` | `60` | Modifica/conferma | `1200` | Operativa | `ES-OK-IMPOSTA(1200)` |
| `TF-BEN-01-04` | `C1.2 C2.2 C3.5 C4.1` | `utente_test@h4h.it` | `60` | Rimuovi/conferma | `null` (`C3.5`) | Operativa | `ES-OK-RIMUOVI` (`limiteGiornaliero == null`) |
| `TF-BEN-01-05` | `C1.2 C2.3 C3.5 C4.1` | `utente_test@h4h.it` | `60` | Annulla senza conferma | `null` (`C3.5`) | Operativa | `ES-OK-ANNULLA(60)` |
| `TF-BEN-01-06` | `C1.1 C2.1 C3.1 C4.2` | `utente_test@h4h.it` | `null` | Imposta/conferma | `45` | Errore in scrittura | `ES-ERR-PERSISTENZA(null)` |
| `TF-BEN-01-07` | `C1.1 C2.1 C3.4 C4.1` | `utente_test@h4h.it` | `null` | Imposta/conferma | `7` | Operativa | `ES-ERR-VALIDAZIONE(null)`[cite: 1, 3]

## Fuori ambito (non coperto da questi test)
Interfaccia grafica (`Impostazioni` / `FormLimiteGiornaliero`), messaggi a video, evidenziazione campi o pulsanti, gestione della sessione/autenticazione (`Accesso`), rete/HTTPS, log applicativi, database reale, invio effettivo di notifiche (`ServizioNotifiche` / `NotificaWebApp` / `NotificaWebPush`) e verifica di avviso al superamento soglia (`REQ-F-BEN-02`). Restano verifiche di integrazione, E2E o manuali[cite: 1].
# Category partition e test frame — UC-REL-01

Fonte degli esiti attesi: `UC-REL-01` (inclusi scenari `SC-REL-01.1`, `SC-REL-01.2` e flussi di errore `5a`, `5b`), `REQ-F-REL-01` (`docs/rad/REQ-REL-01(2).md`), `REQ-F-REL-04` (`docs/rad/REQ-REL-01(1).md`) — non il codice implementato; tracciabilità a valle sul feed verso `REQ-F-REL-03` (`docs/rad/REQ-REL-01(3).md`) e `REQ-NF-FUN-01` (`docs/rad/REQ-REL-01(4).md`).
Test a livello unit sulla classe Control `GestoreRelazioni` (package *Relazioni*). Mockito per i collaboratori.

## Unità sotto test
- Classe: `GestoreRelazioni` *(Control del package Relazioni; nota: nel BCE di `UC-REL-01` nel RAD compare `GestioneRelazioniController`, mentre il component diagram dell'SDD usa `GestoreRelazioni`)*.
- Modello di dominio coinvolto: `Utente` (attributi `idUtente`, `nickname`, `nome`, `cognome`, `bio`), `RelazioneUtente` (attributo `tipo : TipoRelazione`, associazioni orientate `origine` e `destinazione` verso `Utente`), enum `TipoRelazione` (`SEGUITO`, `BLOCCATO`).
- Metodi e tipi di errore: firme esatte dei metodi, tipi di ritorno e rappresentazione dell'errore non presenti nei diagrammi forniti e non richiesti in questa specifica; il test si basa sulle regole di comportamento, sullo stato risultante e sulle interazioni con i mock definiti qui.

## Collaboratori simulati
- `UtenteRepository` *(gestisce l'aggregato `Utente`, `ImpostazioniUtente` e `UtilizzoGiornaliero`)*:
  - verifica dell'esistenza dell'account target: configurato per restituire esistente per `marcorus4`, `cbianchi12` e `lverdi99`, e non esistente per `utente_inesistente`.
- `RelazioneRepository` *(gestisce `RelazioneUtente`)*:
  - verifica della presenza di un blocco dal target verso il richiedente (`tipo = BLOCCATO`, `origine = target`, `destinazione = richiedente`): configurato per restituire presente per `lverdi99 -> marcorus4` (`TF-REL-01-04`), assente negli altri frame;
  - verifica della presenza di una relazione di seguito già attiva (`tipo = SEGUITO`, `origine = richiedente`, `destinazione = target`): configurato per restituire presente per `marcorus4 -> cbianchi12` (`TF-REL-01-02`), assente negli altri frame;
  - salvataggio della nuova `RelazioneUtente` (`tipo = SEGUITO`): configurato per completare senza errori.
- `GestoreSessione` *(Singleton, come in `UC-BEN-01`)*: simulato con Mockito per restituire l'utente autenticato di test `marcorus4` senza dipendere da `Accesso` o da una sessione reale.

## Regole di validazione
- Relazione orientata e non reciproca (`Glossario` RAD, `REQ-F-REL-01`): seguire un utente crea la sola relazione orientata `origine -> destinazione` con `tipo = TipoRelazione.SEGUITO`; non viene creata alcuna relazione inversa.
- Esistenza del target (`ES1` / `ES2`, flusso di errore `5a` di `UC-REL-01`): il target deve esistere al momento dell'operazione; se non esiste (`ES1`), l'operazione viene rifiutata e nessuna relazione viene salvata su `RelazioneRepository`.
- Assenza di blocco da parte del target (`BL1` / `BL2`, flusso di errore `5b` di `UC-REL-01`, `REQ-F-REL-04`): se esiste una relazione `RelazioneUtente` con `tipo = BLOCCATO` da `target -> richiedente` (`BL1`), l'operazione viene rifiutata, nessuna nuova relazione viene salvata e la relazione di blocco preesistente resta invariata.
- Relazione di seguito già esistente (`RE1` / `RE2`, TCS `TF-REL-01-02`): se esiste già una relazione `SEGUITO` da `richiedente -> target` (`RE1`), l'operazione segnala errore e non crea relazioni duplicate su `RelazioneRepository`.
- Ordine delle letture: il RAD non impone un ordine vincolante tra le chiamate di lettura sui repository; i test di errore verificano quindi che non venga eseguita alcuna scrittura/salvataggio su `RelazioneRepository` (e, in `TF-REL-01-04`, nessuna rimozione o modifica del blocco esistente).

## Dati di riferimento
- Utente richiedente (utente A, da `GestoreSessione`): `marcorus4`
- Utente target (utente B): `cbianchi12`
- Stato target su `UtenteRepository`: esistente (`ES2`)
- Stato blocco su `RelazioneRepository`: non bloccato da target (`BL2`)
- Stato relazione `SEGUITO` su `RelazioneRepository`: non seguito (`RE2`)

## Esiti ricorrenti
- **ES-OK-SEGUI**: nessuna eccezione; `RelazioneRepository` viene invocato una volta per salvare la nuova `RelazioneUtente` con `origine = marcorus4`, `destinazione = cbianchi12` e `tipo = TipoRelazione.SEGUITO`; non viene creata alcuna relazione inversa.
- **ES-ERR-GIA-SEGUITO**: viene rilevata la relazione `SEGUITO` già esistente tra `marcorus4` e `cbianchi12`; la condizione di errore viene sollevata/restituita e nessun metodo di salvataggio su `RelazioneRepository` viene invocato (nessuna relazione duplicata).
- **ES-ERR-TARGET-INESISTENTE**: viene rilevato che l'account target `utente_inesistente` non esiste; la condizione di errore viene sollevata/restituita e nessun metodo di salvataggio su `RelazioneRepository` viene invocato.
- **ES-ERR-BLOCCATO**: viene rilevato che `lverdi99` ha bloccato `marcorus4` (`tipo = BLOCCATO`); la condizione di errore viene sollevata/restituita, nessun metodo di salvataggio su `RelazioneRepository` viene invocato e la relazione di blocco `lverdi99 -> marcorus4` non viene rimossa né modificata.

## Category partition
| Parametro / Ambiente | Categoria | Scelta | Codice | Vincolo |
|---|---|---|---|---|
| Target (`UtenteRepository`) | Esistenza | Account non esistente | `ES1` | `[error]` |
| | | Account esistente | `ES2` | `[property TARGET_ESISTE]` |
| Target (`RelazioneRepository`) | Target bloccato | Utente bloccato da Target (`BLOCCATO` presente) | `BL1` | `[if TARGET_ESISTE] [error]` |
| | | Utente non bloccato da Target (`BLOCCATO` assente) | `BL2` | `[if TARGET_ESISTE] [property NON_BLOCCATO]` |
| Relazione utenti (`RelazioneRepository`) | Stato attuale | Già seguito (`SEGUITO` presente) | `RE1` | `[if NON_BLOCCATO] [error]` |
| | | Non seguito (`SEGUITO` assente) | `RE2` | `[if NON_BLOCCATO]` |

## Test frame
| Frame | Scelte | Utente A (sessione) | Target | Esistenza target (mock) | Blocco target→A (mock) | Relazione A→target (mock) | Esito atteso |
|---|---|---|---|---|---|---|---|
| `TF-REL-01-01` | `ES2 BL2 RE2` | `marcorus4` | `cbianchi12` | Esistente | Assente | Non seguito | `ES-OK-SEGUI` |
| `TF-REL-01-02` | `ES2 BL2 RE1` | `marcorus4` | `cbianchi12` | Esistente | Assente | Già seguito (`SEGUITO`) | `ES-ERR-GIA-SEGUITO` |
| `TF-REL-01-03` | `ES1` | `marcorus4` | `utente_inesistente` | Non esistente | Assente | Non seguito | `ES-ERR-TARGET-INESISTENTE` |
| `TF-REL-01-04` | `ES2 BL1` | `marcorus4` | `lverdi99` | Esistente | Presente (`BLOCCATO`) | Non seguito | `ES-ERR-BLOCCATO` |

## Fuori ambito (non coperto da questi test)
Interfaccia grafica (`Home`, `SchedaProfilo`, `ListaUtenti`, `BarraDiRicerca`, `SchedaProfiloUtente`), ricerca utenti in tempo reale ed esclusione visiva degli account bloccanti nei risultati (`RicercaController`, flussi `1a`, `1b`, `3b`), navigazione alla scheda profilo, cambio etichetta del pulsante «Segui» / «Segui già», messaggi e notifiche a schermo, aggiornamento e filtraggio del feed principale (`REQ-F-REL-03`, `REQ-NF-FUN-01`), gestione reale della sessione/autenticazione (`Accesso`), rete/HTTPS, esecuzione su browser e database reale. Restano verifiche di integrazione, E2E o manuali.

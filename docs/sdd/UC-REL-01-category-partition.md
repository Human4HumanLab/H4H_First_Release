# Category partition e test frame — UC-REL-01

Fonte degli esiti attesi: `UC-REL-01` (inclusi scenari `SC-REL-01.1`, `SC-REL-01.2` e flussi di errore `1a`, `1b`, `3b`, `5a`, `5b`), `REQ-F-REL-01` (`docs/requirements/REQ-REL-01(2).md`), `REQ-F-REL-04` (`docs/requirements/REQ-REL-01(1).md`), `REQ-F-REL-05` (`docs/requirements/REQ-REL-01(5).md`), `REQ-F-REL-03` (`docs/requirements/REQ-REL-01(3).md`) e `REQ-NF-FUN-01` (`docs/requirements/REQ-REL-01(4).md`) — non il codice implementato.
Test a livello unit sulla classe Control `GestoreRelazioni` (package *Relazioni*) e, per il filtraggio del feed Home (`TF-REL-01-12`, `TF-REL-01-13`), sulla classe Control `GestoreContenuti` (package *Contenuti*). Mockito per i collaboratori.

## Unità sotto test
- Classi: `GestoreRelazioni` *(Control del package Relazioni; nota: nel BCE di `UC-REL-01` nel RAD compare `GestioneRelazioniController`, mentre il component diagram dell'SDD usa `GestoreRelazioni`)* e `GestoreContenuti` *(Control del package Contenuti, per `feedSeguiti`)*.
- Modello di dominio coinvolto: `Utente` (attributi `idUtente`, `nickname`, `nome`, `cognome`, `bio`), `RelazioneUtente` (attributo `tipo : TipoRelazione`, associazioni orientate `origine` e `destinazione` verso `Utente`), enum `TipoRelazione` (`SEGUITO`, `BLOCCATO`), `Post` (attributi `idPost`, `testo`, `dataPubblicazione`).
- Metodi e tipi di errore:
  - `GestoreRelazioni`: `RelazioneUtente segui(Long idRichiedente, Long idTarget)`, `boolean staSeguendo(Long idRichiedente, Long idTarget)`, `boolean isBloccatoDa(Long idRichiedente, Long idTarget)`, `List<Utente> cercaUtenti(Long idRichiedente, String query)`, `List<Utente> getUtentiSeguiti(Long idRichiedente)`.
  - `GestoreContenuti`: `List<Post> feedSeguiti(List<Utente> seguiti)`.
  - Errori di `segui`: eccezione `RelazioneException` con enum `MotivoRelazione` (`TARGET_INESISTENTE`, `UTENTE_BLOCCATO`, `GIA_SEGUITO`).

## Collaboratori simulati
- `UtenteRepository` *(gestisce l'aggregato `Utente`, `ImpostazioniUtente` e `UtilizzoGiornaliero`)*:
  - `findById(Long)`: configurato per restituire presente per `1L` (`marcorus4`), `2L` (`cbianchi12`) e `3L` (`lverdi99`), e assente (`Optional.empty()`) per `999L` (`utente_inesistente`);
  - `findByNicknameContainingIgnoreCase(String)`: configurato per restituire `[2L]` (`cbianchi12`) per `"cbianchi"`, `[]` per `"utente_inesistente"` e `[3L]` (`lverdi99`) per `"lverdi99"`.
- `RelazioneRepository` *(gestisce `RelazioneUtente`)*:
  - verifica della presenza di un blocco dal target verso il richiedente (`tipo = BLOCCATO`, `origine = target`, `destinazione = richiedente`): configurato per restituire presente per `lverdi99 -> marcorus4` (`TF-REL-01-04`), assente negli altri frame;
  - verifica della presenza di una relazione di seguito già attiva (`tipo = SEGUITO`, `origine = richiedente`, `destinazione = target`): configurato per restituire presente per `marcorus4 -> cbianchi12` (`TF-REL-01-02`), assente negli altri frame;
  - salvataggio della nuova `RelazioneUtente` (`tipo = SEGUITO`): configurato per completare senza errori.
- `PostRepository` *(gestisce `Post`, `Commento`, `Immagine` — usato in `TF-REL-01-12` e `TF-REL-01-13`)*:
  - `findByAutoreInOrderByDataPubblicazioneDesc(...)`: configurato in `TF-REL-01-12` con `postVecchio` e `postRecente` di `2L` (`cbianchi12`, seguito) e un `Post` di `3L` (`lverdi99`, non seguito); non invocato in `TF-REL-01-13`.

## Regole di validazione
- Relazione orientata e non reciproca (`Glossario` RAD, `REQ-F-REL-01`): seguire un utente crea la sola relazione orientata `origine -> destinazione` con `tipo = TipoRelazione.SEGUITO`; non viene creata alcuna relazione inversa.
- Esistenza del target (`ES1` / `ES2`, flusso di errore `5a` di `UC-REL-01`): il target deve esistere al momento dell'operazione; se non esiste (`ES1`), l'operazione viene rifiutata e nessuna relazione viene salvata su `RelazioneRepository`.
- Assenza di blocco da parte del target (`BL1` / `BL2`, flusso di errore `5b` di `UC-REL-01`, `REQ-F-REL-04`): se esiste una relazione `RelazioneUtente` con `tipo = BLOCCATO` da `target -> richiedente` (`BL1`), l'operazione viene rifiutata, nessuna nuova relazione viene salvata e la relazione di blocco preesistente resta invariata.
- Relazione di seguito già esistente (`RE1` / `RE2`, TCS `TF-REL-01-02`): se esiste già una relazione `SEGUITO` da `richiedente -> target` (`RE1`), l'operazione segnala errore e non crea relazioni duplicate su `RelazioneRepository`.
- Ordine delle letture: il RAD non impone un ordine vincolante tra le chiamate di lettura sui repository; i test di errore verificano quindi che non venga eseguita alcuna scrittura/salvataggio su `RelazioneRepository` (e, in `TF-REL-01-04`, nessuna rimozione o modifica del blocco esistente).
- Identificazione utenti (`idUtente : Long`): richiedente e target sono passati come parametri di tipo `Long` e verificati tramite `UtenteRepository.findById(Long)`.
- Verifica stato seguito (`staSeguendo`): restituisce `true` se esiste `RelazioneUtente(origine = richiedente, destinazione = target, tipo = SEGUITO)`, `false` altrimenti, senza alcuna scrittura su `RelazioneRepository`.
- Verifica stato blocco profilo (`isBloccatoDa`, flusso `3b`, `REQ-F-REL-04`): restituisce `true` se esiste `RelazioneUtente(origine = target, destinazione = richiedente, tipo = BLOCCATO)`, `false` altrimenti, senza alcuna scrittura su `RelazioneRepository`.
- Ricerca utenti (`cercaUtenti`, `REQ-REL-01(5)`, flussi `1a` e `1b`): restituisce gli utenti trovati tramite `findByNicknameContainingIgnoreCase(query)` escludendo gli utenti che hanno bloccato il richiedente (`tipo = BLOCCATO`); in assenza di risultati o se l'utente trovato è bloccante restituisce lista vuota (`[]`).
- Composizione feed Home (`feedSeguiti`, `REQ-REL-01(3)`, `REQ-REL-01(4)`): restituisce esclusivamente i `Post` degli utenti seguiti in ordine cronologico inverso (dal più recente al più vecchio); se la lista seguiti è vuota (`[]`), restituisce lista vuota (`[]`) senza invocare `PostRepository`.
- Auto-follow (`idRichiedente == idTarget`) e concorrenza (race condition): esclusi da questi test frame unitari.

## Dati di riferimento
- Utente richiedente (utente A, parametro in input): `1L` (`marcorus4`)
- Utente target (utente B, parametro in input): `2L` (`cbianchi12`)
- Altri utenti di riferimento: `3L` (`lverdi99`, bloccante/non seguito), `999L` (`utente_inesistente`, non esistente)
- Stato target su `UtenteRepository`: esistente (`ES2`)
- Stato blocco su `RelazioneRepository`: non bloccato da target (`BL2`)
- Stato relazione `SEGUITO` su `RelazioneRepository`: non seguito (`RE2`)

## Esiti ricorrenti
- **ES-OK-SEGUI**: nessuna eccezione; `RelazioneRepository` viene invocato una volta per salvare la nuova `RelazioneUtente` con `origine = 1L` (`marcorus4`), `destinazione = 2L` (`cbianchi12`) e `tipo = TipoRelazione.SEGUITO`; non viene creata alcuna relazione inversa.
- **ES-ERR-GIA-SEGUITO**: viene rilevata la relazione `SEGUITO` già esistente tra `1L` (`marcorus4`) e `2L` (`cbianchi12`); viene lanciata `RelazioneException` con `MotivoRelazione.GIA_SEGUITO` e nessun metodo di salvataggio su `RelazioneRepository` viene invocato (nessuna relazione duplicata).
- **ES-ERR-TARGET-INESISTENTE**: viene rilevato che l'account target `999L` (`utente_inesistente`) non esiste (`findById(999L)` vuoto); viene lanciata `RelazioneException` con `MotivoRelazione.TARGET_INESISTENTE` e nessun metodo di salvataggio su `RelazioneRepository` viene invocato.
- **ES-ERR-BLOCCATO**: viene rilevato che `3L` (`lverdi99`) ha bloccato `1L` (`marcorus4`) (`tipo = BLOCCATO`); viene lanciata `RelazioneException` con `MotivoRelazione.UTENTE_BLOCCATO`, nessun metodo di salvataggio su `RelazioneRepository` viene invocato e la relazione di blocco `3L -> 1L` (`lverdi99 -> marcorus4`) non viene rimossa né modificata.
- **ES-OK-STA-SEGUENDO-TRUE**: nessuna eccezione; `GestoreRelazioni.staSeguendo(1L, 2L)` restituisce `true` (nessuna scrittura su `RelazioneRepository`).
- **ES-OK-STA-SEGUENDO-FALSE**: nessuna eccezione; `GestoreRelazioni.staSeguendo(1L, 2L)` restituisce `false` (nessuna scrittura su `RelazioneRepository`).
- **ES-OK-BLOCCATO-TRUE**: nessuna eccezione; `GestoreRelazioni.isBloccatoDa(1L, 3L)` restituisce `true` (flusso `3b`, `REQ-F-REL-04`; nessuna scrittura su `RelazioneRepository`).
- **ES-OK-BLOCCATO-FALSE**: nessuna eccezione; `GestoreRelazioni.isBloccatoDa(1L, 2L)` restituisce `false` (nessuna scrittura su `RelazioneRepository`).
- **ES-OK-RICERCA-TROVATO**: nessuna eccezione; `GestoreRelazioni.cercaUtenti(1L, "cbianchi")` restituisce la lista contenente `cbianchi12` (`2L`) (`UC-REL-01` passi 1–2, `REQ-REL-01(5)`; nessuna scrittura su `RelazioneRepository`).
- **ES-OK-RICERCA-VUOTA**: nessuna eccezione; `GestoreRelazioni.cercaUtenti(...)` restituisce una lista vuota (`[]`) (flusso `1a` per utente inesistente o flusso `1b` per esclusione account bloccante; nessuna scrittura su `RelazioneRepository`).
- **ES-OK-FEED-SOLO-SEGUITI**: nessuna eccezione; `GestoreContenuti.feedSeguiti([cbianchi12])` restituisce esclusivamente i `Post` di `cbianchi12` (`2L`) in ordine cronologico inverso (`[postRecente, postVecchio]`) e nessun `Post` di `lverdi99` (`3L`, non seguito) (`REQ-REL-01(3)`, `REQ-REL-01(4)`).
- **ES-OK-FEED-VUOTO**: nessuna eccezione; `GestoreContenuti.feedSeguiti([])` restituisce lista vuota (`[]`) e `PostRepository` non viene invocato (evita query `IN ()`).

## Category partition
| Parametro / Ambiente | Categoria | Scelta | Codice | Vincolo |
|---|---|---|---|---|
| Target (`UtenteRepository`) | Esistenza | Account non esistente | `ES1` | `[error]` |
| | | Account esistente | `ES2` | `[property TARGET_ESISTE]` |
| Target (`RelazioneRepository`) | Target bloccato | Utente bloccato da Target (`BLOCCATO` presente) | `BL1` | `[if TARGET_ESISTE] [error]` |
| | | Utente non bloccato da Target (`BLOCCATO` assente) | `BL2` | `[if TARGET_ESISTE] [property NON_BLOCCATO]` |
| Relazione utenti (`RelazioneRepository`) | Stato attuale | Già seguito (`SEGUITO` presente) | `RE1` | `[if NON_BLOCCATO] [error]` |
| | | Non seguito (`SEGUITO` assente) | `RE2` | `[if NON_BLOCCATO]` |
| Stato seguito (`RelazioneRepository`) | Verifica `staSeguendo` | Target seguito (`SEGUITO` presente) | `ST1` | `[single]` |
| | | Target non seguito (`SEGUITO` assente) | `ST2` | `[single]` |
| Stato blocco profilo (`RelazioneRepository`) | Verifica `isBloccatoDa` (flusso `3b`) | Target ha bloccato richiedente (`BLOCCATO` presente) | `BP1` | `[single]` |
| | | Target non ha bloccato richiedente (`BLOCCATO` assente) | `BP2` | `[single]` |
| Ricerca utenti (`UtenteRepository` / `RelazioneRepository`) | Esito `cercaUtenti` (`REQ-REL-01(5)`) | Corrispondenza trovata, non bloccante | `RI1` | `[single]` |
| | | Nessuna corrispondenza (flusso `1a`) | `RI2` | `[single]` |
| | | Corrispondenza trovata ma bloccante (flusso `1b`) | `RI3` | `[single]` |
| Feed Home (`PostRepository`) | Composizione `feedSeguiti` (`REQ-REL-01(3)(4)`) | Lista seguiti non vuota con post di seguiti e non seguiti | `FD1` | `[single]` |
| | | Lista seguiti vuota (`[]`) | `FD2` | `[single]` |

## Test frame
| Frame | Scelte | Utente A (parametro, `idUtente`) | Target | Esistenza target (mock) | Blocco target→A (mock) | Relazione A→target (mock) | Esito atteso |
|---|---|---|---|---|---|---|---|
| `TF-REL-01-01` | `ES2 BL2 RE2` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) | `1L`, `2L` presenti (`findById`) | Assente | Non seguito | `ES-OK-SEGUI` |
| `TF-REL-01-02` | `ES2 BL2 RE1` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) | `1L`, `2L` presenti (`findById`) | Assente | Già seguito (`SEGUITO`) | `ES-ERR-GIA-SEGUITO` |
| `TF-REL-01-03` | `ES1` | `1L` (`marcorus4`) | `999L` (`utente_inesistente`) | `findById(999L)` → `Optional.empty()` | Assente | Non seguito | `ES-ERR-TARGET-INESISTENTE` |
| `TF-REL-01-04` | `ES2 BL1` | `1L` (`marcorus4`) | `3L` (`lverdi99`) | `1L`, `3L` presenti (`findById`) | Presente (`BLOCCATO`) | Non seguito | `ES-ERR-BLOCCATO` |
| `TF-REL-01-05` | `ST1` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) — op: `staSeguendo` | `1L`, `2L` presenti (`findById`) | Assente | `1L -> 2L` (`SEGUITO`) presente | `ES-OK-STA-SEGUENDO-TRUE` |
| `TF-REL-01-06` | `ST2` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) — op: `staSeguendo` | `1L`, `2L` presenti (`findById`) | Assente | `1L -> 2L` (`SEGUITO`) assente | `ES-OK-STA-SEGUENDO-FALSE` |
| `TF-REL-01-07` | `BP1` | `1L` (`marcorus4`) | `3L` (`lverdi99`) — op: `isBloccatoDa` | `1L`, `3L` presenti (`findById`) | `3L -> 1L` (`BLOCCATO`) presente | Non seguito | `ES-OK-BLOCCATO-TRUE` |
| `TF-REL-01-08` | `BP2` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) — op: `isBloccatoDa` | `1L`, `2L` presenti (`findById`) | `2L -> 1L` (`BLOCCATO`) assente | Non seguito | `ES-OK-BLOCCATO-FALSE` |
| `TF-REL-01-09` | `RI1` | `1L` (`marcorus4`) | query: `"cbianchi"` — op: `cercaUtenti` | `findByNicknameContainingIgnoreCase("cbianchi")` → `[2L]` | Assente (`[]`) | Non seguito | `ES-OK-RICERCA-TROVATO` |
| `TF-REL-01-10` | `RI2` | `1L` (`marcorus4`) | query: `"utente_inesistente"` — op: `cercaUtenti` | `findByNicknameContainingIgnoreCase("utente_inesistente")` → `[]` | Assente (`[]`) | Non seguito | `ES-OK-RICERCA-VUOTA` |
| `TF-REL-01-11` | `RI3` | `1L` (`marcorus4`) | query: `"lverdi99"` — op: `cercaUtenti` | `findByNicknameContainingIgnoreCase("lverdi99")` → `[3L]` | `3L -> 1L` (`BLOCCATO`) presente | Non seguito | `ES-OK-RICERCA-VUOTA` |
| `TF-REL-01-12` | `FD1` | `1L` (`marcorus4`) | `seguiti = [2L]` — op: `GestoreContenuti.feedSeguiti` | `PostRepository`: `postVecchio`, `postRecente` di `2L` (e post di `3L` non seguito) | Assente | `1L -> 2L` (`SEGUITO`); `1L -> 3L` assente | `ES-OK-FEED-SOLO-SEGUITI` |
| `TF-REL-01-13` | `FD2` | `1L` (`marcorus4`) | `seguiti = []` — op: `GestoreContenuti.feedSeguiti` | `PostRepository` non invocato | Assente | Nessun seguito | `ES-OK-FEED-VUOTO` |

## Fuori ambito (non coperto da questi test)
Interfaccia grafica e template HTML (`Home`, `SchedaProfilo`, `ListaUtenti`, `BarraDiRicerca`, `SchedaProfiloUtente`), navigazione alla scheda profilo, cambio visivo dell'etichetta del pulsante «Segui» / «Segui già», barra di ricerca grafica, messaggi e notifiche a schermo, recupero dell'utente autenticato tramite `GestoreSessione` / `HttpSession` (`Accesso`), auto-follow (`idRichiedente == idTarget`), concorrenza / race condition, rete/HTTPS, esecuzione su browser e database reale. Restano verifiche di integrazione, E2E o manuali.

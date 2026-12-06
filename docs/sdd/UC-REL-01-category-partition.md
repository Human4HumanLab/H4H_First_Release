# Category partition e test frame — UC-REL-01

Fonte degli esiti attesi: `UC-REL-01` (`docs/rad/UC-REL-01.md`, inclusi flusso principale e flussi alternativi/di errore `1a`, `1b`, `3b`, `5a`, `5b`), `REQ-F-REL-01` (`docs/requirements/REQ-REL-01(2).md`), `REQ-F-REL-04` (`docs/requirements/REQ-REL-01(1).md`), `REQ-F-REL-05` (`docs/requirements/REQ-REL-01(5).md`), `REQ-F-REL-03` (`docs/requirements/REQ-REL-01(3).md`), `REQ-NF-FUN-01` (`docs/requirements/REQ-REL-01(4).md`) e i modelli approvati (`docs/modelli/class_diagram.puml`, `docs/modelli/component_diagram.puml`) — non il codice implementato.
Test a livello unit sulla classe Control `it.h4h.relazioni.GestoreRelazioni` (package *Relazioni*, `TF-REL-01-01`..`TF-REL-01-11`) e, per il filtraggio del feed Home (`TF-REL-01-12`, `TF-REL-01-13`), sulla classe Control `it.h4h.contenuti.GestoreContenuti` (package *Contenuti*). Mockito per i collaboratori.

## Unità sotto test
- Classi: `it.h4h.relazioni.GestoreRelazioni` *(Control unico del package Relazioni, come da component diagram e class diagram)* e `it.h4h.contenuti.GestoreContenuti` *(Control del package Contenuti, per `feedSeguiti`)*.
- Modello di dominio coinvolto: `Utente` (attributi `idUtente : Long`, `nickname : String`, `nome : String`, `cognome : String`, `impostazioni : ImpostazioniUtente`), `RelazioneUtente` (attributi `idRelazione : Long`, `tipo : TipoRelazione`, `origine : Utente`, `destinazione : Utente`), enum `TipoRelazione` (`SEGUITO`, `BLOCCATO`), `Post` (attributi `idPost : Long`, `testo : String`, `dataPubblicazione : LocalDateTime`, `autore : Utente`, `immagine : Immagine`).
- Metodi e tipi di errore:
  - `GestoreRelazioni` *(documentati in `class_diagram.puml`)*:
    - `public RelazioneUtente segui(Long idRichiedente, Long idTarget)` *(Fase A)*
    - `public boolean staSeguendo(Long idRichiedente, Long idTarget)` *(Fase A)*
    - `public boolean isBloccatoDa(Long idRichiedente, Long idTarget)` *(Fase A)*
    - `public List<Utente> getUtentiSeguiti(Long idRichiedente)` *(Fase A)*
    - `public List<Utente> cercaUtenti(Long idRichiedente, String query)` *(Fase B)*
  - `GestoreContenuti` *(documentato in `class_diagram.puml`)*:
    - `public List<Post> feedSeguiti(List<Utente> seguiti)` *(Fase C)*
  - Errori di `segui`: eccezione unchecked `RelazioneException` (`extends RuntimeException`) con motivo leggibile tramite `getMotivo() : MotivoRelazione` ed enum `MotivoRelazione` (`TARGET_INESISTENTE`, `UTENTE_BLOCCATO`, `GIA_SEGUITO`).

## Package, costruttori e dipendenze
- `GestoreRelazioni`: package `it.h4h.relazioni` (`@Service`); costruttore pubblico approvato `GestoreRelazioni(UtenteRepository utenteRepository, RelazioneRepository relazioneRepository)` *(ordine esatto dei parametri: prima `UtenteRepository`, poi `RelazioneRepository`)*. Non dipende da `GestoreSessione`.
- `GestoreContenuti`: package `it.h4h.contenuti` (`@Service`); costruttore pubblico `GestoreContenuti(PostRepository postRepository)`.
- `RelazioneUtente`: package `it.h4h.relazioni`; costruttore pubblico `RelazioneUtente(TipoRelazione tipo, Utente origine, Utente destinazione)` (costruttore senza argomenti `protected` per JPA); accessor pubblici `getIdRelazione() : Long`, `getTipo() : TipoRelazione`, `getOrigine() : Utente`, `getDestinazione() : Utente`.
- `TipoRelazione`, `RelazioneException`, `MotivoRelazione`: package `it.h4h.relazioni`. `RelazioneException` ha costruttore pubblico `RelazioneException(MotivoRelazione motivo)` e accessor pubblico `getMotivo() : MotivoRelazione`.
- `RelazioneRepository`: package `it.h4h.storage`, estende `JpaRepository<RelazioneUtente, Long>` con i metodi:
  - `boolean existsByOrigineAndDestinazioneAndTipo(Utente origine, Utente destinazione, TipoRelazione tipo)`
  - `List<RelazioneUtente> findByOrigineAndTipo(Utente origine, TipoRelazione tipo)`
  - `List<RelazioneUtente> findByDestinazioneAndTipo(Utente destinazione, TipoRelazione tipo)`
  - `RelazioneUtente save(RelazioneUtente relazione)` *(ereditato da `JpaRepository`)*.
- `UtenteRepository`: package `it.h4h.storage`, estende `JpaRepository<Utente, Long>` con `Optional<Utente> findById(Long id)` *(ereditato)* e `List<Utente> findByNicknameContainingIgnoreCase(String query)`.
- `PostRepository`: package `it.h4h.storage`, estende `JpaRepository<Post, Long>` con `List<Post> findByAutoreInOrderByDataPubblicazioneDesc(List<Utente> autori)`.
- Costruzione fixture `Utente` (`it.h4h.account`, da `class_diagram.puml`): `new ImpostazioniUtente(String email, String passwordHash)` e `new Utente(String nickname, String nome, String cognome, ImpostazioniUtente impostazioni)` (costruttori senza argomenti `protected` per JPA).
- Costruzione fixture `Post` (`it.h4h.contenuti`, da `class_diagram.puml`): `new Post(Utente autore, String testo, Immagine immagine)` (costruttore senza argomenti `protected` per JPA); accessor `getIdPost()`, `getTesto()`, `getDataPubblicazione()`, `getAutore()`, `getImmagine()`.
- Organizzazione delle suite JUnit:
  - **Fase A (`TF-REL-01-01`..`TF-REL-01-08`):** coperti da `src/test/java/it/h4h/relazioni/GestoreRelazioniTest.java` (già in `main`, non sovrascrivere).
  - **Fasi B e C (`TF-REL-01-09`..`TF-REL-01-13`):** raccogliere tutti e 5 i test frame (`GestoreRelazioni.cercaUtenti` e `GestoreContenuti.feedSeguiti`) in un'unica **nuova** classe di test `src/test/java/it/h4h/relazioni/GestoreRelazioniRicercaFeedTest.java`, usando `@MockitoSettings(strictness = Strictness.LENIENT)` come in `GestoreRelazioniTest` (non sovrascrive i test di Fase A e rispetta il vincolo di `test.yml` sul target `GestoreRelazioni.cercaUtenti`).

## Collaboratori simulati
- `it.h4h.storage.UtenteRepository` *(gestisce l'aggregato `Utente`, `ImpostazioniUtente` e `UtilizzoGiornaliero`)*:
  - `findById(Long)`: configurato per restituire `Optional.of(utente)` per `1L` (`marcorus4`, inclusi `TF-REL-01-09..11` per risolvere il richiedente), `2L` (`cbianchi12`) e `3L` (`lverdi99`), e `Optional.empty()` per `999L` (`utente_inesistente`);
  - `findByNicknameContainingIgnoreCase(String)`: configurato per restituire `[cbianchi12]` per `"cbianchi"` (`TF-REL-01-09`), `[]` per `"utente_inesistente"` (`TF-REL-01-10`) e `[lverdi99]` per `"lverdi99"` (`TF-REL-01-11`).
- `it.h4h.storage.RelazioneRepository` *(gestisce `RelazioneUtente`)*:
  - `existsByOrigineAndDestinazioneAndTipo(target, richiedente, TipoRelazione.BLOCCATO)`: configurato per restituire `true` per `lverdi99 -> marcorus4` (`TF-REL-01-04`, `TF-REL-01-07`), `false` negli altri frame che lo interrogano;
  - `existsByOrigineAndDestinazioneAndTipo(richiedente, target, TipoRelazione.SEGUITO)`: configurato per restituire `true` per `marcorus4 -> cbianchi12` (`TF-REL-01-02`, `TF-REL-01-05`), `false` negli altri frame che lo interrogano;
  - `findByDestinazioneAndTipo(marcorus4, TipoRelazione.BLOCCATO)`: configurato per restituire `[new RelazioneUtente(TipoRelazione.BLOCCATO, lverdi99, marcorus4)]` in `TF-REL-01-11` e lista vuota (`[]`) in `TF-REL-01-09` e `TF-REL-01-10`;
  - `save(RelazioneUtente)`: in `TF-REL-01-01` configurato in Mockito per restituire l'istanza ricevuta (`thenAnswer(inv -> inv.getArgument(0))`); in caso di successo `segui` restituisce il `RelazioneUtente` ritornato da `save(...)`.
- `it.h4h.storage.PostRepository` *(gestisce `Post`, `Commento`, `Immagine` — usato in `TF-REL-01-12` e `TF-REL-01-13`)*:
  - `findByAutoreInOrderByDataPubblicazioneDesc(List<Utente>)`: in `TF-REL-01-12`, quando invocato con la lista contenente il solo utente seguito `[cbianchi12]`, restituisce `[postRecente, postVecchio]` (i due `Post` di `cbianchi12` in ordine cronologico inverso/decrescente, dal più recente al più vecchio; nessun `Post` di `lverdi99`, non seguito); in `TF-REL-01-13` non viene invocato (`never()` / `verifyNoInteractions(postRepository)`).

## Regole di validazione
- Relazione orientata e non reciproca (`UC-REL-01` exit condition, `REQ-F-REL-01`): seguire un utente crea la sola relazione orientata `origine -> destinazione` con `tipo = TipoRelazione.SEGUITO`; non viene creata alcuna relazione inversa.
- Esistenza del target (`ES1` / `ES2`, flusso di errore `5a` di `UC-REL-01`): il target deve esistere al momento dell'operazione; se non esiste (`ES1`), l'operazione viene rifiutata e nessuna relazione viene salvata su `RelazioneRepository`.
- Assenza di blocco da parte del target (`BL1` / `BL2`, flusso di errore `5b` di `UC-REL-01`, `REQ-F-REL-04`): se esiste una relazione `RelazioneUtente` con `tipo = BLOCCATO` da `target -> richiedente` (`BL1`), l'operazione viene rifiutata, nessuna nuova relazione viene salvata e la relazione di blocco preesistente resta invariata.
- Relazione di seguito già esistente (`RE1` / `RE2`, `TF-REL-01-02`): se esiste già una relazione `SEGUITO` da `richiedente -> target` (`RE1`), l'operazione segnala errore e non crea relazioni duplicate su `RelazioneRepository`.
- Ordine delle letture e configurazione Mockito: il RAD non impone un ordine vincolante tra le chiamate di lettura sui repository; i test di errore verificano quindi che non venga eseguita alcuna scrittura/salvataggio su `RelazioneRepository` (e, in `TF-REL-01-04`, nessuna rimozione o modifica del blocco esistente). Nei test usare `@MockitoSettings(strictness = Strictness.LENIENT)` o configurare solo gli stub del frame.
- Identificazione utenti (`idUtente : Long`): richiedente e target sono passati come parametri di tipo `Long` e verificati tramite `UtenteRepository.findById(Long)`.
- Verifica stato seguito (`staSeguendo`): restituisce `true` se esiste `RelazioneUtente(origine = richiedente, destinazione = target, tipo = SEGUITO)`, `false` altrimenti, senza alcuna scrittura su `RelazioneRepository`.
- Verifica stato blocco profilo (`isBloccatoDa`, flusso `3b`, `REQ-F-REL-04`): restituisce `true` se esiste `RelazioneUtente(origine = target, destinazione = richiedente, tipo = BLOCCATO)`, `false` altrimenti, senza alcuna scrittura su `RelazioneRepository`.
- Ricerca utenti (`cercaUtenti`, `REQ-F-REL-05`, flussi `1a` e `1b`): risolve il richiedente via `UtenteRepository.findById(idRichiedente)`, cerca i candidati tramite `UtenteRepository.findByNicknameContainingIgnoreCase(query)` ed esclude gli utenti presenti come `origine` nelle relazioni restituite da `RelazioneRepository.findByDestinazioneAndTipo(richiedente, TipoRelazione.BLOCCATO)`; in assenza di risultati o se l'utente trovato è bloccante restituisce lista vuota (`[]`), senza alcuna scrittura sui repository.
- Composizione feed Home (`feedSeguiti`, `REQ-F-REL-03`, `REQ-NF-FUN-01`): delega a `PostRepository.findByAutoreInOrderByDataPubblicazioneDesc(seguiti)` passando esclusivamente gli utenti seguiti, così da restituire solo i `Post` degli utenti seguiti in ordine cronologico inverso/decrescente (dal più recente al più vecchio); se la lista `seguiti` è vuota (`[]`), restituisce lista vuota (`[]`) senza invocare `PostRepository`.
- Auto-follow (`idRichiedente == idTarget`), richiedente inesistente, query `null`/vuota e concorrenza (race condition): esclusi da questi test frame unitari.

## Dati di riferimento
- Utente richiedente (utente A, parametro in input): `1L` (`marcorus4`)
- Utente target (utente B, parametro in input): `2L` (`cbianchi12`)
- Altri utenti di riferimento: `3L` (`lverdi99`, bloccante/non seguito), `999L` (`utente_inesistente`, non esistente)
- Stato target su `UtenteRepository`: esistente (`ES2`)
- Stato blocco su `RelazioneRepository`: non bloccato da target (`BL2`)
- Stato relazione `SEGUITO` su `RelazioneRepository`: non seguito (`RE2`)

## Esiti ricorrenti
- **ES-OK-SEGUI**: nessuna eccezione; `RelazioneRepository.save(...)` viene invocato una sola volta con una nuova `RelazioneUtente` avente `getOrigine()` uguale alla stessa istanza `Utente` restituita da `UtenteRepository.findById(1L)` (`assertSame`), `getDestinazione()` uguale alla stessa istanza `Utente` restituita da `UtenteRepository.findById(2L)` (`assertSame`) e `getTipo() == TipoRelazione.SEGUITO`; `segui` restituisce l'istanza ritornata da `save(...)`; non viene creata alcuna relazione inversa.
- **ES-ERR-GIA-SEGUITO**: viene rilevata la relazione `SEGUITO` già esistente tra `1L` (`marcorus4`) e `2L` (`cbianchi12`); viene lanciata `RelazioneException` con `getMotivo() == MotivoRelazione.GIA_SEGUITO` e `RelazioneRepository.save(...)` non viene mai invocato (nessuna relazione duplicata).
- **ES-ERR-TARGET-INESISTENTE**: viene rilevato che l'account target `999L` (`utente_inesistente`) non esiste (`findById(999L)` vuoto); viene lanciata `RelazioneException` con `getMotivo() == MotivoRelazione.TARGET_INESISTENTE` e `RelazioneRepository.save(...)` non viene mai invocato.
- **ES-ERR-BLOCCATO**: viene rilevato che `3L` (`lverdi99`) ha bloccato `1L` (`marcorus4`) (`tipo = BLOCCATO`); viene lanciata `RelazioneException` con `getMotivo() == MotivoRelazione.UTENTE_BLOCCATO`, `RelazioneRepository.save(...)` non viene mai invocato e nessuna operazione di eliminazione/modifica viene eseguita sulla relazione di blocco `3L -> 1L` (`lverdi99 -> marcorus4`).
- **ES-OK-STA-SEGUENDO-TRUE**: nessuna eccezione; `GestoreRelazioni.staSeguendo(1L, 2L)` restituisce `true` (nessuna scrittura su `RelazioneRepository`).
- **ES-OK-STA-SEGUENDO-FALSE**: nessuna eccezione; `GestoreRelazioni.staSeguendo(1L, 2L)` restituisce `false` (nessuna scrittura su `RelazioneRepository`).
- **ES-OK-BLOCCATO-TRUE**: nessuna eccezione; `GestoreRelazioni.isBloccatoDa(1L, 3L)` restituisce `true` (flusso `3b`, `REQ-F-REL-04`; nessuna scrittura su `RelazioneRepository`).
- **ES-OK-BLOCCATO-FALSE**: nessuna eccezione; `GestoreRelazioni.isBloccatoDa(1L, 2L)` restituisce `false` (nessuna scrittura su `RelazioneRepository`).
- **ES-OK-RICERCA-TROVATO**: nessuna eccezione; `GestoreRelazioni.cercaUtenti(1L, "cbianchi")` restituisce una lista di dimensione 1 contenente esattamente l'istanza `cbianchi12` (`assertSame`) (`UC-REL-01` passi 1–2, `REQ-F-REL-05`; nessuna scrittura su `RelazioneRepository`).
- **ES-OK-RICERCA-VUOTA**: nessuna eccezione; `GestoreRelazioni.cercaUtenti(...)` restituisce una lista vuota (`[]`) (flusso `1a` per utente inesistente o flusso `1b` per esclusione account bloccante; nessuna scrittura su `RelazioneRepository`).
- **ES-OK-FEED-SOLO-SEGUITI**: nessuna eccezione; `PostRepository.findByAutoreInOrderByDataPubblicazioneDesc(...)` viene invocato una volta con la sola lista `[cbianchi12]` (escludendo `lverdi99`, non seguito); `GestoreContenuti.feedSeguiti([cbianchi12])` restituisce esclusivamente i `Post` di `cbianchi12` (`2L`) in ordine cronologico inverso/decrescente (`[postRecente, postVecchio]`, con `assertSame` sull'ordine degli elementi) e nessun `Post` di `lverdi99` (`3L`) (`REQ-F-REL-03`, `REQ-NF-FUN-01`).
- **ES-OK-FEED-VUOTO**: nessuna eccezione; `GestoreContenuti.feedSeguiti([])` restituisce lista vuota (`[]`) e `PostRepository` non viene invocato (`verifyNoInteractions(postRepository)`, evita query `IN ()`).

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
| Ricerca utenti (`UtenteRepository` / `RelazioneRepository`) | Esito `cercaUtenti` (`REQ-F-REL-05`) | Corrispondenza trovata, non bloccante | `RI1` | `[single]` |
| | | Nessuna corrispondenza (flusso `1a`) | `RI2` | `[single]` |
| | | Corrispondenza trovata ma bloccante (flusso `1b`) | `RI3` | `[single]` |
| Feed Home (`PostRepository`) | Composizione `feedSeguiti` (`REQ-F-REL-03`, `REQ-NF-FUN-01`) | Lista seguiti non vuota con post di seguiti e non seguiti | `FD1` | `[single]` |
| | | Lista seguiti vuota (`[]`) | `FD2` | `[single]` |

## Test frame
| Frame | Scelte | Utente A (parametro, `idUtente`) | Target | Esistenza / Ricerca / Feed (mock) | Blocco target→A (mock) | Relazione A→target (mock) | Esito atteso |
|---|---|---|---|---|---|---|---|
| `TF-REL-01-01` | `ES2 BL2 RE2` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) | `1L`, `2L` presenti (`findById`) | Assente (`false`) | Non seguito (`false`) | `ES-OK-SEGUI` |
| `TF-REL-01-02` | `ES2 BL2 RE1` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) | `1L`, `2L` presenti (`findById`) | Assente (`false`) | Già seguito (`true`) | `ES-ERR-GIA-SEGUITO` |
| `TF-REL-01-03` | `ES1` | `1L` (`marcorus4`) | `999L` (`utente_inesistente`) | `findById(999L)` → `Optional.empty()` | — | — | `ES-ERR-TARGET-INESISTENTE` |
| `TF-REL-01-04` | `ES2 BL1` | `1L` (`marcorus4`) | `3L` (`lverdi99`) | `1L`, `3L` presenti (`findById`) | Presente (`true`) | — | `ES-ERR-BLOCCATO` |
| `TF-REL-01-05` | `ST1` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) — op: `staSeguendo` | `1L`, `2L` presenti (`findById`) | — | `1L -> 2L` (`SEGUITO`, `true`) | `ES-OK-STA-SEGUENDO-TRUE` |
| `TF-REL-01-06` | `ST2` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) — op: `staSeguendo` | `1L`, `2L` presenti (`findById`) | — | `1L -> 2L` (`SEGUITO`, `false`) | `ES-OK-STA-SEGUENDO-FALSE` |
| `TF-REL-01-07` | `BP1` | `1L` (`marcorus4`) | `3L` (`lverdi99`) — op: `isBloccatoDa` | `1L`, `3L` presenti (`findById`) | `3L -> 1L` (`BLOCCATO`, `true`) | — | `ES-OK-BLOCCATO-TRUE` |
| `TF-REL-01-08` | `BP2` | `1L` (`marcorus4`) | `2L` (`cbianchi12`) — op: `isBloccatoDa` | `1L`, `2L` presenti (`findById`) | `2L -> 1L` (`BLOCCATO`, `false`) | — | `ES-OK-BLOCCATO-FALSE` |
| `TF-REL-01-09` | `RI1` | `1L` (`marcorus4`) | query: `"cbianchi"` — op: `cercaUtenti` | `findById(1L)` → `marcorus4`; `findByNicknameContainingIgnoreCase("cbianchi")` → `[cbianchi12]` | `findByDestinazioneAndTipo(marcorus4, BLOCCATO)` → `[]` | — | `ES-OK-RICERCA-TROVATO` |
| `TF-REL-01-10` | `RI2` | `1L` (`marcorus4`) | query: `"utente_inesistente"` — op: `cercaUtenti` | `findById(1L)` → `marcorus4`; `findByNicknameContainingIgnoreCase("utente_inesistente")` → `[]` | `findByDestinazioneAndTipo(marcorus4, BLOCCATO)` → `[]` | — | `ES-OK-RICERCA-VUOTA` |
| `TF-REL-01-11` | `RI3` | `1L` (`marcorus4`) | query: `"lverdi99"` — op: `cercaUtenti` | `findById(1L)` → `marcorus4`; `findByNicknameContainingIgnoreCase("lverdi99")` → `[lverdi99]` | `findByDestinazioneAndTipo(marcorus4, BLOCCATO)` → `[RelazioneUtente(BLOCCATO, lverdi99, marcorus4)]` | — | `ES-OK-RICERCA-VUOTA` |
| `TF-REL-01-12` | `FD1` | `1L` (`marcorus4`) | `seguiti = [cbianchi12]` — op: `GestoreContenuti.feedSeguiti` | `findByAutoreInOrderByDataPubblicazioneDesc([cbianchi12])` → `[postRecente, postVecchio]` (nessun post di `lverdi99`) | — | `1L -> 2L` (`SEGUITO`); `1L -> 3L` assente | `ES-OK-FEED-SOLO-SEGUITI` |
| `TF-REL-01-13` | `FD2` | `1L` (`marcorus4`) | `seguiti = []` — op: `GestoreContenuti.feedSeguiti` | `PostRepository` non invocato | — | Nessun seguito | `ES-OK-FEED-VUOTO` |

## Fuori ambito (non coperto da questi test)
Interfaccia grafica e template HTML (`Home`, `SchedaProfilo`, `ListaUtenti`, `BarraDiRicerca`, `SchedaProfiloUtente`), navigazione alla scheda profilo, cambio visivo dell'etichetta del pulsante «Segui» / «Segui già», barra di ricerca grafica (e aggiornamento live ad ogni carattere via JavaScript), messaggi e notifiche a schermo, recupero dell'utente autenticato tramite `GestoreSessione` / `HttpSession` (`Accesso`), auto-follow (`idRichiedente == idTarget`), richiedente inesistente, query `null`/vuota, concorrenza / race condition, rete/HTTPS, esecuzione su browser e database reale. Restano verifiche di integrazione, E2E o manuali.

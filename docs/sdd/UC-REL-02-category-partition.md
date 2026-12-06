# Category Partition — UC-REL-02 (Smettere di seguire un utente / Unfollow)

Fonte degli esiti attesi: `docs/rad/UC-REL-02.md` (v1.4.0), `docs/modelli/class_diagram.puml`, `REQ-F-REL-02`, `REQ-NF-USA-03` (e `REQ-F-REL-01` per la precondizione di seguito; non il codice implementato).
Test a livello unit. Mockito solo sui repository (`UtenteRepository`, `RelazioneRepository`).

---

## 1. Contesto Architetturale e Riferimenti

Dall'analisi congiunta del caso d'uso **UC-REL-02** (`docs/rad/UC-REL-02.md`, Versione 1.4.0, 25/10/2026), dei requisiti pertinenti (`REQ-F-REL-02`, `REQ-NF-USA-03`, e `REQ-F-REL-01` per la precondizione), del diagramma delle classi (`docs/modelli/class_diagram.puml`) e dell'architettura a tre livelli del sistema:

- **Flusso tra i componenti:** `SchedaProfilo` (*Interface layer*) $\rightarrow$ `GestoreRelazioni` (*Application logic layer*) $\rightarrow$ `UtenteRepository` / `RelazioneRepository` (*Storage layer*), operando sull'entità `RelazioneUtente`.
- **Package Java e tipi di riferimento:**
  - `it.h4h.relazioni.GestoreRelazioni`
  - `it.h4h.relazioni.RelazioneUtente`
  - `it.h4h.relazioni.TipoRelazione`
  - `it.h4h.relazioni.RelazioneException`
  - `it.h4h.relazioni.MotivoRelazione`
  - `it.h4h.account.Utente`
  - `it.h4h.account.ImpostazioniUtente`
  - `it.h4h.storage.UtenteRepository`
  - `it.h4h.storage.RelazioneRepository`
- **Unità sotto test:**
  - **Classe:** `GestoreRelazioni` (*Application logic layer*; package `it.h4h.relazioni`)
  - **Metodo:** `public void smettiDiSeguire(Long idRichiedente, Long idTarget)` (`@Transactional`)
  - **Errore di validazione / esecuzione:** `RelazioneException` con `MotivoRelazione.OPERAZIONE_FALLITA` (mappata in `RelazioniController` sul messaggio `"Impossibile completare l'operazione. Riprova"`, come da `docs/rad/UC-REL-02.md` flusso 2.2)
- **Collaboratori simulati (Mockito):**
  - **`UtenteRepository`** (*Storage layer*; package `it.h4h.storage`):
    - Lettura: `findById(Long id)` -> `Optional<Utente>` (risoluzione dell'utente richiedente `idRichiedente` e dell'utente target `idTarget`; se richiedente o target non sono presenti, `smettiDiSeguire` termina normalmente senza eccezioni e senza invocare `RelazioneRepository.delete`)
  - **`RelazioneRepository`** (*Storage layer*; package `it.h4h.storage`):
    - Lettura: `findByOrigineAndTipo(Utente origine, TipoRelazione tipo)` -> `List<RelazioneUtente>` (filtrando in memoria per `getDestinazione().getIdUtente()` uguale all'ID del target; se la relazione `SEGUITO` verso il target non esiste, `smettiDiSeguire` termina normalmente senza eccezioni e senza invocare `delete`)
    - Rimozione: `delete(RelazioneUtente relazione)` -> `void` (ereditato da `JpaRepository`)
    - Configurazione per `ES1` (rimozione completata): `findByOrigineAndTipo` restituisce la lista contenente la relazione `Giuseppe -> Marianna` (`SEGUITO`) e `delete(relazione)` completa senza eccezioni
    - Configurazione per `ES2` (errore di rete durante la rimozione): `delete(relazione)` lancia `DataAccessException` (es. `QueryTimeoutException` / `CannotGetJdbcConnectionException`)
    - Configurazione per `ES3` (malfunzionamento del database durante la rimozione): `delete(relazione)` lancia `DataAccessException` (es. `DataIntegrityViolationException` / `CleanupFailureDataAccessException`)
- **Parametri di Input:**
  - Richiesta di unfollow composta dall'identificativo dell'utente richiedente (`Long idRichiedente`) e dall'identificativo dell'utente target (`Long idTarget`).
- **Condizioni di Ambiente / Stato del Sistema:**
  - Relazione orientata `RelazioneUtente` tra utente richiedente e utente target (con verifica di eventuale reciprocità inversa).
  - Esito dell'operazione di rimozione sullo Storage Layer (`RelazioneRepository`).

---

## 2. Regole di Validazione e Dati di Riferimento

### Regole di validazione
- **Condizione d'ingresso e casi di frontiera (`docs/rad/UC-REL-02.md` v1.4.0, `docs/modelli/class_diagram.puml`, `REQ-F-REL-01`, `REQ-F-REL-02`):** l'utente richiedente è autenticato e segue attualmente l'utente target (`RelazioneUtente` attiva con `TipoRelazione.SEGUITO`). Qualora l'utente richiedente o l'utente target non risulti presente tramite `UtenteRepository.findById(Long)` (`B1`), oppure non esista una relazione `SEGUITO` attiva verso il target (`B2`), il metodo `smettiDiSeguire` termina normalmente (`void`) senza sollevare eccezioni e senza invocare `RelazioneRepository.delete`.
- **Non reciprocità della relazione (`docs/modelli/class_diagram.puml`, nota su `GestoreRelazioni`):** la relazione di following (`RelazioneUtente`) è orientata; l'unfollow dell'utente richiedente verso l'utente target rimuove esclusivamente la relazione orientata verso il target (`delete(relazione)` filtrata per `idUtente` di destinazione) e non altera un'eventuale relazione inversa (`destinazione -> origine`) dell'utente target verso l'utente richiedente.
- **Assenza di conferma (`REQ-NF-USA-03`, `docs/rad/UC-REL-02.md` v1.4.0 scenario principale passi 1–3):** l'operazione di unfollow è immediata e non richiede passaggi di conferma aggiuntivi.
- **Messaggio di errore esatto in caso di fallimento (`docs/rad/UC-REL-02.md` v1.4.0, flusso di errore 2.2):** `"Impossibile completare l'operazione. Riprova"`.

### Dati di riferimento
- **Utente richiedente:** `Giuseppe` (`idUtente = 1L` impostato sul campo `idUtente` dell'istanza in test, dato che `Utente` non espone `setIdUtente`)
- **Utente target:** `Marianna` (`idUtente = 2L` impostato sul campo `idUtente` dell'istanza in test, dato che `Utente` non espone `setIdUtente`)

### Esiti ricorrenti
- **`ES-OK-NON-RECIPROCA`:** rimozione della relazione `RelazioneUtente` (`Giuseppe -> Marianna`) completata tramite `RelazioneRepository.delete(relazione)`; nessuna invocazione di `delete` su relazioni inverse; ritorno normale (`void`) senza eccezioni.
- **`ES-OK-RECIPROCA`:** rimozione della relazione `RelazioneUtente` (`Giuseppe -> Marianna`) completata tramite `RelazioneRepository.delete(relazione)`; nessuna invocazione di `delete` sulla relazione inversa `Marianna -> Giuseppe`; ritorno normale (`void`) senza eccezioni.
- **`ES-ERR-NON-RECIPROCA`:** errore simulato su `RelazioneRepository.delete(relazione)`; viene sollevata `RelazioneException` con `getMotivo() == MotivoRelazione.OPERAZIONE_FALLITA` (associata al messaggio `"Impossibile completare l'operazione. Riprova"`) e nessuna invocazione di `delete` avviene su relazioni inverse (il rollback transazionale su storage reale è fuori ambito del test unit).
- **`ES-ERR-RECIPROCA`:** errore simulato su `RelazioneRepository.delete(relazione)`; viene sollevata `RelazioneException` con `getMotivo() == MotivoRelazione.OPERAZIONE_FALLITA` (associata al messaggio `"Impossibile completare l'operazione. Riprova"`) e nessuna invocazione di `delete` avviene sulla relazione inversa `Marianna -> Giuseppe` (il rollback transazionale su storage reale è fuori ambito del test unit).

---

## 3. Definizione di Categorie, Scelte (Choices) e Vincoli

### Parametro: `Richiesta di unfollow (utente richiedente, utente target)`
- **Reciprocità della relazione (`RelazioneUtente`):**
  - Il target non segue l'utente richiedente (`RC1`)
  - Il target segue a sua volta l'utente richiedente (`RC2`)

### Ambiente: `RelazioneRepository (esito operazione)`
- **Esito della rimozione (`docs/rad/UC-REL-02.md` v1.4.0, Passo 2 / Flusso di errore 2.1):**
  - Rimozione completata (`ES1`)
  - Errore di rete durante la rimozione (`ES2`)
  - Malfunzionamento del database durante la rimozione (`ES3`)

| Parametro | Categoria | Scelta | Codice | Vincolo |
| :--- | :--- | :--- | :--- | :--- |
| Richiesta di unfollow (utente richiedente, utente target) | Reciprocità della relazione | Il target non segue l'utente richiedente | `RC1` | |
| | | Il target segue a sua volta l'utente richiedente | `RC2` | |
| Ambiente / `RelazioneRepository` (esito operazione) | Esito della rimozione | Rimozione completata | `ES1` | |
| | | Errore di rete durante la rimozione | `ES2` | |
| | | Malfunzionamento del database durante la rimozione | `ES3` | |

---

## 4. Casi di Test Generati (Test Frames)

| Frame | Scelte | Test Case | Utente richiedente | Utente target | Relazione iniziale (`RelazioneUtente`) | Configurazione Repository (Mockito) | Esito atteso |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TF-01` | `RC1`, `ES1` | `T-REL-02.1` | Giuseppe (`idUtente = 1L`) | Marianna (`idUtente = 2L`) | Attiva `Giuseppe -> Marianna` (`SEGUITO`); assente `Marianna -> Giuseppe` | `when(utenteRepository.findById(1L)).thenReturn(Optional.of(giuseppe))`, `when(utenteRepository.findById(2L)).thenReturn(Optional.of(marianna))`, `when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO)).thenReturn(List.of(relazioneGiuseppeMarianna))` e `doNothing().when(relazioneRepository).delete(relazioneGiuseppeMarianna)` | `ES-OK-NON-RECIPROCA` |
| `TF-02` | `RC2`, `ES1` | `T-REL-02.2` | Giuseppe (`idUtente = 1L`) | Marianna (`idUtente = 2L`) | Attive `Giuseppe -> Marianna` (`SEGUITO`) e `Marianna -> Giuseppe` (`SEGUITO`) | Come `TF-01` | `ES-OK-RECIPROCA` |
| `TF-03` | `RC1`, `ES2` | `T-REL-02.3` | Giuseppe (`idUtente = 1L`) | Marianna (`idUtente = 2L`) | Attiva `Giuseppe -> Marianna` (`SEGUITO`); assente `Marianna -> Giuseppe` | Come `TF-01` per `findById` e `findByOrigineAndTipo`; `doThrow(new QueryTimeoutException("Errore di rete")).when(relazioneRepository).delete(relazioneGiuseppeMarianna)` | `ES-ERR-NON-RECIPROCA` |
| `TF-04` | `RC2`, `ES2` | `T-REL-02.4` | Giuseppe (`idUtente = 1L`) | Marianna (`idUtente = 2L`) | Attive `Giuseppe -> Marianna` (`SEGUITO`) e `Marianna -> Giuseppe` (`SEGUITO`) | Come `TF-03` | `ES-ERR-RECIPROCA` |
| `TF-05` | `RC1`, `ES3` | `T-REL-02.5` | Giuseppe (`idUtente = 1L`) | Marianna (`idUtente = 2L`) | Attiva `Giuseppe -> Marianna` (`SEGUITO`); assente `Marianna -> Giuseppe` | Come `TF-01` per `findById` e `findByOrigineAndTipo`; `doThrow(new DataIntegrityViolationException("Errore DB")).when(relazioneRepository).delete(relazioneGiuseppeMarianna)` | `ES-ERR-NON-RECIPROCA` |
| `TF-06` | `RC2`, `ES3` | `T-REL-02.6` | Giuseppe (`idUtente = 1L`) | Marianna (`idUtente = 2L`) | Attive `Giuseppe -> Marianna` (`SEGUITO`) e `Marianna -> Giuseppe` (`SEGUITO`) | Come `TF-05` | `ES-ERR-RECIPROCA` |

---

## 5. Fuori Ambito (non coperto da questi test unit)

- Aggiornamento visivo o testo dei pulsanti `"Segui"` / `"Segui già"` sull'interfaccia `SchedaProfilo`.
- Assenza di modale o richiesta di conferma a video (`REQ-NF-USA-03`).
- Visualizzazione o ricaricamento del feed principale (`Home`, `REQ-F-REL-03`, `REQ-NF-FUN-01`).
- Messaggi toast o avvisi a schermo (fatta eccezione per la verifica del testo `"Impossibile completare l'operazione. Riprova"` qualora esposto dall'eccezione o dall'oggetto di errore di dominio).
- Stato di autenticazione della sessione (`Accesso`, `UC-ACC-02`).
- Persistenza su database reale (`RelazioneRepository` su storage reale) e connessione di rete reale.

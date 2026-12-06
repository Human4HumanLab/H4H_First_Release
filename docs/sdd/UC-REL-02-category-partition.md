# Category Partition — UC-REL-02 (Smettere di seguire un utente / Unfollow)

Fonte degli oracoli di test unit: `docs/rad/UC-REL-02.md` (v1.4.0, 25/10/2026) e `docs/modelli/class_diagram.puml` (non il codice sorgente applicativo).
Requisiti associati all'issue (`docs/requirements/REQ-REL-02 (1..7).md`):
- `REQ-REL-02 (1).md` (`REQ-F-REL-02`): smettere di seguire altri utenti (requisito funzionale diretto dell'azione).
- `REQ-REL-02 (7).md` (`REQ-F-REL-01`): seguire altri utenti (precondizione di relazione di following).
- `REQ-REL-02 (6).md` (`REQ-NF-USA-03`): requisito non funzionale sull'usabilità delle azioni di annullamento (fuori dal perimetro unit del metodo di servizio).
- `REQ-REL-02 (2).md` (`REQ-F-REL-03`) e `REQ-REL-02 (3).md` (`REQ-NF-FUN-01`): requisiti relativi alla visualizzazione/composizione del feed (fuori dal perimetro del singolo metodo `GestoreRelazioni.smettiDiSeguire`).
- `REQ-REL-02 (4).md` (`REQ-NF-SUP-01`) e `REQ-REL-02 (5).md` (`REQ-NF-SUP-02`): requisiti trasversali di tracciabilità/processo CI (non oracoli unit).

Livello di test: **Unit test** con **JUnit 5** e **Mockito** esclusivamente sui repository (`UtenteRepository`, `RelazioneRepository`).

---

## 1. Contesto Architetturale e Riferimenti

L'unità sotto test appartiene all'Application Logic Layer ed espone l'operazione di unfollow definita nel caso d'uso **UC-REL-02** (`docs/rad/UC-REL-02.md`, v1.4.0, 25/10/2026) e nel diagramma delle classi (`docs/modelli/class_diagram.puml`):

- **Unità sotto test:**
  - **Classe:** `GestoreRelazioni` (package `it.h4h.relazioni`)
  - **Metodo:** `public void smettiDiSeguire(Long idRichiedente, Long idTarget)` (annotato `@Transactional` nello strato applicativo)
  - **Eccezione di dominio su errore del repository:** `RelazioneException` con `MotivoRelazione.OPERAZIONE_FALLITA` (la mappatura sul messaggio `"Impossibile completare l'operazione. Riprova"` avviene in `RelazioniController` e non è oggetto del test unit su `GestoreRelazioni`).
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
- **Collaboratori simulati (Mockito):**
  - `UtenteRepository` (`it.h4h.storage.UtenteRepository`): `findById(Long id)` -> `Optional<Utente>` per risolvere richiedente (`idRichiedente`) e target (`idTarget`).
  - `RelazioneRepository` (`it.h4h.storage.RelazioneRepository`):
    - `findByOrigineAndTipo(Utente origine, TipoRelazione tipo)` -> `List<RelazioneUtente>` (filtrando per `getDestinazione().getIdUtente()` corrispondente all'ID del target).
    - `delete(RelazioneUtente relazione)` -> `void`.
- **Parametri e stato:**
  - **Input:** `Long idRichiedente`, `Long idTarget`.
  - **Stato / Ambiente simulato:** esistenza delle entità `Utente`, presenza della relazione `SEGUITO` verso il target, eventuale presenza della relazione inversa `SEGUITO` (che deve restare invariata), ed esito della chiamata `RelazioneRepository.delete(...)` (`ES1`, `ES2`, `ES3`).

---

## 2. Regole di Validazione, Dati di Riferimento ed Esiti Attesi

### Regole e vincoli derivati da RAD v1.4.0 e `class_diagram.puml`
- **Relazione orientata e non reciprocità:** l'azione di unfollow rimuove esclusivamente la relazione orientata `richiedente -> target` di tipo `TipoRelazione.SEGUITO` tramite `RelazioneRepository.delete(relazione)` (filtrata per destinazione). L'eventuale relazione inversa `target -> richiedente` non viene rimossa (`verify(..., never()).delete(...)` sulla relazione inversa).
- **Gestione errori del repository:** in caso di errore sollevato dal repository durante la rimozione (`ES2`, `ES3`), il metodo solleva `RelazioneException` con `getMotivo() == MotivoRelazione.OPERAZIONE_FALLITA` e non invoca `delete` sulla relazione inversa.
- **Casi di assenza / precondizioni (`B1`, `B2` nel modello e nella SDD):** qualora il richiedente o il target non risulti presente tramite `UtenteRepository.findById(Long)` (`B1`), oppure non risulti presente una relazione `SEGUITO` verso il target (`B2`), il metodo termina normalmente (`void`) senza sollevare eccezioni e senza invocare `RelazioneRepository.delete`.

### Dati di riferimento
- **Utente richiedente:** `Giuseppe` (`idUtente = 1L`; `Utente` non espone `setIdUtente(Long)`, quindi l'ID `1L` viene valorizzato sul campo `idUtente` dell'istanza tramite reflection/utility di test, usando un'istanza valida di `it.h4h.account.ImpostazioniUtente`).
- **Utente target:** `Marianna` (`idUtente = 2L`; `idUtente = 2L` valorizzato sul campo `idUtente` dell'istanza tramite reflection/utility di test, usando un'istanza valida di `it.h4h.account.ImpostazioniUtente`).

### Esiti ricorrenti (Oracoli)
- **`ES-OK-NON-RECIPROCA`:** `smettiDiSeguire(1L, 2L)` completa senza eccezioni; `relazioneRepository.delete(relazioneGiuseppeMarianna)` è invocato una volta; nessuna `delete` su relazioni inverse.
- **`ES-OK-RECIPROCA`:** `smettiDiSeguire(1L, 2L)` completa senza eccezioni; `relazioneRepository.delete(relazioneGiuseppeMarianna)` è invocato una volta; nessuna `delete` sulla relazione inversa `Marianna -> Giuseppe`.
- **`ES-ERR-NON-RECIPROCA`:** `smettiDiSeguire(1L, 2L)` lancia `RelazioneException` con `getMotivo() == MotivoRelazione.OPERAZIONE_FALLITA`; nessuna `delete` su relazioni inverse.
- **`ES-ERR-RECIPROCA`:** `smettiDiSeguire(1L, 2L)` lancia `RelazioneException` con `getMotivo() == MotivoRelazione.OPERAZIONE_FALLITA`; nessuna `delete` sulla relazione inversa `Marianna -> Giuseppe`.

---

## 3. Categorie, Scelte (Choices) e Vincoli

| Parametro / Ambiente | Categoria | Scelta | Codice | Vincolo / Note |
| :--- | :--- | :--- | :--- | :--- |
| Richiesta di unfollow (`idRichiedente`, `idTarget`) | Reciprocità della relazione | Il target non segue il richiedente | `RC1` | Relazione inversa assente |
| | | Il target segue a sua volta il richiedente | `RC2` | Relazione inversa presente e invariata |
| Ambiente (`RelazioneRepository`) | Esito della rimozione | Rimozione completata | `ES1` | `delete(...)` completa senza eccezioni |
| | | Errore di rete durante la rimozione | `ES2` | `delete(...)` lancia `DataAccessException` (es. `org.springframework.dao.QueryTimeoutException`) |
| | | Malfunzionamento DB durante la rimozione | `ES3` | `delete(...)` lancia `DataAccessException` (es. `org.springframework.dao.DataIntegrityViolationException`) |

---

## 4. Casi di Test Generati (Test Frames)

| Frame | Scelte | Test Case | Utente richiedente | Utente target | Relazione iniziale (`RelazioneUtente`) | Configurazione Mockito | Esito atteso |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TF-01` | `RC1`, `ES1` | `T-REL-02.1` | Giuseppe (`1L`) | Marianna (`2L`) | Attiva `Giuseppe -> Marianna` (`SEGUITO`); assente inversa | `findById(1L)` -> `Optional.of(giuseppe)`, `findById(2L)` -> `Optional.of(marianna)`, `findByOrigineAndTipo(giuseppe, SEGUITO)` -> `[relGiuseppeMarianna]`, `doNothing().when(relazioneRepository).delete(relGiuseppeMarianna)` | `ES-OK-NON-RECIPROCA` |
| `TF-02` | `RC2`, `ES1` | `T-REL-02.2` | Giuseppe (`1L`) | Marianna (`2L`) | Attive `Giuseppe -> Marianna` (`SEGUITO`) e `Marianna -> Giuseppe` (`SEGUITO`) | Come `TF-01` | `ES-OK-RECIPROCA` |
| `TF-03` | `RC1`, `ES2` | `T-REL-02.3` | Giuseppe (`1L`) | Marianna (`2L`) | Attiva `Giuseppe -> Marianna` (`SEGUITO`); assente inversa | Come `TF-01` per letture; `doThrow(new QueryTimeoutException("Errore di rete")).when(relazioneRepository).delete(relGiuseppeMarianna)` | `ES-ERR-NON-RECIPROCA` |
| `TF-04` | `RC2`, `ES2` | `T-REL-02.4` | Giuseppe (`1L`) | Marianna (`2L`) | Attive `Giuseppe -> Marianna` (`SEGUITO`) e `Marianna -> Giuseppe` (`SEGUITO`) | Come `TF-03` | `ES-ERR-RECIPROCA` |
| `TF-05` | `RC1`, `ES3` | `T-REL-02.5` | Giuseppe (`1L`) | Marianna (`2L`) | Attiva `Giuseppe -> Marianna` (`SEGUITO`); assente inversa | Come `TF-01` per letture; `doThrow(new DataIntegrityViolationException("Errore DB")).when(relazioneRepository).delete(relGiuseppeMarianna)` | `ES-ERR-NON-RECIPROCA` |
| `TF-06` | `RC2`, `ES3` | `T-REL-02.6` | Giuseppe (`1L`) | Marianna (`2L`) | Attive `Giuseppe -> Marianna` (`SEGUITO`) e `Marianna -> Giuseppe` (`SEGUITO`) | Come `TF-05` | `ES-ERR-RECIPROCA` |

---

## 5. Fuori Ambito (non coperto dai test unit su `GestoreRelazioni.smettiDiSeguire`)

- Rendering o ricaricamento del feed (`REQ-F-REL-03`, `REQ-NF-FUN-01`, `HomeController` / `GestoreContenuti`): la rimozione della relazione di following su `RelazioneRepository` è il presupposto a livello di dominio/persistenza, mentre la visualizzazione del feed appartiene ai componenti/casi d'uso del feed e non è esposta da `GestoreRelazioni.smettiDiSeguire(Long, Long)`.
- Aggiornamento visivo o testo dei pulsanti `"Segui"` / `"Segui già"` nella vista profilo (`SchedaProfilo` / `RelazioniController`).
- Verifica UI del numero di passaggi di annullamento (`REQ-NF-USA-03`) e formattazione/invio del messaggio `"Impossibile completare l'operazione. Riprova"` in `RelazioniController`.
- Gestione della sessione di autenticazione (`UC-ACC-02`).
- Rollback transazionale su database reale e connessione di rete reale.

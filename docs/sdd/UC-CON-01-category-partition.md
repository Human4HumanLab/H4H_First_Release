# UC-CON-01: Pubblicazione post

## 1. Test Items

La presente sezione descrive gli elementi sottoposti a test, le dipendenze, i requisiti ambientali (inclusi *stub* e *driver*) e le procedure speciali per il caso d'uso **UC-CON-01: Pubblicazione post** (comprensivo del flusso di errore `3b` definito nel RAD), in coerenza con il requisito funzionale `REQ-F-CON-01` (priorità Alta) e i requisiti non funzionali `REQ-NF-USA-02` (priorità Alta, WCAG 2.2 AA), `REQ-NF-USA-07` e `REQ-NF-PER-01`.

### Test items
In conformità alla suddivisione architetturale in **package** definita nel diagramma dei package di progetto, il test verifica i seguenti package e la loro collaborazione:
- **Package `Interfaccia account`**: espone le viste dell'area autenticata e i componenti di interfaccia per la composizione e la pubblicazione di un post (form di pubblicazione, pulsante di accesso alla pubblicazione «Pubblica», pulsante «Invio» e avvisi di conferma o errore).
- **Package `Contenuti`**: gestisce la validazione del contenuto (assenza di contenuto vuoto e blocco dei formati non supportati secondo `REQ-NF-USA-07`) e la creazione e pubblicazione dell'entità `Post` (con eventuale `Immagine` allegata).
- **Package `Account`**: fornisce lo stato dell'utente autenticato, verificando che la sessione appartenga a un account attivo e non bannato.
- **Package `Storage`**: gestisce la memorizzazione dei post in memoria tramite *stub* durante la fase di test.

### Intercase dependencies
In coerenza con la pianificazione in fasi del Test Plan (**Fase 2** e **Fase 3**):
- **Indipendenza dalla Fase 2 (`TC-ACC-01` e `TC-ACC-02`) tramite stub/mock:** sul piano funzionale la pubblicazione presuppone un utente autenticato nel package `Account` (verificato in Fase 2); tuttavia, in fase di test, tale dipendenza non è bloccante: utilizzando uno *stub/mock* del package `Account` con sessione attiva pre-inizializzata, i casi di test di `UC-CON-01` risultano eseguibili in modo autonomo senza attendere il completamento di `TC-ACC-01` e `TC-ACC-02`.
- **Esecuzione parallela in Fase 3:** come stabilito dal Test Plan, `TC-CON-01` viene eseguito nella Fase 3 in parallelo ai casi di test dei package `Relazioni` (`TC-REL-01/02`) e `Benessere digitale` (`TC-BEN-01`).
- **Propedeuticità verso altri casi d'uso:** i post pubblicati tramite `Contenuti` costituiscono i dati di ingresso per la verifica della visualizzazione nel feed dei follower (`REQ-F-REL-03`).

### Environmental needs
- **Ambiente di esecuzione:** postazione desktop o laptop con browser aggiornato (Chrome o Firefox) dotato di DevTools per il monitoraggio di rete/tempi e la verifica di accessibilità.
- **Stub (simulazione dei package di supporto e persistenza):**
  - *stub* in memoria del package `Storage` per la persistenza dei post, inizialmente vuoto prima di ogni caso di test (`TC-CON-01-01`–`TC-CON-01-05`);
  - *stub* / stato sessione pre-inizializzato del package `Account` con almeno un utente autenticato attivo (`bannato = false`).
- **Driver (guida ed esecuzione dei test):** *test driver* (harness di test o script di interazione UI) che guida il package `Interfaccia account` verso il package `Contenuti`, simulando le azioni dell'utente e verificando gli oracoli sullo stato degli stub.
- **File campione sul dispositivo di test:** almeno un'immagine in formato supportato (es. `paesaggio.jpg`) e un file in formato non supportato (es. `documento.pdf`).

### Special procedural requirements
- **Isolamento e ripristino dello stato:** al termine di ciascun caso di test, il driver ripristina lo stato iniziale del database, evitando interferenze tra prove successive.
- **Verifica trasversale dei requisiti non funzionali (RAD):** fermo restando che nei *Trade-Off* dell'SDD le prestazioni (`DG-7`) sono subordinate a privacy e sicurezza (`DG-2`, `DG-3`), durante la sessione di test si verifica trasversalmente che:
  1. i file non supportati siano bloccati (`REQ-NF-USA-07`);
  2. interfaccia e messaggi siano accessibili secondo WCAG 2.2 AA (`REQ-NF-USA-02`);
  3. i tempi di risposta risultino compatibili con la soglia di 2 secondi al 95° percentile (`REQ-NF-PER-01`).

---

## 2. Category Partition Analysis

La tabella seguente riporta i parametri di input, le categorie e le relative scelte individuate mediante il metodo Category Partition a partire dalle specifiche di `UC-CON-01`, dal requisito `REQ-F-CON-01`, da `REQ-NF-USA-07` e dallo scenario `SC-CON-01.1` del RAD.

- **Parametri:** testo del post, immagine (presenza e formato).
- **Oggetti dell'ambiente:** database, `Account` (sessione autenticata), `Post`, `Interfaccia account`.

| Parametro | Categoria | Scelta | Codice | Vincolo |
| :--- | :--- | :--- | :---: | :--- |
| Testo del post | Contenuto testuale | Testo assente (vuoto) | `TE1` | `[property testo_vuoto]` |
| | | Testo valido non vuoto | `TE2` | |
| Immagine | Presenza immagine | Nessuna immagine caricata | `IM1` | `[property no_img]` |
| | | Immagine caricata (singola immagine) | `IM2` | `[property has_img]` |
| | Formato immagine | Formato supportato (JPG/PNG) | `FI1` | `[if has_img]` |
| | | Formato non supportato (diverso da JPG/PNG) | `FI2` | `[if has_img] [error]` |

> **Nota.** La condizione di utente autenticato è garantita come pre-condizione dalla dipendenza con la Fase 2 (package `Account`). È stata esclusa la distinzione ridondante tra JPG e PNG (accorpata in `FI1`), ottenendo 5 test frame essenziali e coerenti con tutte le combinazioni ammesse.

---

## 3. Test Frames and Oracle

Dalla combinazione delle scelte della Category Partition, nel rispetto dei vincoli `[property]`, `[if]` ed `[error]`, derivano i seguenti **5 test frame** univoci con il rispettivo oracolo atteso.

| Test frame | Test case | Combinazione di scelte | Oracolo |
| :--- | :--- | :--- | :--- |
| `TF-CON-01-01` | `TC-CON-01-01` | `TE1, IM1` | Il sistema rileva che il contenuto è vuoto, mostra un messaggio di errore e mantiene l'utente sul form di pubblicazione; nessun post viene salvato nel database. |
| `TF-CON-01-02` | `TC-CON-01-02` | `TE2, IM1` | Il sistema pubblica il post testuale nel database, mostra un messaggio di conferma e reindirizza l'utente alla pagina principale; il post è visibile sul profilo. |
| `TF-CON-01-03` | `TC-CON-01-03` | `TE1, IM2, FI1` | Il sistema pubblica il post con la sola immagine in formato supportato nel database, mostra un messaggio di conferma e reindirizza alla pagina principale; il post è visibile sul profilo. |
| `TF-CON-01-04` | `TC-CON-01-04` | `TE2, IM2, FI1` | Il sistema pubblica il post con immagine in formato supportato e didascalia nel database, mostra un messaggio di conferma e reindirizza alla pagina principale; il post è visibile sul profilo. |
| `TF-CON-01-05` | `TC-CON-01-05` | `TE2, IM2, FI2` | Il sistema blocca la pubblicazione del file non supportato (diverso da JPG/PNG), mostra un avviso di errore, rimuove il file allegato e mantiene l'utente sul form; nessun post viene memorizzato nel database. |

---

## 4. Test Cases

### TC-CON-01-01: Pubblicazione di un contenuto vuoto
| Campo | Dettaglio |
| :--- | :--- |
| **Identificativo** | `TC-CON-01-01` |
| **Test frame** | `TF-CON-01-01` |
| **Requisiti verificati** | `REQ-F-CON-01` |
| **Pre-condizioni** | L'utente autenticato dispone di una sessione valida nel package `Account` e si trova sulla pagina principale; il database non contiene post precedenti. |
| **Dati di input** | Testo: *(vuoto)*. Immagine (file): *(nessun file caricato)*. |
| **Flusso di eventi** | 1. Alberto, utente autenticato, dalla pagina principale clicca sul pulsante «Pubblica».<br>2. Il sistema reindirizza Alberto al form di pubblicazione (package `Interfaccia account`).<br>3. Alberto lascia vuoti i campi del form.<br>4. Alberto clicca sul pulsante «Invio».<br>5. Il package `Contenuti` verifica la validità del contenuto e rileva che il post è privo sia di testo sia di immagine. |
| **Oracolo** | Il sistema rileva che il contenuto è vuoto, mostra un messaggio di errore e mantiene Alberto sul form di pubblicazione; nessun post viene memorizzato nel database. |

### TC-CON-01-02: Pubblicazione di un post testuale
| Campo | Dettaglio |
| :--- | :--- |
| **Identificativo** | `TC-CON-01-02` |
| **Test frame** | `TF-CON-01-02` |
| **Requisiti verificati** | `REQ-F-CON-01` |
| **Pre-condizioni** | L'utente autenticato dispone di una sessione valida nel package `Account` e si trova sulla pagina principale; il database è inizialmente vuoto. |
| **Dati di input** | Testo: «Tantissimi auguri a mio zio che oggi compie 67 anni!!». Immagine (file): *(nessun file caricato)*. |
| **Flusso di eventi** | 1. Giulia, utente autenticata, dalla pagina principale clicca sul pulsante «Pubblica».<br>2. Il sistema reindirizza Giulia al form di pubblicazione (package `Interfaccia account`).<br>3. Giulia compila il form inserendo il testo indicato.<br>4. Giulia clicca sul pulsante «Invio».<br>5. Il package `Contenuti` valida il contenuto e delega al database il salvataggio del nuovo `Post`. |
| **Oracolo** | Il sistema pubblica il post testuale nel database, mostra un messaggio di conferma e reindirizza Giulia alla pagina principale; il post risulta visibile sul profilo. |

### TC-CON-01-03: Pubblicazione di un post con sola immagine supportata
| Campo | Dettaglio |
| :--- | :--- |
| **Identificativo** | `TC-CON-01-03` |
| **Test frame** | `TF-CON-01-03` |
| **Requisiti verificati** | `REQ-F-CON-01`, `REQ-NF-USA-07` |
| **Pre-condizioni** | L'utente autenticato dispone di una sessione valida nel package `Account` e si trova sulla pagina principale; il database è inizialmente vuoto. |
| **Dati di input** | Testo: *(vuoto)*. Immagine (file): `paesaggio.jpg` (formato supportato JPG/PNG). |
| **Flusso di eventi** | 1. Alberto, utente autenticato, dalla pagina principale clicca sul pulsante «Pubblica».<br>2. Il sistema reindirizza Alberto al form di pubblicazione (package `Interfaccia account`).<br>3. Alberto carica l'immagine in formato supportato lasciando vuoto il campo testo.<br>4. Alberto clicca sul pulsante «Invio».<br>5. Il package `Contenuti` verifica che il formato dell'immagine sia supportato e salva il nuovo `Post` con l'`Immagine` nel database. |
| **Oracolo** | Il sistema pubblica il post con sola immagine nel database, mostra un messaggio di conferma e reindirizza Alberto alla pagina principale; il post risulta visibile sul profilo. |

### TC-CON-01-04: Pubblicazione di un post con immagine supportata e didascalia
| Campo | Dettaglio |
| :--- | :--- |
| **Identificativo** | `TC-CON-01-04` |
| **Test frame** | `TF-CON-01-04` |
| **Requisiti verificati** | `REQ-F-CON-01`, `REQ-NF-USA-07` (rif. `SC-CON-01.1`) |
| **Pre-condizioni** | L'utente autenticato dispone di una sessione valida nel package `Account` e si trova sulla pagina principale; il database è inizialmente vuoto. |
| **Dati di input** | Testo: «My View». Immagine (file): `paesaggio.jpg` (formato supportato JPG/PNG). |
| **Flusso di eventi** | 1. Alberto, utente autenticato, dalla pagina principale clicca sul pulsante «Pubblica».<br>2. Il sistema reindirizza Alberto al form di pubblicazione (package `Interfaccia account`).<br>3. Alberto carica l'immagine in formato supportato e inserisce la didascalia.<br>4. Alberto clicca sul pulsante «Invio».<br>5. Il package `Contenuti` verifica che testo e formato dell'immagine siano validi e salva il nuovo `Post` con l'`Immagine` nel database. |
| **Oracolo** | Il sistema pubblica il post con immagine e didascalia nel database, mostra un messaggio di conferma e reindirizza Alberto alla pagina principale; il post risulta visibile sul profilo. |

### TC-CON-01-05: Pubblicazione con file in formato non supportato
| Campo | Dettaglio |
| :--- | :--- |
| **Identificativo** | `TC-CON-01-05` |
| **Test frame** | `TF-CON-01-05` |
| **Requisiti verificati** | `REQ-NF-USA-07`; flusso di errore `3b` di `UC-CON-01` |
| **Pre-condizioni** | L'utente autenticato dispone di una sessione valida nel package `Account` e si trova sulla pagina principale; il database è inizialmente vuoto. |
| **Dati di input** | Testo: «Appunti della riunione di oggi.». Immagine (file): `documento.pdf` (formato PDF, non supportato). |
| **Flusso di eventi** | 1. Giuseppe, utente autenticato, dalla pagina principale clicca sul pulsante «Pubblica».<br>2. Il sistema reindirizza Giuseppe al form di pubblicazione (package `Interfaccia account`).<br>3. Giuseppe inserisce una didascalia valida e carica un file in formato non supportato (PDF).<br>4. Giuseppe clicca sul pulsante «Invio».<br>5. Il package `Contenuti` verifica il formato del file caricato e rileva che non corrisponde ai tipi supportati (JPG/PNG). |
| **Oracolo** | Il sistema blocca la pubblicazione del file non supportato (`REQ-NF-USA-07`), mostra un avviso di errore comunicando all'utente il tipo di file errato, rimuove il file allegato e mantiene Giuseppe sul form di pubblicazione; nessun post viene memorizzato nel database. |

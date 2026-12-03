# Category Partition — UC-REL-02 (Smettere di seguire un utente / Unfollow)

Fonte degli esiti attesi: `UC-REL-02`, `SC-REL-02.1`, `SC-REL-02.2`, `REQ-F-REL-01`, `REQ-F-REL-02`, `REQ-F-REL-03`, `REQ-NF-USA-03` (non il codice implementato).
Test a livello unit. Mockito solo sui repository (`RelazioneRepository`).

---

## 1. Contesto Architetturale e Riferimenti

Dall'analisi congiunta del caso d'uso **UC-REL-02** (*RAD*, v1.2.1), degli scenari (`SC-REL-02.1`, `SC-REL-02.2`), dei requisiti collegati (`REQ-F-REL-01`, `REQ-F-REL-02`, `REQ-F-REL-03`, `REQ-NF-USA-03`) e dell'architettura a tre livelli del sistema:

* **Flusso tra i componenti:** `SchedaProfilo` (*Interface layer*) $\rightarrow$ `GestoreRelazioni` (*Application logic layer*) $\rightarrow$ `RelazioneRepository` (*Storage layer*), operando sull'entità `RelazioneUtente`.
* **Unità sotto test:**
  * **Classe:** `GestoreRelazioni` (*Application logic layer*; `[DA DECIDERE: package Java completo della classe GestoreRelazioni nel class model]`)
  * **Metodo:** `[DA DECIDERE: firma esatta del metodo di unfollow in GestoreRelazioni (nome metodo, tipi dei parametri, tipo di ritorno, eccezioni dichiarate)]`
  * **Errore di validazione / esecuzione:** `[DA DECIDERE: tipo di eccezione o oggetto di risultato restituito/lanciato in caso di errore di rete o malfunzionamento del database]`
* **Collaboratori simulati (Mockito):**
  * **`RelazioneRepository`** (*Storage layer*; `[DA DECIDERE: package Java completo di RelazioneRepository]`):
    * `[DA DECIDERE: metodo/i di rimozione e lettura relazione in RelazioneRepository e relative firme]`
    * Configurazione per `ES1` (rimozione completata): `[DA DECIDERE: stub/comportamento configurato su RelazioneRepository senza errori]`
    * Configurazione per `ES2` (errore di rete durante la rimozione): `[DA DECIDERE: eccezione o comportamento simulato su RelazioneRepository per errore di rete]`
    * Configurazione per `ES3` (malfunzionamento del database durante la rimozione): `[DA DECIDERE: eccezione o comportamento simulato su RelazioneRepository per malfunzionamento del database]`
* **Parametri di Input:**
  * Richiesta di unfollow composta dall'identificativo dell'utente richiedente autenticato e dall'identificativo dell'utente target.
* **Condizioni di Ambiente / Stato del Sistema:**
  * Relazione orientata `RelazioneUtente` tra utente richiedente e utente target (con verifica di eventuale reciprocità inversa).
  * Esito dell'operazione di rimozione sullo Storage Layer (`RelazioneRepository`).

---

## 2. Regole di Validazione e Dati di Riferimento

### Regole di validazione
* **Condizione d'ingresso (`UC-REL-02`, `REQ-F-REL-01`):** l'utente richiedente è autenticato e segue attualmente l'utente target (`RelazioneUtente` attiva).
* **Non reciprocità della relazione (`UC-REL-02`, glossario RAD):** la relazione di following (`RelazioneUtente`) è orientata; l'unfollow dell'utente richiedente verso l'utente target rimuove esclusivamente la relazione orientata verso il target e non altera un'eventuale relazione inversa dell'utente target verso l'utente richiedente.
* **Assenza di conferma (`UC-REL-02` Note, `REQ-NF-USA-03`):** l'operazione di unfollow è immediata e non richiede passaggi di conferma aggiuntivi.
* **Messaggio di errore esatto in caso di fallimento (`SC-REL-02.2`, `TC-REL-02` Sez. 2.3–2.4):** `"Impossibile completare l'operazione. Riprova"`.

### Dati di riferimento
* **Utente richiedente:** `Giuseppe` (`[DA DECIDERE: identificativo/ID concreto di Giuseppe]`)
* **Utente target:** `Marianna` (`[DA DECIDERE: identificativo/ID concreto di Marianna]`)

### Esiti ricorrenti
* **`ES-OK-NON-RECIPROCA`:** rimozione della relazione `RelazioneUtente` (`Giuseppe -> Marianna`) completata tramite `RelazioneRepository`; nessuna relazione `Marianna -> Giuseppe` presente. `[DA DECIDERE: valore di ritorno o assenza di eccezione attesa]`
* **`ES-OK-RECIPROCA`:** rimozione della relazione `RelazioneUtente` (`Giuseppe -> Marianna`) completata tramite `RelazioneRepository`; la relazione inversa `Marianna -> Giuseppe` resta invariata. `[DA DECIDERE: valore di ritorno o assenza di eccezione attesa]`
* **`ES-ERR-NON-RECIPROCA`:** operazione annullata a fronte dell'errore simulato su `RelazioneRepository`; la relazione `Giuseppe -> Marianna` resta invariata, nessuna relazione `Marianna -> Giuseppe` presente, errore/esito associato a `"Impossibile completare l'operazione. Riprova"`. `[DA DECIDERE: eccezione o oggetto di errore asseribile a livello unit]`
* **`ES-ERR-RECIPROCA`:** operazione annullata a fronte dell'errore simulato su `RelazioneRepository`; sia la relazione `Giuseppe -> Marianna` sia la relazione `Marianna -> Giuseppe` restano invariate, errore/esito associato a `"Impossibile completare l'operazione. Riprova"`. `[DA DECIDERE: eccezione o oggetto di errore asseribile a livello unit]`

---

## 3. Definizione di Categorie, Scelte (Choices) e Vincoli

### Parametro: `Richiesta di unfollow (utente richiedente, utente target)`
* **Reciprocità della relazione (`RelazioneUtente`):**
  * Il target non segue l'utente richiedente (`RC1`)
  * Il target segue a sua volta l'utente richiedente (`RC2`)

### Ambiente: `RelazioneRepository (esito operazione)`
* **Esito della rimozione (`UC-REL-02` Passo 2 / Flusso di errore 2.1):**
  * Rimozione completata (`ES1`)
  * Errore di rete durante la rimozione (`ES2`)
  * Malfunzionamento del database durante la rimozione (`ES3`)

| Parametro | Categoria | Scelta | Codice | Vincolo |
| :--- | :--- | :--- | :--- | :--- |
| Richiesta di unfollow (utente richiedente, utente target) | Reciprocità della relazione | Il target non segue l'utente richiedente | `RC1` | |
| | | Il target segue a sua volta l'utente richiedente | `RC2` | |
| Ambiente / `RelazioneRepository` (esito operazione) | Esito della rimozione | Rimozione completata | `ES1` | |
| | | Errore di rete durante la rimozione | `ES2` | |
| | | Malfunzionamento del database durante la rimozione | `ES3` | |

---

## 4. Casi di Test Generati (Test Frames)

| Frame | Scelte | Test Case TCS | Utente richiedente | Utente target | Relazione iniziale (`RelazioneUtente`) | Configurazione `RelazioneRepository` (Mockito) | Esito atteso |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `TF-01` | `RC1`, `ES1` | `T-REL-02.1` | Giuseppe (`[DA DECIDERE: ID Giuseppe]`) | Marianna (`[DA DECIDERE: ID Marianna]`) | Attiva `Giuseppe -> Marianna`; assente `Marianna -> Giuseppe` | Rimozione completata con successo (`[DA DECIDERE: metodo e stub Mockito]`) | `ES-OK-NON-RECIPROCA` |
| `TF-02` | `RC2`, `ES1` | `T-REL-02.2` | Giuseppe (`[DA DECIDERE: ID Giuseppe]`) | Marianna (`[DA DECIDERE: ID Marianna]`) | Attive `Giuseppe -> Marianna` e `Marianna -> Giuseppe` | Rimozione completata con successo (`[DA DECIDERE: metodo e stub Mockito]`) | `ES-OK-RECIPROCA` |
| `TF-03` | `RC1`, `ES2` | `T-REL-02.3` | Giuseppe (`[DA DECIDERE: ID Giuseppe]`) | Marianna (`[DA DECIDERE: ID Marianna]`) | Attiva `Giuseppe -> Marianna`; assente `Marianna -> Giuseppe` | Errore di rete durante la rimozione (`[DA DECIDERE: eccezione/comportamento simulato su RelazioneRepository]`) | `ES-ERR-NON-RECIPROCA` |
| `TF-04` | `RC2`, `ES2` | `T-REL-02.4` | Giuseppe (`[DA DECIDERE: ID Giuseppe]`) | Marianna (`[DA DECIDERE: ID Marianna]`) | Attive `Giuseppe -> Marianna` e `Marianna -> Giuseppe` | Errore di rete durante la rimozione (`[DA DECIDERE: eccezione/comportamento simulato su RelazioneRepository]`) | `ES-ERR-RECIPROCA` |
| `TF-05` | `RC1`, `ES3` | `T-REL-02.5` | Giuseppe (`[DA DECIDERE: ID Giuseppe]`) | Marianna (`[DA DECIDERE: ID Marianna]`) | Attiva `Giuseppe -> Marianna`; assente `Marianna -> Giuseppe` | Malfunzionamento del database durante la rimozione (`[DA DECIDERE: eccezione/comportamento simulato su RelazioneRepository]`) | `ES-ERR-NON-RECIPROCA` |
| `TF-06` | `RC2`, `ES3` | `T-REL-02.6` | Giuseppe (`[DA DECIDERE: ID Giuseppe]`) | Marianna (`[DA DECIDERE: ID Marianna]`) | Attive `Giuseppe -> Marianna` e `Marianna -> Giuseppe` | Malfunzionamento del database durante la rimozione (`[DA DECIDERE: eccezione/comportamento simulato su RelazioneRepository]`) | `ES-ERR-RECIPROCA` |

---

## 5. Fuori Ambito (non coperto da questi test unit)

* Aggiornamento visivo o testo dei pulsanti `"Segui"` / `"Segui già"` sull'interfaccia `SchedaProfilo`.
* Assenza di modale o richiesta di conferma a video (`REQ-NF-USA-03`).
* Visualizzazione o ricaricamento del feed principale (`Home`, `REQ-F-REL-03`, `REQ-NF-FUN-01`).
* Messaggi toast o avvisi a schermo (fatta eccezione per la verifica del testo `"Impossibile completare l'operazione. Riprova"` qualora esposto dall'eccezione o dall'oggetto di errore di dominio).
* Stato di autenticazione della sessione (`Accesso`, `UC-ACC-02`).
* Persistenza su database reale (`RelazioneRepository` su storage reale) e connessione di rete reale.
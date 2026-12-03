# Category Partition — UC-ACC-01 (Registrare un nuovo profilo)

## 1. Contesto Architetturale e Riferimenti

Dall'analisi congiunta del caso d'uso **UC-ACC-01** (*RAD*), dei requisiti collegati (`REQ-F-ACC-01`, `REQ-NF-SEC-02`, `REQ-NF-SEC-03`, `REQ-NF-SEC-04`) e dell'architettura **Three-tier** definita nell'*SDD*:

* **Flusso tra i componenti:** `Accesso` (*Interface Layer* / Browser) $\xrightarrow{\text{HTTPS}}$ `GestoreUtenti` (*Application Logic Layer* / Spring Boot `app.jar`) $\xrightarrow{\text{JDBC}}$ `UtenteRepository` (*Storage Layer* / MySQL Server `application_db` con engine transazionale **InnoDB**).
* **Parametri di Input (Form di Registrazione):**
  * `Nome`
  * `Cognome`
  * `Nickname`
  * `E-mail`
  * `Password`
  * `Azione Utente` (`Crea Account` / `Annulla`)
* **Condizioni di Ambiente / Stato del Sistema:**
  * `Stato E-mail su MySQL (application_db)` (univocità verificata da `UtenteRepository`)
  * `Canale Client-Server` (`HTTPS`)
  * `Connessione Storage (JDBC / MySQL InnoDB)` (integrità transazionale e rollback in caso di errore)

---

## 2. Definizione di Categorie, Scelte (Choices) e Vincoli

### Parametro: `Azione Utente`
* **Selezione nel form (`Accesso`):**
  * Conferma invio (`Crea Account`) `[property ConfermaInvio]`
  * Annullamento operazione (`Annulla`) `[single]`

### Parametro: `Nome`
* **Formato / Presenza (`[if ConfermaInvio]`):**
  * Vuoto / solo spazi `[error]`
  * Valido (stringa non vuota) `[property NomeValido]`

### Parametro: `Cognome`
* **Formato / Presenza (`[if ConfermaInvio]`):**
  * Vuoto / solo spazi `[error]`
  * Valido (stringa non vuota) `[property CognomeValido]`

### Parametro: `Nickname`
* **Formato / Presenza (`[if ConfermaInvio]`):**
  * Vuoto / solo spazi `[error]`
  * Valido (stringa non vuota) `[property NicknameValido]`

### Parametro: `E-mail`
* **Formato sintattico (`[if ConfermaInvio]`):**
  * Vuota `[error]`
  * Formato non valido (es. assenza `@`, dominio mancante/errato) `[error]`
  * Formato valido `[property EmailFormatoValido]`

### Ambiente: `Stato E-mail su MySQL (UtenteRepository)`
* **Univocità (`REQ-F-ACC-01`, `[if ConfermaInvio and EmailFormatoValido]`):**
  * Non presente in `application_db` (univoca) `[property EmailUnivoca]`
  * Già associata a un record `Utente` esistente `[error]`

### Parametro: `Password` (`REQ-NF-SEC-03`)
* **Presenza (`[if ConfermaInvio]`):**
  * Vuota `[error]`
* **Lunghezza (`[if ConfermaInvio]`):**
  * Inferiore a 8 caratteri (es. 7 caratteri — *boundary value*) `[error]`
  * Pari a 8 caratteri (*boundary value* valido) `[property LunghezzaOk]`
  * Superiore a 8 caratteri (es. 12 caratteri) `[property LunghezzaOk]`
* **Composizione caratteri (`[if ConfermaInvio and LunghezzaOk]`):**
  * Priva di lettera maiuscola `[error]`
  * Priva di carattere numerico `[error]`
  * Priva di simbolo speciale `[error]`
  * Conforme (almeno 1 maiuscola, 1 numero e 1 simbolo speciale) `[property PasswordValida]`

### Ambiente: `Canale Client-Server` (`REQ-NF-SEC-02`)
* **Protocollo di trasporto:**
  * Non cifrato (`HTTP`) `[error]`
  * Cifrato (`HTTPS`) `[property CanaleSicuro]`

### Ambiente: `Connessione Storage (JDBC / MySQL InnoDB)`
* **Stato del Database Server (`[if ConfermaInvio and EmailUnivoca and PasswordValida]`):**
  * Attivo e disponibile `[property DbOk]`
  * Errore di connessione JDBC / fallimento transazione InnoDB `[error]`

---

## 3. Casi di Test Generati (Test Frames)

| ID Test | Azione | Nome | Cognome | Nickname | E-mail (Formato) | Stato DB (`application_db`) | Password | Canale | Storage (JDBC/MySQL) | Esito Atteso |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-ACC-01.01** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Lunghezza = 8, Conforme | HTTPS | Attivo | **Successo:** `GestoreUtenti` valida i dati, calcola l'hash della password (nessuna password in chiaro nei log, `REQ-NF-SEC-04`), `UtenteRepository` esegue il commit su MySQL e mostra il messaggio di avvenuta registrazione. |
| **TC-ACC-01.02** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Lunghezza > 8, Conforme | HTTPS | Attivo | **Successo:** Profilo `Utente` creato e persistito correttamente su `application_db`, messaggio di conferma a schermo. |
| **TC-ACC-01.03** | Annulla | Qualsiasi | Qualsiasi | Qualsiasi | Qualsiasi | N/A | Qualsiasi | HTTPS | N/A | **Annullamento:** I dati immessi nel form `Accesso` vengono scartati senza invocare `GestoreUtenti`; ritorno alla pagina principale. |
| **TC-ACC-01.04** | Crea Account | Vuoto | Valido | Valido | Valida | N/A | Conforme | HTTPS | Attivo | **Errore:** Campo `Nome` evidenziato con messaggio contestuale, salvataggio interrotto. |
| **TC-ACC-01.05** | Crea Account | Valido | Vuoto | Valido | Valida | N/A | Conforme | HTTPS | Attivo | **Errore:** Campo `Cognome` evidenziato con messaggio contestuale, salvataggio interrotto. |
| **TC-ACC-01.06** | Crea Account | Valido | Valido | Vuoto | Valida | N/A | Conforme | HTTPS | Attivo | **Errore:** Campo `Nickname` evidenziato con messaggio contestuale, salvataggio interrotto. |
| **TC-ACC-01.07** | Crea Account | Valido | Valido | Valido | Vuota | N/A | Conforme | HTTPS | Attivo | **Errore:** Campo `E-mail` evidenziato, salvataggio interrotto. |
| **TC-ACC-01.08** | Crea Account | Valido | Valido | Valido | Formato errato | N/A | Conforme | HTTPS | Attivo | **Errore:** Evidenziato campo `E-mail` con messaggio di formato non valido, restanti dati mantenuti nel form. |
| **TC-ACC-01.09** | Crea Account | Valido | Valido | Valido | Valida | Già in uso | Conforme | HTTPS | Attivo | **Errore:** `UtenteRepository` rileva duplicato; salvataggio interrotto, campo `E-mail` evidenziato e messaggio «Credenziali già in uso». |
| **TC-ACC-01.10** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Vuota | HTTPS | Attivo | **Errore:** Campo `Password` evidenziato, salvataggio interrotto. |
| **TC-ACC-01.11** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Lunghezza < 8 (es. 7) | HTTPS | Attivo | **Errore:** Messaggio contestuale per lunghezza minima (< 8 caratteri) non rispettata; altri dati mantenuti. |
| **TC-ACC-01.12** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Lunghezza $\ge 8$, no maiuscola | HTTPS | Attivo | **Errore:** Messaggio contestuale per assenza di lettera maiuscola (`REQ-NF-SEC-03`). |
| **TC-ACC-01.13** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Lunghezza $\ge 8$, no numero | HTTPS | Attivo | **Errore:** Messaggio contestuale per assenza di carattere numerico (`REQ-NF-SEC-03`). |
| **TC-ACC-01.14** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Lunghezza $\ge 8$, no simbolo | HTTPS | Attivo | **Errore:** Messaggio contestuale per assenza di simbolo speciale (`REQ-NF-SEC-03`). |
| **TC-ACC-01.15** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Conforme | HTTP | Attivo | **Errore Sicurezza:** Richiesta non cifrata rifiutata o reindirizzata su canale cifrato `HTTPS` (`REQ-NF-SEC-02`). |
| **TC-ACC-01.16** | Crea Account | Valido | Valido | Valido | Valida | Univoca | Conforme | HTTPS | Errore JDBC/DB | **Errore Sistema:** Rollback automatico della transazione InnoDB, nessun profilo parziale creato e avviso di errore a schermo (`DG-3` / `DG-4`). |
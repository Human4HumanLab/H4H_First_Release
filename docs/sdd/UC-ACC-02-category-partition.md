# Category Partition — UC-ACC-02 (Login utente per accesso)

## 1. Contesto architetturale e riferimenti

Il caso d'uso **UC-ACC-02** consente a un utente in stato **Guest**, già in possesso di un account, di autenticarsi nella piattaforma Human 4 Human tramite indirizzo e-mail e password. Il flusso prevede l'avvio di una sessione standard oppure persistente; dalla schermata di accesso è inoltre possibile avviare il flusso alternativo «Password dimenticata».

L'analisi è basata sulla sezione UC-ACC-02 del TCS fornito e sui riferimenti in essa indicati:

- `UC-ACC-02` — Login utente per accesso.
- `REQ-F-ACC-02` — autenticazione dell'utente.
- `REQ-F-ACC-05` — comportamento associato all'opzione «Mantieni accesso».
- `REQ-F-ACC-06` — ripristino password, avviato dal collegamento «Password dimenticata».
- `REQ-F-ADM-03` — riferimento allo stato di ban dell'account.
- `REQ-NF-SEC-01` — mascheramento della password nell'interfaccia.
- `REQ-NF-SEC-02` — utilizzo del canale HTTPS.
- `REQ-NF-SEC-04` — assenza di password in chiaro nei log.

### Componenti coinvolti

- **Interfaccia accesso** (*Interface Layer*): presenta i campi E-mail e Password, la casella opzionale «Mantieni accesso», il collegamento «Password dimenticata», il pulsante «Accedi» e i messaggi contestuali.
- **Account** (*Application Logic Layer*): valida sintatticamente i campi obbligatori, verifica la corrispondenza delle credenziali, controlla lo stato `bannato` e coordina l'avvio della sessione standard o persistente.
- **Storage** (*Storage Layer*): fornisce i dati degli account e il relativo stato. Per l'esecuzione dei test viene utilizzato uno stub in memoria.

### Ambiente di test

Lo stub del package `Storage` deve essere inizializzato con le seguenti fixture:

| Account | E-mail | Password di test | Stato |
|---|---|---|---|
| Account attivo | `marta.rossi@example.com` | `Marta!2026` | `bannato = false` |
| Account bannato | `achille.bianchi@example.com` | `Achille!2026` | `bannato = true` |

L'indirizzo `utente.inesistente@example.com` deve risultare assente dallo stub.

L'ambiente client prevede un browser aggiornato (Chrome, Firefox o Edge), supporto a cookie/storage di sessione, DevTools e accesso ai log applicativi. La comunicazione deve avvenire tramite HTTPS.

### Condizioni procedurali

- Ogni test inizia con l'utente in stato Guest, senza sessioni attive nel package `Account`.
- Prima di ogni esecuzione devono essere azzerati cookie e storage del browser, riportando l'utente alla schermata di Login.
- Per il test della sessione persistente è necessario chiudere completamente e riaprire il browser prima di verificare il mantenimento dell'autenticazione.
- Al termine dei test devono essere ispezionati i log applicativi per verificare che non contengano password in chiaro.
- Lo stub deve essere ripristinato allo stato iniziale prima di ogni esecuzione.

## 2. Definizione di categorie, scelte e vincoli

### Parametro: E-mail

**Formato e presenza:**

- Campo vuoto `[error]`
- Formato sintatticamente non valido, ad esempio `martarossi.it` `[error]`
- Formato valido, ma indirizzo non registrato `[property EmailInesistente]`
- Formato valido e indirizzo associato a un account registrato `[property EmailValida]`

### Parametro: Password

**Presenza:**

- Campo vuoto `[error]`
- Password valorizzata

**Corrispondenza con l'account:**

- Password non corrispondente a quella registrata `[if EmailValida] [error]`
- Password corretta per l'account individuato `[property PasswordCorretta]`

### Parametro: opzione «Mantieni accesso»

La scelta è applicabile solo dopo la verifica positiva delle credenziali:

- Non selezionata: avvio di una sessione standard `[if EmailValida and PasswordCorretta]`
- Selezionata: avvio di una sessione persistente `[if EmailValida and PasswordCorretta]`

### Azione alternativa: «Password dimenticata»

- Selezione del collegamento «Password dimenticata» `[single]`

L'azione avvia il flusso di recupero password associato a `REQ-F-ACC-06`.

### Ambiente: stato dell'account

Lo stato dell'account viene controllato dopo la verifica delle credenziali:

- Account attivo (`bannato = false`) `[if EmailValida and PasswordCorretta]`
- Account bannato (`bannato = true`) `[if EmailValida and PasswordCorretta] [error]`

### Ambiente: requisiti di sicurezza dell'interfaccia e della comunicazione

- Password mascherata di default nell'interfaccia; la visualizzazione è attivabile tramite l'apposita icona `[single]`
- Trasmissione delle richieste su HTTPS `[single]`
- Assenza di password in chiaro nei log applicativi `[single]`

Questi controlli sono riferiti rispettivamente a `REQ-NF-SEC-01`, `REQ-NF-SEC-02` e `REQ-NF-SEC-04`.

### Vincoli di combinazione

- Le scelte di errore relative a e-mail o password vuote/non valide producono test dedicati e non vengono combinate con lo stato dell'account o con l'opzione «Mantieni accesso».
- La verifica della password rispetto all'account presuppone un indirizzo e-mail valido e registrato (`EmailValida`).
- L'opzione «Mantieni accesso» e il controllo dello stato dell'account sono significativi solo dopo la verifica positiva delle credenziali.
- L'azione «Password dimenticata» è trattata come flusso alternativo indipendente dal normale tentativo di autenticazione.
- I controlli di sicurezza sono verificati nel test frame dedicato al flusso alternativo, così come strutturato nel TCS di riferimento.

## 3. Casi di test generati (Test Frames)

L'applicazione delle scelte e dei vincoli riportati produce gli 8 test frame definiti per UC-ACC-02.

| ID Test | E-mail | Password | Mantieni accesso | Stato account | Azione alternativa / sicurezza | Esito atteso |
|---|---|---|---|---|---|---|
| **TC-ACC-02-01** | Valida e registrata | Corretta | Non selezionata | Attivo | — | **Successo:** autenticazione, creazione di una sessione standard e reindirizzamento alla Home. |
| **TC-ACC-02-02** | Valida e registrata | Corretta | Selezionata | Attivo | — | **Successo:** autenticazione e sessione persistente; l'utente resta autenticato dopo la chiusura e la riapertura del browser. |
| **TC-ACC-02-03** | Vuota e/o Password vuota | Vuota e/o valorizzata | N/A | N/A | — | **Errore:** accesso impedito, nessuna sessione avviata e messaggio «Campi credenziali incompleti e/o vuoti». |
| **TC-ACC-02-04** | Formato non valido | Valorizzata | N/A | N/A | — | **Errore:** il controllo sintattico fallisce, il campo E-mail viene segnalato e non viene avviata alcuna sessione. |
| **TC-ACC-02-05** | Valida ma non registrata | Valorizzata | N/A | N/A | — | **Errore:** account non trovato, accesso impedito e messaggio di incongruenza delle credenziali. |
| **TC-ACC-02-06** | Valida e registrata | Errata | N/A | Account attivo | — | **Errore:** credenziali non corrispondenti, nessuna sessione avviata e permanenza nella schermata di Login. |
| **TC-ACC-02-07** | Valida e registrata | Corretta | N/A | Bannato | — | **Errore:** il sistema rileva `bannato = true`, impedisce l'accesso e informa l'utente del ban. |
| **TC-ACC-02-08** | N/A | Inserita nell'interfaccia per la verifica di sicurezza | N/A | N/A | «Password dimenticata»; verifiche UI, HTTPS e log | **Flusso alternativo e sicurezza:** password mascherata di default, trasmissione HTTPS, assenza della password in chiaro nei log e reindirizzamento alla pagina di recupero. |

## 4. Specifica dei test frame e degli oracoli

### TF-ACC-02-01 — Login positivo con sessione standard

- **Combinazione:** e-mail valida e registrata (`E4`), password corretta (`P3`), «Mantieni accesso» non selezionata (`M1`), account attivo (`S1`).
- **Dati:** `marta.rossi@example.com` / `Marta!2026`.
- **Oracolo:** il package `Account` valida i campi, verifica le credenziali, inizializza una sessione standard e reindirizza l'utente alla Home in stato autenticato.

### TF-ACC-02-02 — Login positivo con sessione persistente

- **Combinazione:** e-mail valida e registrata (`E4`), password corretta (`P3`), «Mantieni accesso» selezionata (`M2`), account attivo (`S1`).
- **Dati:** `marta.rossi@example.com` / `Marta!2026`.
- **Oracolo:** il sistema avvia una sessione persistente e reindirizza alla Home. Dopo la chiusura completa e la riapertura del browser, l'utente risulta ancora autenticato senza reinserire le credenziali.

### TF-ACC-02-03 — Login con campi vuoti o incompleti

- **Combinazione:** e-mail vuota (`E1`) oppure password vuota (`P1`).
- **Dati:** entrambi i campi vuoti; successivamente, e-mail `marta.rossi@example.com` con password vuota.
- **Oracolo:** in entrambi i tentativi l'accesso viene impedito, non viene avviata alcuna sessione e viene mostrato il messaggio «Campi credenziali incompleti e/o vuoti». L'utente rimane nella schermata di Login.

### TF-ACC-02-04 — Login con formato e-mail non valido

- **Combinazione:** e-mail con formato sintatticamente non valido (`E2`) e password valorizzata.
- **Dati:** `martarossi.example.com` / `Marta!2026`.
- **Oracolo:** il controllo sintattico fallisce prima della verifica nel database; il campo E-mail viene evidenziato con un messaggio di formato non valido e non viene creata alcuna sessione.

### TF-ACC-02-05 — Login con e-mail non registrata

- **Combinazione:** e-mail sintatticamente valida ma inesistente (`E3`), password valorizzata.
- **Dati:** `utente.inesistente@example.com` / `Password!2026`.
- **Oracolo:** il sistema rileva l'assenza dell'account, impedisce l'accesso senza avviare sessioni, mostra un messaggio di incongruenza delle credenziali e mantiene l'utente nella schermata di Login.

### TF-ACC-02-06 — Login con password errata

- **Combinazione:** e-mail valida e registrata (`E4`), password non corrispondente (`P2`).
- **Dati:** `marta.rossi@example.com` / `MartaSbagliata!99`.
- **Oracolo:** il confronto delle credenziali fallisce; il sistema impedisce la creazione della sessione, mostra il messaggio di incongruenza delle credenziali e lascia l'utente nella schermata di Login.

### TF-ACC-02-07 — Login con account bannato

- **Combinazione:** e-mail valida e registrata (`E4`), password corretta (`P3`), account bannato (`S2`).
- **Dati:** `achille.bianchi@example.com` / `Achille!2026`, con `bannato = true`.
- **Oracolo:** dopo la verifica delle credenziali il sistema rileva lo stato di ban, impedisce l'avvio della sessione, mostra un messaggio esplicito relativo al ban e mantiene l'utente nella schermata di accesso.

### TF-ACC-02-08 — Password dimenticata e controlli di sicurezza

- **Combinazione:** selezione del collegamento «Password dimenticata» (`A1`) e verifica dei controlli di sicurezza (`SEC1`).
- **Dati:** password di test `Marta!2026`; DevTools e log applicativi accessibili.
- **Oracolo:**
  1. La password è mascherata di default e diventa leggibile solo tramite l'icona di visualizzazione (`REQ-NF-SEC-01`).
  2. La richiesta di login è trasmessa tramite HTTPS (`REQ-NF-SEC-02`).
  3. La stringa `Marta!2026` non compare in chiaro nei log applicativi (`REQ-NF-SEC-04`).
  4. Selezionando «Password dimenticata», il sistema reindirizza alla pagina di recupero password (`REQ-F-ACC-06`).

## 5. Nota sulla copertura

La specifica comprende i due esiti positivi di autenticazione (sessione standard e persistente), i casi di errore relativi a campi incompleti, formato e-mail, account inesistente, password errata e account bannato, oltre al flusso alternativo di recupero password e ai controlli di sicurezza riportati nel TCS.

Il documento mantiene gli 8 test frame della sezione UC-ACC-02 del TCS di riferimento. In particolare, `TF-ACC-02-08` conserva l'accorpamento, già presente nella fonte, tra flusso «Password dimenticata» e verifiche di sicurezza: non vengono introdotti ulteriori test frame o comportamenti non documentati.

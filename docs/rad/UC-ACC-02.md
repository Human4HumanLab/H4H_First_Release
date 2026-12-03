#### Caso d'uso UC-ACC-02: Login utente per accesso

| | | | |
| :--- | :--- | :--- | :--- |
| **Identificativo** | UC-ACC-02 | **Data** | 25/10/2026 |
| **Nome del caso d'uso** | Login Utente per Accesso | | |
| **Versione** | 1.4.0 | **Autore** | AD |

| | |
| :--- | :--- |
| **Descrizione** | Viene effettuato l'accesso in piattaforma da parte di un utente Guest per poter essere autenticato univocamente tramite il controllo delle proprie credenziali. |
| **Attore Principale** | Guest |
| **Attori secondari** | N/A |
| **Entry Condition** | L'Utente si trova sulla schermata di login, e possiede un account realizzato durante la registrazione |
| **Exit condition (On success)** | L'Utente accede correttamente alla piattaforma e viene reindirizzato alla Home. |
| **Exit condition (On failure)** | L'Utente riceve una schermata di errore e rimane alla pagina di accesso per un'eventuale modifica o recupero credenziali. |
| **Rilevanza/User Priority** | Alta |
| **Frequenza stimata** | N/A |
| **Extension point** | N/A |
| **Generalization of** | N/A |

##### Flusso di Eventi Principale / Scenario N.1

| | | |
| :--- | :--- | :--- |
| 1 | **Guest:** | L'Utente inserisce e-mail e password nei campi appositamente richiesti e opzionalmente seleziona l'opzione "Mantieni accesso". |
| 2 | **Guest:** | L'utente clicca il pulsante presente "Accedi". |
| 3 | **Sistema:** | Il Sistema verifica che le credenziali dei campi obbligatori siano sintatticamente e strutturalmente corrette nelle regole degli standard prefissati. |
| 4 | **Sistema:** | Il Sistema controlla che le credenziali siano corrette e presenti. |
| 5 | **Sistema:** | Il Sistema autentica l'utente, avvia la sessione (configurando una sessione persistente se l'opzione "Mantieni accesso" è attiva) e reindirizza l'utente alla schermata Home. |

##### I Scenario/Flusso di eventi Alternativo: Password Dimenticata

| | | |
| :--- | :--- | :--- |
| 1a.1 | **Guest:** | L'Utente seleziona la voce "Password dimenticata". |
| 1a.2 | **Sistema:** | Il Sistema reindirizza l'Utente nella pagina di recupero password, inviando una e-mail per il reset. |
| 1a.3 | **Guest:** | L'Utente accede tramite il link fornito dal sistema per resettare la password. |
| 1a.4 | **Sistema:** | Il Sistema memorizza le nuove credenziali. |

##### I Scenario/Flusso di eventi di ERRORE: Campi vuoti/incompleti

| | | |
| :--- | :--- | :--- |
| 3a.1 | **Sistema:** | Il Sistema comunica all'Utente tramite una schermata "Campi credenziali incompleti e/o vuoti". |
| 3a.2 | **Sistema:** | Il Sistema si occupa di impedire l'accesso dal momento che non sono stati rispettati i formati delle credenziali. |
| 3a.3 | **Sistema:** | Il Sistema può fornire esempi di formati da rispettare e blocca l'utente dal poter accedere. |

##### II Scenario/Flusso di eventi di ERRORE: Credenziali Errate

| | | |
| :--- | :--- | :--- |
| 4a.1 | **Sistema:** | Il Sistema rileva l'inserimento errato delle credenziali dopo aver verificato le credenziali presenti. |
| 4a.2 | **Sistema:** | Il Sistema blocca l'accesso in sessione e fornisce a Schermo l'informazione appena elaborata riguardo un'incongruenza delle credenziali per l'Utente. |
| 4a.3 | **Guest:** | L'Utente è fermo alla schermata di accesso in attesa di inserire nuovamente credenziali. |

##### III Scenario/Flusso di eventi di ERRORE: Account Bannato

| | | |
| :--- | :--- | :--- |
| 4b.1 | **Sistema:** | Il Sistema, dopo aver verificato la correttezza delle credenziali, rileva che l'account dell'Utente è stato bannato da un Admin. |
| 4b.2 | **Sistema:** | Il Sistema blocca l'accesso senza avviare alcuna sessione e mostra a schermo un messaggio che informa l'Utente che il suo account è stato bannato. |
| 4b.3 | **Guest:** | L'Utente rimane sulla schermata di accesso e non può entrare nella piattaforma. |

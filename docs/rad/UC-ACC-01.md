# Caso d'uso UC-ACC-01: Registrare un nuovo profilo

| Campo | Valore | 
| ----- | ----- | 
| **Identificativo** | UC-ACC-01 | 
| **Nome del caso d'uso** | Registrare un nuovo profilo | 
| **Data** | 25/10/2026 | 
| **Versione** | 1.4.0 | 
| **Autore** | MI | 

## Dettagli del Caso d'Uso

| Attributo | Descrizione | 
| ----- | ----- | 
| **Descrizione** | Permette a un Guest di creare e attivare una nuova utenza nel sistema, attraverso l'inserimento di nome, cognome e nickname e di credenziali di accesso costituite da un indirizzo e-mail univoco e da una password. | 
| **Attore Principale** | Guest | 
| **Attori secondari** | N/A | 
| **Entry Condition** | L'utente si trova sulla pagina principale del sistema e non è autenticato con alcuna sessione attiva. | 
| **Exit condition (On success)** | Il profilo utente è stato correttamente memorizzato nel sistema con un indirizzo e-mail univoco; l'utenza risulta attiva e l'utente può autenticarsi presso il sistema. | 
| **Exit condition (On failure)** | Nessuna utenza viene registrata nel sistema; i dati immessi vengono scartati e lo stato del sistema rimane invariato. | 
| **Rilevanza/User Priority** | Alta | 
| **Frequenza stimata** | N/A | 
| **Extension point** | N/A | 
| **Generalization of** | N/A | 

## Flussi di Eventi

### Flusso di Eventi Principale / Scenario N.1

| Passo | Attore / Sistema | Azione | 
| ----- | ----- | ----- | 
| **1** | **Guest** | Seleziona l'opzione «Registrati» dalla pagina principale del sistema. | 
| **2** | **Sistema** | Presenta il modulo di registrazione, composto dai campi nome, cognome, nickname, e-mail e password, e rende disponibile il pulsante «Annulla». | 
| **3** | **Guest** | Compila i campi richiesti e preme il pulsante «Crea Account». | 
| **4** | **Sistema** | Verifica la correttezza dei dati inseriti per accertare che l'indirizzo e-mail fornito non sia già associato a un profilo esistente. | 
| **5** | **Sistema** | Memorizza il nuovo profilo utente e mostra a schermo il messaggio di avvenuta registrazione. | 

### I Scenario / Flusso di eventi di ERRORE: E-mail già in uso (mancata univocità)

| Passo | Attore / Sistema | Azione | 
| ----- | ----- | ----- | 
| **4a.1** | **Sistema** | Rileva, al passo 4, che l'indirizzo e-mail specificato è già associato a un profilo registrato. | 
| **4a.2** | **Sistema** | Interrompe la procedura di salvataggio, evidenzia il campo e-mail e mostra il messaggio «Credenziali già in uso». | 
| **4a.3** | **Guest** | Decide di non proseguire e preme il pulsante «Annulla». | 
| **4a.4** | **Sistema** | Scarta i dati inseriti e riporta l'utente alla pagina principale. | 

### II Scenario / Flusso di eventi di ERRORE: Formato dei dati o password non conformi

| Passo | Attore / Sistema | Azione | 
| ----- | ----- | ----- | 
| **4b.1** | **Sistema** | Rileva, al passo 4, che il formato dell'e-mail non è valido oppure che la password non rispetta i criteri minimi di robustezza definiti nei Special Requirements. | 
| **4b.2** | **Sistema** | Evidenzia i campi errati con appositi messaggi contestuali, mantiene i restanti dati già inseriti e richiede la correzione. | 
| **4b.3** | **Guest** | Corregge i dati non conformi e preme nuovamente «Crea Account». | 
| **4b.4** | **Sistema** | Il caso d'uso riprende dal passo 4 del Flusso Principale, rieseguendo la validazione. | 

## Note e Requisiti Speciali

* **Note:** N/A

* **Special Requirements:**

  * **[Sicurezza]** La password deve essere trasmessa tramite canale cifrato (HTTPS) e non deve mai comparire in chiaro nei log di sistema (`REQ-NF-SEC-02` e `REQ-NF-SEC-04`).

  * **[Sicurezza]** La password deve rispettare i seguenti criteri di sicurezza: lunghezza minima pari a 8 caratteri, contenente almeno una lettera maiuscola, un carattere numerico e un simbolo speciale (`REQ-NF-SEC-03`).

## Scenari di Riferimento

### SC-ACC-01.1: Indirizzo e-mail già presente
Luca, 34 anni, geometra, in pausa pranzo decide di iscriversi alla piattaforma dal tablet dello studio. Dalla pagina principale seleziona il pulsante «Registrati» e il Sistema gli mostra il modulo di registrazione. Luca inserisce nome e cognome, digita la propria e-mail e una password che rispetta i requisiti richiesti, poi preme «Crea Account». Il Sistema verifica la correttezza formale dei dati e interroga il Database per accertare l’univocità dell’indirizzo e-mail, rilevando che è già associato a un profilo registrato. Il Sistema interrompe quindi il salvataggio, evidenzia il campo e-mail e mostra il messaggio «Credenziali già in uso». Luca si accorge di aver già creato un profilo in passato, decide di non proseguire e preme il pulsante «Annulla». Il Sistema scarta i dati inseriti e lo riporta alla pagina principale.

### SC-ACC-01.2: Dati non conformi con correzione
Giulia, 41 anni, infermiera, a fine turno vuole creare il proprio profilo e apre la pagina principale dallo smartphone. Seleziona l’opzione «Registrati», compila il modulo con nome, cognome ed e-mail e sceglie come password «giulia2024», poi preme «Crea Account». Il Sistema esegue la validazione formale e rileva che la password non rispetta i criteri minimi di robustezza, perché priva di lettera maiuscola e di simbolo speciale. Il Sistema evidenzia il campo password con un messaggio contestuale, mantiene gli altri dati già inseriti e le chiede di correggere l’errore. Giulia modifica la password in «Giulia!2024» e preme di nuovo «Crea Account». Il Sistema ripete la validazione, che questa volta ha esito positivo, verifica l’univocità dell’e-mail e memorizza il nuovo profilo. Infine mostra a Giulia il messaggio di avvenuta registrazione.
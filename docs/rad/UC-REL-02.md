#### Caso d'uso UC-REL-02: Smettere di seguire un utente (Unfollow)

| | | | |
| :--- | :--- | :--- | :--- |
| **Identificativo** | UC-REL-02 | **Data** | 25/10/2026 |
| **Nome del caso d'uso** | Smettere di seguire un utente (Unfollow) | | |
| **Versione** | 1.4.0 | **Autore** | TG |

| | |
| :--- | :--- |
| **Descrizione** | Il sistema consente a un utente autenticato di smettere di seguire un altro utente, rimuovendolo dalla propria lista dei "seguiti" e interrompendo la visualizzazione dei suoi aggiornamenti nel feed |
| **Attore Principale** | Utente Autenticato (che desidera rimuovere il "segui") |
| **Attori secondari** | N/A |
| **Entry Condition** | L'utente segue attualmente l'utente target |
| **Exit condition (On success)** | La relazione di "following" viene interrotta. L'utente target viene rimosso dalla lista dei seguiti e il tasto torna su "Segui" |
| **Exit condition (On failure)** | Lo stato non subisce variazioni (l'utente risulta ancora tra i "seguiti"). Viene mostrato un messaggio di errore |
| **Rilevanza/User Priority** | Alta |
| **Frequenza stimata** | N/A |
| **Extension point** | N/A |
| **Generalization of** | N/A |

##### Flusso di Eventi Principale / Scenario N.1

| | | |
| :--- | :--- | :--- |
| 1 | **Utente Autenticato:** | Seleziona l'opzione "Segui già" (o "Unfollow") in corrispondenza del profilo dell'utente target |
| 2 | **Sistema:** | Registra l'azione e rimuove la relazione di "following" dal database |
| 3 | **Sistema:** | Aggiorna l'interfaccia mutando il pulsante in "Segui" |

##### I Scenario/Flusso di eventi di ERRORE: Mancata connessione

| | | |
| :--- | :--- | :--- |
| 2.1 | **Sistema:** | Durante l'esecuzione del passo 2, si verifica un errore di rete o del database |
| 2.2 | **Sistema:** | Il sistema annulla l'operazione, mostra il messaggio "Impossibile completare l'operazione. Riprova" e ripristina visivamente il tasto a "Segui già" |

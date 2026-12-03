#### Caso d'uso UC-BEN-01: Impostazione del limite d’uso giornaliero

| **Identificativo** | UC-BEN-01 | **Data** | 25/10/2026 |
| :--- | :--- | :--- | :--- |
| **Nome del caso d'uso** | Impostazione del limite d’uso giornaliero | | |
| **Versione** | 1.4.0 | **Autore** | SDM |

| | |
| :--- | :--- |
| **Descrizione** | L’utente definisce o modifica il tempo massimo giornaliero entro il quale vuole utilizzare il sistema. |
| **Attore Principale** | Utente autenticato |
| **Attori secondari** | N/A |
| **Entry Condition** | L’utente ha aperto le impostazioni di benessere digitale. |
| **Exit condition (On success)** | Il limite di tempo viene aggiornato in base alla richiesta; l’utente vede la conferma. |
| **Exit condition (On failure)** | Nessun limite nuovo salvato, resta quello precedente (altrimenti nessuno). |
| **Rilevanza/User Priority** | Alta |
| **Frequenza stimata** | N/A |
| **Extension point** | N/A |
| **Generalization of** | N/A |

##### Flusso di Eventi Principale / Main Scenario

| | | |
| :--- | :--- | :--- |
| 1 | **Utente:** | Apre la sezione "limite giornaliero" del sistema. |
| 2 | **Sistema:** | Mostra un'interfaccia per impostare il limite di tempo e, se presente, il limite attuale |
| 3 | **Utente:** | Seleziona il limite di tempo giornaliero che desidera tramite un'interfaccia apposita e conferma. |
| 4 | **Sistema:** | Salva il limite selezionato e mostra un messaggio di conferma. |

##### Flusso di eventi Alternativo: L'utente annulla

| | | |
| :--- | :--- | :--- |
| 3a.1 | **Utente:** | Annulla esplicitamente oppure chiude la sezione senza confermare. |
| 3a.2 | **Sistema:** | Non applica alcuna modifica e mantiene il limite precedente (se presente). |

##### Flusso di eventi Alternativo: L'utente rimuove il limite

| | | |
| :--- | :--- | :--- |
| 3b.1 | **Utente:** | Sceglie di rimuovere il limite e conferma. |
| 3b.2 | **Sistema:** | Elimina il limite e mostra un messaggio di conferma della rimozione. |

##### Flusso di eventi di ERRORE: Il salvataggio non va a buon fine

| | | |
| :--- | :--- | :--- |
| 4.1 | **Sistema:** | Mostra un avviso di errore e mantiene il limite precedente. |
| 4.2 | **Utente:** | Seleziona nuovamente il limite desiderato (ritorno al passo 3) oppure annulla (3a.1). |

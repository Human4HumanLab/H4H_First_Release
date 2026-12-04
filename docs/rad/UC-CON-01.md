### Caso d'uso UC-CON-01: Pubblicazione post

| | | | |
| :--- | :--- | :--- | :--- |
| **Identificativo** | UC-CON-01 | **Data** | 09/11/2026 |
| **Nome del caso d'uso** | Pubblicazione post | | |
| **Versione** | 1.4.0 | **Autore** | DR |

| | |
| :--- | :--- |
| **Descrizione** | L'utente può pubblicare contenuti che saranno visibili a tutti gli altri utenti che lo seguono. Questi contenuti possono essere un post testuale o immagini con testo allegato. |
| **Attore Principale** | Utente autenticato |
| **Attori secondari** | N/A |
| **Entry condition** | L'utente si trova nella homepage. |
| **Exit condition (On success)** | Il contenuto pubblicato sarà visibile sulla pagina profilo dell'utente. |
| **Exit condition (On failure)** | Il contenuto non è pubblicato. |
| **Rilevanza/User Priority** | Alta |
| **Frequenza stimata** | N/A |
| **Extension point** | N/A |
| **Generalization of** | N/A |

#### Flusso di Eventi Principale / Scenario N.1

| | | |
| :--- | :--- | :--- |
| 1 | **Utente autenticato:** | L'utente autenticato clicca sul bottone "Pubblica" |
| 2 | **Sistema:** | Reindirizza l'utente sul form di pubblicazione |
| 3 | **Utente autenticato:** | Inserisce il contenuto da pubblicare e preme "Invio" |
| 4 | **Sistema:** | Pubblica il contenuto e reindirizza l'utente alla pagina principale |

#### I Scenario/Flusso di eventi Alternativo: L'utente salva una bozza

| | | |
| :--- | :--- | :--- |
| 3a.1 | **Utente autenticato:** | L'utente inserisce il contenuto da pubblicare e cerca di tornare alla pagina principale |
| 3a.2 | **Sistema:** | Manda un avviso che chiede all'utente se intende salvare il contenuto inserito per pubblicarlo successivamente e presenta due bottoni: "Salva come Bozza" o "Elimina" |
| 3a.3 | **Utente autenticato:** | Sceglie l'opzione "Salva come Bozza" |
| 3a.4 | **Sistema:** | Salva il contenuto caricato in precedenza e reindirizza l'utente alla pagina principale |

#### I Scenario/Flusso di eventi di ERRORE: L'utente carica un file sbagliato

| | | |
| :--- | :--- | :--- |
| 3b.1 | **Utente autenticato:** | Carica un file diverso da quelli autorizzati e clicca il pulsante "Invio" |
| 3b.2 | **Sistema:** | Rileva che il formato del file non è supportato, solleva `IllegalArgumentException` con messaggio «Formato Errato», non salva il post, mostra il messaggio di errore, scarta il file allegato e mantiene l'utente sul form di pubblicazione. |

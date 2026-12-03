#### Caso d'uso UC-REL-01: Azione di segui da parte di utente autenticato

| | | | |
| :--- | :--- | :--- | :--- |
| **Identificativo** | UC-REL-01 | **Data** | 25/10/2026 |
| **Nome del caso d'uso** | Azione di segui da parte di utente autenticato | | |
| **Versione** | 1.4.0 | **Autore** | AC |

| | |
| :--- | :--- |
| **Descrizione** | Descrizione del flusso di eventi in cui incorre un utente autenticato che ha intenzione di seguire un account al quale è interessato. |
| **Attore Principale** | Utente autenticato |
| **Attori secondari** | N/A |
| **Entry Condition** | L'utente inizia la ricerca di un altro utente. |
| **Exit condition (On success)** | Il bottone atto al segui di un profilo cambierà da "Segui" a "Segui già". L'utente A che ha seguito l'utente B, avrà l'utente B nei suoi following. L'utente B avrà l'utente A nei suoi follower. |
| **Exit condition (On failure)** | All'utente che intende seguire un profilo apparirà una notifica contenente il tipo di errore verificatosi. La lista dei follower dell'utente B e la lista dei following dell'utente A non si aggiorneranno. Il bottone che permette l'azione non cambierà. |
| **Rilevanza/User Priority** | Alta |
| **Frequenza stimata** | N/A |
| **Extension point** | N/A |
| **Generalization of** | N/A |

##### Flusso di Eventi Principale / Scenario N.1

| | | |
| :--- | :--- | :--- |
| 1 | **Utente autenticato:** | Cerca il nome utente parziale o completo dell'account che ha intenzione di seguire. |
| 2 | **Sistema:** | Mostra a schermo una lista corrispondente ai profili con tali nome utente che si aggiorna ad ogni carattere messo in input dall'utente. |
| 3 | **Utente autenticato:** | Scandaglia la lista e clicca sul nome dell'utente d'interesse. |
| 4 | **Sistema:** | Mostra a schermo la pagina profilo dell'utente su cui Utente autenticato ha cliccato |
| 5 | **Utente autenticato:** | Clicca sul bottone del segui. |
| 6 | **Sistema:** | Adatta la home dell'utente che segue per permettere di vedere i post dell'utente seguito. Aggiorna le liste dei follower del seguito (aggiungendo alla lista chi segue) e dei following di chi segue (aggiungendo alla lista il seguito). |

##### I Scenario/Flusso di eventi Alternativo: Nome utente inesistente

| | | |
| :--- | :--- | :--- |
| 1a.1 | **Utente autenticato:** | Inserisce un nome utente che non corrisponde a nessun account esistente. |
| 1a.2 | **Sistema:** | Al posto della lista, mostra a schermo l'avviso che non esiste alcun account con tale nome utente. |

##### II Scenario/Flusso di eventi Alternativo: Visita dell'account senza passare dalla ricerca

| | | |
| :--- | :--- | :--- |
| 3a.1 | **Utente autenticato:** | Arriva alla pagina dell'utente tramite un link diretto oppure cliccando sul nome dell'utente da seguire dalla pagina della home. |
| 3a.2 | **Sistema:** | Mostra a schermo direttamente il profilo dell'utente di cui si vuole visitare l'account. |

##### I Scenario/Flusso di eventi di ERRORE: Account eliminato mentre si schiaccia il segui

| | | |
| :--- | :--- | :--- |
| 5a.1 | **Utente autenticato:** | Schiaccia il segui su un profilo ma il possessore dell'account ha appena eliminato quest'ultimo. |
| 5a.2 | **Sistema:** | Rileva l'avvenuta eliminazione dell'account, l'azione di segui e avvisa l'utente tramite una notifica che l'account non è più disponibile. |

##### II Scenario/Flusso di eventi di ERRORE: Account blocca mentre un altro schiaccia il segui

| | | |
| :--- | :--- | :--- |
| 5b.1 | **Utente autenticato:** | Schiaccia il segui su un profilo ma il possessore dell'account ha appena bloccato chi desidera seguirlo |
| 5b.2 | **Sistema:** | Rileva il blocco, rifiuta l'operazione di segui e mostra all'utente una notifica. Una volta che l'utente abbandona la pagina profilo, questa non sarà più visibile a meno di uno sblocco. |

##### III Scenario/Flusso di eventi di ERRORE: Utente bloccato durante la ricerca di un profilo

| | | |
| :--- | :--- | :--- |
| 3b.1 | **Utente autenticato:** | Trova l'utente d'interesse e clicca il suo nome. |
| 3b.2 | **Sistema:** | Rileva il blocco e se l'utente prova ad accedere alla pagina profilo mostra una notifica dell'account non disponibile. Non appena l'utente abbandona la sezione di ricerca l'account non sarà più visibile a meno di uno sblocco |

##### IV Scenario/Flusso di eventi di ERRORE: Utente precedentemente bloccato dall'account da seguire

| | | |
| :--- | :--- | :--- |
| 1b.1 | **Utente autenticato:** | Ricerca l'account per accedere al profilo dal quale è stato precedentemente bloccato. |
| 1b.2 | **Sistema:** | Rileva il blocco e non mostra l'account nella lista. |

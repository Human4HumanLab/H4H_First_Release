# Human 4 Human (H4H)

Human 4 Human è una piattaforma web sviluppata in Java con Spring Boot. La prima release contiene le funzionalità applicative di base per la gestione degli account, la pubblicazione di contenuti, le relazioni tra utenti e il benessere digitale. Il repository include inoltre documentazione di progetto, test automatici e un sistema di workflow GitHub Actions che supporta lo sviluppo tramite agenti AI.

> **Stato della release:** il codice applicativo è presente in `src/main/` e l'applicazione Spring Boot può essere avviata localmente. Alcune aree sono ancora da completare o consolidare: il database configurato è H2 in memoria, i test end-to-end Cypress sono disattivati per impostazione predefinita mentre i workflow agentici sono stati utilizzati come supporto al processo di sviluppo e revisione.

## Indice

- [Funzionalità](#funzionalità)
- [Tecnologie](#tecnologie)
- [Architettura e struttura](#architettura-e-struttura)
- [Mappa del codice sorgente](#mappa-del-codice-sorgente)
- [Modelli UML e tracciabilità dell'implementazione](#modelli-uml-e-tracciabilità-dellimplementazione)
- [Requisiti](#requisiti)
- [Download e installazione](#download-e-installazione)
- [Avvio dell'applicazione](#avvio-dellapplicazione)
- [Funzionalità applicative](#funzionalità-applicative)
- [Test e qualità](#test-e-qualità)
- [Utilizzo degli agenti AI nel processo di sviluppo](#utilizzo-degli-agenti-ai-nel-processo-di-sviluppo)
- [Configurazione e limiti noti](#configurazione-e-limiti-noti)
- [Documentazione](#documentazione)

## Funzionalità

La release implementa le seguenti aree:

| Area | Funzionalità presenti |
|---|---|
| Account e accesso | Registrazione, validazione dei dati, controllo di e-mail e nickname già utilizzati, password cifrata tramite BCrypt, login e gestione della sessione |
| Contenuti | Pubblicazione di post testuali, immagini o contenuti misti; validazione delle immagini JPG/PNG |
| Relazioni | Ricerca utenti per nickname, visualizzazione del profilo, azioni Segui e Smetti di seguire, controlli sulle relazioni di blocco |
| Feed | Visualizzazione dei post degli utenti seguiti, ordinati dal più recente |
| Benessere digitale | Impostazione, modifica e rimozione di un limite giornaliero di utilizzo; registrazione dei minuti e rilevamento del raggiungimento del limite |
| Interfaccia web | Pagine server-rendered con Thymeleaf per login, registrazione, home, profilo, ricerca, pubblicazione e impostazioni |
| Qualità del software | Test unitari, build Maven, report di copertura JaCoCo e configurazione per analisi SonarQube |
| Automazione dello sviluppo | Workflow GitHub Actions per pianificazione, implementazione, test, revisione e raccolta delle metriche degli agenti AI |

La presenza di una funzionalità nel codice non implica che sia già disponibile un ambiente pubblico o un servizio di produzione: questa repository fornisce il progetto da eseguire e configurare.

## Tecnologie

- **Java 17**
- **Spring Boot 3.5.0**
- **Spring MVC / Spring Web** per controller e richieste HTTP
- **Thymeleaf** per i template HTML
- **Spring Data JPA** per la persistenza
- **Spring Security** e **BCrypt** per la configurazione di sicurezza e l'hashing delle password
- **H2** come database in memoria per sviluppo e test
- **Maven** per dipendenze, build e test
- **JUnit 5, Mockito e Spring Security Test** per i test
- **JaCoCo** per la copertura del codice
- **SonarQube / SonarCloud** per l'analisi statica, se configurati
- **Cypress** per i test end-to-end, disattivati per default
- **GitHub Actions**, **Claude Code** e **OpenRouter** per i workflow agentici

Le versioni effettive sono definite in `pom.xml` e nei file di configurazione del repository.

## Architettura e struttura

L'applicazione segue una suddivisione per responsabilità e aree funzionali:

- `accesso`: controller web e form per registrazione, login e home.
- `account`: entità utente, impostazioni, esiti e gestione della sessione e degli account.
- `contenuti`: post, immagini, form e logica di pubblicazione.
- `relazioni`: relazioni tra utenti, ricerca, follow e unfollow.
- `bendig`: logica e controller per il limite di utilizzo giornaliero.
- `storage`: repository Spring Data JPA.
- `config`: configurazione Spring Security.

Struttura principale:

```text
.
├── .claude/                  # Modelli e skill degli agenti
├── .github/
│   ├── actions/               # Action riutilizzabili
│   └── workflows/             # CI e workflow agentici
├── docs/
│   ├── decisions/             # Decisioni architetturali
│   ├── modelli/               # Diagrammi UML/PlantUML
│   ├── rad/                   # Casi d'uso
│   ├── requirements/          # Requisiti
│   ├── sdd/                   # Specifiche e category partition
│   └── registri/              # Registri di tool, prompt e metriche
├── e2e/                       # Configurazione e test Cypress
├── scripts/                   # Script per metriche e tracciabilità
├── src/
│   ├── main/                  # Codice applicativo e risorse
│   └── test/                  # Test automatici Java
├── AGENTS.md                  # Regole condivise per agenti e sviluppatori
├── GUIDA.md                   # Guida operativa per il team
├── pom.xml                    # Configurazione Maven
└── README.md
```

## Mappa del codice sorgente

Il codice applicativo è organizzato nel package Java `it.h4h`, suddiviso in package funzionali. La mappa seguente riassume i principali file e le rispettive responsabilità presenti in `src/main/`.

```text
src/main/
├── java/it/h4h/
│   ├── H4HApplication.java           # Entry point Spring Boot
│   ├── accesso/
│   │   ├── FormLogin.java            # Dati del form di login
│   │   ├── FormRegistrazione.java    # Dati del form di registrazione
│   │   ├── HomeController.java       # Home e feed
│   │   ├── LoginController.java      # Richieste di autenticazione
│   │   └── RegistrazioneController.java # Creazione account
│   ├── account/
│   │   ├── Utente.java               # Entità utente
│   │   ├── ImpostazioniUtente.java   # Preferenze e impostazioni
│   │   ├── GestoreUtenti.java        # Logica di gestione account
│   │   ├── GestoreSessione.java      # Gestione sessione applicativa
│   │   ├── EsitoLogin.java           # Esito dell'autenticazione
│   │   ├── EsitoRegistrazione.java   # Esito della registrazione
│   │   ├── LoginException.java       # Eccezioni di login
│   │   ├── MotivoLogin.java          # Motivazioni dell'esito di login
│   │   └── Ruolo.java                # Ruoli utente
│   ├── bendig/
│   │   ├── BenessereController.java  # Endpoint del benessere digitale
│   │   ├── GestoreUtilizzo.java      # Logica di conteggio e limite
│   │   ├── UtilizzoGiornaliero.java  # Dati di utilizzo giornaliero
│   │   ├── AzioneLimite.java         # Azioni sul limite
│   │   └── EsitoLimite.java          # Esito delle operazioni sul limite
│   ├── config/
│   │   └── SecurityConfig.java       # Configurazione Spring Security
│   ├── contenuti/
│   │   ├── Post.java                 # Entità post
│   │   ├── Immagine.java             # Gestione dei dati immagine
│   │   ├── FormPubblicazione.java    # Dati del form di pubblicazione
│   │   ├── GestoreContenuti.java     # Logica dei contenuti
│   │   └── PubblicazioneController.java # Endpoint di pubblicazione
│   ├── relazioni/
│   │   ├── RelazioneUtente.java      # Entità relazione tra utenti
│   │   ├── TipoRelazione.java        # Tipologie di relazione
│   │   ├── MotivoRelazione.java      # Motivazioni/esiti delle relazioni
│   │   ├── RelazioneException.java   # Eccezioni delle relazioni
│   │   ├── GestoreRelazioni.java     # Logica follow e relazioni
│   │   └── RelazioniController.java  # Endpoint delle relazioni
│   └── storage/
│       ├── UtenteRepository.java     # Repository utenti
│       ├── PostRepository.java       # Repository post
│       └── RelazioneRepository.java  # Repository relazioni
└── resources/
    ├── application.properties       # Configurazione Spring Boot
    ├── static/                      # Risorse statiche
    └── templates/                   # Template Thymeleaf
        ├── login.html
        ├── registrazione.html
        ├── home.html
        ├── profilo.html
        ├── ricerca.html
        ├── pubblicazione.html
        ├── impostazioni.html
        └── fragments/
            └── benessere.html        # Frammento UI benessere digitale
```

In sintesi, `accesso` gestisce i flussi di ingresso e la home; `account` contiene il modello utente e la gestione dell'autenticazione/sessione; `contenuti` si occupa dei post; `relazioni` gestisce i rapporti tra utenti; `bendig` implementa il monitoraggio del tempo di utilizzo; `storage` espone i repository JPA; `config` contiene la configurazione di sicurezza. I template in `resources/templates/` costituiscono la vista server-rendered dell'applicazione.


## Modelli UML e tracciabilità dell'implementazione

I modelli di analisi e progettazione sono raccolti in `docs/modelli/`. Sono sorgenti PlantUML (`.puml`). In questa sezione sono inoltre inclusi diagrammi Mermaid visualizzabili direttamente su GitHub, così da rendere immediatamente consultabili le principali viste grafiche.

I diagrammi documentano la struttura prevista, le responsabilità dei componenti e alcuni flussi applicativi. Sono utilizzati insieme ai casi d'uso in `docs/rad/`, ai requisiti in `docs/requirements/` e alle specifiche di test in `docs/sdd/` per collegare analisi, progettazione e codice.

### Catalogo dei diagrammi

| Modello | File | Cosa descrive |
|---|---|---|
| Use Case Diagram | `docs/modelli/uc_diagram.puml` | Casi d'uso dei moduli Account, Relazioni, Contenuti, Benessere Digitale e Amministrazione, con relazioni include/extend |
| Actors Diagram | `docs/modelli/actors_diagram.puml` | Gerarchia degli attori Utente, Guest, Utente autenticato e Admin |
| Class Diagram | `docs/modelli/class_diagram.puml` | Classi di dominio e applicative, attributi, operazioni, associazioni e dipendenze |
| Package Diagram | `docs/modelli/package_diagram.puml` | Organizzazione dei package Java e dipendenze principali |
| Component Diagram | `docs/modelli/component_diagram.puml` | Componenti applicativi organizzati per livello: interfaccia, logica applicativa e storage |
| Deployment Diagram | `docs/modelli/deployment_diagram.puml` | Distribuzione logica tra dispositivo client, application server e database server |
| Sequence – Registrazione | `docs/modelli/sd_acc01.puml` | Interazione tra Guest, form di registrazione e controller |
| Sequence – Login | `docs/modelli/sd_acc02.puml` | Autenticazione, verifica delle credenziali tramite repository e BCrypt e avvio della sessione dopo esito positivo |
| Sequence – Benessere | `docs/modelli/sd_ben01.puml` | Lettura, modifica, conferma, annullamento e rimozione del limite giornaliero |
| Sequence – Pubblicazione | `docs/modelli/sd_con01.puml` | Validazione del contenuto, creazione di immagine e post e salvataggio tramite repository |

### Diagrammi visualizzati

I diagrammi seguenti sono riportati anche in formato Mermaid, così GitHub li visualizza direttamente come grafici nel README (oltre ai sorgenti PlantUML originali conservati in `docs/modelli/`). Le viste qui sotto sono una rappresentazione leggibile dei modelli della repository; per il dettaglio completo di attributi, metodi, molteplicità e note progettuali si rimanda ai file `.puml`.

#### Package Diagram

```mermaid
flowchart TB
    subgraph ACCESSO["it.h4h.accesso"]
        LC["LoginController"]
        FL["FormLogin"]
        RC["RegistrazioneController"]
        FR["FormRegistrazione"]
    end
    subgraph ACCOUNT["it.h4h.account"]
        GU["GestoreUtenti"]
        GS["GestoreSessione"]
        U["Utente"]
        IU["ImpostazioniUtente"]
        EL["EsitoLogin"]
        LE["LoginException"]
        ER["EsitoRegistrazione"]
    end
    subgraph STORAGE["it.h4h.storage"]
        UR["UtenteRepository"]
        PR["PostRepository"]
        RR["RelazioneRepository"]
    end
    subgraph CONFIG["it.h4h.config"]
        SC["SecurityConfig"]
        PE["PasswordEncoder / BCrypt"]
    end
    subgraph CONTENUTI["it.h4h.contenuti"]
        GC["GestoreContenuti"]
        PC["PubblicazioneController"]
        FP["FormPubblicazione"]
        P["Post"]
        I["Immagine"]
    end
    subgraph RELAZIONI["it.h4h.relazioni"]
        GR["GestoreRelazioni"]
        RUC["RelazioniController"]
        RU["RelazioneUtente"]
    end
    subgraph BEN["it.h4h.bendig"]
        BC["BenessereController"]
        GUT["GestoreUtilizzo"]
        UG["UtilizzoGiornaliero"]
    end
    ACCESSO --> ACCOUNT
    ACCOUNT --> STORAGE
    ACCOUNT --> CONFIG
    CONTENUTI --> STORAGE
    RELAZIONI --> STORAGE
    BEN --> STORAGE
    LC --> GS
    GU --> PE
```

#### Actors Diagram

```mermaid
flowchart BT
    U["Utente"]
    G["Guest"]
    UA["Utente autenticato"]
    A["Admin"]
    G -->|"specializza"| U
    UA -->|"specializza"| U
    A -->|"specializza"| UA
```

#### Class Diagram — vista sintetica delle classi implementate

```mermaid
classDiagram
    class Utente {
      +Long id
      +ImpostazioniUtente impostazioni
    }
    class ImpostazioniUtente
    class GestoreUtenti {
      +registra(...)
      +autentica(...)
    }
    class GestoreSessione {
      +avviaSessione(...)
      +getUtenteInSessione()
    }
    class Post {
      +testo
      +dataPubblicazione
    }
    class Immagine
    class GestoreContenuti {
      +pubblicaPost(...)
      +feedSeguiti(...)
    }
    class RelazioneUtente
    class GestoreRelazioni {
      +segui(...)
      +smettiDiSeguire(...)
      +ricercaUtenti(...)
    }
    class UtilizzoGiornaliero
    class GestoreUtilizzo {
      +impostaLimite(...)
      +registraMinuto(...)
    }
    class UtenteRepository
    class PostRepository
    class RelazioneRepository
    Utente *-- ImpostazioniUtente
    GestoreUtenti --> UtenteRepository
    GestoreSessione --> Utente
    GestoreContenuti --> PostRepository
    GestoreContenuti --> Post
    Post *-- Immagine
    GestoreRelazioni --> RelazioneRepository
    GestoreRelazioni --> RelazioneUtente
    GestoreUtilizzo --> UtilizzoGiornaliero
```

#### Sequence Diagram — login

```mermaid
sequenceDiagram
    actor Guest
    participant Form as FormLogin
    participant LC as LoginController
    participant GU as GestoreUtenti
    participant UR as UtenteRepository
    participant PE as PasswordEncoder (BCrypt)
    participant DB as Database
    participant GS as GestoreSessione

    Guest->>Form: inserisce email e password
    Form->>LC: login(email, password, mantieniAccesso)
    LC->>GU: autentica(...)
    GU->>UR: cerca utente per email
    UR->>DB: query account
    DB-->>UR: Utente / assente
    UR-->>GU: Optional<Utente>
    GU->>PE: matches(password, hash)
    PE-->>GU: esito confronto
    alt credenziali valide e account attivo
        GU-->>LC: EsitoLogin
        LC->>GS: avviaSessione(utente, persistente)
        GS-->>LC: sessione avviata
        LC-->>Form: redirect /home
        Form-->>Guest: Home
    else credenziali non valide o account bannato
        GU-->>LC: LoginException
        LC-->>Form: messaggio di errore
        Form-->>Guest: form con errore
    end
```

#### Sequence Diagram — pubblicazione di un post

```mermaid
sequenceDiagram
    actor Utente
    participant Form as FormPubblicazione
    participant PC as PubblicazioneController
    participant GC as GestoreContenuti
    participant Post
    participant Immagine
    participant Repo as PostRepository

    Utente->>Form: inserisce testo e/o immagine
    Form->>PC: inviaContenuto(testo, file)
    PC->>GC: pubblicaPost(autore, testo, file)
    GC->>GC: valida contenuto e formato
    alt contenuto valido
        opt immagine presente
            GC->>Immagine: crea immagine
            Immagine-->>GC: immagine
        end
        GC->>Post: crea post
        Post-->>GC: post
        GC->>Repo: save(post)
        Repo-->>GC: post salvato
        GC-->>PC: conferma pubblicazione
        PC-->>Form: mostra conferma
        Form-->>Utente: pubblicazione completata
    else contenuto non valido
        GC-->>PC: errore di validazione
        PC-->>Form: segnala errore
        Form-->>Utente: mostra messaggio
    end
```

#### Sequence Diagram — limite di benessere digitale

```mermaid
sequenceDiagram
    actor Utente as Utente autenticato
    participant Form as Form limite giornaliero
    participant Controller as Controller benessere
    participant Gestore as Gestore utilizzo
    Utente->>Form: apre la sezione
    Form->>Controller: recupera limite
    Controller->>Gestore: legge limite attuale
    Gestore-->>Controller: limite
    Controller-->>Form: mostra limite e durate
    Form-->>Utente: visualizza impostazioni
    alt modifica limite
        Utente->>Form: seleziona durata e conferma
        Form->>Controller: imposta limite
        Controller->>Gestore: salva limite
        Gestore-->>Controller: esito salvataggio
        Controller-->>Form: conferma o errore
        Form-->>Utente: mostra esito
    else rimozione limite
        Utente->>Form: richiede rimozione
        Form->>Controller: rimuovi limite
        Controller->>Gestore: elimina limite
        Gestore-->>Controller: conferma eliminazione
        Controller-->>Form: conferma rimozione
        Form-->>Utente: mostra conferma
    end
```

#### Deployment Diagram — modello documentato

```mermaid
flowchart LR
    C["Client Device<br/>Browser"] -->|"HTTPS"| A["Application Server<br/>Spring Boot"]
    A -->|"JDBC"| D["Database Server<br/>MySQL nel modello"]
```

> **Attenzione:** il Deployment Diagram originale descrive MySQL, mentre la configurazione effettiva inclusa in questa release usa H2 in memoria. Il grafico di deployment è quindi il modello progettuale, non la configurazione locale corrente.

### Modelli dei design pattern

Nella cartella sono presenti anche diagrammi dedicati ai pattern documentati nel progetto:

| Pattern | File | Ruolo rappresentato |
|---|---|---|
| Facade | `pattern_facade.puml` | `GestoreContenuti` espone un punto di accesso unificato alle operazioni sui contenuti |
| Bridge | `pattern_bridge.puml` | Astrazione della persistenza dei post tramite implementor distinti |
| Proxy | `pattern_proxy.puml` | Controllo dell'accesso alle operazioni di gestione utenti |
| Singleton | `pattern_singleton.puml` | Gestione centralizzata della sessione tramite `GestoreSessione` |
| Strategy | `pattern_strategy.puml` | Selezione della strategia di notifica per il benessere digitale |

I diagrammi dei pattern rappresentano i ruoli e le collaborazioni del modello di progettazione; non tutte le classi mostrate nei diagrammi sono necessariamente presenti come classi Java autonome nella release.

### Collegamento tra modelli e codice sorgente

La tabella seguente indica dove si trovano nel codice le principali responsabilità descritte dai diagrammi.

| Modello / area | Package e classi Java corrispondenti |
|---|---|
| Account e autenticazione | `account/GestoreUtenti.java`, `account/Utente.java`, `account/ImpostazioniUtente.java`, `account/EsitoLogin.java`, `account/LoginException.java`, `accesso/LoginController.java`, `accesso/FormLogin.java` |
| Registrazione | `accesso/RegistrazioneController.java`, `accesso/FormRegistrazione.java`, `account/GestoreUtenti.java`, `account/EsitoRegistrazione.java` |
| Sessione | `account/GestoreSessione.java`, utilizzato dai controller che richiedono un utente autenticato |
| Contenuti e pubblicazione | `contenuti/GestoreContenuti.java`, `contenuti/PubblicazioneController.java`, `contenuti/FormPubblicazione.java`, `contenuti/Post.java`, `contenuti/Immagine.java` |
| Feed e home | `accesso/HomeController.java`, `contenuti/GestoreContenuti.java`, `storage/PostRepository.java` |
| Relazioni | `relazioni/GestoreRelazioni.java`, `relazioni/RelazioniController.java`, `relazioni/RelazioneUtente.java`, `relazioni/TipoRelazione.java`, `storage/RelazioneRepository.java` |
| Benessere digitale | `bendig/BenessereController.java`, `bendig/GestoreUtilizzo.java`, `bendig/UtilizzoGiornaliero.java`, `bendig/AzioneLimite.java`, `bendig/EsitoLimite.java` |
| Persistenza | `storage/UtenteRepository.java`, `storage/PostRepository.java`, `storage/RelazioneRepository.java` |
| Sicurezza | `config/SecurityConfig.java` |

### Specifiche e casi d'uso collegati ai diagrammi

I documenti RAD descrivono i flussi funzionali; i file SDD contengono le specifiche e le category partition associate ai casi d'uso. In particolare:

| Caso d'uso | Documento RAD | Specifica SDD | Diagramma di sequenza |
|---|---|---|---|
| Registrazione profilo (UC-ACC-01) | `docs/rad/UC-ACC-01.md` | `docs/sdd/UC-ACC-01-category-partition.md` | `sd_acc01.puml` |
| Login (UC-ACC-02) | `docs/rad/UC-ACC-02.md` | `docs/sdd/UC-ACC-02-category-partition.md` | `sd_acc02.puml` |
| Limite giornaliero (UC-BEN-01) | `docs/rad/UC-BEN-01.md` | `docs/sdd/UC-BEN-01-category-partition.md` | `sd_ben01.puml` |
| Pubblicazione post (UC-CON-01) | `docs/rad/UC-CON-01.md` | `docs/sdd/UC-CON-01-category-partition.md` | `sd_con01.puml` |
| Segui utente (UC-REL-01) | `docs/rad/UC-REL-01.md` | `docs/sdd/UC-REL-01-category-partition.md` | — |
| Smetti di seguire (UC-REL-02) | `docs/rad/UC-REL-02.md` | `docs/sdd/UC-REL-02-category-partition.md` | — |

### Nota sulla corrispondenza tra modello e implementazione

I diagrammi sono documenti di progettazione e tracciabilità: non vanno interpretati automaticamente come inventario di classi già implementate. Il confronto con i sorgenti della release mostra alcune differenze da tenere presenti:

- Il Package Diagram contiene i package `relazioni` e `bendig` senza dettagliare i relativi elementi, mentre il codice sorgente include le classi descritte nella mappa precedente.
- Il Component Diagram rappresenta anche elementi di progettazione o funzionalità non presenti come classi autonome nella release, ad esempio `BozzaRepository`, `Commento`, `PannelloAdmin` e alcuni componenti di interfaccia.
- Il Class Diagram include elementi di dominio e firme che costituiscono il modello di riferimento; per verificare una specifica operazione occorre consultare la relativa classe Java.
- I diagrammi dei pattern Bridge, Proxy e Strategy documentano soluzioni architetturali, ma le classi concrete rappresentate non corrispondono tutte a implementazioni autonome individuabili in `src/main/java`.
- Il Deployment Diagram rappresenta un database MySQL, mentre la configurazione applicativa inclusa nella release usa H2 in memoria. Il diagramma descrive quindi uno scenario di deployment previsto, non la configurazione locale effettiva.

Per questa ragione, la documentazione distingue il **modello di progettazione** dalla **realizzazione effettiva nella release**, mantenendo entrambi consultabili e verificabili.


## Requisiti

Per compilare ed eseguire il progetto sono necessari:

1. **JDK 17** (non solo JRE).
2. **Apache Maven** installato e disponibile nel `PATH`, oppure Maven Wrapper se aggiunto in una futura revisione del repository.
3. **Git**, se si desidera clonare il repository.
4. Una connessione Internet al primo build, per scaricare le dipendenze Maven.

Verificare l'installazione:

```bash
java -version
mvn -version
git --version
```

La configurazione corrente usa H2 in memoria: non è necessario installare un database esterno per l'avvio locale.

## Download e installazione

### Opzione A — Clonare con Git

Sostituire l'URL di esempio con quello effettivo del repository GitHub:

```bash
git clone https://github.com/<organizzazione>/<repository>.git
cd <repository>
```

### Opzione B — Scaricare lo ZIP

1. Aprire la pagina GitHub del repository.
2. Selezionare **Code → Download ZIP**.
3. Estrarre l'archivio in una cartella locale.
4. Aprire un terminale nella cartella estratta, quella che contiene `pom.xml`.

### Scaricare le dipendenze e compilare

Dalla directory principale del progetto:

```bash
mvn -B clean install
```

Per eseguire la verifica completa, inclusi i test e il report JaCoCo:

```bash
mvn -B verify
```

## Avvio dell'applicazione

Dalla directory che contiene `pom.xml`, eseguire:

```bash
mvn spring-boot:run
```

In alternativa, creare il JAR:

```bash
mvn -B clean package
```

e avviarlo:

```bash
java -jar target/h4h-0.0.1-SNAPSHOT.jar
```

Quando Spring Boot segnala che l'applicazione è partita, aprire nel browser:

```text
http://localhost:8080
```

Le pagine applicative previste dai controller sono:

- `http://localhost:8080/registrazione`
- `http://localhost:8080/login`
- `http://localhost:8080/home`
- `http://localhost:8080/ricerca`
- `http://localhost:8080/impostazioni`

Il profilo viene raggiunto tramite `/profilo/{id}`. Le pagine e le operazioni che richiedono un utente in sessione reindirizzano al login se la sessione non è presente.

Per arrestare il server, usare `Ctrl+C` nel terminale.

### Database locale

La configurazione predefinita in `src/main/resources/application.properties` utilizza:

```properties
spring.datasource.url=jdbc:h2:mem:h4h
spring.jpa.hibernate.ddl-auto=create-drop
```

Il database è quindi **in memoria**: i dati vengono ricreati all'avvio e non sono conservati dopo lo spegnimento dell'applicazione. Questa configurazione è adatta allo sviluppo e non rappresenta una configurazione di persistenza di produzione.

Il caricamento dei file è limitato a 5 MB per file e richiesta, secondo le proprietà Spring configurate.

## Funzionalità applicative

### 1. Registrazione e account

La pagina `/registrazione` permette di creare un account inserendo nickname, nome, cognome, e-mail e password.

La logica applicativa:
- controlla i campi obbligatori;
- verifica il formato dell'e-mail;
- controlla l'unicità di e-mail e nickname;
- applica i requisiti minimi della password (almeno 8 caratteri, una maiuscola, un numero e un simbolo speciale);
- salva la password tramite hash BCrypt, senza conservarla in chiaro;
- avvia la sessione dell'utente dopo la registrazione riuscita.

La pagina `/login` consente l'autenticazione tramite e-mail e password. Sono gestiti gli esiti di credenziali non valide e account bannato; il form prevede anche l'opzione «Mantieni accesso».

### 2. Pubblicazione dei contenuti

La pagina `/pubblicazione` consente di pubblicare un post con:
- solo testo;
- solo immagine;
- testo e immagine.

Il contenuto non può essere vuoto. Le immagini ammesse sono JPG/JPEG e PNG: il controllo considera sia il MIME type dichiarato sia la firma dei byte del file. Il limite di upload configurato è 5 MB.

### 3. Ricerca utenti e relazioni

La pagina `/ricerca` permette di cercare gli utenti tramite nickname. La pagina `/profilo/{id}` mostra il profilo e lo stato della relazione con l'utente selezionato.

Sono implementate le operazioni:
- **Segui:** crea una relazione direzionale tra utente richiedente e utente destinatario;
- **Smetti di seguire:** rimuove la relazione di seguito del richiedente;
- controllo di account inesistente;
- controllo del blocco da parte dell'utente destinatario;
- controllo dei casi in cui l'utente è già seguito.

La ricerca esclude gli account che hanno bloccato il richiedente, secondo la logica presente in `GestoreRelazioni`.

### 4. Feed

La home compone il feed con i post degli utenti seguiti dall'utente corrente. I contenuti sono ordinati dal più recente al meno recente. Se l'utente non segue nessuno, il feed restituisce una lista vuota.

### 5. Benessere digitale

La pagina `/impostazioni` permette di impostare, modificare o rimuovere un limite giornaliero di utilizzo.

I valori ammessi sono compresi tra **5 e 1200 minuti (20 ore)**, con incrementi di 5 minuti. L'endpoint `POST /benessere/minuto` registra un minuto di utilizzo per l'utente in sessione e restituisce se il limite è stato raggiunto. Il conteggio è riferito al giorno corrente nel fuso orario `Europe/Rome` e riparte al cambio di data.

Il comportamento effettivo dell'avviso dipende anche dallo script e dal template che lo integrano nell'interfaccia.

## Test e qualità

### Test Java

Eseguire tutti i test:

```bash
mvn test
```

Eseguire build, test, verifica e report:

```bash
mvn verify
```

I test si trovano in `src/test/java/`. La suite usa JUnit 5 e Mockito; i test di sicurezza possono usare Spring Security Test.

### Report JaCoCo

Il report viene generato durante `verify`. Dopo il comando:

```bash
mvn verify
```

aprire:

```text
target/site/jacoco/index.html
```

La soglia configurata in `pom.xml` è `0.00`: nella configurazione corrente JaCoCo produce il report senza imporre una soglia minima positiva di copertura.

### Analisi Sonar

Il plugin Maven Sonar è configurato nel `pom.xml`, ma l'analisi remota richiede un progetto Sonar e un token validi. In un ambiente configurato, il comando tipico è:

```bash
mvn verify sonar:sonar \
  -Dsonar.projectKey=<SONAR_PROJECT_KEY> \
  -Dsonar.organization=<SONAR_ORGANIZATION> \
  -Dsonar.host.url=https://sonarcloud.io \
  -Dsonar.token=<SONAR_TOKEN>
```

Non inserire token direttamente nei file versionati o nella cronologia Git.

### Test end-to-end Cypress

I test Cypress sono nella cartella `e2e/` e sono disattivati nella CI per impostazione predefinita. Il loro avvio richiede Node.js/npm, un'applicazione avviabile e la configurazione descritta in `e2e/README.md`. La CI li abilita tramite la variabile GitHub `E2E_ENABLED=true`.

## Utilizzo degli agenti AI nel processo di sviluppo

Durante lo sviluppo del progetto sono stati utilizzati workflow automatizzati basati su **GitHub Actions**, **Claude Code** e **OpenRouter** per supportare le diverse fasi del ciclo di sviluppo. Gli agenti sono stati organizzati per ruoli distinti, con istruzioni e skill dedicate conservate in `.claude/` e regole condivise definite in `AGENTS.md`.

I ruoli coperti sono:

| Ruolo | Utilizzo nel progetto |
|---|---|
| Planner | Analisi dei requisiti e delle issue, elaborazione di un piano di lavoro prima dell'implementazione |
| Implementer | Supporto alla realizzazione delle modifiche al codice sulla base dello scope e del piano definiti |
| Tester | Supporto alla progettazione e all'esecuzione delle attività di test e alla verifica dei risultati |
| Reviewer | Analisi delle modifiche rispetto a requisiti, specifiche e modelli, con segnalazione di eventuali problemi |
| Agente general-purpose | Supporto a richieste puntuali di sviluppo e manutenzione |
| Revisione aggiuntiva (Ponytail) | Controllo supplementare opzionale delle modifiche |

I workflow hanno quindi supportato il processo attraverso una separazione delle responsabilità: pianificazione, implementazione, test e revisione. Le attività degli agenti sono state integrate con issue e pull request GitHub, mantenendo la verifica dei risultati e le decisioni di approvazione sotto controllo umano. La CI ha inoltre automatizzato build e test del progetto e, quando configurata, l'analisi statica.

I file che documentano questa parte del progetto si trovano in `.github/workflows/`, `.github/actions/`, `.claude/`, `AGENTS.md`, `GUIDA.md` e `docs/registri/`. Questa descrizione documenta l'approccio adottato durante lo sviluppo; non è una procedura per attivare o configurare i workflow.

## Configurazione e limiti noti

- **Database:** H2 è configurato in memoria e usa `create-drop`; i dati non persistono tra riavvii. Il database di produzione non è definito in questa configurazione.
- **Sicurezza:** la configurazione Spring Security consente esplicitamente solo i percorsi previsti e nega gli altri. I controller verificano la sessione applicativa per le operazioni riservate. Prima di un rilascio pubblico è necessaria una verifica di sicurezza complessiva.
- **Ambiente pubblico:** il repository non documenta un deployment pubblico già attivo.
- **Cypress:** i test end-to-end sono predisposti ma disattivati di default.
- **Sonar:** la configurazione del plugin non equivale a un'istanza Sonar già collegata; servono progetto e credenziali.
- **Agenti AI:** richiedono secret, ID modello validi, label e permessi GitHub. La sola presenza dei workflow non li attiva automaticamente.
- **Metriche:** i costi riportati dai workflow agentici sono stime e non sostituiscono la rendicontazione del provider.
- **Specifiche:** i documenti in `docs/` sono la fonte di riferimento per i requisiti e i comportamenti attesi. In caso di differenze tra codice e specifiche, la discrepanza va verificata e non risolta assumendo che una delle due fonti sia automaticamente corretta.

## Documentazione

| Documento | Contenuto |
|---|---|
| `GUIDA.md` | Procedura di lavoro per il team e uso degli agenti |
| `AGENTS.md` | Regole condivise per agenti e sviluppatori |
| `.github/workflows/README.md` | Trigger, configurazione e funzionamento dei workflow |
| `docs/rad/` | Casi d'uso |
| `docs/requirements/` | Requisiti funzionali e non funzionali |
| `docs/sdd/` | Specifiche e category partition per i test |
| `docs/modelli/` | Diagrammi UML: casi d'uso, attori, classi, package, componenti, deployment, sequenze e design pattern |
| `docs/decisions/` | Decisioni architetturali (ADR) |
| `docs/registri/` | Registri di tool, prompt, skill e metriche |
| `e2e/README.md` | Configurazione dei test end-to-end Cypress |
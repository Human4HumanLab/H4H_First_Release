# Category partition e test frame — UC-ACC-02

Fonte degli esiti attesi: `UC-ACC-02`, `REQ-ACC-02`, `REQ-ACC-05`, `REQ-ADM-03` (non il codice implementato).
Test a livello unit. Mockito per `UtenteRepository`.

## Unità sotto test

- Classe: `it.h4h.account.GestoreUtenti` (Control).
- Metodo: `EsitoLogin autentica(String email, String password, boolean mantieniAccesso)`.
- Eccezione: `LoginException`, unchecked (`extends RuntimeException`), con motivo verificabile tramite `getMotivo()`.
- Enum dei motivi: `MotivoLogin`, con i valori `EMAIL`, `PASSWORD`, `CREDENZIALI`, `BANNATO`.
- `EsitoLogin` contiene l'utente autenticato e il valore booleano `persistente`, verificabile tramite `getUtente()` e `isPersistente()`.

La firma approvata dal PM è:

```java
public EsitoLogin autentica(
    String email,
    String password,
    boolean mantieniAccesso
)
```



## Package, costruttori e dipendenze

- `GestoreUtenti`: `it.h4h.account`; costruttore effettivo `GestoreUtenti(UtenteRepository utenteRepository, PasswordEncoder passwordEncoder)`.
- `Utente`, `ImpostazioniUtente`, `EsitoLogin`, `LoginException`, `MotivoLogin`: `it.h4h.account`.
- `UtenteRepository`: `it.h4h.storage`.
- `PasswordEncoder` è fornito da `it.h4h.config.SecurityConfig` come bean Spring; implementazione `BCryptPasswordEncoder`.
- `GestoreUtenti` è annotato `@Service`; per test unitari puri si può istanziare direttamente con mock del repository e `new BCryptPasswordEncoder()`.
- `Utente` costruttore pubblico: `(String nickname, String nome, String cognome, ImpostazioniUtente impostazioni)`.
- `ImpostazioniUtente` costruttore pubblico: `(String email, String passwordHash)`.
- `ImpostazioniUtente.bannato`: attributo `boolean`, valore predefinito `false`, persistito. Accessor `isBannato()` e mutator `setBannato(boolean)`; il costruttore pubblico `(String email, String passwordHash)` lascia `bannato = false`. Per costruire un account bannato nelle fixture si usa `impostazioni.setBannato(true)`.
- Elementi da implementare (assegnati nel campo Ambito dell'issue, non da dedurre dal tester): `GestoreUtenti.autentica`, `EsitoLogin`, `LoginException`, `MotivoLogin`, `UtenteRepository.findByImpostazioni_Email`, `ImpostazioniUtente.bannato` con `isBannato()` e `setBannato(boolean)`, `LoginController`. I test si basano sul contratto di questa SDD.

## Collaboratori simulati

- Costruzione fixture (sorgenti effettivi):
  - `new ImpostazioniUtente(email, passwordHash)`;
  - `new Utente(nickname, nome, cognome, impostazioni)`;
  - `passwordHash = passwordEncoder.encode(password)` con `BCryptPasswordEncoder`.
  - I costruttori senza argomenti delle entità sono `protected` e riservati a JPA.
- `it.h4h.storage.UtenteRepository` (gestisce l'aggregato `Utente` / `ImpostazioniUtente`):
  - Metodo target: `Optional<Utente> findByImpostazioni_Email(String email)`.
  - Il repository esistente estende `JpaRepository<Utente, Long>` e dichiara già `existsByImpostazioni_Email` e `existsByNickname`; il metodo `findByImpostazioni_Email` deve essere aggiunto per UC-ACC-02.
  - Restituisce un `Utente` con `ImpostazioniUtente` valorizzate (`email = "marta.rossi@example.com"`, password corrispondente a `Marta!2026`, `bannato = false`) per `marta.rossi@example.com`.
  - Restituisce un `Utente` con `ImpostazioniUtente` valorizzate (`email = "achille.bianchi@example.com"`, password corrispondente a `Achille!2026`, `bannato = true`, impostato con `setBannato(true)`) per `achille.bianchi@example.com`.
  - Restituisce `Optional.empty()` per `utente.inesistente@example.com` e qualsiasi altra e-mail.

## Regole di validazione

- Campi obbligatori: `email` e `password`. Un campo `null`, vuoto (`""`) o composto solo da spazi (`trim().isEmpty()`) è considerato vuoto.
- E-mail valida: contiene esattamente una `@`, con parte locale e dominio non vuoti e almeno un `.` nel dominio.
- Normalizzazione dell'e-mail: prima della ricerca nel repository, rimuovere gli spazi iniziali/finali (`trim()`) e convertire in minuscolo con `Locale.ROOT`. La password non deve essere modificata.
- Ordine dei controlli:
  1. Verifica che l'e-mail sia valorizzata.
  2. Verifica che la password sia valorizzata.
  3. Verifica il formato dell'e-mail.
  4. Normalizza l'e-mail e cerca l'utente nel repository.
  5. Verifica la corrispondenza della password.
  6. Verifica lo stato `bannato`.
  7. Restituisce `EsitoLogin` con `persistente` uguale al valore di `mantieniAccesso`.
- La ricerca dell'utente nel repository avviene solo dopo che i campi obbligatori sono stati verificati e il formato dell'e-mail è risultato valido.
- La password deve essere verificata con `org.springframework.security.crypto.password.PasswordEncoder.matches(password, passwordHash)`.
- Il bean effettivo è definito da `it.h4h.config.SecurityConfig.passwordEncoder()` e restituisce `new BCryptPasswordEncoder()`.
- Per preparare una fixture: ottenere il bean `PasswordEncoder` (oppure istanziare `new BCryptPasswordEncoder()` nel test) e creare l'hash con `passwordEncoder.encode("Marta!2026")`; passare l'hash a `new ImpostazioniUtente(email, passwordHash)`.
- Costruzione utente: `new Utente(nickname, nome, cognome, impostazioni)`. Entrambi i costruttori pubblici sono presenti nei sorgenti caricati. Non usare la password in chiaro come valore di `ImpostazioniUtente.password`.
- La verifica dello stato `bannato` avviene dopo l'individuazione dell'account e dopo la verifica della password.
- Opzione «Mantieni accesso» (`REQ-ACC-05`): determina il valore `persistente` dell'esito e la scelta logica tra sessione persistente (`true`) e standard (`false`), solo in caso di autenticazione riuscita. La durata, i cookie e la riapertura della sessione nel browser non sono definiti da questo test frame e restano fuori dal suo ambito.

## Dati di riferimento

E-mail `marta.rossi@example.com`, password `Marta!2026`, `mantieniAccesso = false`.

## Esiti ricorrenti

- **ES-OK-STD**: nessuna eccezione; `esito.getUtente()` è la stessa istanza (`assertSame`) restituita dallo stub del repository per `marta.rossi@example.com`; `esito.isPersistente()` è `false`.
- **ES-OK-PERS**: nessuna eccezione; `esito.getUtente()` è la stessa istanza (`assertSame`) restituita dallo stub del repository per `marta.rossi@example.com`; `esito.isPersistente()` è `true`.
- **ES-ERR-EMAIL**: viene lanciata `LoginException` con motivo `MotivoLogin.EMAIL`.
- **ES-ERR-PASSWORD**: viene lanciata `LoginException` con motivo `MotivoLogin.PASSWORD`.
- **ES-ERR-CREDENZIALI**: viene lanciata `LoginException` con motivo `MotivoLogin.CREDENZIALI` per credenziali non valide o account non trovato.
- **ES-ERR-BANNATO**: viene lanciata `LoginException` con motivo `MotivoLogin.BANNATO` per account sospeso (`bannato = true`).

Nota sulla sessione: `GestoreUtenti.autentica` non interagisce con `GestoreSessione` (vedi `docs/modelli/sd_acc02.puml`). L'avvio della sessione è responsabilità di `LoginController`, dopo un `EsitoLogin` positivo, ed è fuori dall'unit test. Gli esiti ES-ERR-* non includono quindi alcuna asserzione sulla sessione.

## Category partition

| Parametro | Categoria | Scelta | Codice | Vincolo |
|---|---|---|---|---|
| email, password | Campi obbligatori | Almeno un campo vuoto o solo spazi | CO1 | [error] |
| | | Entrambi valorizzati | CO2 | [property INPUT_OK] |
| email | Formato | Sintatticamente non valido | FE1 | [if INPUT_OK] [error] |
| | | Valido | FE2 | [if INPUT_OK] [property EMAIL_OK] |
| UtenteRepository (stub) | Esistenza account | Non registrato | EA1 | [if EMAIL_OK] [error] |
| | | Registrato | EA2 | [if EMAIL_OK] [property ACCOUNT_TROVATO] |
| password | Corrispondenza credenziali | Non corrispondente | PC1 | [if ACCOUNT_TROVATO] [error] |
| | | Corrispondente | PC2 | [if ACCOUNT_TROVATO] [property CRED_OK] |
| UtenteRepository (stub) | Stato account | Attivo (`bannato = false`) | SA1 | [if CRED_OK] |
| | | Bannato (`bannato = true`) | SA2 | [if CRED_OK] [error] |
| mantieniAccesso | Tipo sessione | Non selezionata (`false`) | MA1 | [if CRED_OK] |
| | | Selezionata (`true`) | MA2 | [if CRED_OK] |

## Test frame

| Frame | Scelte | email | password | mantieniAccesso | Configurazione `UtenteRepository` | Esito atteso |
|---|---|---|---|---|---|---|
| TF-ACC-02-01 | CO2 FE2 EA2 PC2 SA1 MA1 | `marta.rossi@example.com` | `Marta!2026` | `false` | `marta.rossi@example.com` presente (`bannato = false`, password corrispondente) | ES-OK-STD |
| TF-ACC-02-02 | CO2 FE2 EA2 PC2 SA1 MA2 | `marta.rossi@example.com` | `Marta!2026` | `true` | `marta.rossi@example.com` presente (`bannato = false`, password corrispondente) | ES-OK-PERS |
| TF-ACC-02-03 | CO1 | `""` | `Marta!2026` | `false` | Nessuna chiamata al repository | ES-ERR-EMAIL; `findByImpostazioni_Email` mai chiamato |
| TF-ACC-02-04 | CO1 | `marta.rossi@example.com` | `""` | `false` | Nessuna chiamata al repository | ES-ERR-PASSWORD; `findByImpostazioni_Email` mai chiamato |
| TF-ACC-02-05 | CO2 FE1 | `martarossi.it` | `Marta!2026` | `false` | Nessuna chiamata al repository | ES-ERR-EMAIL; `findByImpostazioni_Email` mai chiamato |
| TF-ACC-02-06 | CO2 FE2 EA1 | `utente.inesistente@example.com` | `Marta!2026` | `false` | `utente.inesistente@example.com` assente (`Optional.empty()`) | ES-ERR-CREDENZIALI |
| TF-ACC-02-07 | CO2 FE2 EA2 PC1 | `marta.rossi@example.com` | `PasswordSbagliata!1` | `false` | `marta.rossi@example.com` presente (`bannato = false`, password diversa) | ES-ERR-CREDENZIALI |
| TF-ACC-02-08 | CO2 FE2 EA2 PC2 SA2 MA1 | `achille.bianchi@example.com` | `Achille!2026` | `false` | `achille.bianchi@example.com` presente (`bannato = true`, password corrispondente) | ES-ERR-BANNATO |

## Contratto e stato rispetto ai sorgenti

Il contratto di test UC-ACC-02 è definito come segue. Le classi/metodi indicati come target devono essere implementati prima che i test possano compilare; non vanno reinterpretati dal tester.

- La firma del login è `EsitoLogin autentica(String email, String password, boolean mantieniAccesso)`.
- L'eccezione è `LoginException`, con `MotivoLogin` (`EMAIL`, `PASSWORD`, `CREDENZIALI`, `BANNATO`).
- Il metodo repository è `Optional<Utente> findByImpostazioni_Email(String email)`.
- `ImpostazioniUtente.bannato` è richiesto dal contratto UC-ACC-02 e dal frame TF-ACC-02-08. Tipo `boolean`, valore predefinito `false`, persistito, con `isBannato()` e `setBannato(boolean)`. Lo schema H2 usa `ddl-auto=create-drop`; per un database persistente la migrazione/default va definita separatamente.
- `persistente` descrive l'esito logico restituito da `EsitoLogin`. Il controller chiama `GestoreSessione.avviaSessione(Utente, boolean persistente)`; `avviaSessione(Utente)` resta come overload equivalente a `persistente = false` (usato da UC-ACC-01). La gestione di cookie persistenti/remember-me non è definita da questo test frame. Il test unitario di `GestoreUtenti.autentica` verifica soltanto `EsitoLogin.isPersistente()`; la sessione HTTP è responsabilità del `LoginController`, fuori dall'unit test.
- La sequenza `docs/modelli/sd_acc02.puml` documenta il flusso applicativo; la verifica unitaria non testa controller, HTTP, cookie o sessione.

## Fuori ambito (non coperto da questi test)

Interfaccia utente (`Accesso`, `Home`, messaggi contestuali a video, campo evidenziato), mascheramento password in UI (`REQ-SEC-01`), flusso alternativo di recupero password (`REQ-ACC-06`), gestione browser/cookie/riapertura sessione, trasmissione su HTTPS (`REQ-SEC-02`), assenza di password nei log applicativi (`REQ-SEC-04`), persistenza su database reale. Restano verifiche di integrazione, E2E o manuali.

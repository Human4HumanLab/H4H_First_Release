# Category partition e test frame — UC-ACC-02

Fonte degli esiti attesi: `UC-ACC-02`, `REQ-F-ACC-02`, `REQ-F-ACC-05` (non il codice implementato).
Test a livello unit. Mockito per `UtenteRepository`.

## Unità sotto test

- Classe: `GestoreUtenti` (Control, package del dominio Utenti da confermare in `docs/modelli`).
- Metodo: `EsitoLogin autentica(String email, String password, boolean mantieniAccesso)`.
- Eccezione: `LoginException`, unchecked (`extends RuntimeException`), con motivo verificabile tramite `getMotivo()`.
- Enum dei motivi: `MotivoLogin`, con i valori `EMAIL`, `PASSWORD`, `CREDENZIALI`, `BANNATO`.
- `EsitoLogin` contiene l'utente autenticato e il valore booleano `persistente`, verificabile tramite `getUtente()` e `isPersistente()`.

La firma proposta è quindi:

```java
public EsitoLogin autentica(
    String email,
    String password,
    boolean mantieniAccesso
)
```

## Collaboratori simulati

- `UtenteRepository` (gestisce l'aggregato `Utente` / `ImpostazioniUtente`):
  - Metodo: `Optional<Utente> findByImpostazioni_Email(String email)`.
  - Restituisce un `Utente` con `ImpostazioniUtente` valorizzate (`email = "marta.rossi@example.com"`, password corrispondente a `Marta!2026`, `bannato = false`) per `marta.rossi@example.com`.
  - Restituisce un `Utente` con `ImpostazioniUtente` valorizzate (`email = "achille.bianchi@example.com"`, password corrispondente a `Achille!2026`, `bannato = true`) per `achille.bianchi@example.com`.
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
- La password deve essere verificata usando il meccanismo di hashing già adottato dal progetto (ad esempio `PasswordEncoder.matches` se il `PasswordEncoder` è quello effettivamente configurato); non deve essere confrontata in chiaro con il valore memorizzato.
- La verifica dello stato `bannato` avviene dopo l'individuazione dell'account e dopo la verifica della password.
- Opzione «Mantieni accesso» (`REQ-F-ACC-05`): determina il valore `persistente` dell'esito e la scelta logica tra sessione persistente (`true`) e standard (`false`), solo in caso di autenticazione riuscita. La durata, i cookie e la riapertura della sessione nel browser non sono definiti da questo test frame e restano fuori dal suo ambito.

## Dati di riferimento

E-mail `marta.rossi@example.com`, password `Marta!2026`, `mantieniAccesso = false`.

## Esiti ricorrenti

- **ES-OK-STD**: nessuna eccezione; il metodo restituisce l'esito di autenticazione relativo a `marta.rossi@example.com` con `persistente = false`.
- **ES-OK-PERS**: nessuna eccezione; il metodo restituisce l'esito di autenticazione relativo a `marta.rossi@example.com` con `persistente = true`.
- **ES-ERR-EMAIL**: viene lanciata `LoginException` con motivo `MotivoLogin.EMAIL`; nessuna sessione avviata.
- **ES-ERR-PASSWORD**: viene lanciata `LoginException` con motivo `MotivoLogin.PASSWORD`; nessuna sessione avviata.
- **ES-ERR-CREDENZIALI**: viene lanciata `LoginException` con motivo `MotivoLogin.CREDENZIALI` per credenziali non valide o account non trovato; nessuna sessione avviata.
- **ES-ERR-BANNATO**: viene lanciata `LoginException` con motivo `MotivoLogin.BANNATO` per account sospeso (`bannato = true`); nessuna sessione avviata.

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

## Decisioni implementative da formalizzare

Le definizioni sopra completano i segnaposto della category partition e costituiscono la proposta di contratto per i test unitari. Prima di considerarle specifica approvata, il PM deve approvare e riportare la modifica nella documentazione di progetto, come richiesto dalle regole del repository.

- La firma del login è `EsitoLogin autentica(String email, String password, boolean mantieniAccesso)`.
- L'eccezione è `LoginException`, con `MotivoLogin` (`EMAIL`, `PASSWORD`, `CREDENZIALI`, `BANNATO`).
- Il metodo repository è `Optional<Utente> findByImpostazioni_Email(String email)`.
- Il campo `bannato` è richiesto dai dati e dai test di questa category partition, ma la sua aggiunta all'entità e allo schema resta una modifica dati da approvare. Per i record esistenti, la proposta è valorizzare `false` tramite migrazione/default esplicito; non modificare lo schema prima dell'approvazione.
- `persistente` descrive l'esito logico richiesto dal test. Durata della sessione, cookie, remember-me e comportamento alla riapertura del browser non sono specificati qui e restano fuori dall'ambito di questi test.
- Si procede senza `sd_acc02.puml`. La tracciabilità può riferirsi a `UC-ACC-02` e ai requisiti applicabili (`REQ-F-ACC-02`, `REQ-F-ACC-05`), senza inventare identificativi SD.

## Fuori ambito (non coperto da questi test)

Interfaccia utente (`Accesso`, `Home`, messaggi contestuali a video, campo evidenziato), mascheramento password in UI (`REQ-NF-SEC-01`), flusso alternativo di recupero password (`REQ-F-ACC-06`), gestione browser/cookie/riapertura sessione, trasmissione su HTTPS (`REQ-NF-SEC-02`), assenza di password nei log applicativi (`REQ-NF-SEC-04`), persistenza su database reale. Restano verifiche di integrazione, E2E o manuali.

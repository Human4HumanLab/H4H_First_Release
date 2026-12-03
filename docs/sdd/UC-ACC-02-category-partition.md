# Category partition e test frame — UC-ACC-02

Fonte degli esiti attesi: `UC-ACC-02`, `REQ-F-ACC-02`, `REQ-F-ACC-05` (non il codice implementato).
Test a livello unit. Mockito per `UtenteRepository`.

## Unità sotto test
- Classe: `GestoreUtenti` (Control, package del dominio Utenti da confermare in `docs/modelli`)
- Metodo: `<TipoRitorno> <nomeMetodoLogin>(String email, String password, boolean mantieniAccesso)` (firma esatta da confermare in `docs/modelli`)
- Rappresentazione dell'errore / esito: `<EccezioneLogin>` con campo/motivo verificabile tramite asserzione JUnit (da confermare in `docs/modelli`).

## Collaboratori simulati
- `UtenteRepository` (gestisce l'aggregato `Utente` / `ImpostazioniUtente`):
  - `<metodoRicercaPerEmail>(String email)`:
    - restituisce un `Utente` con `ImpostazioniUtente` valorizzate (`email = "marta.rossi@example.com"`, `password` corrispondente a `Marta!2026`, `bannato = false`) per `marta.rossi@example.com`;
    - restituisce un `Utente` con `ImpostazioniUtente` valorizzate (`email = "achille.bianchi@example.com"`, `password` corrispondente a `Achille!2026`, `bannato = true`) per `achille.bianchi@example.com`;
    - restituisce `null` / `Optional.empty()` per `utente.inesistente@example.com` e qualsiasi altra e-mail.

## Regole di validazione
- Campi obbligatori: `email` e `password`. Un campo `null`, vuoto (`""`) o composto solo da spazi (`trim().isEmpty()`) è considerato "vuoto".
- E-mail valida: contiene esattamente una `@` con parte locale e dominio non vuoti e almeno un `.` nel dominio.
- Ordine dei controlli: la ricerca dell'utente nel repository avviene solo dopo che i campi obbligatori sono stati verificati come valorizzati e il formato dell'e-mail è risultato valido. La verifica dello stato `bannato` avviene dopo l'individuazione dell'account.
- Opzione «Mantieni accesso» (`REQ-F-ACC-05`): determina l'avvio di una sessione persistente se `true` oppure standard se `false`, solo in caso di autenticazione riuscita.

## Dati di riferimento
e-mail `marta.rossi@example.com`, password `Marta!2026`, mantieni accesso `false`.

## Esiti ricorrenti
- **ES-OK-STD**: nessuna eccezione; il metodo restituisce l'esito/oggetto di autenticazione relativo a `marta.rossi@example.com` con sessione standard (`persistente = false`).
- **ES-OK-PERS**: nessuna eccezione; il metodo restituisce l'esito/oggetto di autenticazione relativo a `marta.rossi@example.com` con sessione persistente (`persistente = true`).
- **ES-ERR-EMAIL**: viene lanciata `<EccezioneLogin>` riferita al campo `EMAIL`; nessuna sessione avviata.
- **ES-ERR-PASSWORD**: viene lanciata `<EccezioneLogin>` riferita al campo `PASSWORD`; nessuna sessione avviata.
- **ES-ERR-CREDENZIALI**: viene lanciata `<EccezioneLogin>` per credenziali non valide / account non trovato; nessuna sessione avviata.
- **ES-ERR-BANNATO**: viene lanciata `<EccezioneLogin>` per account sospeso (`bannato = true`); nessuna sessione avviata.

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
| TF-ACC-02-03 | CO1 | `""` | `Marta!2026` | `false` | Nessuna chiamata al repository | ES-ERR-EMAIL; `<metodoRicercaPerEmail>` mai chiamato |
| TF-ACC-02-04 | CO1 | `marta.rossi@example.com` | `""` | `false` | Nessuna chiamata al repository | ES-ERR-PASSWORD; `<metodoRicercaPerEmail>` mai chiamato |
| TF-ACC-02-05 | CO2 FE1 | `martarossi.it` | `Marta!2026` | `false` | Nessuna chiamata al repository | ES-ERR-EMAIL; `<metodoRicercaPerEmail>` mai chiamato |
| TF-ACC-02-06 | CO2 FE2 EA1 | `utente.inesistente@example.com` | `Marta!2026` | `false` | `utente.inesistente@example.com` assente (`null` / empty) | ES-ERR-CREDENZIALI |
| TF-ACC-02-07 | CO2 FE2 EA2 PC1 | `marta.rossi@example.com` | `PasswordSbagliata!1` | `false` | `marta.rossi@example.com` presente (`bannato = false`, password diversa) | ES-ERR-CREDENZIALI |
| TF-ACC-02-08 | CO2 FE2 EA2 PC2 SA2 MA1 | `achille.bianchi@example.com` | `Achille!2026` | `false` | `achille.bianchi@example.com` presente (`bannato = true`, password corrispondente) | ES-ERR-BANNATO |

## Fuori ambito (non coperto da questi test)
Interfaccia utente (`Accesso`, `Home`, messaggi contestuali a video, campo evidenziato), mascheramento password in UI (`REQ-NF-SEC-01`), flusso alternativo di recupero password (`REQ-F-ACC-06`), gestione browser/cookie/riapertura sessione, trasmissione su HTTPS (`REQ-NF-SEC-02`), assenza di password nei log applicativi (`REQ-NF-SEC-04`), persistenza su database reale. Restano verifiche di integrazione, E2E o manuali.
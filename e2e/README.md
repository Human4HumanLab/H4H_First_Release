# Test end-to-end (Cypress)

Spento di default: la CI esegue il job `e2e` solo con la variabile di repository `E2E_ENABLED=true`
(Settings > Secrets and variables > Actions > Variables). Prerequisito: un'applicazione web avviabile
(`E2E_START_CMD`, default `mvn -B -f ../pom.xml spring-boot:run`) e raggiungibile su `E2E_BASE_URL`.

- I test dei flussi nascono dal caso d'uso e dalla category partition, non dal codice dell'interfaccia.
- Selettori `data-cy` concordati in `AGENTS.md`.
- `00-smoke.cy.js` e' solo un controllo di infrastruttura.

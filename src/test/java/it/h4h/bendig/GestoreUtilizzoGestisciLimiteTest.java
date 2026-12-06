package it.h4h.bendig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.storage.UtenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

/**
 * Test unitari del metodo {@code GestoreUtilizzo.gestisciLimite}.
 *
 * <p>Oracoli derivati esclusivamente da UC-BEN-01 (RAD), da
 * docs/sdd/UC-BEN-01-category-partition.md (category partition, esiti ES-*)
 * e dai test frame TF-BEN-01-01..07. Nessuna fonte di implementazione o test
 * preesistente è stata usata.
 *
 * <p>Il collaboratore {@code UtenteRepository} è simulato con Mockito; l'utente
 * è un'entità reale. Il limite iniziale è letto dall'oggetto {@code Utente}
 * passato come parametro.
 *
 * @h4h-trace UC-BEN-01 REQ-F-BEN-01
 */
class GestoreUtilizzoGestisciLimiteTest {

    private UtenteRepository utenteRepository;
    private GestoreUtilizzo gestoreUtilizzo;

    @BeforeEach
    void preparaCollaboratori() {
        utenteRepository = mock(UtenteRepository.class);
        gestoreUtilizzo = new GestoreUtilizzo(utenteRepository);
    }

    private static Utente utenteConLimite(Integer limiteIniziale) {
        ImpostazioniUtente impostazioni =
                new ImpostazioniUtente("utente_test@h4h.it", "hash-di-test");
        impostazioni.setLimiteGiornaliero(limiteIniziale);
        return new Utente("utente_test", "Nome", "Cognome", impostazioni);
    }

    private static Integer limiteDi(Utente utente) {
        return utente.getImpostazioni().getLimiteGiornaliero();
    }

    // ---------------------------------------------------------------
    // Test frame TF-BEN-01-01..07
    // ---------------------------------------------------------------

    /** TF-BEN-01-01: C1.1 C2.1 C3.1 C4.1 — limite null, imposta 45. */
    @Test
    void tf01_impostaCon45DaLimiteNullSalvaLimite45() {
        Utente utente = utenteConLimite(null);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 45);

        assertEquals(EsitoLimite.LIMITE_SALVATO, esito);
        assertEquals(Integer.valueOf(45), limiteDi(utente));
        verify(utenteRepository, times(1)).save(utente);
    }

    /** TF-BEN-01-02: C1.1 C2.1 C3.2 C4.1 — limite null, imposta 5 (limite inferiore). */
    @Test
    void tf02_impostaCon5DaLimiteNullSalvaLimite5() {
        Utente utente = utenteConLimite(null);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 5);

        assertEquals(EsitoLimite.LIMITE_SALVATO, esito);
        assertEquals(Integer.valueOf(5), limiteDi(utente));
        verify(utenteRepository, times(1)).save(utente);
    }

    /** TF-BEN-01-03: C1.2 C2.1 C3.3 C4.1 — limite 60, imposta 1200 (limite superiore). */
    @Test
    void tf03_impostaCon1200DaLimite60SalvaLimite1200() {
        Utente utente = utenteConLimite(60);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 1200);

        assertEquals(EsitoLimite.LIMITE_SALVATO, esito);
        assertEquals(Integer.valueOf(1200), limiteDi(utente));
        verify(utenteRepository, times(1)).save(utente);
    }

    /** TF-BEN-01-04: C1.2 C2.2 C3.5 C4.1 — limite 60, rimuovi (durata non applicabile). */
    @Test
    void tf04_rimuoviDaLimite60AzzeraLimite() {
        Utente utente = utenteConLimite(60);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.RIMUOVI, null);

        assertEquals(EsitoLimite.LIMITE_RIMOSSO, esito);
        assertNull(limiteDi(utente));
        verify(utenteRepository, times(1)).save(utente);
    }

    /** TF-BEN-01-05: C1.2 C2.3 C3.5 C4.1 — limite 60, annulla senza salvataggio. */
    @Test
    void tf05_annullaLasciaLimite60SenzaSalvataggio() {
        Utente utente = utenteConLimite(60);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.ANNULLA, null);

        assertEquals(EsitoLimite.OPERAZIONE_ANNULLATA, esito);
        assertEquals(Integer.valueOf(60), limiteDi(utente));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    /**
     * TF-BEN-01-06: C1.1 C2.1 C3.1 C4.2 — limite null, save solleva errore.
     * Il limite precedente (null) deve essere ripristinato.
     */
    @Test
    void tf06_impostaConErrorePersistenzaRipristinaLimiteNull() {
        Utente utente = utenteConLimite(null);
        when(utenteRepository.save(any(Utente.class)))
                .thenThrow(new DataAccessResourceFailureException("errore simulato"));

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 45);

        assertEquals(EsitoLimite.ERRORE_PERSISTENZA, esito);
        assertNull(limiteDi(utente));
        verify(utenteRepository, times(1)).save(utente);
    }

    /** TF-BEN-01-07: C1.1 C2.1 C3.4 C4.1 — limite null, imposta 7 (non multiplo di 5). */
    @Test
    void tf07_impostaCon7RifiutaSenzaSalvataggio() {
        Utente utente = utenteConLimite(null);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 7);

        assertEquals(EsitoLimite.ERRORE_VALIDAZIONE, esito);
        assertNull(limiteDi(utente));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    // ---------------------------------------------------------------
    // Casi aggiuntivi derivati in modo non ambiguo dalla SDD
    // (regole di validazione e ES-* con PRE diverso da quello del TF)
    // ---------------------------------------------------------------

    /** Fonte: SDD, Regole di validazione, valore minore di 5 (esempio 0). */
    @Test
    void ext01_impostaCon0RifiutaSenzaSalvataggio() {
        Utente utente = utenteConLimite(null);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 0);

        assertEquals(EsitoLimite.ERRORE_VALIDAZIONE, esito);
        assertNull(limiteDi(utente));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    /** Fonte: SDD, Regole di validazione, valori negativi sotto il minimo. */
    @Test
    void ext02_impostaConValoreNegativoRifiutaSenzaSalvataggio() {
        Utente utente = utenteConLimite(null);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, -5);

        assertEquals(EsitoLimite.ERRORE_VALIDAZIONE, esito);
        assertNull(limiteDi(utente));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    /**
     * Fonte: SDD, Regole di validazione, valore maggiore di 1200.
     * 1205 è multiplo di 5, quindi isola il solo vincolo superiore.
     */
    @Test
    void ext03_impostaCon1205JustAboveLimiteRifiutaSenzaSalvataggio() {
        Utente utente = utenteConLimite(null);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 1205);

        assertEquals(EsitoLimite.ERRORE_VALIDAZIONE, esito);
        assertNull(limiteDi(utente));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    /** Fonte: SDD, Regole di validazione, valore maggiore di 1200 (esempio 1500). */
    @Test
    void ext04_impostaCon1500RifiutaSenzaSalvataggio() {
        Utente utente = utenteConLimite(null);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 1500);

        assertEquals(EsitoLimite.ERRORE_VALIDAZIONE, esito);
        assertNull(limiteDi(utente));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    /**
     * Fonte: SDD, ES-ERR-VALIDAZIONE(&lt;PRE&gt;) con PRE = 60.
     * Il limite preesistente deve restare invariato.
     */
    @Test
    void ext05_impostaCon7DaLimite60LasciaLimite60() {
        Utente utente = utenteConLimite(60);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 7);

        assertEquals(EsitoLimite.ERRORE_VALIDAZIONE, esito);
        assertEquals(Integer.valueOf(60), limiteDi(utente));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    /** Fonte: SDD, ES-OK-ANNULLA(&lt;PRE&gt;) con PRE = null. */
    @Test
    void ext06_annullaDaLimiteNullLasciaNull() {
        Utente utente = utenteConLimite(null);

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.ANNULLA, null);

        assertEquals(EsitoLimite.OPERAZIONE_ANNULLATA, esito);
        assertNull(limiteDi(utente));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    /**
     * Fonte: SDD, ES-ERR-PERSISTENZA(&lt;PRE&gt;) con PRE = 60.
     * Dopo l'errore di scrittura il valore precedente 60 deve essere ripristinato.
     */
    @Test
    void ext07_impostaCon45DaLimite60ErrorePersistenzaRipristina60() {
        Utente utente = utenteConLimite(60);
        when(utenteRepository.save(any(Utente.class)))
                .thenThrow(new DataAccessResourceFailureException("errore simulato"));

        EsitoLimite esito = gestoreUtilizzo.gestisciLimite(utente, AzioneLimite.IMPOSTA, 45);

        assertEquals(EsitoLimite.ERRORE_PERSISTENZA, esito);
        assertEquals(Integer.valueOf(60), limiteDi(utente));
        verify(utenteRepository, times(1)).save(utente);
    }
}

package it.h4h.relazioni;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.storage.RelazioneRepository;
import it.h4h.storage.UtenteRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.QueryTimeoutException;

/**
 * Test unit del metodo {@code GestoreRelazioni.smettiDiSeguire(Long, Long)} per UC-REL-02 (Smettere di seguire / Unfollow).
 *
 * <p>Fonti degli oracoli: {@code docs/rad/UC-REL-02.md} (v1.4.0), {@code docs/sdd/UC-REL-02-category-partition.md}
 * (TF-01..TF-06, esiti ES-OK / ES-ERR), {@code docs/modelli/class_diagram.puml} (nota su {@code GestoreRelazioni}),
 * {@code docs/requirements/REQ-REL-02 (1..7).md}.
 *
 * <p>I collaboratori {@link UtenteRepository} e {@link RelazioneRepository} sono simulati con Mockito;
 * nessun test accede all'implementazione o a test preesistenti.
 */
class GestoreRelazioniSmettiDiSeguireTest {

    private UtenteRepository utenteRepository;
    private RelazioneRepository relazioneRepository;
    private GestoreRelazioni gestore;

    private Utente giuseppe;
    private Utente marianna;
    private RelazioneUtente giuseppeMarianna;
    private RelazioneUtente mariannaGiuseppe;

    @BeforeEach
    void setUp() {
        utenteRepository = mock(UtenteRepository.class);
        relazioneRepository = mock(RelazioneRepository.class);
        gestore = new GestoreRelazioni(utenteRepository, relazioneRepository);

        giuseppe = utente(1L, "Giuseppe");
        marianna = utente(2L, "Marianna");
        giuseppeMarianna = new RelazioneUtente(TipoRelazione.SEGUITO, giuseppe, marianna);
        mariannaGiuseppe = new RelazioneUtente(TipoRelazione.SEGUITO, marianna, giuseppe);

        when(utenteRepository.findById(1L)).thenReturn(Optional.of(giuseppe));
        when(utenteRepository.findById(2L)).thenReturn(Optional.of(marianna));
    }

    // ------------------------------------------------------------------
    // TF-01 — RC1 (target non segue richiedente), ES1 (rimozione completata)
    // Esito atteso: ES-OK-NON-RECIPROCA
    // ------------------------------------------------------------------
    @Test
    void tf01_rimozione_non_reciproca_completata_senza_eccezioni() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        doNothing().when(relazioneRepository).delete(giuseppeMarianna);

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository).delete(giuseppeMarianna);
        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
    }

    // ------------------------------------------------------------------
    // TF-02 — RC2 (target segue a sua volta richiedente), ES1 (rimozione completata)
    // Esito atteso: ES-OK-RECIPROCA
    // ------------------------------------------------------------------
    @Test
    void tf02_rimozione_reciproca_completata_senza_toccare_la_relazione_inversa() {
        // Precondizione della SDD: anche Marianna -> Giuseppe (SEGUITO) è attiva.
        // La query findByOrigineAndTipo(giuseppe, SEGUITO) restituisce solo le relazioni con origine Giuseppe.
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        doNothing().when(relazioneRepository).delete(giuseppeMarianna);

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository).delete(giuseppeMarianna);
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
    }

    // ------------------------------------------------------------------
    // TF-03 — RC1, ES2 (errore di rete durante la rimozione)
    // Esito atteso: ES-ERR-NON-RECIPROCA
    // ------------------------------------------------------------------
    @Test
    void tf03_errore_di_rete_in_rimozione_non_reciproca_solleva_operazione_fallita() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        doThrow(new QueryTimeoutException("Errore di rete"))
                .when(relazioneRepository).delete(giuseppeMarianna);

        assertOperazioneFallita();

        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    // ------------------------------------------------------------------
    // TF-04 — RC2, ES2 (errore di rete durante la rimozione)
    // Esito atteso: ES-ERR-RECIPROCA
    // ------------------------------------------------------------------
    @Test
    void tf04_errore_di_rete_in_rimozione_reciproca_solleva_operazione_fallita() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        doThrow(new QueryTimeoutException("Errore di rete"))
                .when(relazioneRepository).delete(giuseppeMarianna);

        assertOperazioneFallita();

        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    // ------------------------------------------------------------------
    // TF-05 — RC1, ES3 (malfunzionamento del database durante la rimozione)
    // Esito atteso: ES-ERR-NON-RECIPROCA
    // ------------------------------------------------------------------
    @Test
    void tf05_malfunzionamento_db_in_rimozione_non_reciproca_solleva_operazione_fallita() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        doThrow(new DataIntegrityViolationException("Errore DB"))
                .when(relazioneRepository).delete(giuseppeMarianna);

        assertOperazioneFallita();

        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    // ------------------------------------------------------------------
    // TF-06 — RC2, ES3 (malfunzionamento del database durante la rimozione)
    // Esito atteso: ES-ERR-RECIPROCA
    // ------------------------------------------------------------------
    @Test
    void tf06_malfunzionamento_db_in_rimozione_reciproca_solleva_operazione_fallita() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        doThrow(new DataIntegrityViolationException("Errore DB"))
                .when(relazioneRepository).delete(giuseppeMarianna);

        assertOperazioneFallita();

        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    // ------------------------------------------------------------------
    // Casi di frontiera aggiuntivi (non sono TF): derivati in modo esplicito
    // dalla nota su GestoreRelazioni in docs/modelli/class_diagram.puml e dalla
    // regola B1/B2 di docs/sdd/UC-REL-02-category-partition.md.
    // ------------------------------------------------------------------

    /** Frontiera B1: richiedente non presente. Termina normalmente, nessun delete. */
    @Test
    void b1_richiedente_assente_termina_senza_delete() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, never()).delete(any(RelazioneUtente.class));
    }

    /** Frontiera B1: target non presente. Termina normalmente, nessun delete. */
    @Test
    void b1_target_assente_termina_senza_delete() {
        when(utenteRepository.findById(2L)).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, never()).delete(any(RelazioneUtente.class));
    }

    /** Frontiera B2: relazione SEGUITO verso il target assente. Termina normalmente, nessun delete. */
    @Test
    void b2_relazione_seguito_verso_target_assente_termina_senza_delete() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of());

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, never()).delete(any(RelazioneUtente.class));
    }

    /**
     * Filtro per destinazione: tra le relazioni di Giuseppe viene rimossa solo quella verso il target.
     */
    @Test
    void b3_rimuove_solo_la_relazione_verso_il_target_filtrando_per_destinazione() {
        Utente luca = utente(3L, "Luca");
        RelazioneUtente giuseppeLuca = new RelazioneUtente(TipoRelazione.SEGUITO, giuseppe, luca);
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeLuca, giuseppeMarianna));

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(1L, 2L));

        verify(relazioneRepository, times(1)).delete(giuseppeMarianna);
        verify(relazioneRepository, never()).delete(giuseppeLuca);
        verify(relazioneRepository, times(1)).delete(any(RelazioneUtente.class));
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    private void assertOperazioneFallita() {
        RelazioneException eccezione =
                assertThrows(RelazioneException.class, () -> gestore.smettiDiSeguire(1L, 2L));
        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, eccezione.getMotivo());
    }

    private static Utente utente(Long id, String nickname) {
        Utente utente = new Utente(
                nickname,
                nickname,
                "Test",
                new ImpostazioniUtente(nickname.toLowerCase() + "@example.test", "hash-di-prova"));
        utente.setIdUtente(id);
        return utente;
    }
}

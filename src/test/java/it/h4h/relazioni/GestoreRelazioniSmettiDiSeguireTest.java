package it.h4h.relazioni;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.QueryTimeoutException;

/**
 * Test unit di GestoreRelazioni.smettiDiSeguire (UC-REL-02).
 *
 * Derivazione: docs/rad/UC-REL-02.md (v1.4.0), docs/sdd/UC-REL-02-category-partition.md
 * (frame TF-01..TF-06), docs/modelli/class_diagram.puml (nota su GestoreRelazioni).
 * Collaboratori simulati: UtenteRepository e RelazioneRepository (Mockito).
 *
 * @h4h-trace UC-REL-02 SD-REL-02
 */
@ExtendWith(MockitoExtension.class)
class GestoreRelazioniSmettiDiSeguireTest {

    private static final Long ID_GIUSEPPE = 1L;
    private static final Long ID_MARIANNA = 2L;

    @Mock
    private UtenteRepository utenteRepository;

    @Mock
    private RelazioneRepository relazioneRepository;

    private GestoreRelazioni gestore;
    private Utente giuseppe;
    private Utente marianna;
    private RelazioneUtente giuseppeMarianna;
    private RelazioneUtente mariannaGiuseppe;

    @BeforeEach
    void setUp() {
        gestore = new GestoreRelazioni(utenteRepository, relazioneRepository);
        giuseppe = utente(ID_GIUSEPPE, "Giuseppe");
        marianna = utente(ID_MARIANNA, "Marianna");
        giuseppeMarianna = new RelazioneUtente(TipoRelazione.SEGUITO, giuseppe, marianna);
        mariannaGiuseppe = new RelazioneUtente(TipoRelazione.SEGUITO, marianna, giuseppe);

        when(utenteRepository.findById(ID_GIUSEPPE)).thenReturn(Optional.of(giuseppe));
        when(utenteRepository.findById(ID_MARIANNA)).thenReturn(Optional.of(marianna));
    }

    /** TF-01: RC1 (reciprocita assente) + ES1 (rimozione completata). Esito atteso: ES-OK-NON-RECIPROCA. */
    @Test
    void tf01_relazioneNonReciproca_rimozioneCompletata_rimuoveSoloRelazioneOrientata() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(ID_GIUSEPPE, ID_MARIANNA));

        verify(relazioneRepository).delete(giuseppeMarianna);
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    /** TF-02: RC2 (reciprocita presente) + ES1 (rimozione completata). Esito atteso: ES-OK-RECIPROCA. */
    @Test
    void tf02_relazioneReciproca_rimozioneCompletata_lasciaInvariataRelazioneInversa() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        lenient().when(relazioneRepository.findByOrigineAndTipo(marianna, TipoRelazione.SEGUITO))
                .thenReturn(List.of(mariannaGiuseppe));

        assertDoesNotThrow(() -> gestore.smettiDiSeguire(ID_GIUSEPPE, ID_MARIANNA));

        verify(relazioneRepository).delete(giuseppeMarianna);
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    /** TF-03: RC1 + ES2 (errore di rete durante la rimozione). Esito atteso: ES-ERR-NON-RECIPROCA. */
    @Test
    void tf03_relazioneNonReciproca_erroreDiRete_sollevaOperazioneFallita() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        doThrow(new QueryTimeoutException("Errore di rete"))
                .when(relazioneRepository).delete(giuseppeMarianna);

        RelazioneException ex = assertThrows(RelazioneException.class,
                () -> gestore.smettiDiSeguire(ID_GIUSEPPE, ID_MARIANNA));

        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, ex.getMotivo());
        verify(relazioneRepository).delete(giuseppeMarianna);
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    /** TF-04: RC2 + ES2 (errore di rete durante la rimozione). Esito atteso: ES-ERR-RECIPROCA. */
    @Test
    void tf04_relazioneReciproca_erroreDiRete_sollevaOperazioneFallitaSenzaToccareInversa() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        lenient().when(relazioneRepository.findByOrigineAndTipo(marianna, TipoRelazione.SEGUITO))
                .thenReturn(List.of(mariannaGiuseppe));
        doThrow(new QueryTimeoutException("Errore di rete"))
                .when(relazioneRepository).delete(giuseppeMarianna);

        RelazioneException ex = assertThrows(RelazioneException.class,
                () -> gestore.smettiDiSeguire(ID_GIUSEPPE, ID_MARIANNA));

        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, ex.getMotivo());
        verify(relazioneRepository).delete(giuseppeMarianna);
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    /** TF-05: RC1 + ES3 (malfunzionamento del database durante la rimozione). Esito atteso: ES-ERR-NON-RECIPROCA. */
    @Test
    void tf05_relazioneNonReciproca_malfunzionamentoDatabase_sollevaOperazioneFallita() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        doThrow(new DataIntegrityViolationException("Errore DB"))
                .when(relazioneRepository).delete(giuseppeMarianna);

        RelazioneException ex = assertThrows(RelazioneException.class,
                () -> gestore.smettiDiSeguire(ID_GIUSEPPE, ID_MARIANNA));

        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, ex.getMotivo());
        verify(relazioneRepository).delete(giuseppeMarianna);
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    /** TF-06: RC2 + ES3 (malfunzionamento del database durante la rimozione). Esito atteso: ES-ERR-RECIPROCA. */
    @Test
    void tf06_relazioneReciproca_malfunzionamentoDatabase_sollevaOperazioneFallitaSenzaToccareInversa() {
        when(relazioneRepository.findByOrigineAndTipo(giuseppe, TipoRelazione.SEGUITO))
                .thenReturn(List.of(giuseppeMarianna));
        lenient().when(relazioneRepository.findByOrigineAndTipo(marianna, TipoRelazione.SEGUITO))
                .thenReturn(List.of(mariannaGiuseppe));
        doThrow(new DataIntegrityViolationException("Errore DB"))
                .when(relazioneRepository).delete(giuseppeMarianna);

        RelazioneException ex = assertThrows(RelazioneException.class,
                () -> gestore.smettiDiSeguire(ID_GIUSEPPE, ID_MARIANNA));

        assertEquals(MotivoRelazione.OPERAZIONE_FALLITA, ex.getMotivo());
        verify(relazioneRepository).delete(giuseppeMarianna);
        verify(relazioneRepository, never()).delete(mariannaGiuseppe);
    }

    private static Utente utente(Long id, String nickname) {
        Utente utente = new Utente(nickname, nickname, "Test",
                new ImpostazioniUtente(nickname.toLowerCase() + "@test.invalid", "hash-fixture"));
        utente.setIdUtente(id);
        return utente;
    }
}

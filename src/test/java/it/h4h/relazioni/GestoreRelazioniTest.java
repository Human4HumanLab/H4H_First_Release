package it.h4h.relazioni;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.storage.RelazioneRepository;
import it.h4h.storage.UtenteRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Test unitari derivati da UC-REL-01 (Azione di segui), SDD category partition
 * UC-REL-01 e modello class_diagram (classe Control GestoreRelazioni).
 * Frame coperti: TF-REL-01-01 .. TF-REL-01-08.
 *
 * <p>Strictness LENIENT: le letture dei repository non hanno un ordine vincolante
 * nel RAD/SDD; gli stub sono quindi configurati per frame senza imporre la sequenza
 * interna dell'implementazione. Le asserzioni di esito restano esatte.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GestoreRelazioniTest {

    private static final Long RICHIEDENTE = 1L;          // marcorus4
    private static final Long TARGET_SEGUITO = 2L;       // cbianchi12
    private static final Long TARGET_BLOCCANTE = 3L;     // lverdi99
    private static final Long TARGET_INESISTENTE = 999L; // utente_inesistente

    @Mock
    private UtenteRepository utenteRepository;

    @Mock
    private RelazioneRepository relazioneRepository;

    private GestoreRelazioni gestore;
    private Utente marcorus4;
    private Utente cbianchi12;
    private Utente lverdi99;

    @BeforeEach
    void setUp() {
        marcorus4 = new Utente("marcorus4", "Marco", "Rossi",
                new ImpostazioniUtente("marco.rossi@example.test", "hash-marcorus4"));
        cbianchi12 = new Utente("cbianchi12", "Chiara", "Bianchi",
                new ImpostazioniUtente("chiara.bianchi@example.test", "hash-cbianchi12"));
        lverdi99 = new Utente("lverdi99", "Luca", "Verdi",
                new ImpostazioniUtente("luca.verdi@example.test", "hash-lverdi99"));
        gestore = new GestoreRelazioni(utenteRepository, relazioneRepository);
    }

    /** TF-REL-01-01: ES2 BL2 RE2 -> ES-OK-SEGUI. */
    @Test
    void tf01_segui_utente_esistente_non_bloccato_e_non_seguito_salva_sola_relazione_seguito_orientata() {
        when(utenteRepository.findById(RICHIEDENTE)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findById(TARGET_SEGUITO)).thenReturn(Optional.of(cbianchi12));
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                cbianchi12, marcorus4, TipoRelazione.BLOCCATO)).thenReturn(false);
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                marcorus4, cbianchi12, TipoRelazione.SEGUITO)).thenReturn(false);
        when(relazioneRepository.save(any(RelazioneUtente.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RelazioneUtente risultato = gestore.segui(RICHIEDENTE, TARGET_SEGUITO);

        ArgumentCaptor<RelazioneUtente> captor = ArgumentCaptor.forClass(RelazioneUtente.class);
        verify(relazioneRepository, times(1)).save(captor.capture());
        RelazioneUtente salvata = captor.getValue();
        assertSame(marcorus4, salvata.getOrigine());
        assertSame(cbianchi12, salvata.getDestinazione());
        assertEquals(TipoRelazione.SEGUITO, salvata.getTipo());
        assertSame(salvata, risultato);
    }

    /** TF-REL-01-02: ES2 BL2 RE1 -> ES-ERR-GIA-SEGUITO. */
    @Test
    void tf02_segui_utente_gia_seguito_lancia_GIA_SEGUITO_senza_salvare() {
        when(utenteRepository.findById(RICHIEDENTE)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findById(TARGET_SEGUITO)).thenReturn(Optional.of(cbianchi12));
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                cbianchi12, marcorus4, TipoRelazione.BLOCCATO)).thenReturn(false);
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                marcorus4, cbianchi12, TipoRelazione.SEGUITO)).thenReturn(true);

        RelazioneException eccezione = assertThrows(RelazioneException.class,
                () -> gestore.segui(RICHIEDENTE, TARGET_SEGUITO));

        assertEquals(MotivoRelazione.GIA_SEGUITO, eccezione.getMotivo());
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
    }

    /** TF-REL-01-03: ES1 -> ES-ERR-TARGET-INESISTENTE. */
    @Test
    void tf03_segui_target_inesistente_lancia_TARGET_INESISTENTE_senza_salvare() {
        when(utenteRepository.findById(RICHIEDENTE)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findById(TARGET_INESISTENTE)).thenReturn(Optional.empty());

        RelazioneException eccezione = assertThrows(RelazioneException.class,
                () -> gestore.segui(RICHIEDENTE, TARGET_INESISTENTE));

        assertEquals(MotivoRelazione.TARGET_INESISTENTE, eccezione.getMotivo());
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
    }

    /**
     * TF-REL-01-04: ES2 BL1 -> ES-ERR-BLOCCATO. La relazione di blocco preesistente
     * (lverdi99 -> marcorus4) non deve essere modificata: nessun save e nessun
     * salvataggio di relazioni di seguito. La rimozione non è verificabile con
     * l'Ambito approvato (nessun metodo di eliminazione previsto per RelazioneRepository).
     */
    @Test
    void tf04_segui_target_che_ha_bloccato_richiedente_lancia_UTENTE_BLOCCATO_senza_salvare() {
        when(utenteRepository.findById(RICHIEDENTE)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findById(TARGET_BLOCCANTE)).thenReturn(Optional.of(lverdi99));
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                lverdi99, marcorus4, TipoRelazione.BLOCCATO)).thenReturn(true);

        RelazioneException eccezione = assertThrows(RelazioneException.class,
                () -> gestore.segui(RICHIEDENTE, TARGET_BLOCCANTE));

        assertEquals(MotivoRelazione.UTENTE_BLOCCATO, eccezione.getMotivo());
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
    }

    /** TF-REL-01-05: ST1 -> ES-OK-STA-SEGUENDO-TRUE. */
    @Test
    void tf05_staSeguendo_con_relazione_seguito_presente_restituisce_true_senza_scritture() {
        when(utenteRepository.findById(RICHIEDENTE)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findById(TARGET_SEGUITO)).thenReturn(Optional.of(cbianchi12));
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                marcorus4, cbianchi12, TipoRelazione.SEGUITO)).thenReturn(true);

        boolean risultato = gestore.staSeguendo(RICHIEDENTE, TARGET_SEGUITO);

        assertTrue(risultato);
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
    }

    /** TF-REL-01-06: ST2 -> ES-OK-STA-SEGUENDO-FALSE. */
    @Test
    void tf06_staSeguendo_senza_relazione_seguito_restituisce_false_senza_scritture() {
        when(utenteRepository.findById(RICHIEDENTE)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findById(TARGET_SEGUITO)).thenReturn(Optional.of(cbianchi12));
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                marcorus4, cbianchi12, TipoRelazione.SEGUITO)).thenReturn(false);

        boolean risultato = gestore.staSeguendo(RICHIEDENTE, TARGET_SEGUITO);

        assertFalse(risultato);
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
    }

    /** TF-REL-01-07: BP1 -> ES-OK-BLOCCATO-TRUE (flusso 3b). */
    @Test
    void tf07_isBloccatoDa_con_blocco_del_target_restituisce_true_senza_scritture() {
        when(utenteRepository.findById(RICHIEDENTE)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findById(TARGET_BLOCCANTE)).thenReturn(Optional.of(lverdi99));
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                lverdi99, marcorus4, TipoRelazione.BLOCCATO)).thenReturn(true);

        boolean risultato = gestore.isBloccatoDa(RICHIEDENTE, TARGET_BLOCCANTE);

        assertTrue(risultato);
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
    }

    /** TF-REL-01-08: BP2 -> ES-OK-BLOCCATO-FALSE (flusso 3b, nessun blocco). */
    @Test
    void tf08_isBloccatoDa_senza_blocco_del_target_restituisce_false_senza_scritture() {
        when(utenteRepository.findById(RICHIEDENTE)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findById(TARGET_SEGUITO)).thenReturn(Optional.of(cbianchi12));
        when(relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                cbianchi12, marcorus4, TipoRelazione.BLOCCATO)).thenReturn(false);

        boolean risultato = gestore.isBloccatoDa(RICHIEDENTE, TARGET_SEGUITO);

        assertFalse(risultato);
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
    }
}

package it.h4h.relazioni;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.contenuti.GestoreContenuti;
import it.h4h.contenuti.Post;
import it.h4h.storage.PostRepository;
import it.h4h.storage.RelazioneRepository;
import it.h4h.storage.UtenteRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/**
 * Test unitari di UC-REL-01, Fasi B e C (ricerca utenti e feed Home).
 *
 * Fonti degli oracle: docs/rad/UC-REL-01.md (flussi 1a, 1b, passi 1-2),
 * docs/sdd/UC-REL-01-category-partition.md (TF-REL-01-09..13, ES-OK-RICERCA-TROVATO,
 * ES-OK-RICERCA-VUOTA, ES-OK-FEED-SOLO-SEGUITI, ES-OK-FEED-VUOTO),
 * docs/requirements/REQ-REL-01(3).md, REQ-REL-01(5).md, docs/modelli/class_diagram.puml.
 * I test non derivano dal codice implementativo né da test preesistenti.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GestoreRelazioniRicercaFeedTest {

    @Mock
    private UtenteRepository utenteRepository;

    @Mock
    private RelazioneRepository relazioneRepository;

    @Mock
    private PostRepository postRepository;

    private GestoreRelazioni gestoreRelazioni;
    private GestoreContenuti gestoreContenuti;

    private Utente marcorus4;
    private Utente cbianchi12;
    private Utente lverdi99;

    @BeforeEach
    void setUp() {
        gestoreRelazioni = new GestoreRelazioni(utenteRepository, relazioneRepository);
        gestoreContenuti = new GestoreContenuti(postRepository);

        marcorus4 = new Utente("marcorus4", "Marco", "Rossi",
                new ImpostazioniUtente("marcorus4@test.invalid", "hash-fittizio-1"));
        cbianchi12 = new Utente("cbianchi12", "Carla", "Bianchi",
                new ImpostazioniUtente("cbianchi12@test.invalid", "hash-fittizio-2"));
        lverdi99 = new Utente("lverdi99", "Luca", "Verdi",
                new ImpostazioniUtente("lverdi99@test.invalid", "hash-fittizio-3"));
    }

    // TF-REL-01-09 — classi di equivalenza RI1: corrispondenza trovata, non bloccante.
    // Esito atteso ES-OK-RICERCA-TROVATO (UC-REL-01 passi 1-2, REQ-REL-01(5)).
    @Test
    void tf09_cercaUtenti_corrispondenzaNonBloccante_restituisceSoloCbianchi12() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findByNicknameContainingIgnoreCase("cbianchi"))
                .thenReturn(List.of(cbianchi12));
        when(relazioneRepository.findByDestinazioneAndTipo(marcorus4, TipoRelazione.BLOCCATO))
                .thenReturn(List.of());

        List<Utente> risultato = gestoreRelazioni.cercaUtenti(1L, "cbianchi");

        assertEquals(1, risultato.size());
        assertSame(cbianchi12, risultato.get(0));
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    // TF-REL-01-10 — classe di equivalenza RI2: nessuna corrispondenza (flusso 1a).
    // Esito atteso ES-OK-RICERCA-VUOTA (lista vuota, nessuna eccezione).
    @Test
    void tf10_cercaUtenti_nessunaCorrispondenza_restituisceListaVuota() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findByNicknameContainingIgnoreCase("utente_inesistente"))
                .thenReturn(List.of());
        when(relazioneRepository.findByDestinazioneAndTipo(marcorus4, TipoRelazione.BLOCCATO))
                .thenReturn(List.of());

        List<Utente> risultato = gestoreRelazioni.cercaUtenti(1L, "utente_inesistente");

        assertTrue(risultato.isEmpty());
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    // TF-REL-01-11 — classe di equivalenza RI3: corrispondenza trovata ma bloccante (flusso 1b).
    // lverdi99 ha bloccato marcorus4 (origine = lverdi99, destinazione = marcorus4, BLOCCATO),
    // quindi lverdi99 non deve comparire nella lista. Esito atteso ES-OK-RICERCA-VUOTA.
    @Test
    void tf11_cercaUtenti_corrispondenzaBloccante_escludeLVerdi99() {
        when(utenteRepository.findById(1L)).thenReturn(Optional.of(marcorus4));
        when(utenteRepository.findByNicknameContainingIgnoreCase("lverdi99"))
                .thenReturn(List.of(lverdi99));
        when(relazioneRepository.findByDestinazioneAndTipo(marcorus4, TipoRelazione.BLOCCATO))
                .thenReturn(List.of(new RelazioneUtente(TipoRelazione.BLOCCATO, lverdi99, marcorus4)));

        List<Utente> risultato = gestoreRelazioni.cercaUtenti(1L, "lverdi99");

        assertTrue(risultato.isEmpty());
        verify(relazioneRepository, never()).save(any(RelazioneUtente.class));
        verify(utenteRepository, never()).save(any(Utente.class));
    }

    // TF-REL-01-12 — classe FD1: lista seguiti non vuota (solo cbianchi12).
    // Esito atteso ES-OK-FEED-SOLO-SEGUITI: il repository è interrogato con la sola lista
    // [cbianchi12] (nessun lverdi99, non seguito) e i Post restituiti sono quelli di cbianchi12
    // nell'ordine restituito dalla query (REQ-REL-01(3), REQ-REL-01(4)).
    @Test
    void tf12_feedSeguiti_listaNonVuota_interrogaSoloSeguitiERestituisceSuoiPost() {
        Post postRecente = new Post(cbianchi12, "post recente", null);
        Post postVecchio = new Post(cbianchi12, "post vecchio", null);
        when(postRepository.findByAutoreInOrderByDataPubblicazioneDesc(List.of(cbianchi12)))
                .thenReturn(List.of(postRecente, postVecchio));

        List<Post> risultato = gestoreContenuti.feedSeguiti(List.of(cbianchi12));

        verify(postRepository).findByAutoreInOrderByDataPubblicazioneDesc(List.of(cbianchi12));
        assertEquals(2, risultato.size());
        assertSame(postRecente, risultato.get(0));
        assertSame(postVecchio, risultato.get(1));
        for (Post post : risultato) {
            assertSame(cbianchi12, post.getAutore());
        }
    }

    // TF-REL-01-13 — classe FD2: lista seguiti vuota.
    // Esito atteso ES-OK-FEED-VUOTO: lista vuota e PostRepository non invocato.
    @Test
    void tf13_feedSeguiti_listaVuota_restituisceVuotaSenzaInterrogareRepository() {
        List<Post> risultato = gestoreContenuti.feedSeguiti(List.of());

        assertTrue(risultato.isEmpty());
        verifyNoInteractions(postRepository);
    }
}

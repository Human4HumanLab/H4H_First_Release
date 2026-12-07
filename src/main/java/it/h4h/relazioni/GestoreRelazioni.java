package it.h4h.relazioni;

import it.h4h.account.Utente;
import it.h4h.storage.RelazioneRepository;
import it.h4h.storage.UtenteRepository;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Control delle relazioni tra utenti: azione «segui» con controlli su esistenza del target, blocco da parte
 * del target e relazione già attiva (UC-REL-01, Fase A); azione «smetti di seguire» (UC-REL-02); letture di stato
 * per la vista e per il feed. Il richiedente è passato come parametro (il recupero dalla sessione è responsabilità
 * del livello web). In caso di rifiuto di {@link #segui(Long, Long)} nulla viene salvato.
 *
 * @h4h-trace UC-REL-01 UC-REL-02 REQ-F-REL-01 REQ-F-REL-02 REQ-F-REL-03 REQ-F-REL-04 REQ-F-REL-05 REQ-NF-USA-03
 */
@Service
public class GestoreRelazioni {

    private final UtenteRepository utenteRepository;
    private final RelazioneRepository relazioneRepository;

    public GestoreRelazioni(UtenteRepository utenteRepository, RelazioneRepository relazioneRepository) {
        this.utenteRepository = utenteRepository;
        this.relazioneRepository = relazioneRepository;
    }

    /**
     * Fa seguire al richiedente il target. Crea la sola relazione {@code richiedente -> target} di tipo
     * {@link TipoRelazione#SEGUITO}; non crea alcuna relazione inversa.
     *
     * @param idRichiedente id dell'utente autenticato che segue
     * @param idTarget id dell'utente da seguire
     * @return la relazione salvata
     * @throws RelazioneException con {@link MotivoRelazione#TARGET_INESISTENTE} se il target non esiste,
     *         {@link MotivoRelazione#UTENTE_BLOCCATO} se il target ha bloccato il richiedente,
     *         {@link MotivoRelazione#GIA_SEGUITO} se la relazione di seguito è già presente
     */
    @Transactional
    public RelazioneUtente segui(Long idRichiedente, Long idTarget) {
        Utente target = utenteRepository.findById(idTarget)
                .orElseThrow(() -> new RelazioneException(MotivoRelazione.TARGET_INESISTENTE));
        Utente richiedente = utenteRepository.findById(idRichiedente).orElseThrow();
        if (relazioneRepository.existsByOrigineAndDestinazioneAndTipo(target, richiedente, TipoRelazione.BLOCCATO)) {
            throw new RelazioneException(MotivoRelazione.UTENTE_BLOCCATO);
        }
        if (relazioneRepository.existsByOrigineAndDestinazioneAndTipo(richiedente, target, TipoRelazione.SEGUITO)) {
            throw new RelazioneException(MotivoRelazione.GIA_SEGUITO);
        }
        return relazioneRepository.save(new RelazioneUtente(TipoRelazione.SEGUITO, richiedente, target));
    }

    /**
     * Fa smettere di seguire al richiedente il target (UC-REL-02). Rimuove la sola relazione
     * {@code richiedente -> target} di tipo {@link TipoRelazione#SEGUITO}; l'eventuale relazione inversa
     * {@code target -> richiedente} non viene toccata. Nessuna conferma richiesta (REQ-NF-USA-03).
     * Se il richiedente o il target non esistono, o se il richiedente non segue il target, il metodo
     * non elimina nulla e non solleva eccezioni (comportamento idempotente).
     *
     * @param idRichiedente id dell'utente autenticato che smette di seguire
     * @param idTarget id dell'utente da smettere di seguire
     * @throws RelazioneException con {@link MotivoRelazione#OPERAZIONE_FALLITA} se una chiamata al repository
     *         fallisce; l'errore è intercettato solo attorno alle chiamate al repository
     */
    @Transactional
    public void smettiDiSeguire(Long idRichiedente, Long idTarget) {
        try {
            Optional<Utente> richiedente = utenteRepository.findById(idRichiedente);
            Optional<Utente> target = utenteRepository.findById(idTarget);
            if (richiedente.isEmpty() || target.isEmpty()) {
                return;
            }
            relazioneRepository.findByOrigineAndTipo(richiedente.get(), TipoRelazione.SEGUITO).stream()
                    .filter(relazione -> Objects.equals(relazione.getDestinazione().getIdUtente(), idTarget))
                    .findFirst()
                    .ifPresent(relazioneRepository::delete);
        } catch (RuntimeException errore) {
            throw new RelazioneException(MotivoRelazione.OPERAZIONE_FALLITA);
        }
    }

    /**
     * Indica se il richiedente segue il target (stato per il bottone «Segui» / «Segui già»). Sola lettura.
     *
     * @param idRichiedente id dell'utente autenticato
     * @param idTarget id dell'utente osservato
     * @return {@code true} se esiste la relazione {@code richiedente -> target} di tipo SEGUITO
     */
    @Transactional(readOnly = true)
    public boolean staSeguendo(Long idRichiedente, Long idTarget) {
        Optional<Utente> richiedente = utenteRepository.findById(idRichiedente);
        Optional<Utente> target = utenteRepository.findById(idTarget);
        if (richiedente.isEmpty() || target.isEmpty()) {
            return false;
        }
        return relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                richiedente.get(), target.get(), TipoRelazione.SEGUITO);
    }

    /**
     * Indica se il target ha bloccato il richiedente (flusso 3b di UC-REL-01). Sola lettura.
     *
     * @param idRichiedente id dell'utente autenticato
     * @param idTarget id dell'utente osservato
     * @return {@code true} se esiste la relazione {@code target -> richiedente} di tipo BLOCCATO
     */
    @Transactional(readOnly = true)
    public boolean isBloccatoDa(Long idRichiedente, Long idTarget) {
        Optional<Utente> richiedente = utenteRepository.findById(idRichiedente);
        Optional<Utente> target = utenteRepository.findById(idTarget);
        if (richiedente.isEmpty() || target.isEmpty()) {
            return false;
        }
        return relazioneRepository.existsByOrigineAndDestinazioneAndTipo(
                target.get(), richiedente.get(), TipoRelazione.BLOCCATO);
    }

    /**
     * Cerca gli utenti per nickname (UC-REL-01, flussi 1a/1b). Esclude gli utenti che hanno bloccato il richiedente
     * (relazioni BLOCCATO con destinazione il richiedente). Sola lettura: nessuna relazione viene salvata.
     *
     * @param idRichiedente id dell'utente autenticato che effettua la ricerca
     * @param query testo cercato nel nickname, senza distinzione tra maiuscole e minuscole
     * @return utenti corrispondenti non bloccanti; lista vuota se non ce ne sono o se il richiedente non esiste
     */
    @Transactional(readOnly = true)
    public List<Utente> cercaUtenti(Long idRichiedente, String query) {
        Optional<Utente> richiedente = utenteRepository.findById(idRichiedente);
        if (richiedente.isEmpty()) {
            return List.of();
        }
        List<Utente> bloccanti = relazioneRepository.findByDestinazioneAndTipo(richiedente.get(), TipoRelazione.BLOCCATO)
                .stream()
                .map(RelazioneUtente::getOrigine)
                .toList();
        return utenteRepository.findByNicknameContainingIgnoreCase(query).stream()
                .filter(candidato -> !bloccanti.contains(candidato))
                .toList();
    }

    /**
     * Utenti seguiti dal richiedente, per la composizione del feed (REQ-REL-01(3)). Sola lettura.
     *
     * @param idRichiedente id dell'utente autenticato
     * @return utenti destinazione delle relazioni SEGUITO del richiedente; lista vuota se non ne segue nessuno
     */
    @Transactional(readOnly = true)
    public List<Utente> getUtentiSeguiti(Long idRichiedente) {
        Optional<Utente> richiedente = utenteRepository.findById(idRichiedente);
        if (richiedente.isEmpty()) {
            return List.of();
        }
        return relazioneRepository.findByOrigineAndTipo(richiedente.get(), TipoRelazione.SEGUITO).stream()
                .map(RelazioneUtente::getDestinazione)
                .toList();
    }
}

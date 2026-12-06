package it.h4h.bendig;

import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.storage.UtenteRepository;
import java.time.LocalDate;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

/**
 * Control del limite d'uso giornaliero (UC-BEN-01): impostazione, modifica, rimozione e annullamento,
 * più il conteggio dei minuti di utilizzo. Riceve l'utente come parametro e non dipende da GestoreSessione.
 * Nei flussi funzionali nessuna eccezione viene propagata: gli esiti sono restituiti come {@link EsitoLimite}.
 *
 * Non è annotato con {@code @Transactional}: con una transazione esterna, l'eccezione di persistenza
 * marcherebbe la transazione come rollback-only e il commit fallirebbe, propagando un'eccezione.
 *
 * @h4h-trace UC-BEN-01 REQ-F-BEN-01
 */
@Service
public class GestoreUtilizzo {

    public static final int MINUTI_MINIMI = 5;
    public static final int MINUTI_MASSIMI = 1200;
    public static final int PASSO_MINUTI = 5;

    private final UtenteRepository utenteRepository;

    public GestoreUtilizzo(UtenteRepository utenteRepository) {
        this.utenteRepository = utenteRepository;
    }

    /**
     * Applica l'azione richiesta sul limite d'uso giornaliero dell'utente.
     * IMPOSTA richiede {@code minuti} tra 5 e 1200, multipli di 5; RIMUOVI e ANNULLA ignorano {@code minuti}.
     * Lo stato risultante è quello dell'oggetto {@code utente}: il valore precedente è ripristinato
     * in caso di errore di persistenza.
     *
     * @param utente utente di cui modificare il limite
     * @param azione azione richiesta
     * @param minuti durata in minuti (solo per IMPOSTA)
     * @return esito dell'operazione
     */
    public EsitoLimite gestisciLimite(Utente utente, AzioneLimite azione, Integer minuti) {
        ImpostazioniUtente impostazioni = utente.getImpostazioni();
        Integer precedente = impostazioni.getLimiteGiornaliero();
        Integer nuovo;
        EsitoLimite esitoAtteso;
        switch (azione) {
            case ANNULLA:
                return EsitoLimite.OPERAZIONE_ANNULLATA;
            case RIMUOVI:
                nuovo = null;
                esitoAtteso = EsitoLimite.LIMITE_RIMOSSO;
                break;
            case IMPOSTA:
                if (!durataValida(minuti)) {
                    return EsitoLimite.ERRORE_VALIDAZIONE;
                }
                nuovo = minuti;
                esitoAtteso = EsitoLimite.LIMITE_SALVATO;
                break;
            default:
                throw new IllegalArgumentException("Azione non gestita: " + azione);
        }
        impostazioni.setLimiteGiornaliero(nuovo);
        try {
            utenteRepository.save(utente);
            return esitoAtteso;
        } catch (DataAccessException errore) {
            impostazioni.setLimiteGiornaliero(precedente);
            return EsitoLimite.ERRORE_PERSISTENZA;
        }
    }

    /**
     * @param utente utente di cui leggere il limite
     * @return il limite in minuti, o {@code null} se non è impostato
     */
    public Integer recuperaLimite(Utente utente) {
        return utente.getImpostazioni().getLimiteGiornaliero();
    }

    /**
     * Conta un minuto d'uso per la data indicata. Se il giorno cambia, il conteggio riparte da zero.
     * In caso di errore di persistenza lo stato dell'utilizzo è ripristinato e il metodo ritorna {@code false}.
     *
     * @param utente utente che sta usando l'applicazione
     * @param oggi data corrente
     * @return {@code true} se il limite è impostato e raggiunto o superato, {@code false} altrimenti
     */
    public boolean registraMinuto(Utente utente, LocalDate oggi) {
        UtilizzoGiornaliero utilizzo = utente.getUtilizzo();
        boolean creato = utilizzo == null;
        int tempoPrecedente = 0;
        LocalDate dataPrecedente = null;
        if (creato) {
            utilizzo = new UtilizzoGiornaliero(0, oggi);
            utente.setUtilizzo(utilizzo);
        } else {
            tempoPrecedente = utilizzo.getTempoDiUtilizzo();
            dataPrecedente = utilizzo.getData();
            if (!oggi.equals(dataPrecedente)) {
                utilizzo.setTempoDiUtilizzo(0);
                utilizzo.setData(oggi);
            }
        }
        utilizzo.setTempoDiUtilizzo(utilizzo.getTempoDiUtilizzo() + 1);
        try {
            utenteRepository.save(utente);
        } catch (DataAccessException errore) {
            if (creato) {
                utente.setUtilizzo(null);
            } else {
                utilizzo.setTempoDiUtilizzo(tempoPrecedente);
                utilizzo.setData(dataPrecedente);
            }
            return false;
        }
        Integer limite = recuperaLimite(utente);
        return limite != null && utilizzo.getTempoDiUtilizzo() >= limite;
    }

    private static boolean durataValida(Integer minuti) {
        return minuti != null
                && minuti >= MINUTI_MINIMI
                && minuti <= MINUTI_MASSIMI
                && minuti % PASSO_MINUTI == 0;
    }
}

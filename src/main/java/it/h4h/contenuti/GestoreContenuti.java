package it.h4h.contenuti;

import it.h4h.account.Utente;
import it.h4h.storage.PostRepository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Facade della pubblicazione di contenuti (UC-CON-01). Valida il contenuto (testo e/o immagine),
 * controlla che l'immagine sia JPG o PNG (verifica del tipo MIME dichiarato e della firma dei byte)
 * e persiste il {@link Post} associato all'autore. In caso di errore non salva nulla.
 *
 * @h4h-trace UC-CON-01 SD_CON_01 REQ-F-CON-01 REQ-NF-USA-07
 */
@Service
public class GestoreContenuti {

    static final String CONTENUTO_VUOTO = "Inserire un testo oppure caricare un'immagine";
    static final String FORMATO_NON_SUPPORTATO = "Formato non supportato: caricare un'immagine in formato JPG o PNG";

    static final String FORMATO_JPG = "JPG";
    static final String FORMATO_PNG = "PNG";

    private static final byte[] FIRMA_JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] FIRMA_PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

    private final PostRepository postRepository;

    public GestoreContenuti(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    /**
     * Pubblica un post con testo e/o immagine.
     *
     * @param autore utente autenticato che pubblica
     * @param testo testo del post; {@code null} o solo spazi equivalgono ad assenza di testo
     * @param file immagine allegata; {@code null} o vuota equivale ad assenza di immagine
     * @return il post salvato
     * @throws IllegalArgumentException se mancano sia testo sia immagine, o se l'immagine non è JPG/PNG;
     *         in tal caso nulla viene salvato
     */
    @Transactional
    public Post pubblicaPost(Utente autore, String testo, MultipartFile file) {
        String testoNormalizzato = testo == null || testo.trim().isEmpty() ? null : testo.trim();
        boolean immagineAssente = file == null || file.isEmpty();
        if (testoNormalizzato == null && immagineAssente) {
            throw new IllegalArgumentException(CONTENUTO_VUOTO);
        }
        Immagine immagine = immagineAssente ? null : creaImmagine(file);
        return postRepository.save(new Post(autore, testoNormalizzato, immagine));
    }

    private static Immagine creaImmagine(MultipartFile file) {
        byte[] bytes = leggiBytes(file);
        String formato = formatoSupportato(file.getContentType(), bytes);
        if (formato == null) {
            throw new IllegalArgumentException(FORMATO_NON_SUPPORTATO);
        }
        return new Immagine(bytes, formato, null);
    }

    private static byte[] leggiBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Impossibile leggere il file caricato", e);
        }
    }

    /** Restituisce il formato ammesso, oppure {@code null} se tipo MIME e firma non sono entrambi JPG o PNG. */
    private static String formatoSupportato(String contentType, byte[] bytes) {
        if (contentType == null) {
            return null;
        }
        String tipo = contentType.toLowerCase(Locale.ROOT);
        if ("image/jpeg".equals(tipo) && iniziaCon(bytes, FIRMA_JPG)) {
            return FORMATO_JPG;
        }
        if ("image/png".equals(tipo) && iniziaCon(bytes, FIRMA_PNG)) {
            return FORMATO_PNG;
        }
        return null;
    }

    private static boolean iniziaCon(byte[] bytes, byte[] firma) {
        return bytes.length >= firma.length && Arrays.equals(Arrays.copyOf(bytes, firma.length), firma);
    }
}

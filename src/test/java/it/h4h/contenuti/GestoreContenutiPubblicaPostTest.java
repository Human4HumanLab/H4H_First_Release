package it.h4h.contenuti;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import it.h4h.account.ImpostazioniUtente;
import it.h4h.account.Utente;
import it.h4h.storage.PostRepository;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

/**
 * Test di unità del metodo {@code GestoreContenuti.pubblicaPost(Utente, String, MultipartFile)}.
 *
 * <p>Fonti degli oracoli (esclusivamente specifica approvata):
 * docs/rad/UC-CON-01.md, docs/sdd/UC-CON-01-category-partition.md (TF/TC),
 * docs/requirements/REQ-CON-01 (1..3).md, docs/modelli/sd_con01.puml, docs/modelli/class_diagram.puml.
 *
 * <p>Il {@code PostRepository} è sostituito da un mock: {@code GestoreContenuti} è qualificato
 * come {@code control} in sd_con01.puml, e il mock serve solo a verificare l'invocazione di
 * {@code save}. Non è stato letto alcun codice implementativo.
 */
@ExtendWith(MockitoExtension.class)
class GestoreContenutiPubblicaPostTest {

    private static final String MSG_TESTO_O_IMMAGINE = "Inserire un testo oppure caricare un'immagine";
    private static final String MSG_FORMATO_ERRATO = "Formato Errato";

    // Firme dei byte da REQ-NF-USA-07 / L7.
    private static final byte[] FIRMA_JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] FIRMA_PNG = {
        (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    // Contenuti di esempio: dopo la firma il payload è arbitrario, l'oracolo confronta i byte caricati.
    private static final byte[] JPG_BYTES = concat(FIRMA_JPG, new byte[] {0x00, 0x10, 0x4A, 0x46});
    private static final byte[] PNG_BYTES = concat(FIRMA_PNG, new byte[] {0x00, 0x00, 0x00, 0x0D});
    // Contenuto PDF (primi byte 25 50 44 46), come da TC-CON-01-06.
    private static final byte[] PDF_BYTES = "%PDF-1.4".getBytes(StandardCharsets.US_ASCII);

    @Mock
    private PostRepository postRepository;

    private GestoreContenuti gestore;
    private Utente autore;

    @BeforeEach
    void setUp() {
        gestore = new GestoreContenuti(postRepository);
        autore = new Utente(
                "giulia",
                "Giulia",
                "Rossi",
                new ImpostazioniUtente("giulia@example.it", "hash-password"));
    }

    // TF-CON-01-01: testo vuoto (null) e immagine assente (null) -> IllegalArgumentException.
    @Test
    void tf01_testoNullEFileNullSollevaErroreSenzaSalvataggio() {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> gestore.pubblicaPost(autore, null, null));

        assertEquals(MSG_TESTO_O_IMMAGINE, e.getMessage());
        verify(postRepository, never()).save(any());
    }

    // TF-CON-01-01 (caso aggiuntivo): testo "solo spazi" (trim) e file vuoto = assenza di contenuto.
    @Test
    void tf01_testoSoloSpaziEFileVuotoSollevaErroreSenzaSalvataggio() {
        MockMultipartFile fileVuoto = new MockMultipartFile("file", "allegato", "image/jpeg", new byte[0]);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> gestore.pubblicaPost(autore, "   ", fileVuoto));

        assertEquals(MSG_TESTO_O_IMMAGINE, e.getMessage());
        verify(postRepository, never()).save(any());
    }

    // TF-CON-01-02: solo testo, immagine assente -> Post salvato con testo e immagine null.
    @Test
    void tf02_soloTestoSalvaPostSenzaImmagine() {
        String testo = "Tantissimi auguri a mio zio che oggi compie 67 anni!!";

        gestore.pubblicaPost(autore, testo, null);

        Post salvato = verificaSalvataggioUnico();
        assertSame(autore, salvato.getAutore());
        assertEquals(testo, salvato.getTesto());
        assertNull(salvato.getImmagine());
        assertNotNull(salvato.getDataPubblicazione());
    }

    // TF-CON-01-03: sola immagine JPG valida -> file = byte caricati, formato "JPG", testoAlternativo null.
    @Test
    void tf03_soloImmagineJpegSalvaPostConFormatoJPG() {
        gestore.pubblicaPost(autore, null, file("image/jpeg", JPG_BYTES));

        Post salvato = verificaSalvataggioUnico();
        assertSame(autore, salvato.getAutore());
        assertNull(salvato.getTesto());
        assertNotNull(salvato.getDataPubblicazione());
        Immagine immagine = salvato.getImmagine();
        assertNotNull(immagine);
        assertArrayEquals(JPG_BYTES, immagine.getFile());
        assertEquals("JPG", immagine.getFormato());
        assertNull(immagine.getTestoAlternativo());
    }

    // TF-CON-01-03 (caso aggiuntivo, variante PNG della stessa classe FI1; mappatura da L6).
    @Test
    void tf03_soloImmaginePngSalvaPostConFormatoPNG() {
        gestore.pubblicaPost(autore, null, file("image/png", PNG_BYTES));

        Post salvato = verificaSalvataggioUnico();
        assertSame(autore, salvato.getAutore());
        assertNull(salvato.getTesto());
        assertNotNull(salvato.getDataPubblicazione());
        Immagine immagine = salvato.getImmagine();
        assertNotNull(immagine);
        assertArrayEquals(PNG_BYTES, immagine.getFile());
        assertEquals("PNG", immagine.getFormato());
        assertNull(immagine.getTestoAlternativo());
    }

    // TF-CON-01-04: testo "My View" e immagine JPG valida -> Post con testo, file, formato "JPG", testoAlternativo null.
    @Test
    void tf04_testoEImmagineJpegSalvaPostConTestoEImmagine() {
        gestore.pubblicaPost(autore, "My View", file("image/jpeg", JPG_BYTES));

        Post salvato = verificaSalvataggioUnico();
        assertSame(autore, salvato.getAutore());
        assertEquals("My View", salvato.getTesto());
        assertNotNull(salvato.getDataPubblicazione());
        Immagine immagine = salvato.getImmagine();
        assertNotNull(immagine);
        assertArrayEquals(JPG_BYTES, immagine.getFile());
        assertEquals("JPG", immagine.getFormato());
        assertNull(immagine.getTestoAlternativo());
    }

    // TF-CON-01-05: formato diverso da JPG/PNG (documento PDF) -> "Formato Errato", nessun salvataggio.
    @Test
    void tf05_formatoNonSupportatoSollevaFormatoErratoSenzaSalvataggio() {
        verificaRifiutoFormatoErrato(
                "Appunti della riunione di oggi.",
                file("application/pdf", PDF_BYTES));
    }

    // TF-CON-01-06: MIME image/jpeg dichiarato ma contenuto PDF -> "Formato Errato", nessun salvataggio.
    @Test
    void tf06_mimeJpegConContenutoPdfSollevaFormatoErratoSenzaSalvataggio() {
        verificaRifiutoFormatoErrato("Foto della gita", file("image/jpeg", PDF_BYTES));
    }

    // TF-CON-01-06 (caso aggiuntivo da REQ-NF-USA-07: "MIME e firma incoerenti" = formato non supportato).
    @Test
    void tf06_mimeJpegConFirmaPngSollevaFormatoErratoSenzaSalvataggio() {
        verificaRifiutoFormatoErrato("Foto della gita", file("image/jpeg", PNG_BYTES));
    }

    // TF-CON-01-06 (caso aggiuntivo da REQ-NF-USA-07: MIME e firma incoerenti, direzione opposta).
    @Test
    void tf06_mimePngConFirmaJpegSollevaFormatoErratoSenzaSalvataggio() {
        verificaRifiutoFormatoErrato("Foto della gita", file("image/png", JPG_BYTES));
    }

    private void verificaRifiutoFormatoErrato(String testo, MockMultipartFile allegato) {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> gestore.pubblicaPost(autore, testo, allegato));

        assertEquals(MSG_FORMATO_ERRATO, e.getMessage());
        verify(postRepository, never()).save(any());
    }

    private Post verificaSalvataggioUnico() {
        ArgumentCaptor<Post> captor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(captor.capture());
        return captor.getValue();
    }

    private static MockMultipartFile file(String mimeDichiarato, byte[] contenuto) {
        return new MockMultipartFile("file", "allegato", mimeDichiarato, contenuto);
    }

    private static byte[] concat(byte[] primo, byte[] secondo) {
        byte[] risultato = new byte[primo.length + secondo.length];
        System.arraycopy(primo, 0, risultato, 0, primo.length);
        System.arraycopy(secondo, 0, risultato, primo.length, secondo.length);
        return risultato;
    }
}

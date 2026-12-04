package it.h4h.contenuti;

import org.springframework.web.multipart.MultipartFile;

/**
 * Dati del modulo di pubblicazione: testo e immagine opzionali (UC-CON-01).
 *
 * @h4h-trace UC-CON-01 SD_CON_01 REQ-F-CON-01 REQ-NF-USA-07
 */
public class FormPubblicazione {

    private String testo;
    private MultipartFile file;

    public String getTesto() {
        return testo;
    }

    public void setTesto(String testo) {
        this.testo = testo;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }
}

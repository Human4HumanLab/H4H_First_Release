package it.h4h.contenuti;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

/**
 * Immagine allegata a un {@link Post}. Formati ammessi: JPG e PNG (REQ-NF-USA-07).
 *
 * @h4h-trace UC-CON-01 SD_CON_01 REQ-F-CON-01 REQ-NF-USA-07
 */
@Entity
@Table(name = "immagine")
public class Immagine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idImmagine;

    @Lob
    @Column(nullable = false)
    private byte[] file;

    @Column(nullable = false)
    private String formato;

    private String testoAlternativo;

    protected Immagine() {
        // richiesto da JPA
    }

    public Immagine(byte[] file, String formato, String testoAlternativo) {
        this.file = file;
        this.formato = formato;
        this.testoAlternativo = testoAlternativo;
    }

    public byte[] getFile() {
        return file;
    }

    public String getFormato() {
        return formato;
    }

    public String getTestoAlternativo() {
        return testoAlternativo;
    }
}

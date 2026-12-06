package it.h4h.bendig;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/**
 * Tempo d'uso registrato per l'utente nella giornata {@code data} (UC-BEN-01), in minuti.
 * Composizione 1-1 con {@link it.h4h.account.Utente}.
 *
 * @h4h-trace UC-BEN-01 REQ-F-BEN-01
 */
@Entity
@Table(name = "utilizzo_giornaliero")
public class UtilizzoGiornaliero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int tempoDiUtilizzo;

    @Column(nullable = false)
    private LocalDate data;

    protected UtilizzoGiornaliero() {
        // richiesto da JPA
    }

    public UtilizzoGiornaliero(int tempoDiUtilizzo, LocalDate data) {
        this.tempoDiUtilizzo = tempoDiUtilizzo;
        this.data = data;
    }

    public Long getId() {
        return id;
    }

    public int getTempoDiUtilizzo() {
        return tempoDiUtilizzo;
    }

    public void setTempoDiUtilizzo(int tempoDiUtilizzo) {
        this.tempoDiUtilizzo = tempoDiUtilizzo;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }
}

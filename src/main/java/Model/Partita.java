package Model;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class Partita {
    private int id;
    private String zona;
    private int numGiocatori;
    private int durata; // in minuti
    private LocalDateTime orario;
    private String luogo;
    private BigDecimal prezzoPerGiocatore;
    private int creatoreId;
    private String creatoreUsername; // per mostrare il nome del creatore
    private int numPrenotazioni; // numero di persone prenotate

    // Costruttore completo
    public Partita(int id, String zona, int numGiocatori, int durata, LocalDateTime orario,
                   String luogo, BigDecimal prezzoPerGiocatore, int creatoreId, String creatoreUsername) {
        this.id = id;
        this.zona = zona;
        this.numGiocatori = numGiocatori;
        this.durata = durata;
        this.orario = orario;
        this.luogo = luogo;
        this.prezzoPerGiocatore = prezzoPerGiocatore;
        this.creatoreId = creatoreId;
        this.creatoreUsername = creatoreUsername;
        this.numPrenotazioni = 0; // Inizialmente 0, verrà aggiornato dal database
    }

    // Costruttore per creare nuova partita (senza ID)
    public Partita(String zona, int numGiocatori, int durata, LocalDateTime orario,
                   String luogo, BigDecimal prezzoPerGiocatore, int creatoreId) {
        this.zona = zona;
        this.numGiocatori = numGiocatori;
        this.durata = durata;
        this.orario = orario;
        this.luogo = luogo;
        this.prezzoPerGiocatore = prezzoPerGiocatore;
        this.creatoreId = creatoreId;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }

    public int getNumGiocatori() { return numGiocatori; }
    public void setNumGiocatori(int numGiocatori) { this.numGiocatori = numGiocatori; }

    public int getDurata() { return durata; }
    public void setDurata(int durata) { this.durata = durata; }

    public LocalDateTime getOrario() { return orario; }
    public void setOrario(LocalDateTime orario) { this.orario = orario; }

    public String getLuogo() { return luogo; }
    public void setLuogo(String luogo) { this.luogo = luogo; }

    public BigDecimal getPrezzoPerGiocatore() { return prezzoPerGiocatore; }
    public void setPrezzoPerGiocatore(BigDecimal prezzoPerGiocatore) { this.prezzoPerGiocatore = prezzoPerGiocatore; }

    public int getCreatoreId() { return creatoreId; }
    public void setCreatoreId(int creatoreId) { this.creatoreId = creatoreId; }

    public String getCreatoreUsername() { return creatoreUsername; }
    public void setCreatoreUsername(String creatoreUsername) { this.creatoreUsername = creatoreUsername; }

    public int getNumPrenotazioni() { return numPrenotazioni; }
    public void setNumPrenotazioni(int numPrenotazioni) { this.numPrenotazioni = numPrenotazioni; }

    @Override
    public String toString() {
        return String.format("Partita a %s - %d giocatori, %d minuti, €%.2f",
                zona, numGiocatori, durata, prezzoPerGiocatore);
    }
}

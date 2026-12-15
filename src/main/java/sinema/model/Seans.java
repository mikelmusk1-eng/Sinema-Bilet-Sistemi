package sinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Seans {
    public static final DateTimeFormatter BICIM = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private int id;
    private Film film;
    private Salon salon;
    private LocalDateTime tarihSaat;

    public Seans(int id, Film film, Salon salon, LocalDateTime tarihSaat) {
        this.id = id;
        this.film = film;
        this.salon = salon;
        this.tarihSaat = tarihSaat;
    }

    public String getTarihSaatMetin() {
        return tarihSaat.format(BICIM);
    }

    public boolean gectiMi() {
        return tarihSaat.isBefore(LocalDateTime.now());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Salon getSalon() { return salon; }
    public void setSalon(Salon salon) { this.salon = salon; }

    public LocalDateTime getTarihSaat() { return tarihSaat; }
    public void setTarihSaat(LocalDateTime tarihSaat) { this.tarihSaat = tarihSaat; }

    @Override
    public String toString() {
        return film.getAd() + " - " + salon + " - " + getTarihSaatMetin();
    }
}

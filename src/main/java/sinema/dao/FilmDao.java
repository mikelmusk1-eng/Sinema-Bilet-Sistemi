package sinema.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sinema.model.Film;

public class FilmDao {
    public List<Film> tumu() throws SQLException {
        List<Film> liste = new ArrayList<>();
        String sql = "SELECT * FROM film ORDER BY ad";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Film(rs.getInt("id"), rs.getString("ad"), rs.getInt("sure"),
                        rs.getString("tur"), rs.getInt("yas_siniri")));
            }
        }
        return liste;
    }

    public void ekle(Film film) throws SQLException {
        String sql = "INSERT INTO film(ad, sure, tur, yas_siniri) VALUES (?, ?, ?, ?)";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setString(1, film.getAd());
            ps.setInt(2, film.getSure());
            ps.setString(3, film.getTur());
            ps.setInt(4, film.getYasSiniri());
            ps.executeUpdate();
        }
    }

    public void guncelle(Film film) throws SQLException {
        String sql = "UPDATE film SET ad = ?, sure = ?, tur = ?, yas_siniri = ? WHERE id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setString(1, film.getAd());
            ps.setInt(2, film.getSure());
            ps.setString(3, film.getTur());
            ps.setInt(4, film.getYasSiniri());
            ps.setInt(5, film.getId());
            ps.executeUpdate();
        }
    }

    public void sil(int id) throws SQLException {
        String sql = "DELETE FROM film WHERE id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int seansSayisi(int filmId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM seans WHERE film_id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, filmId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}

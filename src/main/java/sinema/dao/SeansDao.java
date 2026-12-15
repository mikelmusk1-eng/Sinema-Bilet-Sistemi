package sinema.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import sinema.model.Film;
import sinema.model.Salon;
import sinema.model.Seans;

public class SeansDao {
    static final String SEANS_KOLONLARI =
            "s.id AS seans_id, s.tarih_saat,"
            + " f.id AS film_id, f.ad AS film_ad, f.sure, f.tur, f.yas_siniri,"
            + " sa.id AS salon_id, sa.no AS salon_no, sa.satir_sayisi, sa.sutun_sayisi";

    private static final String SECIM = "SELECT " + SEANS_KOLONLARI
            + " FROM seans s"
            + " JOIN film f ON f.id = s.film_id"
            + " JOIN salon sa ON sa.id = s.salon_id";

    public List<Seans> tumu() throws SQLException {
        List<Seans> liste = new ArrayList<>();
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(SECIM + " ORDER BY s.tarih_saat");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(satirdanSeans(rs));
            }
        }
        return liste;
    }

    public List<Seans> filminGelecekSeanslari(int filmId) throws SQLException {
        List<Seans> liste = new ArrayList<>();
        String sql = SECIM + " WHERE s.film_id = ? AND s.tarih_saat > ? ORDER BY s.tarih_saat";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, filmId);
            ps.setString(2, LocalDateTime.now().format(Seans.BICIM));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(satirdanSeans(rs));
                }
            }
        }
        return liste;
    }

    public void ekle(int filmId, int salonId, LocalDateTime tarihSaat) throws SQLException {
        String sql = "INSERT INTO seans(film_id, salon_id, tarih_saat) VALUES (?, ?, ?)";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, filmId);
            ps.setInt(2, salonId);
            ps.setString(3, tarihSaat.format(Seans.BICIM));
            ps.executeUpdate();
        }
    }

    public void guncelle(int seansId, int filmId, int salonId, LocalDateTime tarihSaat) throws SQLException {
        String sql = "UPDATE seans SET film_id = ?, salon_id = ?, tarih_saat = ? WHERE id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, filmId);
            ps.setInt(2, salonId);
            ps.setString(3, tarihSaat.format(Seans.BICIM));
            ps.setInt(4, seansId);
            ps.executeUpdate();
        }
    }

    public void sil(int seansId) throws SQLException {
        String sql = "DELETE FROM seans WHERE id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, seansId);
            ps.executeUpdate();
        }
    }

    public int biletSayisi(int seansId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bilet WHERE seans_id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, seansId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    static Seans satirdanSeans(ResultSet rs) throws SQLException {
        Film film = new Film(rs.getInt("film_id"), rs.getString("film_ad"), rs.getInt("sure"),
                rs.getString("tur"), rs.getInt("yas_siniri"));
        Salon salon = new Salon(rs.getInt("salon_id"), rs.getInt("salon_no"),
                rs.getInt("satir_sayisi"), rs.getInt("sutun_sayisi"));
        LocalDateTime zaman = LocalDateTime.parse(rs.getString("tarih_saat"), Seans.BICIM);
        return new Seans(rs.getInt("seans_id"), film, salon, zaman);
    }
}

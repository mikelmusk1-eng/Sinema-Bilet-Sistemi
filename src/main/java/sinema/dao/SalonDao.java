package sinema.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import sinema.model.Salon;

public class SalonDao {
    public List<Salon> tumu() throws SQLException {
        List<Salon> liste = new ArrayList<>();
        String sql = "SELECT * FROM salon ORDER BY no";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Salon(rs.getInt("id"), rs.getInt("no"),
                        rs.getInt("satir_sayisi"), rs.getInt("sutun_sayisi")));
            }
        }
        return liste;
    }

    public void ekle(Salon salon) throws SQLException {
        String sql = "INSERT INTO salon(no, satir_sayisi, sutun_sayisi) VALUES (?, ?, ?)";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, salon.getNo());
            ps.setInt(2, salon.getSatirSayisi());
            ps.setInt(3, salon.getSutunSayisi());
            ps.executeUpdate();
        }
    }

    public void guncelle(Salon salon) throws SQLException {
        String sql = "UPDATE salon SET no = ?, satir_sayisi = ?, sutun_sayisi = ? WHERE id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, salon.getNo());
            ps.setInt(2, salon.getSatirSayisi());
            ps.setInt(3, salon.getSutunSayisi());
            ps.setInt(4, salon.getId());
            ps.executeUpdate();
        }
    }

    public void sil(int id) throws SQLException {
        String sql = "DELETE FROM salon WHERE id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int seansSayisi(int salonId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM seans WHERE salon_id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, salonId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int[] enBuyukSatilanKoltuk(int salonId) throws SQLException {
        String sql = "SELECT MAX(unicode(b.koltuk_sira) - 64), MAX(b.koltuk_no) FROM bilet b"
                + " JOIN seans s ON s.id = b.seans_id WHERE s.salon_id = ? AND b.iptal_mi = 0";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, salonId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new int[] { rs.getInt(1), rs.getInt(2) };
                }
                return new int[] { 0, 0 };
            }
        }
    }
}

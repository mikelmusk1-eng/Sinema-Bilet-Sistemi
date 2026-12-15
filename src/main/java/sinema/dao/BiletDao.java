package sinema.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import sinema.model.Bilet;
import sinema.model.Koltuk;
import sinema.model.Odeme;

public class BiletDao {
    private static final String SECIM = "SELECT b.*, " + SeansDao.SEANS_KOLONLARI
            + " FROM bilet b"
            + " JOIN seans s ON s.id = b.seans_id"
            + " JOIN film f ON f.id = s.film_id"
            + " JOIN salon sa ON sa.id = s.salon_id";

    private final OdemeDao odemeDao = new OdemeDao();

    /**
     * Bileti ve ödemesini tek bir işlem (transaction) içinde kaydeder.
     * İkisinden biri başarısız olursa hiçbiri kaydedilmez (rollback).
     */
    public void biletVeOdemeKaydet(Bilet bilet, Odeme odeme) throws SQLException {
        String sql = "INSERT INTO bilet(seans_id, musteri_id, satan_personel_id, koltuk_sira, koltuk_no,"
                + " bilet_tipi, fiyat, iptal_mi) VALUES (?, ?, ?, ?, ?, ?, ?, 0)";
        try (Connection baglanti = VeritabaniBaglantisi.baglan()) {
            baglanti.setAutoCommit(false);
            try (PreparedStatement ps = baglanti.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, bilet.getSeans().getId());
                ps.setInt(2, bilet.getMusteriId());
                if (bilet.getSatanPersonelId() == null) {
                    ps.setNull(3, Types.INTEGER);
                } else {
                    ps.setInt(3, bilet.getSatanPersonelId());
                }
                ps.setString(4, bilet.getKoltuk().getSira());
                ps.setInt(5, bilet.getKoltuk().getNo());
                ps.setString(6, bilet.getTipKodu());
                ps.setDouble(7, bilet.fiyatHesapla());
                ps.executeUpdate();

                try (ResultSet anahtar = ps.getGeneratedKeys()) {
                    if (anahtar.next()) {
                        bilet.setId(anahtar.getInt(1));
                    }
                }
                odeme.setBiletId(bilet.getId());
                odemeDao.ekle(baglanti, odeme); // aynı bağlantı = aynı işlem
                baglanti.commit();
            } catch (SQLException e) {
                baglanti.rollback();
                throw e;
            }
        }
    }

    /** Verilen seansta satılmış (iptal edilmemiş) koltukları döner. Doluluk buradan hesaplanır. */
    public List<Koltuk> doluKoltuklar(int seansId) throws SQLException {
        List<Koltuk> liste = new ArrayList<>();
        String sql = "SELECT koltuk_sira, koltuk_no FROM bilet WHERE seans_id = ? AND iptal_mi = 0";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, seansId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Koltuk(rs.getString("koltuk_sira"), rs.getInt("koltuk_no"), true));
                }
            }
        }
        return liste;
    }

    public boolean koltukDoluMu(int seansId, String sira, int no) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bilet WHERE seans_id = ? AND koltuk_sira = ? AND koltuk_no = ? AND iptal_mi = 0";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, seansId);
            ps.setString(2, sira);
            ps.setInt(3, no);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public List<Bilet> musterininBiletleri(int musteriId) throws SQLException {
        List<Bilet> liste = new ArrayList<>();
        String sql = SECIM + " WHERE b.musteri_id = ? ORDER BY s.tarih_saat DESC";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, musteriId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(satirdanBilet(rs));
                }
            }
        }
        return liste;
    }

    public List<Bilet> satilanBiletler() throws SQLException {
        List<Bilet> liste = new ArrayList<>();
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(SECIM + " WHERE b.iptal_mi = 0");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(satirdanBilet(rs));
            }
        }
        return liste;
    }

    public void iptalEt(int biletId) throws SQLException {
        String sql = "UPDATE bilet SET iptal_mi = 1 WHERE id = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setInt(1, biletId);
            ps.executeUpdate();
        }
    }

    private Bilet satirdanBilet(ResultSet rs) throws SQLException {
        Koltuk koltuk = new Koltuk(rs.getString("koltuk_sira"), rs.getInt("koltuk_no"), true);
        Bilet bilet = Bilet.olustur(rs.getString("bilet_tipi"), SeansDao.satirdanSeans(rs),
                koltuk, rs.getInt("musteri_id"));
        bilet.setId(rs.getInt("id"));
        bilet.setIptal(rs.getInt("iptal_mi") == 1);
        int satan = rs.getInt("satan_personel_id");
        bilet.setSatanPersonelId(rs.wasNull() ? null : satan);
        return bilet;
    }
}

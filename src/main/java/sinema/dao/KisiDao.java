package sinema.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import sinema.model.Calisan;
import sinema.model.GiseGorevlisi;
import sinema.model.Kisi;
import sinema.model.Musteri;
import sinema.model.Yonetici;

public class KisiDao {
    private static final String SECIM = "SELECT k.*,"
            + " (SELECT COUNT(*) FROM bilet b WHERE b.satan_personel_id = k.id AND b.iptal_mi = 0) AS satis_sayisi"
            + " FROM kisi k";

    public Kisi girisYap(String email, String sifre) throws SQLException {
        String sql = SECIM + " WHERE k.email = ? AND k.sifre = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, sifre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? satirdanKisi(rs) : null;
            }
        }
    }

    public boolean emailVarMi(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kisi WHERE email = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void ekle(Kisi kisi) throws SQLException {
        String sql = "INSERT INTO kisi(tip, ad, soyad, email, sifre, maas) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, kisi.getTip());
            ps.setString(2, kisi.getAd());
            ps.setString(3, kisi.getSoyad());
            ps.setString(4, kisi.getEmail());
            ps.setString(5, kisi.getSifre());
            if (kisi instanceof Calisan) {
                ps.setDouble(6, ((Calisan) kisi).getMaas());
            } else {
                ps.setNull(6, Types.REAL);
            }
            ps.executeUpdate();
            try (ResultSet anahtar = ps.getGeneratedKeys()) {
                if (anahtar.next()) {
                    kisi.setId(anahtar.getInt(1));
                }
            }
        }
    }

    public List<Kisi> tumKisiler() throws SQLException {
        return listele(SECIM + " ORDER BY k.tip, k.ad");
    }

    public List<Musteri> tumMusteriler() throws SQLException {
        List<Musteri> sonuc = new ArrayList<>();
        for (Kisi k : listele(SECIM + " WHERE k.tip = 'MUSTERI' ORDER BY k.ad")) {
            sonuc.add((Musteri) k);
        }
        return sonuc;
    }

    public List<Calisan> tumCalisanlar() throws SQLException {
        List<Calisan> sonuc = new ArrayList<>();
        for (Kisi k : listele(SECIM + " WHERE k.tip <> 'MUSTERI' ORDER BY k.tip, k.ad")) {
            sonuc.add((Calisan) k);
        }
        return sonuc;
    }

    private List<Kisi> listele(String sql) throws SQLException {
        List<Kisi> liste = new ArrayList<>();
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = baglanti.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(satirdanKisi(rs));
            }
        }
        return liste;
    }

    private Kisi satirdanKisi(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String tip = rs.getString("tip");
        String ad = rs.getString("ad");
        String soyad = rs.getString("soyad");
        String email = rs.getString("email");
        String sifre = rs.getString("sifre");
        double maas = rs.getDouble("maas");

        switch (tip) {
            case Yonetici.TIP:
                return new Yonetici(id, ad, soyad, email, sifre, maas);
            case GiseGorevlisi.TIP:
                GiseGorevlisi gise = new GiseGorevlisi(id, ad, soyad, email, sifre, maas);
                gise.setSatilanBiletSayisi(rs.getInt("satis_sayisi"));
                return gise;
            default:
                return new Musteri(id, ad, soyad, email, sifre);
        }
    }
}

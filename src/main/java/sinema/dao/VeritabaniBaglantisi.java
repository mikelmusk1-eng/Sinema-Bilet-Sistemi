package sinema.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import sinema.model.Seans;

public class VeritabaniBaglantisi {
    private static final String URL = "jdbc:sqlite:sinema.db";

    private VeritabaniBaglantisi() {
    }

    public static Connection baglan() throws SQLException {
        Connection baglanti = DriverManager.getConnection(URL);
        try (Statement st = baglanti.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON"); // SQLite'ta yabancı anahtarlar varsayılan olarak kapalıdır
        }
        return baglanti;
    }

    public static void hazirla() throws SQLException {
        try (Connection baglanti = baglan(); Statement st = baglanti.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS kisi ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " tip TEXT NOT NULL,"
                    + " ad TEXT NOT NULL,"
                    + " soyad TEXT NOT NULL,"
                    + " email TEXT NOT NULL UNIQUE,"
                    + " sifre TEXT NOT NULL,"
                    + " maas REAL)");

            st.execute("CREATE TABLE IF NOT EXISTS film ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " ad TEXT NOT NULL,"
                    + " sure INTEGER NOT NULL,"
                    + " tur TEXT,"
                    + " yas_siniri INTEGER DEFAULT 0)");

            st.execute("CREATE TABLE IF NOT EXISTS salon ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " no INTEGER NOT NULL UNIQUE,"
                    + " satir_sayisi INTEGER NOT NULL,"
                    + " sutun_sayisi INTEGER NOT NULL)");

            st.execute("CREATE TABLE IF NOT EXISTS seans ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " film_id INTEGER NOT NULL REFERENCES film(id),"
                    + " salon_id INTEGER NOT NULL REFERENCES salon(id),"
                    + " tarih_saat TEXT NOT NULL)");

            st.execute("CREATE TABLE IF NOT EXISTS bilet ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " seans_id INTEGER NOT NULL REFERENCES seans(id),"
                    + " musteri_id INTEGER NOT NULL REFERENCES kisi(id),"
                    + " satan_personel_id INTEGER REFERENCES kisi(id),"
                    + " koltuk_sira TEXT NOT NULL,"
                    + " koltuk_no INTEGER NOT NULL,"
                    + " bilet_tipi TEXT NOT NULL,"
                    + " fiyat REAL NOT NULL,"
                    + " iptal_mi INTEGER NOT NULL DEFAULT 0)");

            // Aynı seansta aynı koltuk iki kez satılamaz.
            // İptal edilen biletler (iptal_mi = 1) kısıta dahil değildir, böylece koltuk yeniden satılabilir.
            st.execute("CREATE UNIQUE INDEX IF NOT EXISTS ux_bilet_koltuk"
                    + " ON bilet(seans_id, koltuk_sira, koltuk_no) WHERE iptal_mi = 0");

            st.execute("CREATE TABLE IF NOT EXISTS odeme ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " bilet_id INTEGER NOT NULL REFERENCES bilet(id),"
                    + " tutar REAL NOT NULL,"
                    + " yontem TEXT NOT NULL,"
                    + " tarih TEXT NOT NULL)");

            if (bosMu(baglanti)) {
                ornekVerileriEkle(baglanti);
            }
        }
    }

    private static boolean bosMu(Connection baglanti) throws SQLException {
        try (Statement st = baglanti.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM kisi")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void ornekVerileriEkle(Connection baglanti) throws SQLException {
        String kisiSql = "INSERT INTO kisi(tip, ad, soyad, email, sifre, maas) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = baglanti.prepareStatement(kisiSql)) {
            kisiEkle(ps, "YONETICI", "Ayşe", "Yılmaz", "admin@sinema.com", "admin123", 40000.0);
            kisiEkle(ps, "GISE", "Mehmet", "Demir", "gise@sinema.com", "gise123", 25000.0);
            kisiEkle(ps, "MUSTERI", "Ali", "Kaya", "musteri@sinema.com", "1234", null);
        }

        String filmSql = "INSERT INTO film(ad, sure, tur, yas_siniri) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = baglanti.prepareStatement(filmSql)) {
            filmEkle(ps, "Yıldızlararası Yolculuk", 169, "Bilim Kurgu", 13);
            filmEkle(ps, "Küçük Ayı Maceraları", 95, "Animasyon", 0);
            filmEkle(ps, "Gece Nöbeti", 118, "Gerilim", 18);
            filmEkle(ps, "Anadolu Hikâyesi", 130, "Dram", 7);
        }

        String salonSql = "INSERT INTO salon(no, satir_sayisi, sutun_sayisi) VALUES (?, ?, ?)";
        try (PreparedStatement ps = baglanti.prepareStatement(salonSql)) {
            salonEkle(ps, 1, 8, 10);
            salonEkle(ps, 2, 6, 8);
        }

        // Seanslar her zaman gelecekte olsun diye bugünden itibaren hesaplanır.
        LocalDate yarin = LocalDate.now().plusDays(1);
        String seansSql = "INSERT INTO seans(film_id, salon_id, tarih_saat) VALUES (?, ?, ?)";
        try (PreparedStatement ps = baglanti.prepareStatement(seansSql)) {
            seansEkle(ps, 1, 1, LocalDateTime.of(yarin, LocalTime.of(14, 0)));
            seansEkle(ps, 1, 1, LocalDateTime.of(yarin, LocalTime.of(20, 30)));
            seansEkle(ps, 2, 2, LocalDateTime.of(yarin, LocalTime.of(11, 0)));
            seansEkle(ps, 2, 2, LocalDateTime.of(yarin.plusDays(1), LocalTime.of(13, 0)));
            seansEkle(ps, 3, 2, LocalDateTime.of(yarin, LocalTime.of(22, 0)));
            seansEkle(ps, 4, 1, LocalDateTime.of(yarin.plusDays(1), LocalTime.of(17, 0)));
        }
    }

    private static void kisiEkle(PreparedStatement ps, String tip, String ad, String soyad,
                                 String email, String sifre, Double maas) throws SQLException {
        ps.setString(1, tip);
        ps.setString(2, ad);
        ps.setString(3, soyad);
        ps.setString(4, email);
        ps.setString(5, sifre);
        if (maas == null) {
            ps.setNull(6, java.sql.Types.REAL);
        } else {
            ps.setDouble(6, maas);
        }
        ps.executeUpdate();
    }

    private static void filmEkle(PreparedStatement ps, String ad, int sure, String tur, int yas) throws SQLException {
        ps.setString(1, ad);
        ps.setInt(2, sure);
        ps.setString(3, tur);
        ps.setInt(4, yas);
        ps.executeUpdate();
    }

    private static void salonEkle(PreparedStatement ps, int no, int satir, int sutun) throws SQLException {
        ps.setInt(1, no);
        ps.setInt(2, satir);
        ps.setInt(3, sutun);
        ps.executeUpdate();
    }

    private static void seansEkle(PreparedStatement ps, int filmId, int salonId, LocalDateTime zaman) throws SQLException {
        ps.setInt(1, filmId);
        ps.setInt(2, salonId);
        ps.setString(3, zaman.format(Seans.BICIM));
        ps.executeUpdate();
    }
}

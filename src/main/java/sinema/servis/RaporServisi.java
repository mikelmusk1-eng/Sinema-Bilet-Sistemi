package sinema.servis;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import sinema.dao.BiletDao;
import sinema.dao.KisiDao;
import sinema.dao.OdemeDao;
import sinema.model.Bilet;
import sinema.model.Calisan;
import sinema.model.Kisi;

public class RaporServisi {
    private final BiletDao biletDao = new BiletDao();
    private final KisiDao kisiDao = new KisiDao();
    private final OdemeDao odemeDao = new OdemeDao();

    public List<Bilet> satilanBiletler() throws SQLException {
        return biletDao.satilanBiletler();
    }

    /** POLİMORFİZM: her bilet kendi fiyatHesapla() metodunu çalıştırır. */
    public double toplamSatis(List<Bilet> biletler) {
        double toplam = 0;
        for (Bilet bilet : biletler) {
            toplam += bilet.fiyatHesapla();
        }
        return toplam;
    }

    public Map<String, Double> filmeGoreSatis(List<Bilet> biletler) {
        Map<String, Double> sonuc = new TreeMap<>();
        for (Bilet bilet : biletler) {
            String filmAdi = bilet.getSeans().getFilm().getAd();
            sonuc.put(filmAdi, sonuc.getOrDefault(filmAdi, 0.0) + bilet.fiyatHesapla());
        }
        return sonuc;
    }

    public Map<String, Integer> filmeGoreAdet(List<Bilet> biletler) {
        Map<String, Integer> sonuc = new TreeMap<>();
        for (Bilet bilet : biletler) {
            String filmAdi = bilet.getSeans().getFilm().getAd();
            sonuc.put(filmAdi, sonuc.getOrDefault(filmAdi, 0) + 1);
        }
        return sonuc;
    }

    public Map<String, Integer> biletTipiDagilimi(List<Bilet> biletler) {
        Map<String, Integer> sonuc = new LinkedHashMap<>();
        sonuc.put("Tam", 0);
        sonuc.put("Öğrenci", 0);
        sonuc.put("VIP", 0);
        sonuc.put("Çocuk", 0);
        for (Bilet bilet : biletler) {
            String tip = bilet.getTipAdi(); // polimorfik çağrı
            sonuc.put(tip, sonuc.getOrDefault(tip, 0) + 1);
        }
        return sonuc;
    }

    public Map<String, Double> odemeYontemineGore() throws SQLException {
        return odemeDao.yontemeGoreToplam();
    }

    /** POLİMORFİZM: her kişi kendi bilgiGoster() metodunu çalıştırır. */
    public String kisiRaporu() throws SQLException {
        List<Kisi> kisiler = kisiDao.tumKisiler();
        StringBuilder sb = new StringBuilder();
        for (Kisi kisi : kisiler) {
            sb.append(kisi.bilgiGoster()).append("\n");
        }
        return sb.toString();
    }

    /** POLİMORFİZM: her çalışan kendi maasHesapla() kuralını uygular. */
    public double toplamMaasGideri() throws SQLException {
        double toplam = 0;
        for (Calisan calisan : kisiDao.tumCalisanlar()) {
            toplam += calisan.maasHesapla();
        }
        return toplam;
    }
}

package sinema.servis;

import java.sql.SQLException;
import java.util.List;
import sinema.dao.BiletDao;
import sinema.dao.FilmDao;
import sinema.dao.KisiDao;
import sinema.dao.SeansDao;
import sinema.model.Bilet;
import sinema.model.Calisan;
import sinema.model.Film;
import sinema.model.Koltuk;
import sinema.model.Musteri;
import sinema.model.Odeme;
import sinema.model.Salon;
import sinema.model.Seans;

public class SatisServisi {
    private static final int COCUK_BILETI_YAS_LIMITI = 13;

    private final FilmDao filmDao = new FilmDao();
    private final SeansDao seansDao = new SeansDao();
    private final BiletDao biletDao = new BiletDao();
    private final KisiDao kisiDao = new KisiDao();

    public List<Film> filmler() throws SQLException {
        return filmDao.tumu();
    }

    public List<Seans> filmSeanslari(Film film) throws SQLException {
        return seansDao.filminGelecekSeanslari(film.getId());
    }

    public List<Musteri> musteriler() throws SQLException {
        return kisiDao.tumMusteriler();
    }

    /**
     * Seansın koltuk planını oluşturur: [satır][sütun].
     * Doluluk salondan değil, bu seansa ait biletlerden hesaplanır.
     */
    public Koltuk[][] koltukPlani(Seans seans) throws SQLException {
        Salon salon = seans.getSalon();
        Koltuk[][] plan = new Koltuk[salon.getSatirSayisi()][salon.getSutunSayisi()];
        for (int i = 0; i < plan.length; i++) {
            for (int j = 0; j < plan[i].length; j++) {
                plan[i][j] = new Koltuk(Koltuk.siraHarfi(i), j + 1);
            }
        }
        for (Koltuk dolu : biletDao.doluKoltuklar(seans.getId())) {
            int satir = dolu.getSira().charAt(0) - 'A';
            int sutun = dolu.getNo() - 1;
            if (satir < plan.length && sutun < plan[satir].length) {
                plan[satir][sutun].setDolu(true);
            }
        }
        return plan;
    }

    public double fiyatHesapla(String biletTipi, Seans seans, Koltuk koltuk) {
        Bilet geciciBilet = Bilet.olustur(biletTipi, seans, koltuk, 0);
        return geciciBilet.fiyatHesapla(); // polimorfik çağrı: hangi alt sınıfsa onun kuralı çalışır
    }

    public Bilet biletSat(Seans seans, Koltuk koltuk, String biletTipi, Musteri musteri,
                          Calisan satan, Odeme odeme) throws SQLException {
        if (seans == null || koltuk == null || musteri == null || odeme == null) {
            throw new IllegalArgumentException("Seans, koltuk, müşteri ve ödeme bilgisi gerekli.");
        }
        if (seans.gectiMi()) {
            throw new IllegalStateException("Bu seans başladı, bilet satılamaz.");
        }
        if (Bilet.COCUK.equals(biletTipi) && seans.getFilm().getYasSiniri() >= COCUK_BILETI_YAS_LIMITI) {
            throw new IllegalArgumentException("Bu film " + seans.getFilm().getYasSiniri()
                    + "+ olduğu için çocuk bileti satılamaz.");
        }
        if (biletDao.koltukDoluMu(seans.getId(), koltuk.getSira(), koltuk.getNo())) {
            throw new IllegalStateException(koltuk.getEtiket() + " koltuğu bu seans için zaten satılmış.");
        }

        Bilet bilet = Bilet.olustur(biletTipi, seans, koltuk, musteri.getId());
        if (satan != null) {
            bilet.setSatanPersonelId(satan.getId());
        }
        if (Math.abs(odeme.getTutar() - bilet.fiyatHesapla()) > 0.01) {
            throw new IllegalArgumentException("Ödeme tutarı bilet fiyatıyla uyuşmuyor.");
        }
        if (!odeme.ode()) {
            throw new IllegalArgumentException("Ödeme alınamadı. Bilgileri kontrol edin.");
        }

        try {
            biletDao.biletVeOdemeKaydet(bilet, odeme);
        } catch (SQLException e) {
            // İki kişi aynı anda aynı koltuğu almaya çalışırsa UNIQUE kısıtı devreye girer.
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                throw new IllegalStateException(koltuk.getEtiket() + " koltuğu az önce başkası tarafından alındı.");
            }
            throw e;
        }
        koltuk.setDolu(true);
        return bilet;
    }

    public List<Bilet> musterininBiletleri(Musteri musteri) throws SQLException {
        return biletDao.musterininBiletleri(musteri.getId());
    }

    public void biletIptal(Bilet bilet) throws SQLException {
        if (bilet.getSeans().gectiMi()) {
            throw new IllegalStateException("Başlamış ya da geçmiş seansın bileti iptal edilemez.");
        }
        bilet.iptalEt();
        biletDao.iptalEt(bilet.getId());
    }
}

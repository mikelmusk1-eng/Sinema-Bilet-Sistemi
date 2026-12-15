package sinema.servis;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import sinema.dao.FilmDao;
import sinema.dao.KisiDao;
import sinema.dao.SalonDao;
import sinema.dao.SeansDao;
import sinema.model.Calisan;
import sinema.model.Film;
import sinema.model.Salon;
import sinema.model.Seans;

public class YonetimServisi {
    private static final int EN_FAZLA_SATIR = 26;

    private final FilmDao filmDao = new FilmDao();
    private final SalonDao salonDao = new SalonDao();
    private final SeansDao seansDao = new SeansDao();
    private final KisiDao kisiDao = new KisiDao();

    public List<Film> filmler() throws SQLException {
        return filmDao.tumu();
    }

    public void filmKaydet(Film film) throws SQLException {
        if (film.getAd() == null || film.getAd().trim().isEmpty()) {
            throw new IllegalArgumentException("Film adı boş olamaz.");
        }
        if (film.getSure() <= 0) {
            throw new IllegalArgumentException("Süre pozitif olmalı.");
        }
        if (film.getYasSiniri() < 0) {
            throw new IllegalArgumentException("Yaş sınırı negatif olamaz.");
        }
        if (film.getId() == 0) {
            filmDao.ekle(film);
        } else {
            filmDao.guncelle(film);
        }
    }

    public void filmSil(Film film) throws SQLException {
        if (filmDao.seansSayisi(film.getId()) > 0) {
            throw new IllegalStateException("Bu filmin seansları var. Önce seansları silin.");
        }
        filmDao.sil(film.getId());
    }

    public List<Salon> salonlar() throws SQLException {
        return salonDao.tumu();
    }

    public void salonKaydet(Salon salon) throws SQLException {
        if (salon.getNo() <= 0) {
            throw new IllegalArgumentException("Salon numarası pozitif olmalı.");
        }
        if (salon.getSatirSayisi() < 1 || salon.getSatirSayisi() > EN_FAZLA_SATIR) {
            throw new IllegalArgumentException("Satır sayısı 1 ile " + EN_FAZLA_SATIR + " arasında olmalı.");
        }
        if (salon.getSutunSayisi() < 1 || salon.getSutunSayisi() > 30) {
            throw new IllegalArgumentException("Sütun sayısı 1 ile 30 arasında olmalı.");
        }
        for (Salon diger : salonDao.tumu()) {
            if (diger.getNo() == salon.getNo() && diger.getId() != salon.getId()) {
                throw new IllegalArgumentException("Bu numarada bir salon zaten var.");
            }
        }
        if (salon.getId() == 0) {
            salonDao.ekle(salon);
        } else {
            int[] enBuyuk = salonDao.enBuyukSatilanKoltuk(salon.getId());
            if (salon.getSatirSayisi() < enBuyuk[0] || salon.getSutunSayisi() < enBuyuk[1]) {
                throw new IllegalStateException("Salon, satılmış koltukları dışarıda bırakacak kadar küçültülemez.");
            }
            salonDao.guncelle(salon);
        }
    }

    public void salonSil(Salon salon) throws SQLException {
        if (salonDao.seansSayisi(salon.getId()) > 0) {
            throw new IllegalStateException("Bu salonda seans var. Önce seansları silin.");
        }
        salonDao.sil(salon.getId());
    }

    public List<Seans> seanslar() throws SQLException {
        return seansDao.tumu();
    }

    public LocalDateTime tarihCoz(String metin) {
        try {
            return LocalDateTime.parse(metin.trim(), Seans.BICIM);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Tarih biçimi yyyy-AA-gg SS:dd olmalı. Örnek: 2026-12-31 20:30");
        }
    }

    public void seansKaydet(int seansId, Film film, Salon salon, LocalDateTime zaman) throws SQLException {
        if (film == null || salon == null) {
            throw new IllegalArgumentException("Film ve salon seçin.");
        }
        if (zaman.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Geçmiş bir tarihe seans eklenemez.");
        }
        if (seansId == 0) {
            seansDao.ekle(film.getId(), salon.getId(), zaman);
        } else {
            if (seansDao.biletSayisi(seansId) > 0) {
                throw new IllegalStateException("Bileti satılmış seans değiştirilemez.");
            }
            seansDao.guncelle(seansId, film.getId(), salon.getId(), zaman);
        }
    }

    public void seansSil(Seans seans) throws SQLException {
        if (seansDao.biletSayisi(seans.getId()) > 0) {
            throw new IllegalStateException("Bu seansa bilet satılmış, silinemez.");
        }
        seansDao.sil(seans.getId());
    }

    public List<Calisan> calisanlar() throws SQLException {
        return kisiDao.tumCalisanlar();
    }
}

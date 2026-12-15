package sinema.servis;

import java.sql.SQLException;
import sinema.dao.KisiDao;
import sinema.model.Calisan;
import sinema.model.Kisi;
import sinema.model.Musteri;

public class GirisServisi {
    private final KisiDao kisiDao = new KisiDao();

    public Kisi girisYap(String email, String sifre, boolean personelGirisi) throws SQLException {
        if (bosMu(email) || bosMu(sifre)) {
            throw new IllegalArgumentException("E-posta ve şifre boş bırakılamaz.");
        }
        Kisi kisi = kisiDao.girisYap(email.trim(), sifre);
        if (kisi == null) {
            throw new IllegalArgumentException("E-posta veya şifre hatalı.");
        }
        if (personelGirisi && !(kisi instanceof Calisan)) {
            throw new IllegalArgumentException("Bu hesap bir personel hesabı değil. 'Müşteri' seçeneğiyle giriş yapın.");
        }
        if (!personelGirisi && !(kisi instanceof Musteri)) {
            throw new IllegalArgumentException("Bu bir personel hesabı. 'Personel' seçeneğiyle giriş yapın.");
        }
        return kisi;
    }

    public Musteri kayitOl(String ad, String soyad, String email, String sifre) throws SQLException {
        if (bosMu(ad) || bosMu(soyad) || bosMu(email) || bosMu(sifre)) {
            throw new IllegalArgumentException("Tüm alanları doldurun.");
        }
        email = email.trim();
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Geçerli bir e-posta adresi girin.");
        }
        if (sifre.length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalı.");
        }
        if (kisiDao.emailVarMi(email)) {
            throw new IllegalArgumentException("Bu e-posta ile zaten kayıt olunmuş.");
        }
        Musteri musteri = new Musteri(0, ad.trim(), soyad.trim(), email, sifre);
        kisiDao.ekle(musteri);
        return musteri;
    }

    private boolean bosMu(String metin) {
        return metin == null || metin.trim().isEmpty();
    }
}

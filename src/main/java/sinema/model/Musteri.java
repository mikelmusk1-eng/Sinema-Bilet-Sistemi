package sinema.model;

public class Musteri extends Kisi {
    public static final String TIP = "MUSTERI";

    public Musteri(int id, String ad, String soyad, String email, String sifre) {
        super(id, ad, soyad, email, sifre);
    }

    @Override
    public String bilgiGoster() {
        return "[Müşteri] " + getAdSoyad() + " - " + getEmail();
    }

    @Override
    public String getTip() {
        return TIP;
    }
}

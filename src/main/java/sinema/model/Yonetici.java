package sinema.model;

public class Yonetici extends Calisan {
    public static final String TIP = "YONETICI";
    public static final double VARSAYILAN_EK_ODENEK = 5000.0;

    private double ekOdenek;

    public Yonetici(int id, String ad, String soyad, String email, String sifre, double maas) {
        super(id, ad, soyad, email, sifre, maas);
        this.ekOdenek = VARSAYILAN_EK_ODENEK;
    }

    @Override
    public double maasHesapla() {
        return getMaas() + ekOdenek;
    }

    @Override
    public String bilgiGoster() {
        return String.format("[Yönetici] %s - Maaş: %.2f TL (ek ödenek dahil)",
                getAdSoyad(), maasHesapla());
    }

    @Override
    public String getTip() {
        return TIP;
    }

    public double getEkOdenek() { return ekOdenek; }
    public void setEkOdenek(double ekOdenek) { this.ekOdenek = ekOdenek; }
}

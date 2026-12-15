package sinema.model;

public class VipBilet extends Bilet {
    public static final double VARSAYILAN_EK_UCRET = 75.0;

    private double ekUcret;

    public VipBilet(Seans seans, Koltuk koltuk, int musteriId) {
        super(seans, koltuk, musteriId);
        this.ekUcret = VARSAYILAN_EK_UCRET;
    }

    @Override
    public double fiyatHesapla() {
        return TEMEL_FIYAT + ekUcret;
    }

    @Override
    public String getTipAdi() { return "VIP"; }

    @Override
    public String getTipKodu() { return VIP; }

    public double getEkUcret() { return ekUcret; }
    public void setEkUcret(double ekUcret) { this.ekUcret = ekUcret; }
}

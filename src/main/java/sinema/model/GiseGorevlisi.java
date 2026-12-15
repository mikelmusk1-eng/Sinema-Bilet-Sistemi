package sinema.model;

public class GiseGorevlisi extends Calisan {
    public static final String TIP = "GISE";
    public static final double VARSAYILAN_PRIM = 10.0;

    private double biletBasinaPrim;
    private int satilanBiletSayisi;

    public GiseGorevlisi(int id, String ad, String soyad, String email, String sifre, double maas) {
        super(id, ad, soyad, email, sifre, maas);
        this.biletBasinaPrim = VARSAYILAN_PRIM;
        this.satilanBiletSayisi = 0;
    }

    @Override
    public double maasHesapla() {
        return getMaas() + biletBasinaPrim * satilanBiletSayisi;
    }

    @Override
    public String bilgiGoster() {
        return String.format("[Gişe Görevlisi] %s - Satış: %d bilet - Maaş: %.2f TL",
                getAdSoyad(), satilanBiletSayisi, maasHesapla());
    }

    @Override
    public String getTip() {
        return TIP;
    }

    public double getBiletBasinaPrim() { return biletBasinaPrim; }
    public void setBiletBasinaPrim(double biletBasinaPrim) { this.biletBasinaPrim = biletBasinaPrim; }

    public int getSatilanBiletSayisi() { return satilanBiletSayisi; }
    public void setSatilanBiletSayisi(int satilanBiletSayisi) { this.satilanBiletSayisi = satilanBiletSayisi; }
}

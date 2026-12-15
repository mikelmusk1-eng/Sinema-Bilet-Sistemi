package sinema.model;

public class TamBilet extends Bilet {
    public TamBilet(Seans seans, Koltuk koltuk, int musteriId) {
        super(seans, koltuk, musteriId);
    }

    @Override
    public double fiyatHesapla() {
        return TEMEL_FIYAT;
    }

    @Override
    public String getTipAdi() { return "Tam"; }

    @Override
    public String getTipKodu() { return TAM; }
}

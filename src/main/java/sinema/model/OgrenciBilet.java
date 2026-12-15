package sinema.model;

import sinema.arayuz.IIndirimli;

public class OgrenciBilet extends Bilet implements IIndirimli {
    private static final double INDIRIM_ORANI = 0.30;

    public OgrenciBilet(Seans seans, Koltuk koltuk, int musteriId) {
        super(seans, koltuk, musteriId);
    }

    @Override
    public double indirimUygula(double fiyat) {
        return fiyat * (1 - INDIRIM_ORANI);
    }

    @Override
    public double getIndirimOrani() {
        return INDIRIM_ORANI;
    }

    @Override
    public double fiyatHesapla() {
        return indirimUygula(TEMEL_FIYAT);
    }

    @Override
    public String getTipAdi() { return "Öğrenci"; }

    @Override
    public String getTipKodu() { return OGRENCI; }
}

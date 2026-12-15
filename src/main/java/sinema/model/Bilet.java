package sinema.model;

import sinema.arayuz.IIptalEdilebilir;

public abstract class Bilet implements IIptalEdilebilir {
    public static final double TEMEL_FIYAT = 150.0;

    public static final String TAM = "TAM";
    public static final String OGRENCI = "OGRENCI";
    public static final String VIP = "VIP";
    public static final String COCUK = "COCUK";

    private int id;
    private Seans seans;
    private Koltuk koltuk;
    private int musteriId;
    private Integer satanPersonelId;
    private boolean iptal;

    public Bilet(Seans seans, Koltuk koltuk, int musteriId) {
        this.seans = seans;
        this.koltuk = koltuk;
        this.musteriId = musteriId;
        this.iptal = false;
    }

    public abstract double fiyatHesapla();

    public abstract String getTipAdi();

    public abstract String getTipKodu();

    /**
     * Tip koduna göre doğru alt sınıftan bilet nesnesi üretir.
     * Dönüş tipi Bilet olsa da içerideki nesne TamBilet, VipBilet vb. olur.
     */
    public static Bilet olustur(String tipKodu, Seans seans, Koltuk koltuk, int musteriId) {
        switch (tipKodu) {
            case TAM:     return new TamBilet(seans, koltuk, musteriId);
            case OGRENCI: return new OgrenciBilet(seans, koltuk, musteriId);
            case VIP:     return new VipBilet(seans, koltuk, musteriId);
            case COCUK:   return new CocukBilet(seans, koltuk, musteriId);
            default:
                throw new IllegalArgumentException("Bilinmeyen bilet tipi: " + tipKodu);
        }
    }

    @Override
    public void iptalEt() {
        if (iptal) {
            throw new IllegalStateException("Bu bilet zaten iptal edilmiş.");
        }
        iptal = true;
    }

    @Override
    public boolean iptalEdildiMi() {
        return iptal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Seans getSeans() { return seans; }
    public void setSeans(Seans seans) { this.seans = seans; }

    public Koltuk getKoltuk() { return koltuk; }
    public void setKoltuk(Koltuk koltuk) { this.koltuk = koltuk; }

    public int getMusteriId() { return musteriId; }
    public void setMusteriId(int musteriId) { this.musteriId = musteriId; }

    public Integer getSatanPersonelId() { return satanPersonelId; }
    public void setSatanPersonelId(Integer satanPersonelId) { this.satanPersonelId = satanPersonelId; }

    public void setIptal(boolean iptal) { this.iptal = iptal; }

    @Override
    public String toString() {
        return String.format("%s bilet | %s | Koltuk %s | %.2f TL%s",
                getTipAdi(), seans, koltuk.getEtiket(), fiyatHesapla(), iptal ? " (İPTAL)" : "");
    }
}

package sinema.model;

import java.time.LocalDateTime;
import sinema.arayuz.IOdenebilir;

public abstract class Odeme implements IOdenebilir {
    private int id;
    private int biletId;
    private double tutar;
    private LocalDateTime tarih;
    private boolean odendi;

    public Odeme(double tutar) {
        if (tutar <= 0) {
            throw new IllegalArgumentException("Ödeme tutarı sıfırdan büyük olmalı.");
        }
        this.tutar = tutar;
        this.tarih = LocalDateTime.now();
        this.odendi = false;
    }

    public abstract String getYontem();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBiletId() { return biletId; }
    public void setBiletId(int biletId) { this.biletId = biletId; }

    public double getTutar() { return tutar; }

    public LocalDateTime getTarih() { return tarih; }

    public boolean isOdendi() { return odendi; }

    protected void setOdendi(boolean odendi) { this.odendi = odendi; }

    @Override
    public String toString() {
        return String.format("%s ödeme: %.2f TL", getYontem(), tutar);
    }
}

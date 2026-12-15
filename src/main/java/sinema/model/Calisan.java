package sinema.model;

public abstract class Calisan extends Kisi {
    private double maas;

    public Calisan(int id, String ad, String soyad, String email, String sifre, double maas) {
        super(id, ad, soyad, email, sifre); // constructor zincirleme
        this.maas = maas;
    }

    public abstract double maasHesapla();

    public double getMaas() { return maas; }

    public void setMaas(double maas) {
        if (maas < 0) {
            throw new IllegalArgumentException("Maaş negatif olamaz.");
        }
        this.maas = maas;
    }
}

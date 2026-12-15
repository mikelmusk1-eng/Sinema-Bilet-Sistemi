package sinema.model;

public abstract class Kisi {
    private int id;
    private String ad;
    private String soyad;
    private String email;
    private String sifre;

    public Kisi(int id, String ad, String soyad, String email, String sifre) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.email = email;
        this.sifre = sifre;
    }

    public abstract String bilgiGoster();

    public abstract String getTip();

    public String getAdSoyad() {
        return ad + " " + soyad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSifre() { return sifre; }
    public void setSifre(String sifre) { this.sifre = sifre; }

    @Override
    public String toString() {
        return getAdSoyad() + " (" + email + ")";
    }
}

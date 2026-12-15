package sinema.model;

public class Film {
    private int id;
    private String ad;
    private int sure;
    private String tur;
    private int yasSiniri;

    public Film(int id, String ad, int sure, String tur, int yasSiniri) {
        this.id = id;
        this.ad = ad;
        this.sure = sure;
        this.tur = tur;
        this.yasSiniri = yasSiniri;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public int getSure() { return sure; }
    public void setSure(int sure) { this.sure = sure; }

    public String getTur() { return tur; }
    public void setTur(String tur) { this.tur = tur; }

    public int getYasSiniri() { return yasSiniri; }
    public void setYasSiniri(int yasSiniri) { this.yasSiniri = yasSiniri; }

    @Override
    public String toString() {
        return ad;
    }
}

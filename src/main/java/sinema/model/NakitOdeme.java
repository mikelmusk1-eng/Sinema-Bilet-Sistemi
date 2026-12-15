package sinema.model;

public class NakitOdeme extends Odeme {
    public static final String YONTEM = "NAKIT";

    private double alinanPara;

    public NakitOdeme(double tutar, double alinanPara) {
        super(tutar);
        this.alinanPara = alinanPara;
    }

    @Override
    public boolean ode() {
        if (alinanPara >= getTutar()) {
            setOdendi(true);
            return true;
        }
        return false;
    }

    public double paraUstu() {
        return alinanPara - getTutar();
    }

    @Override
    public String getYontem() {
        return YONTEM;
    }

    public double getAlinanPara() { return alinanPara; }
    public void setAlinanPara(double alinanPara) { this.alinanPara = alinanPara; }
}

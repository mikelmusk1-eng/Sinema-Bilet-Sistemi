// Güvenlik için kart numarasının tamamı saklanmaz, yalnızca son 4 hanesi tutulur.
package sinema.model;

public class KrediKartiOdeme extends Odeme {
    public static final String YONTEM = "KART";

    private String kartSon4;
    private String kartSahibi;
    private boolean kartGecerli;

    public KrediKartiOdeme(double tutar, String kartNo, String kartSahibi) {
        super(tutar);
        String temizNo = kartNo == null ? "" : kartNo.replace(" ", "");
        this.kartGecerli = temizNo.matches("\\d{16}");
        this.kartSon4 = temizNo.length() >= 4 ? temizNo.substring(temizNo.length() - 4) : "";
        this.kartSahibi = kartSahibi == null ? "" : kartSahibi.trim();
    }

    @Override
    public boolean ode() {
        if (kartGecerli && !kartSahibi.isEmpty()) {
            setOdendi(true);
            return true;
        }
        return false;
    }

    public String getMaskeliKartNo() {
        return "**** **** **** " + kartSon4;
    }

    @Override
    public String getYontem() {
        return YONTEM;
    }

    public String getKartSon4() { return kartSon4; }

    public String getKartSahibi() { return kartSahibi; }
    public void setKartSahibi(String kartSahibi) { this.kartSahibi = kartSahibi; }
}

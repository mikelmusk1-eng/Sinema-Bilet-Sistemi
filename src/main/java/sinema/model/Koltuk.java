package sinema.model;

public class Koltuk {
    private String sira;   // "A", "B", ...
    private int no;
    private boolean dolu;

    public Koltuk(String sira, int no) {
        this(sira, no, false);
    }

    public Koltuk(String sira, int no, boolean dolu) {
        this.sira = sira;
        this.no = no;
        this.dolu = dolu;
    }

    public static String siraHarfi(int satirIndeksi) {
        return String.valueOf((char) ('A' + satirIndeksi));
    }

    public String getEtiket() {
        return sira + no;
    }

    public String getSira() { return sira; }
    public void setSira(String sira) { this.sira = sira; }

    public int getNo() { return no; }
    public void setNo(int no) { this.no = no; }

    public boolean isDolu() { return dolu; }
    public void setDolu(boolean dolu) { this.dolu = dolu; }

    @Override
    public String toString() {
        return getEtiket();
    }
}

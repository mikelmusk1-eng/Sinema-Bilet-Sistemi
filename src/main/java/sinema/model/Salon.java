// Not: Koltukların dolu/boş bilgisi salonda DEĞİL, seans bazında biletlerden hesaplanır.
package sinema.model;

public class Salon {
    private int id;
    private int no;
    private int satirSayisi;
    private int sutunSayisi;

    public Salon(int id, int no, int satirSayisi, int sutunSayisi) {
        this.id = id;
        this.no = no;
        this.satirSayisi = satirSayisi;
        this.sutunSayisi = sutunSayisi;
    }

    public int getKapasite() {
        return satirSayisi * sutunSayisi;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNo() { return no; }
    public void setNo(int no) { this.no = no; }

    public int getSatirSayisi() { return satirSayisi; }
    public void setSatirSayisi(int satirSayisi) { this.satirSayisi = satirSayisi; }

    public int getSutunSayisi() { return sutunSayisi; }
    public void setSutunSayisi(int sutunSayisi) { this.sutunSayisi = sutunSayisi; }

    @Override
    public String toString() {
        return "Salon " + no;
    }
}

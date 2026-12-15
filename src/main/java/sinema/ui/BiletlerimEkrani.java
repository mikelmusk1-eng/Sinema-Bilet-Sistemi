package sinema.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sinema.model.Bilet;
import sinema.model.Musteri;
import sinema.servis.SatisServisi;

public class BiletlerimEkrani extends JPanel {

    private final SatisServisi satisServisi = new SatisServisi();
    private final Musteri musteri;

    private final DefaultTableModel model = Yardimci.tabloModeli(
            "Bilet No", "Film", "Salon", "Tarih / Saat", "Koltuk", "Tip", "Fiyat", "Durum");
    private final JTable tablo = new JTable(model);
    private List<Bilet> biletler = new ArrayList<>();

    public BiletlerimEkrani(Musteri musteri) {
        this.musteri = musteri;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        JButton btnYenile = new JButton("Yenile");
        JButton btnIptal = new JButton("Seçili Bileti İptal Et");
        btnYenile.addActionListener(e -> yenile());
        btnIptal.addActionListener(e -> iptalEt());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alt.add(btnYenile);
        alt.add(btnIptal);
        add(alt, BorderLayout.SOUTH);

        yenile();
    }

    public void yenile() {
        try {
            biletler = satisServisi.musterininBiletleri(musteri);
            model.setRowCount(0);
            for (Bilet b : biletler) {
                String durum = b.iptalEdildiMi() ? "İptal" : (b.getSeans().gectiMi() ? "Geçmiş" : "Aktif");
                model.addRow(new Object[] {
                        b.getId(), b.getSeans().getFilm().getAd(), b.getSeans().getSalon(),
                        b.getSeans().getTarihSaatMetin(), b.getKoltuk().getEtiket(), b.getTipAdi(),
                        Yardimci.para(b.fiyatHesapla()), durum });
            }
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }

    private void iptalEt() {
        int satir = tablo.getSelectedRow();
        if (satir < 0) {
            Yardimci.bilgi(this, "İptal etmek için bir bilet seçin.");
            return;
        }
        Bilet bilet = biletler.get(satir);
        if (!Yardimci.onayla(this, bilet.getKoltuk().getEtiket() + " koltuklu "
                + bilet.getSeans().getFilm().getAd() + " biletini iptal etmek istiyor musunuz?")) {
            return;
        }
        try {
            satisServisi.biletIptal(bilet);
            Yardimci.bilgi(this, "Bilet iptal edildi. " + Yardimci.para(bilet.fiyatHesapla()) + " iade edilecek.");
            yenile();
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }
}

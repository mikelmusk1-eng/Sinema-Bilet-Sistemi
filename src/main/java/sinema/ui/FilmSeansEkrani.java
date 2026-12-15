package sinema.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sinema.model.Calisan;
import sinema.model.Film;
import sinema.model.Musteri;
import sinema.model.Seans;
import sinema.servis.SatisServisi;

// Müşteri kendisi için, gişe görevlisi ise seçtiği müşteri adına bilet alır.
public class FilmSeansEkrani extends JPanel {

    private final SatisServisi satisServisi = new SatisServisi();
    private final JFrame sahip;
    private final Musteri musteri;
    private final Calisan satan;
    private final Runnable satisSonrasi;

    private final DefaultTableModel modelFilm = Yardimci.tabloModeli("Film", "Süre (dk)", "Tür", "Yaş Sınırı");
    private final DefaultTableModel modelSeans = Yardimci.tabloModeli("Tarih / Saat", "Salon", "Kapasite");
    private final JTable tblFilm = new JTable(modelFilm);
    private final JTable tblSeans = new JTable(modelSeans);
    private final JComboBox<Musteri> cmbMusteri = new JComboBox<>();

    private List<Film> filmler = new ArrayList<>();
    private List<Seans> seanslar = new ArrayList<>();

    public FilmSeansEkrani(JFrame sahip, Musteri musteri, Calisan satan, Runnable satisSonrasi) {
        this.sahip = sahip;
        this.musteri = musteri;
        this.satan = satan;
        this.satisSonrasi = satisSonrasi;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        if (musteri == null) {
            JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT));
            ust.add(new JLabel("Müşteri:"));
            ust.add(cmbMusteri);
            add(ust, BorderLayout.NORTH);
        }

        tblFilm.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSeans.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblFilm.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seanslariYukle();
            }
        });

        JScrollPane spFilm = new JScrollPane(tblFilm);
        spFilm.setBorder(BorderFactory.createTitledBorder("1. Film seçin"));
        JScrollPane spSeans = new JScrollPane(tblSeans);
        spSeans.setBorder(BorderFactory.createTitledBorder("2. Seans seçin"));
        JPanel orta = new JPanel(new GridLayout(1, 2, 10, 0));
        orta.add(spFilm);
        orta.add(spSeans);
        add(orta, BorderLayout.CENTER);

        JButton btnYenile = new JButton("Yenile");
        JButton btnKoltuk = new JButton("3. Koltuk Seç →");
        btnYenile.addActionListener(e -> yenile());
        btnKoltuk.addActionListener(e -> koltukSec());
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alt.add(btnYenile);
        alt.add(btnKoltuk);
        add(alt, BorderLayout.SOUTH);

        yenile();
    }

    public void yenile() {
        try {
            filmler = satisServisi.filmler();
            modelFilm.setRowCount(0);
            for (Film f : filmler) {
                modelFilm.addRow(new Object[] { f.getAd(), f.getSure(), f.getTur(),
                        f.getYasSiniri() == 0 ? "Genel" : f.getYasSiniri() + "+" });
            }
            modelSeans.setRowCount(0);
            seanslar = new ArrayList<>();

            if (musteri == null) {
                cmbMusteri.removeAllItems();
                for (Musteri m : satisServisi.musteriler()) {
                    cmbMusteri.addItem(m);
                }
            }
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }

    private void seanslariYukle() {
        modelSeans.setRowCount(0);
        int satir = tblFilm.getSelectedRow();
        if (satir < 0) {
            return;
        }
        try {
            seanslar = satisServisi.filmSeanslari(filmler.get(satir));
            for (Seans s : seanslar) {
                modelSeans.addRow(new Object[] { s.getTarihSaatMetin(), s.getSalon(),
                        s.getSalon().getKapasite() + " koltuk" });
            }
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }

    private void koltukSec() {
        int satir = tblSeans.getSelectedRow();
        if (satir < 0) {
            Yardimci.bilgi(this, "Lütfen önce bir film ve seans seçin.");
            return;
        }
        Musteri alici = (musteri != null) ? musteri : (Musteri) cmbMusteri.getSelectedItem();
        if (alici == null) {
            Yardimci.bilgi(this, "Lütfen bir müşteri seçin.");
            return;
        }

        KoltukSecimEkrani ekran = new KoltukSecimEkrani(sahip, seanslar.get(satir), alici, satan);
        ekran.setVisible(true);
        if (ekran.isSatisYapildi() && satisSonrasi != null) {
            satisSonrasi.run();
        }
    }
}

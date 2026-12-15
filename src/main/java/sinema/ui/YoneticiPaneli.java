package sinema.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sinema.model.Calisan;
import sinema.model.Film;
import sinema.model.GiseGorevlisi;
import sinema.model.Salon;
import sinema.model.Seans;
import sinema.model.Yonetici;
import sinema.servis.YonetimServisi;

public class YoneticiPaneli extends JPanel {

    private final YonetimServisi servis = new YonetimServisi();

    private final DefaultTableModel modelFilm = Yardimci.tabloModeli("No", "Ad", "Süre (dk)", "Tür", "Yaş Sınırı");
    private final JTable tblFilm = new JTable(modelFilm);
    private final JTextField txtFilmAd = new JTextField();
    private final JTextField txtFilmSure = new JTextField();
    private final JTextField txtFilmTur = new JTextField();
    private final JTextField txtFilmYas = new JTextField();
    private List<Film> filmler = new ArrayList<>();

    private final DefaultTableModel modelSalon = Yardimci.tabloModeli("Salon No", "Satır", "Sütun", "Kapasite");
    private final JTable tblSalon = new JTable(modelSalon);
    private final JTextField txtSalonNo = new JTextField();
    private final JTextField txtSalonSatir = new JTextField();
    private final JTextField txtSalonSutun = new JTextField();
    private List<Salon> salonlar = new ArrayList<>();

    private final DefaultTableModel modelSeans = Yardimci.tabloModeli("No", "Film", "Salon", "Tarih / Saat");
    private final JTable tblSeans = new JTable(modelSeans);
    private final JComboBox<Film> cmbSeansFilm = new JComboBox<>();
    private final JComboBox<Salon> cmbSeansSalon = new JComboBox<>();
    private final JTextField txtSeansTarih = new JTextField();
    private List<Seans> seanslar = new ArrayList<>();

    private final DefaultTableModel modelCalisan = Yardimci.tabloModeli(
            "Ad Soyad", "Görev", "E-posta", "Temel Maaş", "Ek (Prim / Ödenek)", "Toplam Maaş");
    private final JLabel lblToplamMaas = new JLabel();

    public YoneticiPaneli() {
        setLayout(new BorderLayout());
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Filmler", filmPaneli());
        sekmeler.addTab("Salonlar", salonPaneli());
        sekmeler.addTab("Seanslar", seansPaneli());
        sekmeler.addTab("Çalışanlar", calisanPaneli());
        add(sekmeler, BorderLayout.CENTER);
        tumunuYukle();
    }

    public void tumunuYukle() {
        try {
            filmler = servis.filmler();
            modelFilm.setRowCount(0);
            cmbSeansFilm.removeAllItems();
            for (Film f : filmler) {
                modelFilm.addRow(new Object[] { f.getId(), f.getAd(), f.getSure(), f.getTur(), f.getYasSiniri() });
                cmbSeansFilm.addItem(f);
            }

            salonlar = servis.salonlar();
            modelSalon.setRowCount(0);
            cmbSeansSalon.removeAllItems();
            for (Salon s : salonlar) {
                modelSalon.addRow(new Object[] { s.getNo(), s.getSatirSayisi(), s.getSutunSayisi(), s.getKapasite() });
                cmbSeansSalon.addItem(s);
            }

            seanslar = servis.seanslar();
            modelSeans.setRowCount(0);
            for (Seans s : seanslar) {
                modelSeans.addRow(new Object[] { s.getId(), s.getFilm().getAd(), s.getSalon(), s.getTarihSaatMetin() });
            }

            calisanlariYukle();
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }

    // ---------------- FİLM ----------------

    private JPanel filmPaneli() {
        tblFilm.getSelectionModel().addListSelectionListener(e -> {
            int i = tblFilm.getSelectedRow();
            if (!e.getValueIsAdjusting() && i >= 0) {
                Film f = filmler.get(i);
                txtFilmAd.setText(f.getAd());
                txtFilmSure.setText(String.valueOf(f.getSure()));
                txtFilmTur.setText(f.getTur());
                txtFilmYas.setText(String.valueOf(f.getYasSiniri()));
            }
        });
        JPanel form = formPaneli(
                new String[] { "Film adı:", "Süre (dk):", "Tür:", "Yaş sınırı (0 = genel):" },
                new JComponent[] { txtFilmAd, txtFilmSure, txtFilmTur, txtFilmYas });
        return crudPaneli(tblFilm, form,
                () -> filmKaydet(0),
                () -> filmKaydet(seciliSatir(tblFilm) < 0 ? -1 : filmler.get(seciliSatir(tblFilm)).getId()),
                this::filmSil,
                () -> temizle(tblFilm, txtFilmAd, txtFilmSure, txtFilmTur, txtFilmYas));
    }

    private void filmKaydet(int id) {
        if (id < 0) {
            Yardimci.bilgi(this, "Güncellemek için tablodan bir film seçin.");
            return;
        }
        try {
            Film film = new Film(id, txtFilmAd.getText().trim(), Yardimci.sayiOku(txtFilmSure, "Süre"),
                    txtFilmTur.getText().trim(), Yardimci.sayiOku(txtFilmYas, "Yaş sınırı"));
            servis.filmKaydet(film);
            tumunuYukle();
            temizle(tblFilm, txtFilmAd, txtFilmSure, txtFilmTur, txtFilmYas);
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }

    private void filmSil() {
        int i = tblFilm.getSelectedRow();
        if (i < 0) {
            Yardimci.bilgi(this, "Silmek için bir film seçin.");
            return;
        }
        Film film = filmler.get(i);
        if (Yardimci.onayla(this, film.getAd() + " silinsin mi?")) {
            try {
                servis.filmSil(film);
                tumunuYukle();
            } catch (Exception e) {
                Yardimci.hataGoster(this, e);
            }
        }
    }

    // ---------------- SALON ----------------

    private JPanel salonPaneli() {
        tblSalon.getSelectionModel().addListSelectionListener(e -> {
            int i = tblSalon.getSelectedRow();
            if (!e.getValueIsAdjusting() && i >= 0) {
                Salon s = salonlar.get(i);
                txtSalonNo.setText(String.valueOf(s.getNo()));
                txtSalonSatir.setText(String.valueOf(s.getSatirSayisi()));
                txtSalonSutun.setText(String.valueOf(s.getSutunSayisi()));
            }
        });
        JPanel form = formPaneli(
                new String[] { "Salon no:", "Satır sayısı (en fazla 26):", "Sütun sayısı (en fazla 30):" },
                new JComponent[] { txtSalonNo, txtSalonSatir, txtSalonSutun });
        return crudPaneli(tblSalon, form,
                () -> salonKaydet(0),
                () -> salonKaydet(seciliSatir(tblSalon) < 0 ? -1 : salonlar.get(seciliSatir(tblSalon)).getId()),
                this::salonSil,
                () -> temizle(tblSalon, txtSalonNo, txtSalonSatir, txtSalonSutun));
    }

    private void salonKaydet(int id) {
        if (id < 0) {
            Yardimci.bilgi(this, "Güncellemek için tablodan bir salon seçin.");
            return;
        }
        try {
            Salon salon = new Salon(id, Yardimci.sayiOku(txtSalonNo, "Salon no"),
                    Yardimci.sayiOku(txtSalonSatir, "Satır sayısı"), Yardimci.sayiOku(txtSalonSutun, "Sütun sayısı"));
            servis.salonKaydet(salon);
            tumunuYukle();
            temizle(tblSalon, txtSalonNo, txtSalonSatir, txtSalonSutun);
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }

    private void salonSil() {
        int i = tblSalon.getSelectedRow();
        if (i < 0) {
            Yardimci.bilgi(this, "Silmek için bir salon seçin.");
            return;
        }
        Salon salon = salonlar.get(i);
        if (Yardimci.onayla(this, salon + " silinsin mi?")) {
            try {
                servis.salonSil(salon);
                tumunuYukle();
            } catch (Exception e) {
                Yardimci.hataGoster(this, e);
            }
        }
    }

    // ---------------- SEANS ----------------

    private JPanel seansPaneli() {
        txtSeansTarih.setText(LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).format(Seans.BICIM));
        tblSeans.getSelectionModel().addListSelectionListener(e -> {
            int i = tblSeans.getSelectedRow();
            if (!e.getValueIsAdjusting() && i >= 0) {
                Seans s = seanslar.get(i);
                comboSec(cmbSeansFilm, s.getFilm().getId());
                comboSec(cmbSeansSalon, s.getSalon().getId());
                txtSeansTarih.setText(s.getTarihSaatMetin());
            }
        });
        JPanel form = formPaneli(
                new String[] { "Film:", "Salon:", "Tarih / Saat (yyyy-AA-gg SS:dd):" },
                new JComponent[] { cmbSeansFilm, cmbSeansSalon, txtSeansTarih });
        return crudPaneli(tblSeans, form,
                () -> seansKaydet(0),
                () -> seansKaydet(seciliSatir(tblSeans) < 0 ? -1 : seanslar.get(seciliSatir(tblSeans)).getId()),
                this::seansSil,
                () -> tblSeans.clearSelection());
    }

    private void seansKaydet(int id) {
        if (id < 0) {
            Yardimci.bilgi(this, "Güncellemek için tablodan bir seans seçin.");
            return;
        }
        try {
            LocalDateTime zaman = servis.tarihCoz(txtSeansTarih.getText());
            servis.seansKaydet(id, (Film) cmbSeansFilm.getSelectedItem(),
                    (Salon) cmbSeansSalon.getSelectedItem(), zaman);
            tumunuYukle();
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }

    private void seansSil() {
        int i = tblSeans.getSelectedRow();
        if (i < 0) {
            Yardimci.bilgi(this, "Silmek için bir seans seçin.");
            return;
        }
        Seans seans = seanslar.get(i);
        if (Yardimci.onayla(this, seans + " seansı silinsin mi?")) {
            try {
                servis.seansSil(seans);
                tumunuYukle();
            } catch (Exception e) {
                Yardimci.hataGoster(this, e);
            }
        }
    }

    // ---------------- ÇALIŞANLAR ----------------

    private JPanel calisanPaneli() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(new JTable(modelCalisan)), BorderLayout.CENTER);
        panel.add(lblToplamMaas, BorderLayout.SOUTH);
        return panel;
    }

    private void calisanlariYukle() throws Exception {
        modelCalisan.setRowCount(0);
        double toplam = 0;
        for (Calisan c : servis.calisanlar()) {
            String gorev;
            String ek;
            if (c instanceof GiseGorevlisi) {
                GiseGorevlisi g = (GiseGorevlisi) c;
                gorev = "Gişe Görevlisi";
                ek = g.getSatilanBiletSayisi() + " bilet x " + Yardimci.para(g.getBiletBasinaPrim());
            } else {
                gorev = "Yönetici";
                ek = Yardimci.para(((Yonetici) c).getEkOdenek());
            }
            double maas = c.maasHesapla(); // polimorfik çağrı
            toplam += maas;
            modelCalisan.addRow(new Object[] { c.getAdSoyad(), gorev, c.getEmail(),
                    Yardimci.para(c.getMaas()), ek, Yardimci.para(maas) });
        }
        lblToplamMaas.setText("Toplam maaş gideri: " + Yardimci.para(toplam));
    }

    // ---------------- ORTAK ----------------

    private JPanel crudPaneli(JTable tablo, JPanel form, Runnable ekle, Runnable guncelle,
                              Runnable sil, Runnable temizle) {
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton btnEkle = new JButton("Ekle");
        JButton btnGuncelle = new JButton("Güncelle");
        JButton btnSil = new JButton("Sil");
        JButton btnTemizle = new JButton("Temizle");
        btnEkle.addActionListener(e -> ekle.run());
        btnGuncelle.addActionListener(e -> guncelle.run());
        btnSil.addActionListener(e -> sil.run());
        btnTemizle.addActionListener(e -> temizle.run());

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        butonlar.add(btnEkle);
        butonlar.add(btnGuncelle);
        butonlar.add(btnSil);
        butonlar.add(btnTemizle);

        JPanel sag = new JPanel(new BorderLayout());
        sag.setBorder(BorderFactory.createTitledBorder("Bilgiler"));
        sag.add(form, BorderLayout.NORTH);
        sag.add(butonlar, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(tablo), BorderLayout.CENTER);
        panel.add(sag, BorderLayout.EAST);
        return panel;
    }

    private JPanel formPaneli(String[] etiketler, JComponent[] alanlar) {
        JPanel form = new JPanel(new GridLayout(0, 1, 3, 3));
        for (int i = 0; i < etiketler.length; i++) {
            form.add(new JLabel(etiketler[i]));
            form.add(alanlar[i]);
        }
        return form;
    }

    private int seciliSatir(JTable tablo) {
        return tablo.getSelectedRow();
    }

    private void temizle(JTable tablo, JTextField... alanlar) {
        tablo.clearSelection();
        for (JTextField alan : alanlar) {
            alan.setText("");
        }
    }

    private <T> void comboSec(JComboBox<T> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            T oge = combo.getItemAt(i);
            int ogeId = (oge instanceof Film) ? ((Film) oge).getId() : ((Salon) oge).getId();
            if (ogeId == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
}

package sinema.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import sinema.model.Bilet;
import sinema.model.Calisan;
import sinema.model.KrediKartiOdeme;
import sinema.model.Koltuk;
import sinema.model.Musteri;
import sinema.model.NakitOdeme;
import sinema.model.Odeme;
import sinema.model.Seans;
import sinema.servis.SatisServisi;

public class OdemeEkrani extends JDialog {

    private static final String[] TIP_KODLARI = { Bilet.TAM, Bilet.OGRENCI, Bilet.VIP, Bilet.COCUK };
    private static final String[] TIP_ADLARI = { "Tam", "Öğrenci (%30 indirim)", "VIP (+75 TL)", "Çocuk (%50 indirim)" };

    private final SatisServisi satisServisi = new SatisServisi();
    private final Seans seans;
    private final Koltuk koltuk;
    private final Musteri musteri;
    private final Calisan satan;

    private final JComboBox<String> cmbTip = new JComboBox<>(TIP_ADLARI);
    private final JLabel lblFiyat = new JLabel();
    private final JRadioButton rbNakit = new JRadioButton("Nakit");
    private final JRadioButton rbKart = new JRadioButton("Kredi Kartı");
    private final JTextField txtAlinan = new JTextField(10);
    private final JTextField txtKartNo = new JTextField(16);
    private final JTextField txtKartSahibi = new JTextField(16);
    private final CardLayout kartDuzeni = new CardLayout();
    private final JPanel pnlOdemeDetay = new JPanel(kartDuzeni);

    private boolean basarili = false;

    public OdemeEkrani(Window sahip, Seans seans, Koltuk koltuk, Musteri musteri, Calisan satan) {
        super(sahip, "Bilet Tipi ve Ödeme", ModalityType.APPLICATION_MODAL);
        this.seans = seans;
        this.koltuk = koltuk;
        this.musteri = musteri;
        this.satan = satan;

        JPanel icerik = new JPanel();
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));
        icerik.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        icerik.add(ozetPaneli());
        icerik.add(biletTipiPaneli());
        icerik.add(odemePaneli());
        add(icerik, BorderLayout.CENTER);

        JButton btnVazgec = new JButton("Vazgeç");
        JButton btnOnayla = new JButton("Onayla ve Öde");
        btnVazgec.addActionListener(e -> dispose());
        btnOnayla.addActionListener(e -> onayla());
        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        butonlar.add(btnVazgec);
        butonlar.add(btnOnayla);
        add(butonlar, BorderLayout.SOUTH);

        fiyatiGuncelle();
        pack();
        setResizable(false);
        setLocationRelativeTo(sahip);
    }

    public boolean isBasarili() {
        return basarili;
    }

    private JPanel ozetPaneli() {
        JPanel p = new JPanel(new GridLayout(0, 2, 5, 3));
        p.setBorder(BorderFactory.createTitledBorder("Özet"));
        p.add(new JLabel("Film:"));
        p.add(new JLabel(seans.getFilm().getAd()));
        p.add(new JLabel("Salon:"));
        p.add(new JLabel(seans.getSalon().toString()));
        p.add(new JLabel("Seans:"));
        p.add(new JLabel(seans.getTarihSaatMetin()));
        p.add(new JLabel("Koltuk:"));
        p.add(new JLabel(koltuk.getEtiket()));
        p.add(new JLabel("Müşteri:"));
        p.add(new JLabel(musteri.getAdSoyad()));
        return p;
    }

    private JPanel biletTipiPaneli() {
        lblFiyat.setFont(lblFiyat.getFont().deriveFont(Font.BOLD, 18f));
        lblFiyat.setForeground(new Color(0, 102, 51));
        cmbTip.addActionListener(e -> fiyatiGuncelle());

        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.setBorder(BorderFactory.createTitledBorder("Bilet Tipi"));
        p.add(new JLabel("Tip:"));
        p.add(cmbTip);
        p.add(new JLabel("Ödenecek tutar:"));
        p.add(lblFiyat);
        return p;
    }

    private JPanel odemePaneli() {
        ButtonGroup grup = new ButtonGroup();
        grup.add(rbNakit);
        grup.add(rbKart);
        rbNakit.addActionListener(e -> kartDuzeni.show(pnlOdemeDetay, "NAKIT"));
        rbKart.addActionListener(e -> kartDuzeni.show(pnlOdemeDetay, "KART"));

        JPanel nakit = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nakit.add(new JLabel("Alınan para (TL):"));
        nakit.add(txtAlinan);

        JPanel kart = new JPanel(new GridLayout(2, 2, 5, 5));
        kart.add(new JLabel("Kart No (16 hane):"));
        kart.add(txtKartNo);
        kart.add(new JLabel("Kart Sahibi:"));
        kart.add(txtKartSahibi);

        pnlOdemeDetay.add(nakit, "NAKIT");
        pnlOdemeDetay.add(kart, "KART");

        JPanel secim = new JPanel(new FlowLayout(FlowLayout.LEFT));
        secim.add(rbNakit);
        secim.add(rbKart);

        // Müşteri online alırken nakit ödeyemez; nakit sadece gişede.
        if (satan == null) {
            rbNakit.setEnabled(false);
            rbKart.setSelected(true);
            kartDuzeni.show(pnlOdemeDetay, "KART");
        } else {
            rbNakit.setSelected(true);
            kartDuzeni.show(pnlOdemeDetay, "NAKIT");
        }

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Ödeme Yöntemi"));
        p.add(secim, BorderLayout.NORTH);
        p.add(pnlOdemeDetay, BorderLayout.CENTER);
        return p;
    }

    private String seciliTipKodu() {
        return TIP_KODLARI[cmbTip.getSelectedIndex()];
    }

    private void fiyatiGuncelle() {
        lblFiyat.setText(Yardimci.para(satisServisi.fiyatHesapla(seciliTipKodu(), seans, koltuk)));
    }

    private void onayla() {
        try {
            double fiyat = satisServisi.fiyatHesapla(seciliTipKodu(), seans, koltuk);
            Odeme odeme;
            if (rbNakit.isSelected()) {
                double alinan;
                try {
                    alinan = Double.parseDouble(txtAlinan.getText().trim().replace(',', '.'));
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Alınan para geçerli bir sayı olmalı.");
                }
                if (alinan < fiyat) {
                    throw new IllegalArgumentException("Alınan para yetersiz. Ödenecek: " + Yardimci.para(fiyat));
                }
                odeme = new NakitOdeme(fiyat, alinan);
            } else {
                odeme = new KrediKartiOdeme(fiyat, txtKartNo.getText(), txtKartSahibi.getText());
            }

            Bilet bilet = satisServisi.biletSat(seans, koltuk, seciliTipKodu(), musteri, satan, odeme);

            String mesaj = "Bilet başarıyla satıldı!\n\n" + bilet;
            if (odeme instanceof NakitOdeme) {
                mesaj += "\nPara üstü: " + Yardimci.para(((NakitOdeme) odeme).paraUstu());
            } else {
                mesaj += "\nKart: " + ((KrediKartiOdeme) odeme).getMaskeliKartNo();
            }
            Yardimci.bilgi(this, mesaj);
            basarili = true;
            dispose();
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
            if (e instanceof IllegalStateException) {
                dispose();
            }
        }
    }
}

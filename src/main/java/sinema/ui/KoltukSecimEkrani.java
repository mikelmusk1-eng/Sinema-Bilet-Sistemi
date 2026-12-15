package sinema.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import sinema.model.Calisan;
import sinema.model.Koltuk;
import sinema.model.Musteri;
import sinema.model.Seans;
import sinema.servis.SatisServisi;

public class KoltukSecimEkrani extends JDialog {

    private static final Color BOS = new Color(76, 175, 80);
    private static final Color DOLU = new Color(229, 57, 53);
    private static final Color SECILI = new Color(253, 216, 53);

    private final SatisServisi satisServisi = new SatisServisi();
    private final Seans seans;
    private final Musteri musteri;
    private final Calisan satan;

    private final JPanel pnlKoltuklar = new JPanel();
    private final JLabel lblSecim = new JLabel("Seçili koltuk: -");
    private Koltuk seciliKoltuk;
    private JButton seciliButon;
    private boolean satisYapildi = false;

    public KoltukSecimEkrani(JFrame sahip, Seans seans, Musteri musteri, Calisan satan) {
        super(sahip, "Koltuk Seçimi", true);
        this.seans = seans;
        this.musteri = musteri;
        this.satan = satan;

        setLayout(new BorderLayout(10, 10));

        JLabel lblSeans = new JLabel(seans.toString(), SwingConstants.CENTER);
        lblSeans.setFont(lblSeans.getFont().deriveFont(Font.BOLD, 15f));
        JLabel lblPerde = new JLabel("PERDE", SwingConstants.CENTER);
        lblPerde.setOpaque(true);
        lblPerde.setBackground(Color.DARK_GRAY);
        lblPerde.setForeground(Color.WHITE);
        JPanel ust = new JPanel(new GridLayout(2, 1, 5, 5));
        ust.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        ust.add(lblSeans);
        ust.add(lblPerde);
        add(ust, BorderLayout.NORTH);

        pnlKoltuklar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(pnlKoltuklar, BorderLayout.CENTER);

        JPanel lejant = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lejant.add(renkKutusu(BOS, "Boş"));
        lejant.add(renkKutusu(DOLU, "Dolu"));
        lejant.add(renkKutusu(SECILI, "Seçili"));
        lejant.add(lblSecim);

        JButton btnVazgec = new JButton("Vazgeç");
        JButton btnDevam = new JButton("Devam → Ödeme");
        btnVazgec.addActionListener(e -> dispose());
        btnDevam.addActionListener(e -> odemeyeGec());
        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        butonlar.add(btnVazgec);
        butonlar.add(btnDevam);

        JPanel alt = new JPanel(new BorderLayout());
        alt.add(lejant, BorderLayout.WEST);
        alt.add(butonlar, BorderLayout.EAST);
        add(alt, BorderLayout.SOUTH);

        koltuklariCiz();
        pack();
        setLocationRelativeTo(sahip);
    }

    public boolean isSatisYapildi() {
        return satisYapildi;
    }

    private void koltuklariCiz() {
        Koltuk[][] plan;
        try {
            plan = satisServisi.koltukPlani(seans);
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
            return;
        }

        pnlKoltuklar.removeAll();
        pnlKoltuklar.setLayout(new GridLayout(plan.length, plan[0].length + 1, 4, 4));
        String oncekiSecim = seciliKoltuk == null ? null : seciliKoltuk.getEtiket();
        seciliKoltuk = null;
        seciliButon = null;

        for (Koltuk[] sira : plan) {
            JLabel lblSira = new JLabel(sira[0].getSira(), SwingConstants.CENTER);
            lblSira.setFont(lblSira.getFont().deriveFont(Font.BOLD));
            pnlKoltuklar.add(lblSira);

            for (Koltuk koltuk : sira) {
                JButton btn = new JButton(koltuk.getEtiket());
                btn.setPreferredSize(new Dimension(54, 32));
                btn.setMargin(new Insets(1, 1, 1, 1));
                btn.setFont(btn.getFont().deriveFont(11f));
                btn.setFocusPainted(false);
                btn.setOpaque(true);

                if (koltuk.isDolu()) {
                    btn.setBackground(DOLU);
                    btn.setEnabled(false);
                    btn.setToolTipText("Bu koltuk satılmış");
                } else {
                    btn.setBackground(BOS);
                    btn.addActionListener(e -> koltukTiklandi(koltuk, btn));
                    if (koltuk.getEtiket().equals(oncekiSecim)) {
                        koltukTiklandi(koltuk, btn);
                    }
                }
                pnlKoltuklar.add(btn);
            }
        }
        if (seciliKoltuk == null) {
            lblSecim.setText("Seçili koltuk: -");
        }
        pnlKoltuklar.revalidate();
        pnlKoltuklar.repaint();
    }

    private void koltukTiklandi(Koltuk koltuk, JButton btn) {
        if (seciliButon != null) {
            seciliButon.setBackground(BOS);
        }
        seciliKoltuk = koltuk;
        seciliButon = btn;
        btn.setBackground(SECILI);
        lblSecim.setText("Seçili koltuk: " + koltuk.getEtiket());
    }

    private void odemeyeGec() {
        if (seciliKoltuk == null) {
            Yardimci.bilgi(this, "Lütfen boş (yeşil) bir koltuk seçin.");
            return;
        }
        OdemeEkrani odeme = new OdemeEkrani(this, seans, seciliKoltuk, musteri, satan);
        odeme.setVisible(true);
        if (odeme.isBasarili()) {
            satisYapildi = true;
            dispose();
        } else {
            koltuklariCiz(); // bu arada başkası almış olabilir
        }
    }

    private JPanel renkKutusu(Color renk, String metin) {
        JLabel kutu = new JLabel("   ");
        kutu.setOpaque(true);
        kutu.setBackground(renk);
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        p.add(kutu);
        p.add(new JLabel(metin));
        return p;
    }
}

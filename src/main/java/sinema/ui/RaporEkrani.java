package sinema.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import sinema.model.Bilet;
import sinema.servis.RaporServisi;

public class RaporEkrani extends JPanel {

    private final RaporServisi raporServisi = new RaporServisi();

    private final JLabel lblBiletSayisi = new JLabel();
    private final JLabel lblToplamSatis = new JLabel();
    private final JLabel lblOdemeYontemi = new JLabel();
    private final JLabel lblMaasGideri = new JLabel();

    private final DefaultTableModel modelFilm = Yardimci.tabloModeli("Film", "Satılan Bilet", "Tutar");
    private final DefaultTableModel modelTip = Yardimci.tabloModeli("Bilet Tipi", "Adet", "Oran");
    private final JTextArea txtKisiler = new JTextArea(8, 60);

    public RaporEkrani() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel ozet = new JPanel(new GridLayout(2, 2, 10, 5));
        ozet.setBorder(BorderFactory.createTitledBorder("Genel Özet"));
        for (JLabel lbl : new JLabel[] { lblBiletSayisi, lblToplamSatis, lblOdemeYontemi, lblMaasGideri }) {
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 13f));
            ozet.add(lbl);
        }
        JButton btnYenile = new JButton("Yenile");
        btnYenile.addActionListener(e -> yenile());
        JPanel ust = new JPanel(new BorderLayout());
        ust.add(ozet, BorderLayout.CENTER);
        ust.add(btnYenile, BorderLayout.EAST);
        add(ust, BorderLayout.NORTH);

        JScrollPane spFilm = new JScrollPane(new JTable(modelFilm));
        spFilm.setBorder(BorderFactory.createTitledBorder("Filme Göre Satış"));
        JScrollPane spTip = new JScrollPane(new JTable(modelTip));
        spTip.setBorder(BorderFactory.createTitledBorder("Bilet Tipine Göre Dağılım"));
        JPanel tablolar = new JPanel(new GridLayout(1, 2, 10, 0));
        tablolar.add(spFilm);
        tablolar.add(spTip);
        add(tablolar, BorderLayout.CENTER);

        txtKisiler.setEditable(false);
        txtKisiler.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane spKisi = new JScrollPane(txtKisiler);
        spKisi.setBorder(BorderFactory.createTitledBorder("Kayıtlı Kişiler"));
        add(spKisi, BorderLayout.SOUTH);
    }

    public void yenile() {
        try {
            List<Bilet> biletler = raporServisi.satilanBiletler();

            lblBiletSayisi.setText("Satılan bilet: " + biletler.size());
            lblToplamSatis.setText("Toplam satış: " + Yardimci.para(raporServisi.toplamSatis(biletler)));

            Map<String, Double> yontemler = raporServisi.odemeYontemineGore();
            lblOdemeYontemi.setText("Nakit: " + Yardimci.para(yontemler.getOrDefault("NAKIT", 0.0))
                    + "  |  Kart: " + Yardimci.para(yontemler.getOrDefault("KART", 0.0)));
            lblMaasGideri.setText("Aylık maaş gideri: " + Yardimci.para(raporServisi.toplamMaasGideri()));

            modelFilm.setRowCount(0);
            Map<String, Integer> adetler = raporServisi.filmeGoreAdet(biletler);
            for (Map.Entry<String, Double> satir : raporServisi.filmeGoreSatis(biletler).entrySet()) {
                modelFilm.addRow(new Object[] { satir.getKey(), adetler.get(satir.getKey()),
                        Yardimci.para(satir.getValue()) });
            }

            modelTip.setRowCount(0);
            for (Map.Entry<String, Integer> satir : raporServisi.biletTipiDagilimi(biletler).entrySet()) {
                String oran = biletler.isEmpty() ? "-" : String.format("%%%.1f", 100.0 * satir.getValue() / biletler.size());
                modelTip.addRow(new Object[] { satir.getKey(), satir.getValue(), oran });
            }

            txtKisiler.setText(raporServisi.kisiRaporu());
            txtKisiler.setCaretPosition(0);
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }
}

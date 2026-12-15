package sinema.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import sinema.model.GiseGorevlisi;
import sinema.model.Kisi;
import sinema.model.Musteri;
import sinema.model.Yonetici;

public class AnaPencere extends JFrame {

    private final Kisi kullanici;

    public AnaPencere(Kisi kullanici) {
        super("Sinema Bilet Sistemi");
        this.kullanici = kullanici;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(ustCubuk(), BorderLayout.NORTH);
        add(sekmeler(), BorderLayout.CENTER);
    }

    private JPanel ustCubuk() {
        JLabel lblKullanici = new JLabel("Hoş geldiniz, " + kullanici.getAdSoyad() + " (" + rolAdi() + ")");
        lblKullanici.setFont(lblKullanici.getFont().deriveFont(Font.BOLD, 14f));

        JButton btnCikis = new JButton("Çıkış Yap");
        btnCikis.addActionListener(e -> {
            dispose();
            new GirisEkrani().setVisible(true);
        });

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        panel.add(lblKullanici, BorderLayout.WEST);
        panel.add(btnCikis, BorderLayout.EAST);
        return panel;
    }

    // Her rol sadece kendi ekranlarını görür.
    private JTabbedPane sekmeler() {
        JTabbedPane sekmeler = new JTabbedPane();

        if (kullanici instanceof Musteri) {
            Musteri musteri = (Musteri) kullanici;
            BiletlerimEkrani biletlerim = new BiletlerimEkrani(musteri);
            sekmeler.addTab("Bilet Al", new FilmSeansEkrani(this, musteri, null, biletlerim::yenile));
            sekmeler.addTab("Biletlerim", biletlerim);
        } else if (kullanici instanceof GiseGorevlisi) {
            sekmeler.addTab("Gişe Satışı", new FilmSeansEkrani(this, null, (GiseGorevlisi) kullanici, null));
        } else if (kullanici instanceof Yonetici) {
            YoneticiPaneli panel = new YoneticiPaneli();
            RaporEkrani rapor = new RaporEkrani();
            sekmeler.addTab("Yönetim", panel);
            sekmeler.addTab("Raporlar", rapor);
            sekmeler.addChangeListener(e -> {
                if (sekmeler.getSelectedComponent() == rapor) {
                    rapor.yenile();
                } else {
                    panel.tumunuYukle();
                }
            });
        }
        return sekmeler;
    }

    private String rolAdi() {
        if (kullanici instanceof Yonetici) {
            return "Yönetici";
        } else if (kullanici instanceof GiseGorevlisi) {
            return "Gişe Görevlisi";
        }
        return "Müşteri";
    }
}

package sinema.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import sinema.model.Kisi;
import sinema.model.Musteri;
import sinema.servis.GirisServisi;

public class GirisEkrani extends JFrame {

    private final GirisServisi girisServisi = new GirisServisi();

    private final JTextField txtEmail = new JTextField(20);
    private final JPasswordField txtSifre = new JPasswordField(20);
    private final JRadioButton rbMusteri = new JRadioButton("Müşteri", true);
    private final JRadioButton rbPersonel = new JRadioButton("Personel");

    public GirisEkrani() {
        super("Sinema Bilet Sistemi - Giriş");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel baslik = new JLabel("Sinema Bilet Sistemi", SwingConstants.CENTER);
        baslik.setFont(baslik.getFont().deriveFont(Font.BOLD, 22f));
        baslik.setBorder(BorderFactory.createEmptyBorder(15, 10, 0, 10));
        add(baslik, BorderLayout.NORTH);

        ButtonGroup grup = new ButtonGroup();
        grup.add(rbMusteri);
        grup.add(rbPersonel);
        JPanel pnlTur = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlTur.add(rbMusteri);
        pnlTur.add(rbPersonel);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        form.add(new JLabel("E-posta:"));
        form.add(txtEmail);
        form.add(new JLabel("Şifre:"));
        form.add(txtSifre);
        form.add(new JLabel("Giriş türü:"));
        form.add(pnlTur);
        add(form, BorderLayout.CENTER);

        JButton btnGiris = new JButton("Giriş Yap");
        JButton btnKayit = new JButton("Kayıt Ol");
        btnGiris.addActionListener(e -> girisYap());
        btnKayit.addActionListener(e -> kayitOl());
        JPanel butonlar = new JPanel();
        butonlar.add(btnGiris);
        butonlar.add(btnKayit);
        add(butonlar, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnGiris);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void girisYap() {
        try {
            Kisi kisi = girisServisi.girisYap(txtEmail.getText(),
                    new String(txtSifre.getPassword()), rbPersonel.isSelected());
            new AnaPencere(kisi).setVisible(true);
            dispose();
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }

    private void kayitOl() {
        JTextField txtAd = new JTextField();
        JTextField txtSoyad = new JTextField();
        JTextField txtYeniEmail = new JTextField();
        JPasswordField txtYeniSifre = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Ad:"));
        panel.add(txtAd);
        panel.add(new JLabel("Soyad:"));
        panel.add(txtSoyad);
        panel.add(new JLabel("E-posta:"));
        panel.add(txtYeniEmail);
        panel.add(new JLabel("Şifre (en az 4):"));
        panel.add(txtYeniSifre);

        int secim = JOptionPane.showConfirmDialog(this, panel, "Müşteri Kaydı",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (secim != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Musteri musteri = girisServisi.kayitOl(txtAd.getText(), txtSoyad.getText(),
                    txtYeniEmail.getText(), new String(txtYeniSifre.getPassword()));
            Yardimci.bilgi(this, "Kayıt başarılı. Hoş geldiniz, " + musteri.getAdSoyad() + "!");
            txtEmail.setText(musteri.getEmail());
            rbMusteri.setSelected(true);
            txtSifre.requestFocus();
        } catch (Exception e) {
            Yardimci.hataGoster(this, e);
        }
    }
}
